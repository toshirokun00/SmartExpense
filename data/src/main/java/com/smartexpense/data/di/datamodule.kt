package com.smartexpense.data.di

import com.smartexpense.data.remote.SupabaseCategoryRemoteDataSource
import com.smartexpense.data.remote.SupabaseBudgetRemoteDataSource
import com.smartexpense.data.remote.SupabaseBillRemoteDataSource
import com.smartexpense.data.remote.SupabaseExpenseRemoteDataSource
import com.smartexpense.data.remote.SupabasePaycheckRemoteDataSource
import com.smartexpense.data.remote.SupabaseStorageRemoteDataSource
import com.smartexpense.data.recurring.RecurringExpenseProcessor
import com.smartexpense.data.repositoryimpl.AccountDataManagerImpl
import com.smartexpense.data.repositoryimpl.BudgetAlertRepositoryImpl
import com.smartexpense.data.repositoryimpl.BudgetRepositoryImpl
import com.smartexpense.data.repositoryimpl.CategoryRepositoryImpl
import com.smartexpense.data.repositoryimpl.ExpenseRepositoryImpl
import com.smartexpense.data.repositoryimpl.ProfileRepositoryImpl
import com.smartexpense.data.repositoryimpl.BillRepositoryImpl
import com.smartexpense.data.repositoryimpl.PaycheckRepositoryImpl
import com.smartexpense.data.repositoryimpl.RecurringExpenseRepositoryImpl
import com.smartexpense.data.repositoryimpl.SettingsRepositoryImpl
import com.smartexpense.data.repositoryimpl.SupabaseProfileRemoteRepository
import com.smartexpense.data.sync.ExpenseSyncEnqueuer
import com.smartexpense.data.sync.ExpenseSyncEnqueuerImpl
import com.smartexpense.data.sync.ExpenseSyncScheduler
import com.smartexpense.data.sync.ExpenseSyncWorkerFactory
import com.smartexpense.data.sync.RecurringExpenseScheduler
import com.smartexpense.data.sync.RemoteDataSync
import com.smartexpense.domain.repository.AccountDataManager
import com.smartexpense.domain.repository.BudgetAlertRepository
import com.smartexpense.domain.repository.BudgetRepository
import com.smartexpense.domain.repository.CategoryRepository
import com.smartexpense.domain.repository.ExpenseRepository
import com.smartexpense.domain.repository.ProfileRepository
import com.smartexpense.domain.repository.ProfileRemoteRepository
import com.smartexpense.domain.repository.AuthRepository
import com.smartexpense.domain.repository.BillRepository
import com.smartexpense.domain.repository.PaycheckRepository
import com.smartexpense.domain.repository.RecurringExpenseRepository
import com.smartexpense.domain.repository.SettingsRepository
import com.smartexpense.domain.repository.SyncEnqueuer
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val dataModule = module {
    single {
        ExpenseSyncScheduler(androidContext())
    }

    single<AccountDataManager> {
        AccountDataManagerImpl(
            context = androidContext(),
            database = get()
        )
    }

    single<ExpenseSyncEnqueuer> {
        ExpenseSyncEnqueuerImpl(
            scheduler = get()
        )
    }

    single<SyncEnqueuer> {
        get<ExpenseSyncEnqueuer>()
    }

    single {
        ExpenseSyncWorkerFactory(
            expenseRepository = get(),
            processRecurringExpensesUseCase = get(),
            billDao = get(),
            authRepository = get(),
            settingsRepository = get()
        )
    }

    single {
        RecurringExpenseScheduler(
            context = androidContext()
        )
    }

    single {
        RecurringExpenseProcessor(
            database = get()
        )
    }

    single {
        SupabaseExpenseRemoteDataSource(
            supabaseClient = get()
        )
    }

    single {
        SupabaseStorageRemoteDataSource(
            supabaseClient = get(),
            context = androidContext()
        )
    }

    single {
        com.smartexpense.data.remote.SupabaseProfileRemoteDataSource(
            supabaseClient = get(),
            storageDataSource = get()
        )
    }

    single {
        SupabaseBudgetRemoteDataSource(
            supabaseClient = get()
        )
    }

    single {
        SupabaseCategoryRemoteDataSource(
            supabaseClient = get()
        )
    }

    single {
        SupabaseBillRemoteDataSource(
            supabaseClient = get()
        )
    }

    single {
        SupabasePaycheckRemoteDataSource(
            supabaseClient = get()
        )
    }

    single {
        RemoteDataSync(
            categoryDao = get(),
            expenseDao = get(),
            budgetDao = get(),
            billDao = get(),
            billPaymentDao = get(),
            pendingExpenseDeletionDao = get(),
            pendingBudgetDeletionDao = get(),
            pendingBillDeletionDao = get(),
            paycheckDao = get(),
            paycheckBillDao = get(),
            paycheckScheduleDao = get(),
            pendingPaycheckDeletionDao = get(),
            categoryRemoteDataSource = get(),
            expenseRemoteDataSource = get(),
            budgetRemoteDataSource = get(),
            billRemoteDataSource = get(),
            paycheckRemoteDataSource = get()
        )
    }

    single<ExpenseRepository> {
        ExpenseRepositoryImpl(
            expenseDao = get(),
            supabaseExpenseRemoteDataSource = get(),
            supabaseStorageRemoteDataSource = get(),
            supabaseClient = get(),
            categoryRepository = get(),
            budgetRepository = get(),
            billRepository = get(),
            paycheckRepository = get(),
            expenseSyncEnqueuer = get(),
            pendingExpenseDeletionDao = get(),
            deletionTransaction = get(),
            remoteDataSync = get()
        )
    }

    single<CategoryRepository> {
        CategoryRepositoryImpl(
            categoryDao = get(),
            supabaseCategoryRemoteDataSource = get(),
            supabaseClient = get(),
            expenseSyncEnqueuer = get()
        )
    }

    single<BudgetRepository> {
        BudgetRepositoryImpl(
            budgetDao = get(),
            supabaseBudgetRemoteDataSource = get(),
            categoryRepository = get(),
            expenseSyncEnqueuer = get(),
            pendingBudgetDeletionDao = get(),
            deletionTransaction = get()
        )
    }

    single<BudgetAlertRepository> {
        BudgetAlertRepositoryImpl(
            budgetAlertDao = get()
        )
    }

    single<RecurringExpenseRepository> {
        RecurringExpenseRepositoryImpl(
            scheduleDao = get(),
            authRepository = get(),
            processor = get(),
            expenseSyncEnqueuer = get(),
            scheduler = get(),
            clock = get()
        )
    }

    single<BillRepository> {
        BillRepositoryImpl(
            billDao = get(),
            billPaymentDao = get(),
            supabaseBillRemoteDataSource = get(),
            categoryRepository = get(),
            expenseSyncEnqueuer = get(),
            pendingBillDeletionDao = get(),
            billDeletionTransaction = get(),
            authRepository = get(),
            clock = get()
        )
    }

    single<SettingsRepository> {
        SettingsRepositoryImpl(
            dataStore = get()
        )
    }

    single<PaycheckRepository> {
        PaycheckRepositoryImpl(
            paycheckDao = get(),
            paycheckBillDao = get(),
            paycheckScheduleDao = get(),
            pendingPaycheckDeletionDao = get(),
            supabasePaycheckRemoteDataSource = get(),
            billDao = get(),
            expenseSyncEnqueuer = get(),
            authRepository = get(),
            clock = get()
        )
    }

    single<ProfileRepository> {
        ProfileRepositoryImpl(
            userProfileDao = get()
        )
    }

    single<ProfileRemoteRepository> {
        SupabaseProfileRemoteRepository(
            remoteDataSource = get()
        )
    }
}
