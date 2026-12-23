package com.example.grademanager.modules.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.grademanager.data.entity.UserRole
import com.example.grademanager.data.entity.UserSummary
import com.example.grademanager.ui.theme.AverageCardColor
import com.example.grademanager.ui.theme.BackgroundGray
import com.example.grademanager.ui.theme.CardBorderColor
import com.example.grademanager.ui.theme.GradeCardColor
import com.example.grademanager.ui.theme.PrimaryNavy
import com.example.grademanager.ui.theme.SecondaryGold
import com.example.grademanager.ui.theme.StudentCardColor
import com.example.grademanager.ui.theme.SubjectCardColor
import com.example.grademanager.ui.theme.SurfaceWhite
import com.example.grademanager.ui.theme.TextSecondary
import com.example.grademanager.viewmodel.DashboardViewModel

@Composable
fun DashboardScreen(
    dashboardViewModel: DashboardViewModel,
    currentUser: UserSummary?,
    onStudentsClick: () -> Unit,
    onSubjectsClick: () -> Unit,
    onGradesClick: () -> Unit,
    onReportsClick: () -> Unit,
    onLogout: () -> Unit = {},
    onSeedData: () -> Unit = {}
) {

    val stats by dashboardViewModel.stats.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundGray)
            .verticalScroll(rememberScrollState())
    ) {

        DashboardHeader(
            currentUser = currentUser,
            onLogout = onLogout
        )

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            if (currentUser?.role == UserRole.ADMIN) {

                OutlinedButton(
                    onClick = onSeedData,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Seed Demo Data")
                }

                Spacer(
                    modifier = Modifier.height(24.dp)
                )
            }

            Text(
                text = "Quick Actions",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                DashboardActionCard(
                    modifier = Modifier.weight(1f),
                    title = "Students",
                    icon = Icons.Default.People,
                    iconColor = StudentCardColor,
                    onClick = onStudentsClick
                )

                DashboardActionCard(
                    modifier = Modifier.weight(1f),
                    title = "Subjects",
                    icon = Icons.Default.Book,
                    iconColor = SubjectCardColor,
                    onClick = onSubjectsClick
                )
            }

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                DashboardActionCard(
                    modifier = Modifier.weight(1f),
                    title = "Grades",
                    icon = Icons.Default.School,
                    iconColor = GradeCardColor,
                    onClick = onGradesClick
                )

                DashboardActionCard(
                    modifier = Modifier.weight(1f),
                    title = "Reports",
                    icon = Icons.Default.Assessment,
                    iconColor = AverageCardColor,
                    onClick = onReportsClick
                )
            }

            Spacer(
                modifier = Modifier.height(28.dp)
            )

            Text(
                text = "School Statistics",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                ModernStatCard(
                    modifier = Modifier.weight(1f),
                    value = stats.studentCount.toString(),
                    title = "Students",
                    color = StudentCardColor
                )

                ModernStatCard(
                    modifier = Modifier.weight(1f),
                    value = stats.subjectCount.toString(),
                    title = "Subjects",
                    color = SubjectCardColor
                )
            }

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                ModernStatCard(
                    modifier = Modifier.weight(1f),
                    value = stats.gradeCount.toString(),
                    title = "Grades",
                    color = GradeCardColor
                )

                ModernStatCard(
                    modifier = Modifier.weight(1f),
                    value = String.format("%.1f", stats.averageScore),
                    title = "Average",
                    color = AverageCardColor
                )
            }

            Spacer(
                modifier = Modifier.height(28.dp)
            )

            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.elevatedCardElevation(
                    defaultElevation = 6.dp
                )
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    Text(
                        text = "Performance Overview",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(20.dp)
                    )

                    PerformanceRow(
                        emoji = "🏆",
                        label = "Highest Score",
                        value = String.format(
                            "%.1f",
                            stats.highestScore
                        )
                    )

                    PerformanceRow(
                        emoji = "📉",
                        label = "Lowest Score",
                        value = String.format(
                            "%.1f",
                            stats.lowestScore
                        )
                    )

                    PerformanceRow(
                        emoji = "📊",
                        label = "Average Score",
                        value = String.format(
                            "%.1f",
                            stats.averageScore
                        )
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(24.dp)
            )
        }
    }
}

@Composable
private fun DashboardHeader(
    currentUser: UserSummary?,
    onLogout: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(PrimaryNavy)
            .statusBarsPadding()
            .padding(20.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement =
                Arrangement.SpaceBetween,
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Column {

                Text(
                    text = "SchoolGoals",
                    color = Color.White,
                    style =
                        MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Academic Excellence",
                    color = SecondaryGold,
                    style =
                        MaterialTheme.typography.bodyMedium
                )
            }

            IconButton(
                onClick = onLogout
            ) {

                Icon(
                    imageVector =
                        Icons.Default.Logout,
                    contentDescription =
                        "Logout",
                    tint = Color.White
                )
            }
        }

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        Text(
            text = "Welcome Back",
            color = Color.White.copy(alpha = 0.8f)
        )

        Text(
            text = currentUser?.let { "${it.username} (${it.role.label})" }.orEmpty(),
            color = Color.White,
            style =
                MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun DashboardActionCard(
    modifier: Modifier = Modifier,
    title: String,
    icon: ImageVector,
    iconColor: Color,
    onClick: () -> Unit
) {

    ElevatedCard(
        modifier = modifier,
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.elevatedCardElevation(
            defaultElevation = 4.dp
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),

            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(
                        iconColor.copy(alpha = 0.15f),
                        CircleShape
                    ),

                contentAlignment =
                    Alignment.Center
            ) {

                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor
                )
            }

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Text(
                text = title,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ModernStatCard(
    modifier: Modifier,
    value: String,
    title: String,
    color: Color
) {

    Card(
        modifier = modifier,
        colors =
            CardDefaults.cardColors(
                containerColor = color
            ),
        shape = RoundedCornerShape(20.dp)
    ) {

        Column(
            modifier = Modifier.padding(18.dp)
        ) {

            Text(
                text = value,
                color = Color.White,
                style =
                    MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(
                modifier = Modifier.height(6.dp)
            )

            Text(
                text = title,
                color = Color.White.copy(alpha = 0.9f)
            )
        }
    }
}

@Composable
private fun PerformanceRow(
    emoji: String,
    label: String,
    value: String
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),

        horizontalArrangement =
            Arrangement.SpaceBetween,

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Row {

            Text(
                text = emoji
            )

            Spacer(
                modifier = Modifier.width(8.dp)
            )

            Text(
                text = label
            )
        }

        Text(
            text = value,
            fontWeight = FontWeight.Bold
        )
    }
}