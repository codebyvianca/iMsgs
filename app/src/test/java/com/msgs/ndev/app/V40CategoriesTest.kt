package com.msgs.ndev.app

import com.msgs.ndev.app.data.Parsers
import org.junit.Assert.assertEquals
import org.junit.Test

class V40CategoriesTest {
    @Test
    fun creditsAreIncome() {
        assertEquals("Income", Parsers.categorizeTransaction("Rs. 500 credited", "BANK", true))
    }

    @Test
    fun debitsAreCategorizedByMerchantKeywords() {
        assertEquals("Food", Parsers.categorizeTransaction("Paid Rs. 450 to Zomato via UPI", "PAYTM", false))
        assertEquals("Shopping", Parsers.categorizeTransaction("Rs. 1,299 debited at AMAZON.IN", "HDFC", false))
        assertEquals("Bills", Parsers.categorizeTransaction("Electricity bill Rs. 900 debited", "BANK", false))
        assertEquals("Bills", Parsers.categorizeTransaction("Jio recharge Rs. 239 paid", "BANK", false))
        assertEquals("Transfers", Parsers.categorizeTransaction("Sent Rs. 2,000 to RAHUL via UPI", "PHONEPE", false))
        assertEquals("Other", Parsers.categorizeTransaction("Rs. 100 debited at STATIONERY POINT", "BANK", false))
    }

    @Test
    fun extractTransactionCarriesCategory() {
        val txn = Parsers.extractTransaction("1", "Rs. 450 debited to Swiggy", "PAYTM", "VM-PAYTM-S", 0L)
        assertEquals("Food", txn?.category)
    }
}
