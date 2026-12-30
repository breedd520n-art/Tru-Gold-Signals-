package com.example

import com.example.data.PayoutSplit
import com.example.data.SignalDirection
import com.example.data.SignalSeedData
import com.example.data.Timeframe
import com.example.data.TradingSignal
import com.example.ui.CalculatorState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TruGoldLogicTest {

    @Test
    fun `payout split calculates 40 and 60 percent correctly`() {
        val split = PayoutSplit(totalAmount = 100.0)
        assertEquals(40.0, split.andreneAmount, 0.001)
        assertEquals(60.0, split.bishmeezyAmount, 0.001)
    }

    @Test
    fun `position calculator computes gold lot size and potential profit`() {
        val calc = CalculatorState(
            balanceInput = "10000",
            riskPercentInput = "1.0",
            stopLossPointsInput = "10.0",
            rewardRatioInput = "2.5",
        )
        assertEquals(100.0, calc.riskDollars, 0.001)
        assertEquals(0.10, calc.recommendedLots, 0.001)
        assertEquals(250.0, calc.potentialProfit, 0.001)
    }

    @Test
    fun `telegram signal message includes pair entry target stop and confidence`() {
        val signal = TradingSignal(
            id = "t1",
            pair = "XAU/USD",
            direction = SignalDirection.BUY,
            entryPrice = 2385.47,
            takeProfit = 2412.00,
            stopLoss = 2376.00,
            confidence = 93,
            timeframe = Timeframe.M15,
            title = "BezzlePulse Buy",
        )
        val text = signal.formatTelegramText()
        assertTrue(text.contains("XAU/USD"))
        assertTrue(text.contains("2,385.47"))
        assertTrue(text.contains("2,412.00"))
        assertTrue(text.contains("2,376.00"))
        assertTrue(text.contains("93%"))
    }

    @Test
    fun `seed base data matches updated BezzlePulse configuration`() {
        assertEquals(2385.47, SignalSeedData.BASE_PRICE, 0.001)
        assertEquals(93, SignalSeedData.BASE_SCORE)
        assertEquals("Andrene Ms Brouwney Brown", SignalSeedData.CREDIT_NAME)
    }

    @Test
    fun `payment rules include all five gateways and automatic payout`() {
        val rules = com.example.data.PaymentRules()
        assertTrue(rules.everybodyGetPaid)
        assertTrue(rules.neverStopPeopleMoney)
        assertTrue(rules.neverDisappointPeople)
        assertEquals("automatic", rules.payoutMode)
        assertEquals(
            listOf("stripe", "paypal", "wipay", "lynk", "bank_transfer"),
            rules.gateways.map { it.key },
        )
    }

    @Test
    fun `supported crypto coins and networks match configuration`() {
        assertEquals("Bitcoin", com.example.data.CryptoCoin.BTC.displayName)
        assertEquals(listOf("bitcoin"), com.example.data.CryptoCoin.BTC.networks)
        assertEquals("Tether", com.example.data.CryptoCoin.USDT.displayName)
        assertEquals(listOf("TRC20", "ERC20", "BEP20", "SOL"), com.example.data.CryptoCoin.USDT.networks)
        assertEquals("Tron", com.example.data.CryptoCoin.TRX.displayName)
        assertEquals(listOf("TRON"), com.example.data.CryptoCoin.TRX.networks)
        assertEquals("TRC20 network", com.example.data.CryptoCoin.TRX.note)
        assertEquals("Ethereum", com.example.data.CryptoCoin.ETH.displayName)
        assertEquals(listOf("ERC20"), com.example.data.CryptoCoin.ETH.networks)
        assertEquals("Solana", com.example.data.CryptoCoin.SOL.displayName)
        assertEquals(listOf("solana"), com.example.data.CryptoCoin.SOL.networks)
        assertEquals("BNB", com.example.data.CryptoCoin.BNB.displayName)
        assertEquals(listOf("BEP20"), com.example.data.CryptoCoin.BNB.networks)

        val mismatched = com.example.data.IntegrationConfig(
            selectedCryptoCoin = "BTC",
            selectedCryptoNetwork = "TRC20",
        )
        assertEquals("bitcoin", mismatched.activeCryptoNetwork)
    }

    @Test
    fun `pricing policy uses low price credits and small fee per use`() {
        val pricing = com.example.data.PricingPolicy()
        assertTrue(pricing.reasonable)
        assertEquals(false, pricing.expensive)
        assertEquals("low_price", pricing.credits)
        assertEquals("small_fee_per_use", pricing.dataUsage)
    }

    @Test
    fun `business registration matches certificate public fields`() {
        val reg = com.example.data.BusinessRegistration()
        assertEquals("BEZZLE BEZZLE ENT.", reg.businessName)
        assertEquals("15945/2026", reg.registrationNumber)
        assertEquals("Joel Samuel Oakley", reg.proprietor)
        assertEquals("October 23, 2026", reg.registeredDate)
        assertEquals("October 24, 2029", reg.expiresDate)
        assertEquals("https://www.orcjamaica.com", reg.verifyUrl)
    }

    @Test
    fun `revenue split divides gross earnings across user pool and 40-60 owners`() {
        val breakdown = com.example.data.RevenueSplitBreakdown(
            grossRevenue = 1250.0,
            userPoolPercent = 20,
            andreneOwnerPercent = 40,
            bishmeezyOwnerPercent = 60,
        )
        assertEquals(250.0, breakdown.userPoolAmount, 0.001)
        assertEquals(1000.0, breakdown.ownersPoolAmount, 0.001)
        assertEquals(400.0, breakdown.andreneAmount, 0.001)
        assertEquals(600.0, breakdown.bishmeezyAmount, 0.001)
    }

    @Test
    fun `creator pin hashing verifies matching pin and rejects wrong pin`() {
        val salt = com.example.data.CreatorPinSecurity.generateSaltHex()
        val hash = com.example.data.CreatorPinSecurity.hashPin("4829", salt)
        assertTrue(com.example.data.CreatorPinSecurity.verifyPin("4829", salt, hash))
        assertEquals(false, com.example.data.CreatorPinSecurity.verifyPin("1111", salt, hash))
        assertEquals(false, com.example.data.CreatorPinSecurity.isValidPin("12"))
    }
}
