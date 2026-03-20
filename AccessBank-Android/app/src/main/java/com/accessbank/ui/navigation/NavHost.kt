package com.accessbank.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.accessbank.ui.screens.AccessibilityScreen
import com.accessbank.ui.screens.HomeScreen
import com.accessbank.ui.screens.TransactionHistoryScreen
import com.accessbank.ui.screens.BillPaymentScreen

object Routes {
    const val HOME = "home"
    const val ACCESSIBILITY = "accessibility"
    const val TRANSACTIONS = "transactions"
    const val BILLS = "bills"
}

@Composable
fun AccessBankNavHost() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                onNavigateToAccessibility = { navController.navigate(Routes.ACCESSIBILITY) },
                onNavigateToTransactions = { navController.navigate(Routes.TRANSACTIONS) },
                onNavigateToBills = { navController.navigate(Routes.BILLS) }
            )
        }
        composable(Routes.ACCESSIBILITY) {
            AccessibilityScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.TRANSACTIONS) {
            TransactionHistoryScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.BILLS) {
            BillPaymentScreen(onBack = { navController.popBackStack() })
        }
    }
}
