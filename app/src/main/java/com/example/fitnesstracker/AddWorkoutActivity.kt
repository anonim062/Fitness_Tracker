package com.example.fitnesstracker

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.fitnesstracker.ui.theme.FitnessTrackerTheme

class AddWorkoutActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            val sharedPref = context.getSharedPreferences("FitnessPrefs", Context.MODE_PRIVATE)
            val userId = sharedPref.getLong("current_user_id", -1)

            FitnessTrackerTheme {
                AddWorkoutScreen(onSave = { workout ->
                    if (userId != -1L) {
                        val dbHelper = FitnessDatabaseHelper(this)
                        dbHelper.insertWorkout(workout, userId)
                        Toast.makeText(this, "Workout Saved!", Toast.LENGTH_SHORT).show()
                        finish() // Return to previous activity
                    } else {
                        Toast.makeText(this, "Could not save workout. User not logged in.", Toast.LENGTH_SHORT).show()
                    }
                })
            }
        }
    }
}

@Composable
fun AddWorkoutScreen(onSave: (Workout) -> Unit) {
    var selectedType by remember { mutableStateOf("Walking") }
    var inputValue by remember { mutableStateOf("") }
    val context = LocalContext.current

    Column(modifier = Modifier.padding(16.dp).fillMaxSize()) {
        Text("Add New Workout", style = MaterialTheme.typography.headlineMedium)
        
        Spacer(modifier = Modifier.height(16.dp))

        // Type Selection
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            FilterChip(selected = selectedType == "Walking", onClick = { selectedType = "Walking" }, label = { Text("Walking") })
            FilterChip(selected = selectedType == "Running", onClick = { selectedType = "Running" }, label = { Text("Running") })
            FilterChip(selected = selectedType == "Weights", onClick = { selectedType = "Weights" }, label = { Text("Weights") })
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Input Field
        val label = when (selectedType) {
            "Walking" -> "Steps"
            "Running" -> "Distance (km)"
            else -> "Duration (mins)"
        }
        
        OutlinedTextField(
            value = inputValue,
            onValueChange = { inputValue = it },
            label = { Text(label) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = Color.Black,
                focusedBorderColor = Color.Black
            )
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                val value = inputValue.toDoubleOrNull()
                if (value == null || value <= 0) {
                    Toast.makeText(context, "Please enter a positive value", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                val timestamp = System.currentTimeMillis()
                val workout = when (selectedType) {
                    "Walking" -> Walking(0, timestamp, value.toInt())
                    "Running" -> Running(0, timestamp, value)
                    "Weights" -> WeightLifting(0, timestamp, value.toInt())
                    else -> Walking(0, timestamp, 0)
                }
                onSave(workout)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Workout")
        }
    }
}
