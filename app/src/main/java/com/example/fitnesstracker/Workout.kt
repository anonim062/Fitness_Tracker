package com.example.fitnesstracker

// OOP & Polymorphism Requirement
// Abstract base class representing a generic Workout
abstract class Workout(open val id: Long, open val timestamp: Long) {
    abstract fun getCaloriesBurned(): Int
    abstract fun getName(): String
    
    // Polymorphic behavior: Each subclass implements this differently
    open fun getDescription(): String {
        return "Performed ${getName()} burning ${getCaloriesBurned()} calories."
    }
}

// Concrete class for Walking
class Walking(id: Long, timestamp: Long, val steps: Int) : Workout(id, timestamp) {
    override fun getCaloriesBurned(): Int = (steps * 0.04).toInt()
    override fun getName(): String = "Walking"
    override fun getDescription(): String = "Walked $steps steps."
}

// Concrete class for Running
class Running(id: Long, timestamp: Long, val distanceKm: Double) : Workout(id, timestamp) {
    override fun getCaloriesBurned(): Int = (distanceKm * 60).toInt()
    override fun getName(): String = "Running"
    override fun getDescription(): String = "Ran $distanceKm km."
}

// Concrete class for Weight Lifting
class WeightLifting(id: Long, timestamp: Long, val durationMinutes: Int) : Workout(id, timestamp) {
    override fun getCaloriesBurned(): Int = (durationMinutes * 6).toInt()
    override fun getName(): String = "Weight Lifting"
    override fun getDescription(): String = "Lifted weights for $durationMinutes mins."
}
