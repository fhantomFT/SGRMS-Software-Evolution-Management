package com.example.grademanager.modules.more

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.grademanager.ui.theme.BackgroundGray
import com.example.grademanager.ui.theme.PrimaryNavy
import com.example.grademanager.ui.theme.SecondaryGold

@Composable
fun MoreScreen(
    onSubjectsClick: () -> Unit,
    onReportsClick: () -> Unit,
    onProgressClick: () -> Unit,
    showManageUsers: Boolean,
    onManageUsersClick: () -> Unit
) {

    Scaffold(
        containerColor = BackgroundGray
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
                    text = "Administration",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                Text(
                    text = "Manage school records and analytics",
                    color = Color.White.copy(alpha = 0.8f)
                )
            }

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            NavigationCard(
                title = "Subjects",
                description = "Manage school subjects",
                icon = Icons.Default.MenuBook,
                onClick = onSubjectsClick
            )

            NavigationCard(
                title = "Reports",
                description = "View class performance reports",
                icon = Icons.Default.Analytics,
                onClick = onReportsClick
            )

            NavigationCard(
                title = "Student Progress",
                description = "Track academic achievements",
                icon = Icons.Default.TrendingUp,
                onClick = onProgressClick
            )

            if (showManageUsers) {

                NavigationCard(
                    title = "Manage Users",
                    description = "Add or remove admin and teacher accounts",
                    icon = Icons.Default.ManageAccounts,
                    onClick = onManageUsersClick
                )
            }
        }
    }
}

@Composable
private fun NavigationCard(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 16.dp,
                vertical = 6.dp
            )
            .clickable {
                onClick()
            },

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

            verticalAlignment =
                Alignment.CenterVertically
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
                    imageVector = icon,
                    contentDescription = null,
                    tint = PrimaryNavy
                )
            }

            Spacer(
                modifier = Modifier.width(12.dp)
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = title,
                    style =
                        MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(2.dp)
                )

                Text(
                    text = description
                )
            }

            Icon(
                imageVector =
                    Icons.AutoMirrored.Filled.ArrowForwardIos,

                contentDescription = null,

                tint = SecondaryGold
            )
        }
    }
}