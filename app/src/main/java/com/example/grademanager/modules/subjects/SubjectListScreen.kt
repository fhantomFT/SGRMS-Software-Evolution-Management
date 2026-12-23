package com.example.grademanager.modules.subjects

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
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.grademanager.data.entity.Subject
import com.example.grademanager.ui.theme.BackgroundGray
import com.example.grademanager.ui.theme.ErrorRed
import com.example.grademanager.ui.theme.PrimaryNavy
import com.example.grademanager.ui.theme.SecondaryGold
import com.example.grademanager.viewmodel.SubjectViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectListScreen(
    subjectViewModel: SubjectViewModel,
    canManage: Boolean,
    onAddSubjectClick: () -> Unit,
    onEditSubjectClick: (Int) -> Unit
) {

    var searchQuery by remember {
        mutableStateOf("")
    }

    var subjectToDelete by remember {
        mutableStateOf<Subject?>(null)
    }

    val subjects by subjectViewModel.subjects.collectAsState()

    val filteredSubjects =
        subjects.filter {

            it.subjectName.contains(
                searchQuery,
                ignoreCase = true
            )
        }

    if (subjectToDelete != null) {

        AlertDialog(
            onDismissRequest = {
                subjectToDelete = null
            },

            title = {
                Text("Delete Subject")
            },

            text = {
                Text(
                    "Delete ${subjectToDelete?.subjectName}?"
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        subjectViewModel.deleteSubject(
                            subjectToDelete!!
                        )

                        subjectToDelete = null
                    }
                ) {

                    Text("Delete")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        subjectToDelete = null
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
                    onClick = onAddSubjectClick,
                    containerColor = SecondaryGold
                ) {

                    Icon(
                        Icons.Default.Add,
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
                    text = "Subjects",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "${filteredSubjects.size} Subjects",
                    color = Color.White.copy(alpha = 0.8f)
                )
            }

            OutlinedTextField(
                value = searchQuery,

                onValueChange = {
                    searchQuery = it
                },

                label = {
                    Text("Search Subject")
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

                items(filteredSubjects) { subject ->

                    SubjectCard(
                        subject = subject,
                        canManage = canManage,

                        onEdit = {
                            onEditSubjectClick(
                                subject.subjectId
                            )
                        },

                        onDelete = {
                            subjectToDelete = subject
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SubjectCard(
    subject: Subject,
    canManage: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {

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
                            Icons.Default.MenuBook,

                        contentDescription = null,

                        tint = PrimaryNavy
                    )
                }

                Spacer(
                    modifier = Modifier.width(12.dp)
                )

                Column {

                    Text(
                        text = subject.subjectName,
                        style =
                            MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    AssistChip(
                        onClick = {},

                        label = {
                            Text(subject.subjectCode)
                        }
                    )

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    Text(
                        text = "Credit hours: ${subject.creditHours}\n${subject.description}".trimEnd()
                    )
                }
            }

            if (canManage) {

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
}