package com.example.grademanager.modules.subjects

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.grademanager.data.entity.Subject
import com.example.grademanager.ui.theme.BackgroundGray
import com.example.grademanager.ui.theme.PrimaryNavy
import com.example.grademanager.ui.theme.SecondaryGold

@Composable
fun EditSubjectScreen(
    subject: Subject,
    onSave: (Subject) -> Unit,
    onCancel: () -> Unit
) {

    var subjectCode by remember {
        mutableStateOf(subject.subjectCode)
    }

    var subjectName by remember {
        mutableStateOf(subject.subjectName)
    }

    var credits by remember { mutableStateOf(subject.creditHours.toString()) }
    val hours = credits.toIntOrNull()?.takeIf { it in 1..6 }

    var description by remember {
        mutableStateOf(subject.description)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundGray)
            .navigationBarsPadding()
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(PrimaryNavy)
                .padding(24.dp)
        ) {

            Text(
                text = "Edit Subject",
                color = Color.White,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Update subject information",
                color = Color.White.copy(alpha = 0.8f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(
                    rememberScrollState()
                )
                .padding(16.dp)
        ) {

            Card(
                shape = RoundedCornerShape(20.dp),
                elevation =
                    CardDefaults.cardElevation(4.dp)
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    OutlinedTextField(
                        value = subjectCode,
                        onValueChange = {
                            subjectCode = it
                        },
                        label = {
                            Text("Subject Code")
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    OutlinedTextField(
                        value = subjectName,
                        onValueChange = {
                            subjectName = it
                        },
                        label = {
                            Text("Subject Name")
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    OutlinedTextField(
                        value = credits,
                        onValueChange = { credits = it },
                        label = { Text("Credit Hours") },
                        supportingText = { Text("Enter a whole number from 1 to 6") },
                        isError = hours == null,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = description,
                        onValueChange = {
                            description = it
                        },
                        label = {
                            Text("Description")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                Button(
                    enabled = hours != null,
                    modifier = Modifier.weight(1f),

                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = SecondaryGold
                        ),

                    onClick = {

                        onSave(
                            subject.copy(
                                subjectCode = subjectCode,
                                subjectName = subjectName,
                                description = description,
                                creditHours = hours ?: return@Button
                            )
                        )
                    }
                ) {

                    Text("Save Changes")
                }

                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    onClick = onCancel
                ) {

                    Text("Cancel")
                }
            }

            Spacer(
                modifier = Modifier.height(24.dp)
            )
        }
    }
}