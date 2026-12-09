package com.smartexpense.budget.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartexpense.core.common.toDateString
import com.smartexpense.core.common.toPesoAmount
import com.smartexpense.core.common.util.MoneyInputUtil
import com.smartexpense.designsystems.DateRangeCalendarDialog
import com.smartexpense.designsystems.LivelyIconBadge
import com.smartexpense.designsystems.LivelyConfirmDialog
import com.smartexpense.designsystems.LivelyDialogDetailRow
import com.smartexpense.designsystems.LivelyIndigo
import com.smartexpense.designsystems.LivelyPink
import com.smartexpense.designsystems.LivelyViolet
import com.smartexpense.designsystems.ModernHeader
import com.smartexpense.designsystems.MoneyAmountField
import com.smartexpense.designsystems.livelyTextColor
import com.smartexpense.budget.effect.BudgetEffect
import com.smartexpense.budget.intent.BudgetIntent
import com.smartexpense.budget.viewmodel.BudgetViewModel
import org.koin.androidx.compose.koinViewModel

private const val MILLIS_PER_DAY = 86_400_000L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetFormScreen(
    viewModel: BudgetViewModel = koinViewModel(),
    budgetId: Long? = null,
    onNavigateBack: () -> Unit,
    onSaved: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    var showCategoryDropdown by remember { mutableStateOf(false) }
    var showDateRangePicker by remember { mutableStateOf(false) }
    var showUpdateConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(budgetId) {
        if (budgetId != null) {
            viewModel.onIntent(BudgetIntent.LoadBudget(budgetId))
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                BudgetEffect.BudgetAdded -> {
                    onSaved()
                }
                BudgetEffect.BudgetUpdated -> {
                    onSaved()
                }
                BudgetEffect.BudgetDeleted -> {
                    onSaved()
                }
                is BudgetEffect.ShowError -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
            }
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        // The header draws behind the status bar and handles its own inset.
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .navigationBarsPadding()
        ) {
            ModernHeader(
                title = if (budgetId == null) "Add Budget" else "Edit Budget",
                subtitle = "Set limits and track spending by category",
                icon = Icons.Default.Wallet,
                onBackClick = onNavigateBack
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f),
                                    shape = CircleShape,
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Category,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                            tint = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }

                                Text(
                                    text = if (budgetId == null) "New Budget" else "Edit Budget",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            val selectedCategory = uiState.categories.firstOrNull {
                                it.id == uiState.form.categoryId
                            }

                            ExposedDropdownMenuBox(
                                expanded = showCategoryDropdown,
                                onExpandedChange = {
                                    showCategoryDropdown = !showCategoryDropdown
                                }
                            ) {
                                OutlinedTextField(
                                    value = selectedCategory?.name ?: "",
                                    onValueChange = {},
                                    readOnly = true,
                                    label = {
                                        Text("Category")
                                    },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(
                                            expanded = showCategoryDropdown
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor()
                                )

                                ExposedDropdownMenu(
                                    expanded = showCategoryDropdown,
                                    onDismissRequest = {
                                        showCategoryDropdown = false
                                    }
                                ) {
                                    uiState.categories.forEach { category ->
                                        CategoryDropdownItem(
                                            name = category.name,
                                            selected = category.id == uiState.form.categoryId,
                                            onClick = {
                                                viewModel.onIntent(
                                                    BudgetIntent.CategoryChanged(
                                                        category.id
                                                    )
                                                )
                                                showCategoryDropdown = false
                                            }
                                        )
                                    }
                                }
                            }

                            MoneyAmountField(
                                value = uiState.form.amount,
                                onValueChange = {
                                    viewModel.onIntent(BudgetIntent.AmountChanged(it))
                                },
                                label = "Budget Amount",
                                prefix = "₱",
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp)
                            )

                            val startDate = uiState.form.startDate
                            val endDate = uiState.form.endDate
                            val rangeText = when {
                                startDate != null && endDate != null ->
                                    "${startDate.toDateString()} – ${endDate.toDateString()}"

                                startDate != null -> "Starts ${startDate.toDateString()}"
                                else -> "Select a start and end date"
                            }

                            BudgetDateRangeField(
                                rangeText = rangeText,
                                hasRange = startDate != null && endDate != null,
                                onClick = { showDateRangePicker = true }
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(
                                        brush = Brush.horizontalGradient(
                                            colors = listOf(
                                                MaterialTheme.colorScheme.secondary,
                                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.8f)
                                            )
                                        )
                                    )
                                    .clickable(
                                        enabled = !uiState.form.isSaving,
                                        onClick = {
                                            if (budgetId == null) {
                                                viewModel.onIntent(BudgetIntent.AddBudget)
                                            } else {
                                                showUpdateConfirm = true
                                            }
                                        }
                                    )
                                    .padding(vertical = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (uiState.form.isSaving) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onSecondary
                                    )
                                } else {
                                    Text(
                                        text = if (budgetId == null) "Add Budget" else "Update Budget",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.White
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }
                }
            }
        }
    }

    if (showDateRangePicker) {
        DateRangeCalendarDialog(
            initialStartDateInclusive = uiState.form.startDate ?: 0L,
            initialEndDateExclusive = uiState.form.endDate?.let { it + MILLIS_PER_DAY } ?: 0L,
            onDismiss = { showDateRangePicker = false },
            onRangeSelected = { startInclusive, endExclusive ->
                viewModel.onIntent(BudgetIntent.StartDateChanged(startInclusive))
                // The calendar returns an exclusive end; budgets store the
                // last day of the period (inclusive).
                viewModel.onIntent(
                    BudgetIntent.EndDateChanged(endExclusive - MILLIS_PER_DAY)
                )
                showDateRangePicker = false
            }
        )
    }

    if (showUpdateConfirm) {
        val selectedCategory = uiState.categories.firstOrNull {
            it.id == uiState.form.categoryId
        }
        BudgetUpdateConfirmDialog(
            categoryName = selectedCategory?.name.orEmpty(),
            amount = uiState.form.amount,
            startDate = uiState.form.startDate,
            endDate = uiState.form.endDate,
            onDismiss = { showUpdateConfirm = false },
            onConfirm = {
                showUpdateConfirm = false
                viewModel.onIntent(BudgetIntent.UpdateBudget)
            }
        )
    }
}

