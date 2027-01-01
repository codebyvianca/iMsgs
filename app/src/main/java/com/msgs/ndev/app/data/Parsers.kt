package com.msgs.ndev.app.data

object Parsers {
    enum class MessageCategory { PERSONAL, OTP, BANKING, PROMOTIONAL }

    private val promoSuffix = Regex("""-P$""", RegexOption.IGNORE_CASE)
    private val otpWord = Regex("""\b(otp|code|pin|passcode|verification|one[- ]time)\b""", RegexOption.IGNORE_CASE)
    private val amountPattern = Regex("""(?:\b(?:rs\.?|inr)|₹)\s?([\d,]+(?:\.\d{1,2})?)""", RegexOption.IGNORE_CASE)
    private val accountPattern = Regex(
        """(?:a/c|acct|account|card)(?:\s*no\.?)?[\s:]*(?:ending(?:\s+with)?\s*|[x*]+\s*)?(\d{3,6})\b""",
        RegexOption.IGNORE_CASE,
    )
    private val creditWord = Regex("""\b(credited|received|deposited|refund(?:ed)?|reversed)\b""", RegexOption.IGNORE_CASE)
    private val debitWord = Regex("""\b(debited|spent|paid|withdrawn|purchase(?:d)?)\b""", RegexOption.IGNORE_CASE)
    private val nonCompletedTxn = Regex("""\b(not\s+debited|will\s+be\s+debited|auto[- ]?pay\s+mandate|mandate\s+created|transaction\s+failed|txn\s+failed|declined|unsuccessful)\b""", RegexOption.IGNORE_CASE)
    private val balancePrefix = Regex("""(?:avl\.?|available|clear|closing|current)\s*bal(?:ance)?\s*[:\-]?\s*$""", RegexOption.IGNORE_CASE)
    private val promoAmountPrefix = Regex("""\b(?:flat|upto|up\s+to|save|get|win|earn)\s+$""", RegexOption.IGNORE_CASE)
    private val validityMinutes = Regex("""valid\s+(?:for\s+)?(\d{1,3})\s*(?:min|mins|minute|minutes)\b""", RegexOption.IGNORE_CASE)

    private val otpCodePatterns = listOf(
        Regex("""\b(?:otp|code|pin|passcode|password)\b[^\d]{0,20}?\b(\d{4,8})\b""", RegexOption.IGNORE_CASE),
        Regex("""\b(\d{4,8})\b\s*(?:is\s+(?:your|the|ur)|as\s+(?:your|the))""", RegexOption.IGNORE_CASE),
        Regex("""(?:verify|verification|authenticate)[\s\S]{0,40}?\b(\d{4,8})\b""", RegexOption.IGNORE_CASE),
        Regex("""\b(\d{4,8})\b"""),
    )

    private val urlPattern = Regex("""\b(?:https?://|www\.)\S+\b|\b[a-z0-9-]+\.(?:bit\.ly|tinyurl\.com|top|xyz|co|tk|ml|ga|cf|gq)\b(?:/\S*)?""", RegexOption.IGNORE_CASE)
    private val suspiciousUrl = Regex("""(?:https?://)?(?:\d{1,3}(?:\.\d{1,3}){3}|xn--|[^/\s]+\.(?:top|xyz|tk|ml|ga|cf|gq)(?:/|$|\b)|bit\.ly/|tinyurl\.com/)""", RegexOption.IGNORE_CASE)
    private val scamLure = Regex("""\b(kyc|account\s+(?:will\s+be\s+)?blocked|parcel\s+(?:is\s+)?on\s+hold|pay\s+fee|claim\s+your\s+prize|lottery|suspended)\b""", RegexOption.IGNORE_CASE)
    private val phoneSender = Regex("""^\+?\d{7,}$""")

    fun isPromotionalSender(sender: String): Boolean = promoSuffix.containsMatchIn(sender.trim())

    fun normalizeAddress(address: String): String {
        val trimmed = address.trim()
        val digits = trimmed.filter(Char::isDigit)
        return when {
            digits.length >= 10 && trimmed.all { it.isDigit() || it in "+- ()" } -> digits.takeLast(10)
            else -> trimmed.uppercase()
        }
    }

    fun classify(body: String, sender: String): MessageCategory {
        if (isPromotionalSender(sender)) return MessageCategory.PROMOTIONAL
        if (otpWord.containsMatchIn(body) && extractOtp(body, sender, 0L) != null) return MessageCategory.OTP
        if (amountPattern.containsMatchIn(body) && (creditWord.containsMatchIn(body) || debitWord.containsMatchIn(body))) {
            return MessageCategory.BANKING
        }
        return MessageCategory.PERSONAL
    }

