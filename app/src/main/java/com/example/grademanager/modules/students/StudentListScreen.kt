package com.example.grademanager.modules.students

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.grademanager.data.entity.Student
import com.example.grademanager.ui.theme.BackgroundGray
import com.example.grademanager.ui.theme.ErrorRed
import com.example.grademanager.ui.theme.PrimaryNavy
import com.example.grademanager.ui.theme.SecondaryGold
import com.example.grademanager.ui.theme.SuccessGreen
import com.example.grademanager.viewmodel.StudentViewModel

private val FemalePink = Color(0xFFE91E63)
private val MaleBlue = Color(0xFF2563EB)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentListScreen(
    studentViewModel: StudentViewModel,
    canManage: Boolean,
    onAddStudentClick: () -> Unit,
    onEditStudentClick: (Int) -> Unit,
    onStudentClick: (Int) -> Unit
) {

    var searchQuery by remember {
        mutableStateOf("")
    }

    var studentToDelete by remember {
        mutableStateOf<Student?>(null)
    }

    val students by studentViewModel.students.collectAsState()

    val filteredStudents =
        students.filter {
            it.studentName.contains(
                searchQuery,
                ignoreCase = true
            )
        }

    if (studentToDelete != null) {

        AlertDialog(
            onDismissRequest = {
                studentToDelete = null
            },

            title = {
                Text("Delete Student")
            },

            text = {
                Text(
                    "Are you sure you want to delete ${studentToDelete?.studentName}?"
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        studentViewModel.deleteStudent(
                            studentToDelete!!
                        )

                        studentToDelete = null
                    }
                ) {

                    Text("Delete")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        studentToDelete = null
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

            if (canManage) {

                FloatingActionButton(
                    onClick = onAddStudentClick,
                    containerColor = SecondaryGold
                ) {

                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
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
                    text = "Students",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                Text(
                    text = "${filteredStudents.size} Students",
                    color = Color.White.copy(alpha = 0.8f)
                )
            }

            OutlinedTextField(

                value = searchQuery,

                onValueChange = {
                    searchQuery = it
                },

                label = {
                    Text("Search Student")
                },

                leadingIcon = {

                    Icon(
                        imageVector = Icons.Default.Search,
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

                items(filteredStudents) { student ->

                    StudentCard(
                        student = student,
                        canManage = canManage,

                        onClick = {
                            onStudentClick(
                                student.studentId
                            )
                        },

                        onEdit = {
                            onEditStudentClick(
                                student.studentId
                            )
                        },

                        onDelete = {
                            studentToDelete = student
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun StudentCard(
    student: Student,
    canManage: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onClick()
            }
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

                val isFemale =
                    student.gender.equals(
                        "Female",
                        true
                    )

                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(
                            if (isFemale)
                                FemalePink.copy(alpha = 0.15f)
                            else
                                MaleBlue.copy(alpha = 0.15f)
                        ),

                    contentAlignment =
                        Alignment.Center
                ) {

                    Icon(
                        imageVector =
                            if (isFemale)
                                Icons.Default.Face
                            else
                                Icons.Default.Person,

                        contentDescription = null,

                        tint =
                            if (isFemale)
                                FemalePink
                            else
                                MaleBlue
                    )
                }

                Spacer(
                    modifier = Modifier.width(12.dp)
                )

                Column {

                    Text(
                        text = student.studentName,
                        style =
                            MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = student.studentCode
                    )

                    Spacer(
                        modifier = Modifier.height(4.dp)
                    )

                    Text(
                        text = student.className
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Row {

                        GenderChip(
                            student.gender
                        )

                        Spacer(
                            modifier = Modifier.width(8.dp)
                        )

                        StatusChip(
                            student.status
                        )
                    }
                }
            }

            if (canManage) {

                Column {

                    IconButton(
                        onClick = onEdit
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.Edit,
                            contentDescription = null
                        )
                    }

                    IconButton(
                        onClick = onDelete
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.Delete,
                            contentDescription = null,
                            tint = ErrorRed
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GenderChip(
    gender: String
) {

    val isFemale =
        gender.equals(
            "Female",
            true
        )

    AssistChip(
        onClick = {},

        label = {
            Text(gender)
        },

        colors =
            AssistChipDefaults.assistChipColors(
                containerColor =
                    if (isFemale)
                        FemalePink.copy(alpha = 0.15f)
                    else
                        MaleBlue.copy(alpha = 0.15f)
            )
    )
}

@Composable
private fun StatusChip(
    status: String
) {

    val active =
        status.equals(
            "Active",
            true
        )

    AssistChip(
        onClick = {},

        label = {
            Text(status)
        },

        colors =
            AssistChipDefaults.assistChipColors(
                containerColor =
                    if (active)
                        SuccessGreen.copy(alpha = 0.15f)
                    else
                        ErrorRed.copy(alpha = 0.15f)
            )
    )
}