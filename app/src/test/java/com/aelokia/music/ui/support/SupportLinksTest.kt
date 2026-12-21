package com.aelokia.music.ui.support

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Guards the donation wallet address: it must stay the exact configured
 * value, complete and untruncated, so the copy feature never copies a
 * modified or partial address.
 */
class SupportLinksTest {

    @Test
    fun usdtAddress_isTheExactConfiguredAddress() {
        assertEquals("0x0594c6816E35E71E51bFc4322565e8D94A2ae406", SupportLinks.USDT_ADDRESS)
    }

    @Test
    fun usdtAddress_isACompleteUntruncatedEvmAddress() {
        assertEquals(42, SupportLinks.USDT_ADDRESS.length)
        assertTrue(
            "address must be 0x + 40 hex characters",
            SupportLinks.USDT_ADDRESS.matches(Regex("^0x[0-9a-fA-F]{40}$")),
        )
    }

    @Test
    fun usdtAddress_hasNoWhitespaceOrFormatting() {
        assertTrue(SupportLinks.USDT_ADDRESS == SupportLinks.USDT_ADDRESS.trim())
        assertTrue(!SupportLinks.USDT_ADDRESS.contains(" "))
    }
}
