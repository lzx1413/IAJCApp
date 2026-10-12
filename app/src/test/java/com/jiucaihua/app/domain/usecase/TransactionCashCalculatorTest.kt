package com.jiucaihua.app.domain.usecase

import com.jiucaihua.app.domain.model.InvestmentTransaction
import com.jiucaihua.app.domain.model.MarketType
import com.jiucaihua.app.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Test

class TransactionCashCalculatorTest {
    @Test
    fun buyIncludesFeesAndExchangeRate() {
        val transaction = InvestmentTransaction(
            code = "00700",
            marketType = MarketType.HK_STOCK,
            type = TransactionType.BUY,
            tradeDate = 1L,
            quantity = 10.0,
            price = 20.0,
            fee = 2.0,
            exchangeRate = 0.92,
        )

        assertEquals(-185.84, TransactionCashCalculator.cashDiff(transaction), 0.0001)
    }

    @Test
    fun editingBuyToHigherAmountReturnsOnlyDifference() {
        val old = InvestmentTransaction(
            type = TransactionType.BUY,
            tradeDate = 1L,
            quantity = 10.0,
            price = 10.0,
        )
        val updated = old.copy(price = 12.0)

        assertEquals(-20.0, TransactionCashCalculator.cashDiff(updated) - TransactionCashCalculator.cashDiff(old), 0.0001)
    }

    @Test
    fun dividendSubtractsTaxFromCashIncrease() {
        val transaction = InvestmentTransaction(
            type = TransactionType.DIVIDEND,
            tradeDate = 1L,
            amount = 100.0,
            tax = 3.0,
            exchangeRate = 7.2,
        )

        assertEquals(698.4, TransactionCashCalculator.cashDiff(transaction), 0.0001)
    }
}
