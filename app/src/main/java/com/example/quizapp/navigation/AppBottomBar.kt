package com.example.quizapp.navigation

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey

@Composable
fun AppBottomBar(
    modifier: Modifier = Modifier,
    currentRoute: NavKey?,
    onSelectDestination: (Destination) -> Unit,
) {
    NavigationBar(
        modifier = modifier
    ) {
        Destination.entries.forEach { destination ->
            NavigationBarItem(
                selected = currentRoute == destination.route,
                onClick = { onSelectDestination(destination) },
                icon = { Icon(destination.icon, contentDescription = null) },
                label = { Text(destination.title) }
            )
        }
    }
}