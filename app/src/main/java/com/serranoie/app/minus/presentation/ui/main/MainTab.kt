package com.serranoie.app.minus.presentation.ui.main

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Today
import androidx.compose.ui.graphics.vector.ImageVector
import com.serranoie.app.minus.R

/**
 * Top level destinations reachable from the bottom navigation bar.
 */
enum class MainTab(
    val labelRes: Int,
    val icon: ImageVector,
) {
    HOME(R.string.tab_home, Icons.Rounded.Home),
    ACTIVITY(R.string.tab_activity, Icons.Rounded.ReceiptLong),
    TODAY(R.string.tab_today, Icons.Rounded.Today),
    STATS(R.string.tab_stats, Icons.Rounded.BarChart),
}
