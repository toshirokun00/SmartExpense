package com.smartexpense.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed interface Route

@Serializable
data object ExpensesRoute : Route

@Serializable
data object AddExpenseRoute : Route

@Serializable
data class ExpenseDetailRoute(
    val expenseId: Long
) : Route

@Serializable
data object CategoryRoute : Route

@Serializable
data object DashboardRoute : Route

@Serializable
data object BudgetRoute : Route

@Serializable
data object SettingsRoute : Route

@Serializable
data object ProfileAboutRoute : Route

@Serializable
data object ReportsRoute : Route

@Serializable
data class AuthRoute(
    val startSignUp: Boolean = false
) : Route

@Serializable
data object EmailConfirmationRoute : Route

@Serializable
data object SplashRoute : Route

@Serializable
data object TransactionsRoute : Route

@Serializable
data object RecurringExpensesRoute : Route

@Serializable
data object AddRecurringExpenseRoute : Route

@Serializable
data class EditRecurringExpenseRoute(
    val scheduleId: Long
) : Route

@Serializable
data object AddBudgetRoute : Route

@Serializable
data class EditBudgetRoute(
    val budgetId: Long
) : Route

@Serializable
data object BillsRoute : Route

@Serializable
data object AddBillRoute : Route

@Serializable
data object BillHistoryRoute : Route

@Serializable
data class EditBillRoute(
    val billId: Long
) : Route

@Serializable
data object PaychecksRoute : Route

@Serializable
data object MoneyTrackerRoute : Route

@Serializable
data object AddPaycheckRoute : Route

@Serializable
data class EditPaycheckRoute(
    val paycheckId: Long
) : Route

