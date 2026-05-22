package com.example.studypartner.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.studypartner.domain.model.Subject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSubjectDialog(
    title: String = "Update/Add Subject",
    isOpen: Boolean,

    subjectName: String,
    goalHours: String,
    selectedColor: List<Color>,

    onSubjectNameChange: (String) -> Unit,
    onGoalHoursChange: (String) -> Unit,
    onColorChange: (List<Color>) -> Unit,

    onDismissRequest: () -> Unit,
    onConfirmRequest: () -> Unit,
) {
    if (isOpen) {

        // validation
        val subjectError: String? = when {
            subjectName.isBlank() -> "Please enter subject name"
            subjectName.length < 2 -> "Subject Name is too short"
            subjectName.length > 20 -> "Subject Name is too long"
            else -> null
        }

       val  hoursError: String? = when {
            goalHours.isBlank() -> "Please enter goal study hours"
            goalHours.toFloatOrNull() == null -> "Invalid number."
            goalHours.toFloat() < 1f -> "Please set at least 1 hour."
            goalHours.toFloat() > 1000f -> "Please set a maximum of 1000 hours."
            else -> null
        }


        BasicAlertDialog(
            onDismissRequest = { onDismissRequest() }
        ) {

            Surface(
                shape = MaterialTheme.shapes.medium
            ) {

                Column(modifier = Modifier.padding(16.dp)) {

                    //  Title
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Colors Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                        ,
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Subject.subjectCardColors.forEach { colors ->
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(brush = Brush.verticalGradient(colors))
                                    .border(
                                        width = 2.dp,
                                        color = if (selectedColor == colors) Color.Black else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable
                                        (
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    )
                                     {
                                        onColorChange(colors)
                                    },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Subject Name
                    OutlinedTextField(
                        value = subjectName,
                        onValueChange = onSubjectNameChange,
                        label = { Text("Subject Name") },
                        singleLine = true,
                        isError = subjectError != null && subjectName.isNotBlank(),
                        supportingText = { Text(text = subjectError.orEmpty()) }
                    )



                    Spacer(modifier = Modifier.height(8.dp))

                    // Goal Hours
                    OutlinedTextField(
                        value = goalHours,
                        onValueChange = onGoalHoursChange,
                        label = { Text("Study Hours") },
                        isError = hoursError != null && goalHours.isNotBlank(),
                        supportingText = { Text(text = hoursError.orEmpty()) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {

                        TextButton(onClick = { onDismissRequest() }) {
                            Text("Cancel")
                        }

                        TextButton(
                            onClick = { onConfirmRequest() },
                            enabled = subjectError == null && hoursError == null
                        ) {
                            Text("Save")
                        }
                    }
                }
            }
        }
    }
}