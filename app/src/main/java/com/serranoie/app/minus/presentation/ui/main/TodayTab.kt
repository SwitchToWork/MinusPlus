package com.serranoie.app.minus.presentation.ui.main

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.serranoie.app.minus.R
import com.serranoie.app.minus.domain.model.Transaction
import java.math.BigDecimal
import java.time.LocalDate

/**
 * "Today's" tab: everything logged today, with the total spent so far.
 */
@Composable
fun TodayTab(
    transactions: List<Transaction>,
    currencyCode: String,
    modifier: Modifier = Modifier,
) {
    val today = LocalDate.now()
    val todaysTransactions =
        remember(transactions, today) {
            transactions
                .filter { it.date?.toLocalDate() == today }
                .sortedByDescending { it.date }
        }
    val spentToday = remember(todaysTransactions) { sumSpent(todaysTransactions) }

    Column(
        modifier = modifier.fillMaxSize().statusBarsPadding(),
    ) {
        TabHeader(
            title = stringResource(R.string.tab_today),
            caption = today.format(TAB_DATE_FORMATTER),
        )
        AmountCard(
            modifier = Modifier.padding(horizontal = 20.dp),
            label = stringResource(R.string.today_spent_label),
            amount = spentToday,
            currencyCode = currencyCode,
            supportingText =
                if (todaysTransactions.isEmpty()) {
                    stringResource(R.string.today_empty_hint)
                } else {
                    stringResource(R.string.today_count_label, todaysTransactions.size)
                },
        )

        if (todaysTransactions.isEmpty()) {
            EmptyState(message = stringResource(R.string.today_empty))
        } else {
            Text(
                text = stringResource(R.string.today_entries_label),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 20.dp, top = 24.dp, bottom = 8.dp),
            )
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                items(todaysTransactions, key = { it.id }) { transaction ->
                    TransactionRow(
                        transaction = transaction,
                        currencyCode = currencyCode,
                    )
                }
            }
        }
    }
}
