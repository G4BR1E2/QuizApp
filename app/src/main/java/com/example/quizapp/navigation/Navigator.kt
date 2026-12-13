package com.example.quizapp.navigation

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey

class Navigator(
    private val backStack: NavBackStack<NavKey>
) {
    val currentRoute: NavKey? get() = backStack.lastOrNull()

    fun navigate(route: NavKey) {
        if (backStack.lastOrNull() != route) {
            backStack.add(route)
        }
    }

    fun navigateToDestination(destination: Destination) {
        val route = destination.route
        if (backStack.lastOrNull() == route) return

        while (backStack.count() > 1) {
            backStack.removeLastOrNull()
        }
        if (route != HomeRoute) {
            backStack.add(route)
        }
    }

    fun goBack() {
        if (backStack.count() > 1) {
            backStack.removeLastOrNull()
        }
    }
}