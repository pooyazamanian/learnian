package com.learnian.review.domain.usecase

import com.learnian.base.BaseUseCase
import com.learnian.review.domain.repository.ReviewRepository

/**
 * Builds the ordered list of word ids for FSRS-safe free review/self-test.
 *
 * Prioritizes previously studied words (`reviewCount > 0`) so learners can
 * revisit material they already learned without mutating FSRS schedules, and
 * falls back to all enrolled words when none have been reviewed yet.
 */
class GetFreeBrowseWordIdsUseCase(
    private val repository: ReviewRepository,
) : BaseUseCase<String?, Result<List<String>>> {

    override suspend fun invoke(params: String?): Result<List<String>> =
        invoke(startWordId = params, savedOnly = false)

    suspend operator fun invoke(
        startWordId: String?,
        savedOnly: Boolean,
    ): Result<List<String>> {
        return repository.getLibrary().map { library ->
            val source = if (savedOnly) {
                library.savedWords
            } else {
                val studied = library.words.filter { it.reviewCount > 0 }
                if (studied.isNotEmpty()) studied else library.words
            }
            val orderedIds = source.map { it.wordId }.distinct().toMutableList()
            val startId = startWordId?.takeIf { it.isNotBlank() }
            if (startId != null) {
                orderedIds.remove(startId)
                orderedIds.add(0, startId)
            }
            orderedIds
        }
    }
}
