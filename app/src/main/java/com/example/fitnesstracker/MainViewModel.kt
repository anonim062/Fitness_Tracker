package com.example.fitnesstracker

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(private val context: Context, private val userId: Long) : ViewModel() {
    private val dbHelper = FitnessDatabaseHelper(context)

    private val _workouts = MutableStateFlow<List<Workout>>(emptyList())
    val workouts: StateFlow<List<Workout>> = _workouts.asStateFlow()

    private val _steps = MutableStateFlow(0)
    val steps: StateFlow<Int> = _steps.asStateFlow()

    private val _calories = MutableStateFlow(0)
    val calories: StateFlow<Int> = _calories.asStateFlow()

    private val _stepGoal = MutableStateFlow(10000)
    val stepGoal: StateFlow<Int> = _stepGoal.asStateFlow()

    init {
        refreshWorkouts()
    }

    fun refreshWorkouts() {
        viewModelScope.launch {
            if (userId != -1L) {
                val loadedWorkouts = dbHelper.getAllWorkouts(userId)
                _workouts.value = loadedWorkouts
                
                _steps.value = loadedWorkouts.filterIsInstance<Walking>().sumOf { it.steps }
                _calories.value = loadedWorkouts.sumOf { it.getCaloriesBurned() }
            }
        }
    }

    fun deleteWorkout(workoutId: Long) {
        viewModelScope.launch {
            dbHelper.deleteWorkout(workoutId)
            refreshWorkouts()
        }
    }
    
    fun updateStepGoal(newGoal: Int) {
        _stepGoal.value = newGoal
    }
}