@Composable
private fun CategoryDropdownItem(
    name: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val accentText = livelyTextColor(LivelyIndigo)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 2.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (selected) LivelyIndigo.copy(alpha = 0.12f)
                else Color.Transparent
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            LivelyIndigo.copy(alpha = 0.85f),
                            LivelyViolet.copy(alpha = 0.85f)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = name.take(1).uppercase(),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium,
                color = Color.White
            )
        }

        Spacer(Modifier.width(10.dp))

        Text(
            text = name,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
            color = if (selected) accentText else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        if (selected) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(LivelyIndigo),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
private fun BudgetDateRangeField(
    rangeText: String,
    hasRange: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(LivelyIndigo.copy(alpha = 0.06f))
            .border(
                width = 1.dp,
                color = LivelyIndigo.copy(alpha = 0.22f),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LivelyIconBadge(
            icon = Icons.Default.DateRange,
            accent = LivelyIndigo,
            accentEnd = LivelyViolet,
            size = 38.dp,
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Budget period",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = rangeText,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = if (hasRange) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = "Choose budget period",
            modifier = Modifier.size(20.dp),
            tint = livelyTextColor(LivelyIndigo)
        )
    }
}

@Composable
private fun BudgetUpdateConfirmDialog(
    categoryName: String,
    amount: String,
    startDate: Long?,
    endDate: Long?,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val periodText = when {
        startDate != null && endDate != null ->
            "${startDate.toDateString()} – ${endDate.toDateString()}"

        startDate != null -> "From ${startDate.toDateString()}"
        else -> "Not set"
    }
    val formattedAmount = MoneyInputUtil.cleanAmount(amount)
        .toDoubleOrNull()
        ?.toPesoAmount()
        ?: "₱$amount"

    LivelyConfirmDialog(
        title = "Update this budget?",
        message = "Review the changes below before saving.",
        icon = Icons.Default.Wallet,
        accent = LivelyIndigo,
        accentEnd = LivelyViolet,
        confirmText = "Save Changes",
        onConfirm = onConfirm,
        onDismiss = onDismiss,
        dismissText = "Keep editing",
        confirmIcon = Icons.Default.Check,
        content = {
            LivelyDialogDetailRow(
                label = "Category",
                value = categoryName.ifBlank { "—" },
                accent = LivelyIndigo
            )
            LivelyDialogDetailRow(
                label = "Amount",
                value = formattedAmount,
                accent = LivelyIndigo
            )
            LivelyDialogDetailRow(
                label = "Period",
                value = periodText,
                accent = LivelyIndigo
            )
        }
    )
}
