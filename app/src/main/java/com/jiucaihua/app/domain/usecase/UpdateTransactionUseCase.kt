package com.jiucaihua.app.domain.usecase

import android.content.SharedPreferences
import com.jiucaihua.app.domain.model.InvestmentTransaction
import com.jiucaihua.app.domain.model.TransactionType
import com.jiucaihua.app.domain.repository.TransactionRepository
import javax.inject.Inject
import javax.inject.Named

class UpdateTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val rebuildHoldingsUseCase: RebuildHoldingsUseCase,
    @param:Named("appPrefs") private val prefs: SharedPreferences,
) {
    suspend operator fun invoke(transaction: InvestmentTransaction) {
        require(transaction.id > 0L) { "交易记录不存在" }
        validate(transaction)
        val old = transactionRepository.getById(transaction.id)
            ?: throw IllegalArgumentException("交易记录不存在")
        val updated = transaction.copy(updatedAt = System.currentTimeMillis())
        transactionRepository.updateTransaction(updated)

        val cashDelta = TransactionCashCalculator.cashDiff(updated) -
            TransactionCashCalculator.cashDiff(old)
        if (cashDelta != 0.0) {
            val current = prefs.getFloat(KEY_CASH, 0f).toDouble()
            prefs.edit().putFloat(KEY_CASH, (current + cashDelta).toFloat()).apply()
        }

        val oldKey = old.code?.let { code -> old.marketType?.let { code to it } }
        val newKey = updated.code?.let { code -> updated.marketType?.let { code to it } }
        if (oldKey != null) rebuildHoldingsUseCase.rebuildOne(oldKey.first, oldKey.second)
        if (newKey != null && newKey != oldKey) rebuildHoldingsUseCase.rebuildOne(newKey.first, newKey.second)
    }

    private fun validate(transaction: InvestmentTransaction) {
        when (transaction.type) {
            TransactionType.BUY, TransactionType.SELL -> {
                require(!transaction.code.isNullOrBlank()) { "交易缺少证券代码" }
                require(transaction.marketType != null) { "交易缺少市场类型" }
                require(transaction.quantity > 0.0) { "交易数量必须大于 0" }
                require(transaction.price > 0.0 || transaction.amount > 0.0) { "交易价格或金额必须大于 0" }
            }
            TransactionType.SPLIT -> require(transaction.quantity > 0.0) { "拆股比例必须大于 0" }
            TransactionType.DIVIDEND, TransactionType.FEE, TransactionType.TAX,
            TransactionType.CASH_IN, TransactionType.CASH_OUT ->
                require(transaction.amount > 0.0) { "交易金额必须大于 0" }
        }
    }

    private companion object { const val KEY_CASH = "cash" }
}
