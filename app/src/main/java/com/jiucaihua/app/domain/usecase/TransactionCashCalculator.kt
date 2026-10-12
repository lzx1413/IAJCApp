package com.jiucaihua.app.domain.usecase

import com.jiucaihua.app.domain.model.InvestmentTransaction
import com.jiucaihua.app.domain.model.TransactionType

/** Calculates the CNY cash balance delta represented by one transaction. */
object TransactionCashCalculator {
    fun cashDiff(transaction: InvestmentTransaction): Double {
        val amount = transaction.effectiveAmount()
        return when (transaction.type) {
            TransactionType.BUY -> -(amount + transaction.fee + transaction.tax) * transaction.exchangeRate
            TransactionType.SELL -> (amount - transaction.fee - transaction.tax) * transaction.exchangeRate
            TransactionType.DIVIDEND -> (transaction.amount - transaction.tax) * transaction.exchangeRate
            TransactionType.FEE, TransactionType.TAX -> -transaction.amount * transaction.exchangeRate
            TransactionType.CASH_IN -> transaction.amount * transaction.exchangeRate
            TransactionType.CASH_OUT -> -transaction.amount * transaction.exchangeRate
            TransactionType.SPLIT -> 0.0
        }
    }

    private fun InvestmentTransaction.effectiveAmount(): Double =
        if (amount > 0.0) amount else quantity * price
}
