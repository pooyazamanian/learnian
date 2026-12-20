package com.learnian.profile.domain.usecase

import com.learnian.base.BaseUseCase
import com.learnian.core.datastore.repository.UserSettingsRepository

/**
 * Validates and persists the learner's daily study reminder time (`HH:mm`).
 */
class UpdateStudyReminderUseCase(
    private val userSettingsRepository: UserSettingsRepository,
) : BaseUseCase<UpdateStudyReminderUseCase.Params, String> {

    data class Params(
        val hour: Int,
        val minute: Int,
        val enabled: Boolean = true,
    )

    override suspend fun invoke(params: Params): String {
        val safeHour = params.hour.coerceIn(0, 23)
        val safeMinute = params.minute.coerceIn(0, 59)
        val formatted = "${safeHour.toString().padStart(2, '0')}:${safeMinute.toString().padStart(2, '0')}"
        userSettingsRepository.setDailyReminderTime(formatted)
        userSettingsRepository.setDailyReminderEnabled(params.enabled)
        return formatted
    }
}
