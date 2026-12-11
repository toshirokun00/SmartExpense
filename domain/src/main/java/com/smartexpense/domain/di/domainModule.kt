package com.smartexpense.domain.di

import com.smartexpense.domain.usecase.AddExpenseUseCase
import com.smartexpense.domain.usecase.AddBillUseCase
import com.smartexpense.domain.usecase.ProfileUseCase
import com.smartexpense.domain.usecase.BudgetUseCase
import com.smartexpense.domain.usecase.CategoryUseCase
import com.smartexpense.domain.usecase.DeleteExpenseUseCase
import com.smartexpense.domain.usecase.DeleteBillUseCase
import com.smartexpense.domain.usecase.EvaluateBudgetAlertsUseCase
import com.smartexpense.domain.usecase.ExportReportCsvUseCase
import com.smartexpense.domain.usecase.ExportReportPdfUseCase
import com.smartexpense.domain.usecase.GetBillPaymentsUseCase
import com.smartexpense.domain.usecase.GetBillPaymentHistoryUseCase
import com.smartexpense.domain.usecase.GetBillUseCase
import com.smartexpense.domain.usecase.GetBillsUseCase
import com.smartexpense.domain.usecase.GetBudgetInsightsUseCase
import com.smartexpense.domain.usecase.GetExpenseByIdUseCase
import com.smartexpense.domain.usecase.GetExpenseReportUseCase
import com.smartexpense.domain.usecase.GetExpenseUseCase
import com.smartexpense.domain.usecase.GetExpensesInRangeUseCase
import com.smartexpense.domain.usecase.PayBillUseCase
import com.smartexpense.domain.usecase.AddPaycheckScheduleUseCase
import com.smartexpense.domain.usecase.AddPaycheckUseCase
import com.smartexpense.domain.usecase.DeletePaycheckUseCase
import com.smartexpense.domain.usecase.EnsurePaycheckOccurrencesUseCase
import com.smartexpense.domain.usecase.GetPaycheckSchedulesUseCase
import com.smartexpense.domain.usecase.GetPaycheckUseCase
import com.smartexpense.domain.usecase.GetPaychecksUseCase
import com.smartexpense.domain.usecase.StopPaycheckScheduleUseCase
import com.smartexpense.domain.usecase.UpdatePaycheckUseCase
import com.smartexpense.domain.usecase.ProcessRecurringExpensesUseCase
import com.smartexpense.domain.usecase.RecurringExpenseUseCase
import com.smartexpense.domain.usecase.SearchExpensesUseCase
import com.smartexpense.domain.usecase.SettingsUseCase
import com.smartexpense.domain.usecase.ScheduleSyncUseCase
import com.smartexpense.domain.usecase.SkipBillUseCase
import com.smartexpense.domain.usecase.UpdateBillUseCase
import com.smartexpense.domain.usecase.UpdateExpenseUseCase
import com.smartexpense.domain.usecase.UploadReceiptPhotoUseCase
import com.smartexpense.domain.usecase.ValidateAmountUseCase
import org.koin.dsl.module
import java.time.Clock

val domainModule = module {

    single<Clock> {
        Clock.systemDefaultZone()
    }

    factory { GetExpenseUseCase(get()) }
    factory { GetExpenseByIdUseCase(get()) }
    factory { AddExpenseUseCase(get()) }
    factory { UpdateExpenseUseCase(get()) }
    factory { DeleteExpenseUseCase(get()) }
    factory { ValidateAmountUseCase() }

    factory { CategoryUseCase(get()) }

    factory { GetBillsUseCase(get()) }
    factory { GetBillUseCase(get()) }
    factory { GetBillPaymentsUseCase(get()) }
    factory { GetBillPaymentHistoryUseCase(get()) }
    factory { AddBillUseCase(get()) }
    factory { UpdateBillUseCase(get()) }
    factory { DeleteBillUseCase(get()) }
    factory { SkipBillUseCase(get()) }
    factory {
        PayBillUseCase(
            billRepository = get(),
            addExpenseUseCase = get()
        )
    }

    factory { GetPaychecksUseCase(get()) }
    factory { GetPaycheckSchedulesUseCase(get()) }
    factory { GetPaycheckUseCase(get()) }
    factory { AddPaycheckUseCase(get()) }
    factory { UpdatePaycheckUseCase(get()) }
    factory { DeletePaycheckUseCase(get()) }
    factory { AddPaycheckScheduleUseCase(get()) }
    factory { StopPaycheckScheduleUseCase(get()) }
    factory { EnsurePaycheckOccurrencesUseCase(get()) }

    factory { BudgetUseCase(get()) }

    factory { GetBudgetInsightsUseCase() }

    factory { EvaluateBudgetAlertsUseCase() }

    factory { SettingsUseCase(get()) }

    factory { GetExpenseReportUseCase(expenseRepository = get()) }

    factory { GetExpensesInRangeUseCase(expenseRepository = get()) }

    factory {
        ExportReportCsvUseCase(
            getExpenseReportUseCase = get(),
            getExpensesInRangeUseCase = get()
        )
    }

    factory {
        ExportReportPdfUseCase(
            getExpenseReportUseCase = get(),
            getExpensesInRangeUseCase = get()
        )
    }

    factory { SearchExpensesUseCase(get()) }

    factory { ScheduleSyncUseCase(syncEnqueuer = get()) }

    factory {
        UploadReceiptPhotoUseCase(
            expenseRepository = get(),
            authRepository = get(),
            settingsRepository = get()
        )
    }

    factory { RecurringExpenseUseCase(repository = get()) }

    single { ProcessRecurringExpensesUseCase(repository = get()) }

    factory {
        ProfileUseCase(
            profileRepository = get(),
            authRepository = get(),
            profileRemoteRepository = get(),
            settingsRepository = get()
        )
    }
}