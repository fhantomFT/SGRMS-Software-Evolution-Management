package com.example.grademanager.modules.grades

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.grademanager.data.entity.Grade
import com.example.grademanager.ui.theme.*
import com.example.grademanager.viewmodel.GradeViewModel
import com.example.grademanager.viewmodel.StudentViewModel
import com.example.grademanager.viewmodel.SubjectViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GradeListScreen(
    gradeViewModel: GradeViewModel,
    studentViewModel: StudentViewModel,
    subjectViewModel: SubjectViewModel,
    onAddGradeClick: () -> Unit,
    onEditGradeClick: (Int) -> Unit
) {

    val grades by gradeViewModel.grades.collectAsState()
    val students by studentViewModel.students.collectAsState()
    val subjects by subjectViewModel.subjects.collectAsState()

    var searchQuery by remember {
        mutableStateOf("")
    }

    var gradeToDelete by remember {
        mutableStateOf<Grade?>(null)
    }

    val filteredGrades =
        grades.filter { grade ->

            val studentName =
                students.find {
                    it.studentId == grade.studentId
                }?.studentName ?: ""

            val subjectName =
                subjects.find {
                    it.subjectId == grade.subjectId
                }?.subjectName ?: ""

            studentName.contains(
                searchQuery,
                true
            ) ||

                    subjectName.contains(
                        searchQuery,
                        true
                    )
        }

    if (gradeToDelete != null) {

        AlertDialog(
            onDismissRequest = {
                gradeToDelete = null
            },

            title = {
                Text("Delete Grade")
            },

            text = {
                Text(
                    "Delete this grade record?"
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        gradeViewModel.deleteGrade(
                            gradeToDelete!!
                        )

                        gradeToDelete = null
                    }
                ) {
                    Text("Delete")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        gradeToDelete = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(

        containerColor = BackgroundGray,

        floatingActionButton = {

            FloatingActionButton(
                onClick = onAddGradeClick,
                containerColor = SecondaryGold
            ) {

                Icon(
                    Icons.Default.Add,
                    contentDescription = null,
                    tint = Color.White
                )
            }
        }

    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PrimaryNavy)
                    .padding(24.dp)
            ) {

                Text(
                    text = "Grades",
                    color = Color.White,
                    style =
                        MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "${filteredGrades.size} Grade Records",
                    color = Color.White.copy(alpha = 0.8f)
                )
            }

            OutlinedTextField(
                value = searchQuery,

                onValueChange = {
                    searchQuery = it
                },

                label = {
                    Text("Search Grade")
                },

                leadingIcon = {

                    Icon(
                        Icons.Default.Search,
                        contentDescription = null
                    )
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),

                shape = RoundedCornerShape(16.dp)
            )

            LazyColumn(
                contentPadding =
                    PaddingValues(bottom = 100.dp)
            ) {

                items(filteredGrades) { grade ->

                    val studentName =
                        students.find {
                            it.studentId ==
                                    grade.studentId
                        }?.studentName
                            ?: "Unknown Student"

                    val subjectName =
                        subjects.find {
                            it.subjectId ==
                                    grade.subjectId
                        }?.subjectName
                            ?: "Unknown Subject"

                    GradeCard(
                        grade = grade,
                        studentName = studentName,
                        subjectName = subjectName,

                        onEdit = {
                            onEditGradeClick(
                                grade.gradeId
                            )
                        },

                        onDelete = {
                            gradeToDelete = grade
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun GradeCard(
    grade: Grade,
    studentName: String,
    subjectName: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {

    val scoreColor =
        when {
            grade.score >= 90 -> SuccessGreen
            grade.score >= 80 -> SecondaryGold
            else -> ErrorRed
        }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 16.dp,
                vertical = 6.dp
            ),

        shape = RoundedCornerShape(20.dp),

        elevation =
            CardDefaults.cardElevation(
                defaultElevation = 4.dp
            )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),

            horizontalArrangement =
                Arrangement.SpaceBetween
        ) {

            Row(
                modifier = Modifier.weight(1f)
            ) {

                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(
                            PrimaryNavy.copy(alpha = 0.15f),
                            CircleShape
                        ),

                    contentAlignment =
                        Alignment.Center
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.Person,

                        contentDescription = null,

                        tint = PrimaryNavy
                    )
                }

                Spacer(
                    modifier = Modifier.width(12.dp)
                )

                Column {

                    Text(
                        text = studentName,
                        style =
                            MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(4.dp)
                    )

                    AssistChip(
                        onClick = {},
                        label = {
                            Text(subjectName)
                        }
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    AssistChip(
                        onClick = {},
                        label = {
                            Text(
                                "Score: ${grade.score}"
                            )
                        },

                        colors =
                            AssistChipDefaults.assistChipColors(
                                containerColor =
                                    scoreColor.copy(alpha = 0.15f)
                            )
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text =
                            "Term: ${grade.term}"
                    )

                    Text(
                        text =
                            "SY: ${grade.schoolYear}"
                    )
                }
            }

            Column {

                IconButton(
                    onClick = onEdit
                ) {

                    Icon(
                        Icons.Default.Edit,
                        contentDescription = null
                    )
                }

                IconButton(
                    onClick = onDelete
                ) {

                    Icon(
                        Icons.Default.Delete,
                        contentDescription = null,
                        tint = ErrorRed
                    )
                }
            }
        }
    }
}