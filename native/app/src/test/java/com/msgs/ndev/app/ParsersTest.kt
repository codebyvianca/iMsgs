package com.msgs.ndev.app

import com.msgs.ndev.app.data.Parsers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ParsersTest {
    @Test
    fun promotionalSuffixOnlyMatchesP() {
        assertTrue(Parsers.isPromotionalSender("AD-AMAZON-P"))
        assertFalse(Parsers.isPromotionalSender("VM-PAYTMB-S"))
        assertFalse(Parsers.isPromotionalSender("+15551234567"))
    }

    @Test
    fun otpPrefersCodeNearKeywordAndExtractsValidity() {
        val otp = Parsers.extractOtp("On 16-11-2026 for A/c 4455, your OTP is 482913. Valid 10 mins.", "VM-HDFC", 1_000_000L)
        assertNotNull(otp)
        assertEquals("482913", otp!!.code)
        assertEquals(10, otp.validityMinutes)
        assertEquals("HDFC", otp.serviceName)
    }

    @Test
    fun otpHandlesCodeBeforeIsYour() {
        val otp = Parsers.extractOtp("2026 sale! 771204 is your verification code", "X", 0L)
        assertEquals("771204", otp?.code)
    }

    @Test
    fun transactionDebitBeforeCreditedToIsDebit() {
        val txn = Parsers.extractTransaction("1", "Rs.2,450.00 debited from A/c XX1234 and credited to AMAZON", "BANK", "VM-BANK", 0L)
        assertNotNull(txn)
        assertFalse(txn!!.isCredit)
        assertEquals("2,450.00", txn.amount)
        assertEquals("A/C …1234", txn.accountLabel)
    }

    @Test
    fun transactionReturnsNullWithoutAmount() {
        assertNull(Parsers.extractTransaction("1", "Your statement is ready", "BANK", "VM-BANK", 0L))
    }

    @Test
    fun scamDetectorFlagsPhishingLinksAndIgnoresContacts() {
        assertTrue(Parsers.isSuspicious("KYC blocked today https://sbi-kyc.co/x", "+919812345678", knownContact = false))
        assertTrue(Parsers.isSuspicious("Login now http://192.168.4.20/login", "AX-BANK", knownContact = false))
        assertFalse(Parsers.isSuspicious("claim your prize bit.ly/x", "+919812345678", knownContact = true))
        assertFalse(Parsers.isSuspicious("Rs 500 debited. Not you? Call 1800", "AX-HDFCBK", knownContact = false))
    }

    @Test
    fun normalizeAddressUsesLastTenDigitsForPhones() {
        assertEquals("9812345678", Parsers.normalizeAddress("+91 98123-45678"))
        assertEquals("VM-HDFC-S", Parsers.normalizeAddress("vm-hdfc-s"))
    }
}
