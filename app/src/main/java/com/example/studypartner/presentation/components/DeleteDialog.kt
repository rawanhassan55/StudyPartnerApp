package com.example.studypartner.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeleteDialog(
    title: String = "Update/Add Subject",
    isOpen: Boolean,
    bodyText: String,
    onDismissRequest: () -> Unit,
    onConfirmRequest: () -> Unit,
) {
    if (isOpen) {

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
                    //body
                    Text(
                        text = bodyText,
                        style = MaterialTheme.typography.bodyMedium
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
                        ) {
                            Text("Delete")
                        }
                    }
                }
            }
        }
    }
}