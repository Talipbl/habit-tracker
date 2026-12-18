package com.talipblnd.habittracker.ads

import com.talipblnd.habittracker.data.preferences.AdFrequencyRepository
import com.talipblnd.habittracker.domain.AdFrequencyPolicy
import com.talipblnd.habittracker.domain.AdPlacement
import kotlinx.coroutines.CancellationException
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdImpressionController @Inject constructor(
    private val frequency: AdFrequencyRepository,
    private val presenter: AdPresenter
) {

    suspend fun showIfAllowed(
        placement: AdPlacement,
        today: LocalDate = LocalDate.now()
    ): Boolean {
        val state = frequency.snapshot(today)
        if (!AdFrequencyPolicy.canShow(placement, today, state)) return false
        val shown = try {
            presenter.show(placement)
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: Throwable) {
            false
        }
        if (shown) {
            frequency.recordShown(placement, today)
        }
        return shown
    }
}
