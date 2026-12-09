package paufregi.connectfeed.presentation.app.activities.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import paufregi.connectfeed.core.usecases.GetActivity
import paufregi.connectfeed.core.usecases.GetCourses
import paufregi.connectfeed.core.usecases.GetEventTypes
import paufregi.connectfeed.core.usecases.GetGears
import paufregi.connectfeed.core.usecases.GetWorkout
import paufregi.connectfeed.core.usecases.UpdateActivity
import paufregi.connectfeed.core.utils.updateIf
import paufregi.connectfeed.presentation.ui.components.NotificationManager
import paufregi.connectfeed.presentation.ui.models.Status

@ExperimentalCoroutinesApi
@HiltViewModel(assistedFactory = EditViewModel.Factory::class)
class EditViewModel @AssistedInject constructor(
    getEventTypes: GetEventTypes,
    getGears: GetGears,
    private val getActivity: GetActivity,
    private val getCourses: GetCourses,
    private val getWorkout: GetWorkout,
    private val updateActivity: UpdateActivity,
    private val notification: NotificationManager,
    @Assisted private val id: Long,
    @Assisted private val stravaId: Long?,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(id: Long, stravaId: Long? = null): EditViewModel
    }

    private val _state = MutableStateFlow(EditState(eventTypes = getEventTypes()))

    val state = combine(_state, getGears()) { state, gears -> state.copy(gears = gears) }
        .onStart { load() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(1000L), _state.value)

    private suspend fun load() = coroutineScope{
        _state.update { it.copy(status = Status.Loading) }

        val activityDeferred = async { getActivity(id, stravaId) }
        val coursesDeferred = async { getCourses() }

        activityDeferred.await()
            .onSuccess { activity -> _state.update { it.copy(activity = activity) } }
            .onFailure { err ->
                notification.show("Failed to load activity: ${err.message}")
                _state.update { it.copy(notFound = true) }
            }

        coursesDeferred.await()
            .onSuccess { courses -> _state.update { it.copy(courses = courses) } }
            .onFailure { notification.show("Failed to load courses: ${it.message}") }

        _state.update { it.copy(status = null) }
    }

    internal fun injectState(state: EditState) {
        _state.value = state
    }

    fun onAction(action: EditAction) = when (action) {
        is EditAction.SetName -> _state.update { it.copy(name = action.name) }
        is EditAction.SetDescription -> _state.update { it.copy(description = action.description) }
        is EditAction.SetEventType -> _state.update { it.copy(eventType = action.eventType) }
        is EditAction.SetCourse -> _state.updateIf({ action.course.compatible(it.activity)}) { it.copy( course = action.course ) }
        is EditAction.SetGear -> _state.updateIf({ action.gear.compatible(it.activity)}) { it.copy(gear = action.gear) }
        is EditAction.SetWater -> _state.update { it.copy(water = action.water) }
        is EditAction.SetEffort -> _state.update { it.copy(effort = action.effort?.takeIf { e -> e > 0 }) }
        is EditAction.SetFeel -> _state.update { it.copy(feel = action.feel) }
        is EditAction.SetTrainingEffect -> _state.update { it.copy(trainingEffect = action.trainingEffect) }
        is EditAction.ResetStatus -> _state.update { it.copy(status = null) }
        is EditAction.Save -> save()
    }

    private fun save() = viewModelScope.launch {
        if (state.value.notFound) return@launch

        _state.update { it.copy(status = Status.Loading) }

        val workout = state.value.activity.workoutId?.let { getWorkout(it) }?.getOrNull()

        updateActivity(
            activity = state.value.activity,
            name = state.value.name ?: state.value.activity.name,
            description = state.value.description,
            eventType = state.value.eventType,
            course = state.value.course,
            water = state.value.water,
            feel = state.value.feel,
            effort = state.value.effort,
            workout = workout,
            gear = state.value.gear,
            trainingEffect = state.value.trainingEffect,
        )
            .onSuccess { _state.update { it.copy(status = Status.Success()) } }
            .onFailure { r -> _state.update { it.copy(status = Status.Failure(r.message ?: "unknown error")) } }
    }
}