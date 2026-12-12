package com.serranoie.app.minus.presentation.ui.main

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.serranoie.app.minus.R
import com.serranoie.app.minus.domain.model.Transaction
import java.time.LocalDate

/**
 * "Activity" tab: the full ledger, newest first, grouped by day.
 */
@Composable
fun ActivityTab(
    transactions: List<Transaction>,
    currencyCode: String,
    modifier: Modifier = Modifier,
) {
    val groupedTransactions =
        remember(transactions) {
            transactions
                .sortedByDescending { it.date }
                .groupBy { it.date?.toLocalDate() }
        }

    Column(
        modifier = modifier.fillMaxSize().statusBarsPadding(),
    ) {
        TabHeader(
            title = stringResource(R.string.tab_activity),
            caption =
                if (transactions.isEmpty()) {
                    null
                } else {
                    stringResource(R.string.activity_count_label, transactions.size)
                },
        )

        if (transactions.isEmpty()) {
            EmptyState(message = stringResource(R.string.activity_empty))
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(bottom = FloatingBarClearance),
            ) {
                groupedTransactions.forEach { (date, dayTransactions) ->
                    item(key = "header-${date ?: LocalDate.MIN}") {
                        DayHeader(
                            date = date,
                            total = sumSpent(dayTransactions),
                            currencyCode = currencyCode,
                        )
                    }
                    items(dayTransactions, key = { it.id }) { transaction ->
                        TransactionRow(
                            transaction = transaction,
                            currencyCode = currencyCode,
                        )
                    }
                }
            }
        }
    }
}
