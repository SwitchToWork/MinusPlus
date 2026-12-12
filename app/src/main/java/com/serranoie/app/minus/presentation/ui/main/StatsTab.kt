package com.serranoie.app.minus.presentation.ui.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.serranoie.app.minus.R
import com.serranoie.app.minus.domain.model.Transaction
import com.serranoie.app.minus.presentation.ui.theme.bodySmallCondensed
import com.serranoie.app.minus.presentation.ui.theme.titleMediumCondensed
import com.serranoie.app.minus.presentation.util.font.format.symbolOnlyCurrencyFormat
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
    val currencyFormat = remember(currencyCode) { symbolOnlyCurrencyFormat(currencyCode) }

    val expenses =
        remember(transactions) {
            transactions.filter { it.amount > BigDecimal.ZERO && it.date != null }
        }

    val todayTotal = remember(expenses, today) { sumSpent(expenses.filter { it.date?.toLocalDate() == today }) }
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
            modifier = Modifier.padding(horizontal = 16.dp),
            label = stringResource(R.string.stats_month_spent_label),
            amount = monthTotal,
            currencyCode = currencyCode,
            supportingText = stringResource(R.string.stats_month_entries, monthTransactions.size),
        )

        Column(modifier = Modifier.padding(top = 12.dp)) {
            StatRow(
                label = stringResource(R.string.stats_today),
                value = currencyFormat.format(todayTotal),
            )
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = MaterialTheme.colorScheme.outlineVariant,
            )
            StatRow(
                label = stringResource(R.string.stats_last_seven_days),
                value = currencyFormat.format(weekTotal),
            )
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = MaterialTheme.colorScheme.outlineVariant,
            )
            StatRow(
                label = stringResource(R.string.stats_daily_average),
                value = currencyFormat.format(dailyAverage),
            )
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = MaterialTheme.colorScheme.outlineVariant,
            )
            StatRow(
                label = stringResource(R.string.stats_biggest_expense),
                value =
                    biggestExpense?.let { currencyFormat.format(it.amount) }
                        ?: stringResource(R.string.stats_no_data),
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.stats_full_analytics_hint),
                style = MaterialTheme.typography.bodySmallCondensed,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                onClick = onOpenFullAnalytics,
                shape = CircleShape,
            ) {
                Text(
                    text = stringResource(R.string.stats_open_analytics),
                    style = MaterialTheme.typography.titleMediumCondensed,
                )
            }
        }

        Spacer(modifier = Modifier.height(FloatingBarClearance))
    }
}
