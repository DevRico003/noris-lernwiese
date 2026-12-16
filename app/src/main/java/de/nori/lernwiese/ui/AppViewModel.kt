package de.nori.lernwiese.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import de.nori.lernwiese.data.AppDatabase
import de.nori.lernwiese.data.AttemptEntity
import de.nori.lernwiese.data.ProgressRepository
import de.nori.lernwiese.data.SettingsStore
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ProgressRepository(AppDatabase.get(application).attemptDao())
    private val settings = SettingsStore(application)

    val attempts: StateFlow<List<AttemptEntity>> = repository.attempts

    var pinChanged by mutableStateOf(settings.pinChanged)
        private set
    var timeLimitEnabled by mutableStateOf(settings.timeLimitEnabled)
        private set
    var timeLimitMinutes by mutableIntStateOf(settings.timeLimitMinutes)
        private set

    init {
        viewModelScope.launch { repository.load() }
    }

    fun recordAttempt(
        skillId: String,
        activityId: String,
        roundId: String,
        correctFirstTry: Boolean,
        usedHint: Boolean
    ) {
        viewModelScope.launch {
            repository.record(
                AttemptEntity(
                    skillId = skillId,
                    activityId = activityId,
                    roundId = roundId,
                    timestamp = System.currentTimeMillis(),
                    correctFirstTry = correctFirstTry,
                    usedHint = usedHint
                )
            )
        }
    }

    fun clearLearningData() {
        viewModelScope.launch { repository.clear() }
    }

    fun checkParentPin(pin: String): Boolean = pin == settings.parentPin

    fun changeParentPin(pin: String) {
        if (pin.length == 4 && pin.all { it.isDigit() }) {
            settings.setParentPin(pin)
            pinChanged = true
        }
    }

    fun updateTimeLimitEnabled(enabled: Boolean) {
        settings.setTimeLimitEnabled(enabled)
        timeLimitEnabled = enabled
    }

    fun updateTimeLimitMinutes(minutes: Int) {
        settings.setTimeLimitMinutes(minutes)
        timeLimitMinutes = minutes.coerceIn(5, 30)
    }
}
