package com.example.grademanager.modules.grades

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.grademanager.data.entity.Grade
import com.example.grademanager.data.entity.Student
import com.example.grademanager.data.entity.Subject
import com.example.grademanager.ui.theme.BackgroundGray
import com.example.grademanager.ui.theme.PrimaryNavy
import com.example.grademanager.ui.theme.SecondaryGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditGradeScreen(
    grade: Grade,
    students: List<Student>,
    subjects: List<Subject>,
    onSave: (Grade) -> Unit,
    onCancel: () -> Unit
) {

    var selectedStudent by remember {

        mutableStateOf(
            students.find {
                it.studentId == grade.studentId
            }
        )
    }

    var selectedSubject by remember {

        mutableStateOf(
            subjects.find {
                it.subjectId == grade.subjectId
            }
        )
    }

    var score by remember {
        mutableStateOf(
            grade.score.toString()
        )
    }

    var term by remember {
        mutableStateOf(
            grade.term
        )
    }

    var schoolYear by remember {
        mutableStateOf(
            grade.schoolYear
        )
    }

    var studentExpanded by remember {
        mutableStateOf(false)
    }

    var subjectExpanded by remember {
        mutableStateOf(false)
    }

    var termExpanded by remember {
        mutableStateOf(false)
    }

    val terms = listOf(
        "1st Quarter",
        "2nd Quarter",
        "3rd Quarter",
        "4th Quarter"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundGray)
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(PrimaryNavy)
                .padding(24.dp)
        ) {

            Text(
                text = "Edit Grade",
                color = Color.White,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Update grade information",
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

                    Text(
                        "Student",
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    ExposedDropdownMenuBox(
                        expanded = studentExpanded,
                        onExpandedChange = {
                            studentExpanded =
                                !studentExpanded
                        }
                    ) {

                        OutlinedTextField(
                            value =
                                selectedStudent?.studentName
                                    ?: "Select Student",

                            onValueChange = {},

                            readOnly = true,

                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(
                                    expanded = studentExpanded
                                )
                            },

                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )

                        ExposedDropdownMenu(
                            expanded = studentExpanded,
                            onDismissRequest = {
                                studentExpanded = false
                            }
                        ) {

                            students.forEach {

                                DropdownMenuItem(
                                    text = {
                                        Text(it.studentName)
                                    },

                                    onClick = {

                                        selectedStudent = it
                                        studentExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    Text(
                        "Subject",
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    ExposedDropdownMenuBox(
                        expanded = subjectExpanded,
                        onExpandedChange = {
                            subjectExpanded =
                                !subjectExpanded
                        }
                    ) {

                        OutlinedTextField(
                            value =
                                selectedSubject?.subjectName
                                    ?: "Select Subject",

                            onValueChange = {},

                            readOnly = true,

                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(
                                    expanded = subjectExpanded
                                )
                            },

                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )

                        ExposedDropdownMenu(
                            expanded = subjectExpanded,
                            onDismissRequest = {
                                subjectExpanded = false
                            }
                        ) {

                            subjects.forEach {

                                DropdownMenuItem(
                                    text = {
                                        Text(it.subjectName)
                                    },

                                    onClick = {

                                        selectedSubject = it
                                        subjectExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    OutlinedTextField(
                        value = score,
                        onValueChange = {
                            score = it
                        },

                        label = {
                            Text("Score")
                        },

                        modifier =
                            Modifier.fillMaxWidth()
                    )

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    Text(
                        "Term",
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    ExposedDropdownMenuBox(
                        expanded = termExpanded,
                        onExpandedChange = {
                            termExpanded =
                                !termExpanded
                        }
                    ) {

                        OutlinedTextField(
                            value = term,
                            onValueChange = {},

                            readOnly = true,

                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(
                                    expanded = termExpanded
                                )
                            },

                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )

                        ExposedDropdownMenu(
                            expanded = termExpanded,
                            onDismissRequest = {
                                termExpanded = false
                            }
                        ) {

                            terms.forEach {

                                DropdownMenuItem(
                                    text = {
                                        Text(it)
                                    },

                                    onClick = {

                                        term = it
                                        termExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    OutlinedTextField(
                        value = schoolYear,
                        onValueChange = {
                            schoolYear = it
                        },

                        label = {
                            Text("School Year")
                        },

                        modifier =
                            Modifier.fillMaxWidth()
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
                    modifier =
                        Modifier.weight(1f),

                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor =
                                SecondaryGold
                        ),

                    onClick = {

                        if (
                            selectedStudent == null ||
                            selectedSubject == null ||
                            score.isBlank()
                        ) return@Button

                        onSave(
                            grade.copy(

                                studentId =
                                    selectedStudent!!.studentId,

                                subjectId =
                                    selectedSubject!!.subjectId,

                                score =
                                    score.toDouble(),

                                term = term,

                                schoolYear =
                                    schoolYear
                            )
                        )
                    }
                ) {

                    Text("Save Changes")
                }

                OutlinedButton(
                    modifier =
                        Modifier.weight(1f),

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