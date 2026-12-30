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

    @Test
    fun `broker connect uses MT5 own account and keeps funds with trader`() {
        val empty = com.example.data.BrokerConnectConfig()
        assertEquals("MT5", empty.type)
        assertTrue(empty.userOwnAccount)
        assertTrue(empty.executeSignal)
        assertTrue(empty.moneyStaysWithTrader)
        assertEquals(false, empty.isMetadataComplete)

        val ready = empty.copy(broker = "Exness", mt5Login = "123456", server = "Exness-MT5Real")
        assertTrue(ready.isMetadataComplete)
    }

    @Test
    fun `rewards account tracks credits plan referral and traffic earnings`() {
        val initial = com.example.data.RewardsAccountState()
        assertEquals(100, initial.credits)
        assertEquals("FREE", initial.subscriptionPlan)
        assertEquals(0, initial.trafficViews)
        assertEquals("BISHMEEZY", initial.referralCode)
        assertEquals(0.0, initial.trafficEarned, 0.0001)

        val earned = initial.copy(trafficViews = 500)
        assertEquals(0.50, earned.trafficEarned, 0.0001)
        assertEquals(0.50, earned.appEarningsWallet, 0.0001)
    }

    @Test
    fun `top traders sample leaderboard matches configured order`() {
        val board = com.example.data.sampleTopTraders
        assertEquals(3, board.size)
        assertEquals("Bishmeezy", board[0].name)
        assertEquals("+$12,450", board[0].profitDisplay)
        assertEquals("Andrene", board[1].name)
        assertEquals("+$8,920", board[1].profitDisplay)
        assertEquals("TraderKing", board[2].name)
        assertEquals("+$5,310", board[2].profitDisplay)
    }

    @Test
    fun `private admin overview 60-40 split matches sample revenue projection`() {
        val split = com.example.data.PayoutSplit(totalAmount = 24860.0, andrenePercent = 40, bishmeezyPercent = 60)
        assertEquals(14916.0, split.bishmeezyAmount, 0.001)
        assertEquals(9944.0, split.andreneAmount, 0.001)
    }

    @Test
    fun `orova gold vault calculates troy ounce value accurately`() {
        val vault = com.example.data.OrovaGoldVaultState(goldGrams = 10.0, goldPricePerOz = 2650.0)
        assertEquals(852, kotlin.math.round(vault.goldValueUsd).toInt())
        assertEquals(85.20, vault.pricePerGramUsd, 0.01)
        assertEquals("https://api.gold-api.com/price/XAU", com.example.data.OrovaGoldVaultState.GOLD_API_XAU_URL)
        val boughtGrams = 100.0 / vault.pricePerGramUsd
        assertEquals(1.17, boughtGrams, 0.01)
    }

    @Test
    fun `owner bank payout details masks account numbers securely and validates setup`() {
        val empty = com.example.data.OwnerBankPayoutDetails()
        assertEquals(false, empty.isConfigured)
        assertEquals("", empty.maskedAccountNumber)

        val dummy = com.example.data.OwnerBankPayoutDetails(
            bankName = "Example Bank",
            accountHolder = "Sample Holder",
            accountNumber = "1234567890",
            accountType = "Checking",
            branch = "Main Branch",
        )
        assertTrue(dummy.isConfigured)
        assertEquals("••••••7890", dummy.maskedAccountNumber)

        val shortNumber = dummy.copy(accountNumber = "1234")
        assertEquals("1234", shortNumber.maskedAccountNumber)
    }
}

