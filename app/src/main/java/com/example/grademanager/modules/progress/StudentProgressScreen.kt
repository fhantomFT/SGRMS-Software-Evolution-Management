package com.example.grademanager.modules.progress

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.grademanager.ui.theme.BackgroundGray
import com.example.grademanager.ui.theme.PrimaryNavy
import com.example.grademanager.ui.theme.SecondaryGold
import com.example.grademanager.viewmodel.StudentViewModel

@Composable
fun StudentProgressScreen(
    studentViewModel: StudentViewModel,
    onStudentClick: (Int) -> Unit
) {

    val students by
    studentViewModel.students.collectAsState()

    val groupedStudents =
        students.groupBy {
            it.className
        }

    Scaffold(
        containerColor = BackgroundGray
    ) { paddingValues ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),

            contentPadding =
                PaddingValues(bottom = 24.dp)
        ) {

            item {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PrimaryNavy)
                        .padding(24.dp)
                ) {

                    Text(
                        text = "Student Progress",
                        color = Color.White,
                        style =
                            MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text =
                            "Track academic performance",
                        color =
                            Color.White.copy(alpha = 0.8f)
                    )
                }

                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )
            }

            groupedStudents.forEach { (className, classStudents) ->

                item {

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = 16.dp,
                                vertical = 6.dp
                            ),

                        colors =
                            CardDefaults.cardColors(
                                containerColor =
                                    PrimaryNavy
                            ),

                        shape =
                            RoundedCornerShape(20.dp)
                    ) {

                        Column(
                            modifier =
                                Modifier.padding(16.dp)
                        ) {

                            Text(
                                text = className,
                                color = Color.White,

                                style =
                                    MaterialTheme.typography.titleLarge,

                                fontWeight =
                                    FontWeight.Bold
                            )

                            Text(
                                text =
                                    "${classStudents.size} Students",

                                color =
                                    Color.White.copy(
                                        alpha = 0.8f
                                    )
                            )
                        }
                    }
                }

                items(classStudents) { student ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = 16.dp,
                                vertical = 6.dp
                            )
                            .clickable {

                                onStudentClick(
                                    student.studentId
                                )
                            },

                        shape =
                            RoundedCornerShape(20.dp),

                        elevation =
                            CardDefaults.cardElevation(
                                4.dp
                            )
                    ) {

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),

                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .background(
                                        PrimaryNavy.copy(
                                            alpha = 0.15f
                                        ),
                                        CircleShape
                                    ),

                                contentAlignment =
                                    Alignment.Center
                            ) {

                                Icon(
                                    imageVector =
                                        Icons.Default.Person,

                                    contentDescription = null,

                                    tint =
                                        PrimaryNavy
                                )
                            }

                            Spacer(
                                modifier =
                                    Modifier.width(12.dp)
                            )

                            Column(
                                modifier =
                                    Modifier.weight(1f)
                            ) {

                                Text(
                                    text =
                                        student.studentName,

                                    style =
                                        MaterialTheme.typography.titleMedium,

                                    fontWeight =
                                        FontWeight.Bold
                                )

                                Text(
                                    text =
                                        student.studentCode
                                )

                                Spacer(
                                    modifier =
                                        Modifier.height(
                                            4.dp
                                        )
                                )

                                AssistChip(
                                    onClick = {},

                                    label = {
                                        Text(
                                            student.status
                                        )
                                    }
                                )
                            }

                            Icon(
                                imageVector =
                                    Icons.AutoMirrored.Filled.ArrowForwardIos,

                                contentDescription =
                                    null,

                                tint =
                                    SecondaryGold
                            )
                        }
                    }
                }
            }
        }
    }
}