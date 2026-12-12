package com.serranoie.app.minus.presentation.ui.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.serranoie.app.minus.R
import com.serranoie.app.minus.domain.model.Transaction
import com.serranoie.app.minus.presentation.ui.theme.bodySmallCondensed
import com.serranoie.app.minus.presentation.ui.theme.displaySmallCondensed
import com.serranoie.app.minus.presentation.ui.theme.headlineMediumCondensed
import com.serranoie.app.minus.presentation.ui.theme.labelLargeCondensed
import com.serranoie.app.minus.presentation.ui.theme.labelMediumCondensed
import com.serranoie.app.minus.presentation.ui.theme.titleMediumCondensed
import com.serranoie.app.minus.presentation.util.font.format.prettyDate
import com.serranoie.app.minus.presentation.util.font.format.symbolOnlyCurrencyFormat
import java.math.BigDecimal
import java.time.LocalDate

/** Space the floating navigation bar takes at the bottom of every tab. */
internal val FloatingBarClearance = 96.dp

/** Sum of the expense amounts in [transactions] (income and adjustments are stored as negatives). */
internal fun sumSpent(transactions: List<Transaction>): BigDecimal =
    transactions.filter { it.amount > BigDecimal.ZERO }.sumOf { it.amount }

@Composable
internal fun TabHeader(
    title: String,
    caption: String? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 12.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMediumCondensed,
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (caption != null) {
            Text(
                text = caption,
                style = MaterialTheme.typography.bodySmallCondensed,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
internal fun AmountCard(
    label: String,
    amount: BigDecimal,
    currencyCode: String,
    supportingText: String? = null,
    modifier: Modifier = Modifier,
) {
    val currencyFormat = remember(currencyCode) { symbolOnlyCurrencyFormat(currencyCode) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMediumCondensed,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = currencyFormat.format(amount),
                style = MaterialTheme.typography.displaySmallCondensed,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (supportingText != null) {
                Text(
                    text = supportingText,
                    style = MaterialTheme.typography.bodySmallCondensed,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
internal fun DayHeader(
    date: LocalDate?,
    total: BigDecimal,
    currencyCode: String,
    modifier: Modifier = Modifier,
) {
    val currencyFormat = remember(currencyCode) { symbolOnlyCurrencyFormat(currencyCode) }

    Row(
        modifier =
            modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text =
                if (date == null) {
                    stringResource(R.string.activity_no_date)
                } else {
                    prettyDate(
                        date = date.atStartOfDay(),
                        showTime = false,
                        forceShowDate = true,
                        human = true,
                    )
                },
            style = MaterialTheme.typography.labelMediumCondensed,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = currencyFormat.format(total),
            style = MaterialTheme.typography.labelLargeCondensed,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
internal fun TransactionRow(
    transaction: Transaction,
    currencyCode: String,
    modifier: Modifier = Modifier,
) {
    val currencyFormat = remember(currencyCode) { symbolOnlyCurrencyFormat(currencyCode) }
    val title = transaction.comment.ifBlank { stringResource(R.string.tab_untitled_transaction) }

    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMediumCondensed,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text =
                    prettyDate(
                        date = transaction.date,
                        showTime = true,
                        forceHideDate = true,
                    ),
                style = MaterialTheme.typography.bodySmallCondensed,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = currencyFormat.format(transaction.amount),
            style = MaterialTheme.typography.titleMediumCondensed,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
internal fun StatRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMediumCondensed,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMediumCondensed,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
internal fun EmptyState(
    message: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmallCondensed,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
