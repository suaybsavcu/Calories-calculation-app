package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.model.UserProfile
import com.example.util.NutritionGoals

@Composable
fun GoalsDialog(
    userProfile: UserProfile,
    onDismiss: () -> Unit,
    onSaveGoals: (calorieGoal: Long, proteinGoal: Long, carbsGoal: Long, fatGoal: Long) -> Unit
) {
    var calorieGoalText by remember { mutableStateOf(userProfile.dailyCalorieGoal.toString()) }
    var proteinGoalText by remember { mutableStateOf(userProfile.dailyProteinGoal.toString()) }
    var carbsGoalText by remember { mutableStateOf(userProfile.dailyCarbsGoal.toString()) }
    var fatGoalText by remember { mutableStateOf(userProfile.dailyFatGoal.toString()) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp)),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.TrackChanges,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Daily Nutrition Targets",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = calorieGoalText,
                    onValueChange = { calorieGoalText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Daily Calorie Target (kcal)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("calorie_target_input"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = proteinGoalText,
                    onValueChange = { proteinGoalText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Daily Protein Target (grams)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("protein_target_input"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = carbsGoalText,
                    onValueChange = { carbsGoalText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Daily Carbs Target (grams)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("carbs_target_input"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = fatGoalText,
                    onValueChange = { fatGoalText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Daily Fat Target (grams)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("fat_target_input"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                val macroKcal = NutritionGoals.macroGoalCalories(
                    proteinGoalText.toLongOrNull() ?: 0L,
                    carbsGoalText.toLongOrNull() ?: 0L,
                    fatGoalText.toLongOrNull() ?: 0L
                )
                val mismatchPercent = NutritionGoals.macroMismatchPercent(
                    calorieGoalText.toLongOrNull() ?: 0L,
                    proteinGoalText.toLongOrNull() ?: 0L,
                    carbsGoalText.toLongOrNull() ?: 0L,
                    fatGoalText.toLongOrNull() ?: 0L
                )
                if (mismatchPercent != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    val direction = if (mismatchPercent > 0) "above" else "below"
                    Text(
                        text = "Macro targets add up to $macroKcal kcal, " +
                            "${kotlin.math.abs(mismatchPercent)}% $direction your calorie target.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.testTag("macro_mismatch_warning")
                    )
                }

                val validationError = NutritionGoals.validationError(
                    calorieGoalText, proteinGoalText, carbsGoalText, fatGoalText
                )
                if (validationError != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = validationError,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.testTag("goals_validation_error")
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = {
                        val goals = NutritionGoals.parseGoals(
                            calorieGoalText, proteinGoalText, carbsGoalText, fatGoalText
                        )
                        if (goals != null) {
                            onSaveGoals(goals.calories, goals.proteinGrams, goals.carbsGrams, goals.fatGrams)
                            onDismiss()
                        }
                    },
                    enabled = validationError == null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("save_goals_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Save Nutrition Goals", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
