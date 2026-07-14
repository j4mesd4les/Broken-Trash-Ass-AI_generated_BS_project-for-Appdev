package com.taskmaster.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.taskmaster.app.ui.theme.*

@Composable
fun TaskMasterBottomNav(
    currentRoute: String,
    onHome: () -> Unit,
    onTasks: () -> Unit,
    onCalendar: () -> Unit,
    onAnalytics: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(DarkSurface)
            .navigationBarsPadding()
            .height(60.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        NavItem(
            icon = Icons.Default.Home,
            tint = if (currentRoute == "dashboard") Color.White else NavInactive,
            onClick = onHome
        )
        NavItem(
            icon = Icons.Default.CheckCircle,
            tint = if (currentRoute == "tasks") Color(0xFFFF9800) else NavInactive,
            onClick = onTasks
        )
        NavItem(
            icon = Icons.Default.CalendarMonth,
            tint = if (currentRoute == "calendar") Color(0xFF4CAF50) else NavInactive,
            onClick = onCalendar
        )
        NavItem(
            icon = Icons.Default.BarChart,
            tint = if (currentRoute == "analytics") Color(0xFFE53935) else NavInactive,
            onClick = onAnalytics
        )
    }
}

@Composable
fun NavItem(icon: ImageVector, tint: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(26.dp))
    }
}