    fun extractOtp(body: String, sender: String, timestampMs: Long): OtpItem? {
        if (!otpWord.containsMatchIn(body)) return null
        val code = otpCodePatterns.firstNotNullOfOrNull { it.find(body)?.groupValues?.getOrNull(1) } ?: return null
        val minutes = validityMinutes.find(body)?.groupValues?.getOrNull(1)?.toIntOrNull()
        val ttlMinutes = minutes ?: 10
        val service = cleanSender(sender)
        return OtpItem(
            code = code,
            serviceName = service,
            validityMinutes = minutes,
            timestampMs = timestampMs,
            expiresAtMs = timestampMs + ttlMinutes * 60_000L,
            address = sender,
        )
    }

    fun categorizeTransaction(body: String, senderName: String, isCredit: Boolean): String {
        if (isCredit) return "Income"
        val haystack = "$body $senderName".lowercase()
        fun has(vararg words: String) = words.any { it in haystack }
        return when {
            has("zomato", "swiggy", "restaurant", "cafe", "coffee", "pizza", "domino", "mcdonald", "burger", "bakery", "blinkit", "zepto", "food") -> "Food"
            has("amazon", "flipkart", "myntra", "ajio", "store", "shop", "mart", "mall") -> "Shopping"
            has("electric", "bill", "recharge", "broadband", "wifi", "insurance", "premium", "emi", "fuel", "petrol", "diesel", "hpcl", "indian oil", "bpcl") -> "Bills"
            has("transfer", "sent to", "paid to", "upi/", "via upi", "sent rs", "neft", "imps", "rtgs") -> "Transfers"
            else -> "Other"
        }
    }

    fun parseAmountValue(amount: String): Double =
        amount.replace(",", "").toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0

    fun formatInr(amount: Double): String {
        val rounded = kotlin.math.round(amount * 100.0) / 100.0
        val whole = rounded.toLong()
        val frac = kotlin.math.round((rounded - whole) * 100.0).toInt()
        val digits = whole.toString()
        val formattedWhole = if (digits.length <= 3) {
            digits
        } else {
            val tail = digits.takeLast(3)
            val head = digits.dropLast(3).reversed().chunked(2).joinToString(",").reversed()
            "$head,$tail"
        }
        return if (frac == 0) "₹$formattedWhole" else "₹$formattedWhole.${frac.toString().padStart(2, '0')}"
    }

    fun extractTransaction(id: String, body: String, senderName: String, address: String, timestampMs: Long): TransactionItem? {
        if (isPromotionalSender(address)) return null
        if (nonCompletedTxn.containsMatchIn(body)) return null
        val creditMatch = creditWord.find(body)
        val debitMatch = debitWord.find(body)
        if (creditMatch == null && debitMatch == null) return null

        val creditStart = creditMatch?.range?.first
        val debitStart = debitMatch?.range?.first
        val isCredit = creditStart != null && (debitStart == null || creditStart < debitStart)
        val anchorPos = creditStart ?: debitStart ?: return null

        val candidates = amountPattern.findAll(body).filter { match ->
            val before = body.substring((match.range.first - 28).coerceAtLeast(0), match.range.first)
            !balancePrefix.containsMatchIn(before) && !promoAmountPrefix.containsMatchIn(before)
        }.toList()

        val chosen = candidates.minByOrNull { kotlin.math.abs(it.range.first - anchorPos) } ?: return null
        val amount = chosen.groupValues.getOrNull(1) ?: return null
        if (parseAmountValue(amount) <= 0.0) return null

        val acct = accountPattern.find(body)?.groupValues?.getOrNull(1)
        return TransactionItem(
            id = id,
            amount = amount,
            isCredit = isCredit,
            accountLabel = if (acct != null) "A/C …$acct" else cleanSender(senderName),
            senderName = senderName,
            timestampMs = timestampMs,
            address = address,
            category = categorizeTransaction(body, senderName, isCredit),
        )
    }

    fun isSuspicious(body: String, sender: String, knownContact: Boolean = false): Boolean {
        if (knownContact) return false
        val urls = urlPattern.findAll(body).map { it.value }.toList()
        if (urls.isEmpty()) return false
        if (urls.any { suspiciousUrl.containsMatchIn(it) }) return true
        return phoneSender.matches(sender.replace(Regex("""[\s\-()]"""), "")) && scamLure.containsMatchIn(body)
    }

    fun matchesBlockedKeyword(body: String, keywords: List<String>): Boolean {
        if (keywords.isEmpty()) return false
        val lower = body.lowercase()
        return keywords.any { kw ->
            val trimmed = kw.trim().lowercase()
            trimmed.isNotEmpty() && lower.contains(trimmed)
        }
    }

    fun cleanSender(sender: String): String {
        val stripped = sender.replace(Regex("""^[A-Z]{2}-"""), "").replace(Regex("""-[A-Z]$"""), "")
        return stripped.ifBlank { sender }
    }
}
