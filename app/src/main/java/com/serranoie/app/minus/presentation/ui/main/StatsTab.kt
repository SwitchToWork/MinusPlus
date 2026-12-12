package com.serranoie.app.minus.presentation.ui.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.serranoie.app.minus.R
import com.serranoie.app.minus.domain.model.Transaction
import com.serranoie.app.minus.presentation.util.font.format.formatCurrencySymbolOnly
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate

/**
 * "Stats" tab: headline numbers computed from the ledger, plus a door into the full analytics screen.
 */
@Composable
fun StatsTab(
    transactions: List<Transaction>,
    currencyCode: String,
    onOpenFullAnalytics: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val today = LocalDate.now()
    val monthStart = today.withDayOfMonth(1)
    val weekStart = today.minusDays(6)

    val expenses =
        remember(transactions) {
            transactions.filter { it.amount > BigDecimal.ZERO && it.date != null }
        }

    val todayTotal =
        remember(expenses, today) {
            sumSpent(expenses.filter { it.date?.toLocalDate() == today })
        }
    val weekTotal =
        remember(expenses, weekStart) {
            sumSpent(expenses.filter { !it.date!!.toLocalDate().isBefore(weekStart) })
        }
    val monthTransactions =
        remember(expenses, monthStart) {
            expenses.filter { !it.date!!.toLocalDate().isBefore(monthStart) }
        }
    val monthTotal = remember(monthTransactions) { sumSpent(monthTransactions) }
    val dailyAverage =
        remember(monthTotal, today) {
            if (today.dayOfMonth <= 0) {
                BigDecimal.ZERO
            } else {
                monthTotal.divide(BigDecimal(today.dayOfMonth), 2, RoundingMode.HALF_UP)
            }
        }
    val biggestExpense = remember(monthTransactions) { monthTransactions.maxByOrNull { it.amount } }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState()),
    ) {
        TabHeader(
            title = stringResource(R.string.tab_stats),
            caption = stringResource(R.string.stats_caption),
        )
        AmountCard(
            modifier = Modifier.padding(horizontal = 20.dp),
            label = stringResource(R.string.stats_month_spent_label),
            amount = monthTotal,
            currencyCode = currencyCode,
            supportingText = stringResource(R.string.stats_month_entries, monthTransactions.size),
        )

        Column(modifier = Modifier.padding(top = 16.dp)) {
            StatRow(
                label = stringResource(R.string.stats_today),
                value = formatCurrencySymbolOnly(todayTotal, currencyCode),
            )
            HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp))
            StatRow(
                label = stringResource(R.string.stats_last_seven_days),
                value = formatCurrencySymbolOnly(weekTotal, currencyCode),
            )
            HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp))
            StatRow(
                label = stringResource(R.string.stats_daily_average),
                value = formatCurrencySymbolOnly(dailyAverage, currencyCode),
            )
            HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp))
            StatRow(
                label = stringResource(R.string.stats_biggest_expense),
                value =
                    biggestExpense?.let {
                        formatCurrencySymbolOnly(it.amount, currencyCode)
                    } ?: stringResource(R.string.stats_no_data),
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.stats_full_analytics_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(onClick = onOpenFullAnalytics) {
                Text(
                    text = stringResource(R.string.stats_open_analytics),
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}
