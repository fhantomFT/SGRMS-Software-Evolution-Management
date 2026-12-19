package com.example.grademanager.modules.students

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
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.grademanager.data.entity.Student
import com.example.grademanager.ui.theme.BackgroundGray
import com.example.grademanager.ui.theme.PrimaryNavy
import com.example.grademanager.ui.theme.SecondaryGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddStudentScreen(
    onSave: (Student) -> Unit,
    onCancel: () -> Unit
) {

    var studentCode by remember {
        mutableStateOf("")
    }

    var studentName by remember {
        mutableStateOf("")
    }

    var gender by remember {
        mutableStateOf("")
    }

    var className by remember {
        mutableStateOf("Grade 10")
    }

    var status by remember {
        mutableStateOf("Active")
    }

    var genderExpanded by remember {
        mutableStateOf(false)
    }

    var classExpanded by remember {
        mutableStateOf(false)
    }

    var statusExpanded by remember {
        mutableStateOf(false)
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
                text = "Add Student",
                color = Color.White,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Create a new student record",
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
                elevation = CardDefaults.cardElevation(4.dp)
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    OutlinedTextField(
                        value = studentCode,
                        onValueChange = {
                            studentCode = it
                        },
                        label = {
                            Text("Student Code")
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    OutlinedTextField(
                        value = studentName,
                        onValueChange = {
                            studentName = it
                        },
                        label = {
                            Text("Student Name")
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    Text(
                        text = "Gender",
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    ExposedDropdownMenuBox(
                        expanded = genderExpanded,
                        onExpandedChange = {
                            genderExpanded = !genderExpanded
                        }
                    ) {

                        OutlinedTextField(
                            value =
                                if (gender.isBlank())
                                    "Select Gender"
                                else
                                    gender,

                            onValueChange = {},

                            readOnly = true,

                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(
                                    expanded = genderExpanded
                                )
                            },

                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )

                        ExposedDropdownMenu(
                            expanded = genderExpanded,
                            onDismissRequest = {
                                genderExpanded = false
                            }
                        ) {

                            listOf(
                                "Male",
                                "Female"
                            ).forEach {

                                DropdownMenuItem(
                                    text = {
                                        Text(it)
                                    },

                                    onClick = {
                                        gender = it
                                        genderExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    Text(
                        text = "Class",
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    ExposedDropdownMenuBox(
                        expanded = classExpanded,
                        onExpandedChange = {
                            classExpanded = !classExpanded
                        }
                    ) {

                        OutlinedTextField(
                            value = className,
                            onValueChange = {},
                            readOnly = true,

                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(
                                    expanded = classExpanded
                                )
                            },

                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )

                        ExposedDropdownMenu(
                            expanded = classExpanded,
                            onDismissRequest = {
                                classExpanded = false
                            }
                        ) {

                            listOf(
                                "Grade 7",
                                "Grade 8",
                                "Grade 9",
                                "Grade 10"
                            ).forEach {

                                DropdownMenuItem(
                                    text = {
                                        Text(it)
                                    },

                                    onClick = {
                                        className = it
                                        classExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    Text(
                        text = "Status",
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    ExposedDropdownMenuBox(
                        expanded = statusExpanded,
                        onExpandedChange = {
                            statusExpanded = !statusExpanded
                        }
                    ) {

                        OutlinedTextField(
                            value = status,
                            onValueChange = {},
                            readOnly = true,

                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(
                                    expanded = statusExpanded
                                )
                            },

                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )

                        ExposedDropdownMenu(
                            expanded = statusExpanded,
                            onDismissRequest = {
                                statusExpanded = false
                            }
                        ) {

                            listOf(
                                "Active",
                                "Inactive"
                            ).forEach {

                                DropdownMenuItem(
                                    text = {
                                        Text(it)
                                    },

                                    onClick = {
                                        status = it
                                        statusExpanded = false
                                    }
                                )
                            }
                        }
                    }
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
                    modifier = Modifier.weight(1f),

                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = SecondaryGold
                        ),

                    onClick = {

                        onSave(
                            Student(
                                studentCode = studentCode,
                                studentName = studentName,
                                gender = gender,
                                className = className,
                                status = status
                            )
                        )
                    }
                ) {

                    Text("Save")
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