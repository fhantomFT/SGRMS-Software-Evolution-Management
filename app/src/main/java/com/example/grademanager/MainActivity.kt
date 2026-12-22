package com.example.grademanager

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.grademanager.modules.auth.LoginScreen
import com.example.grademanager.modules.auth.SplashScreen
import com.example.grademanager.modules.dashboard.DashboardScreen
import com.example.grademanager.modules.progress.StudentProgressScreen
import com.example.grademanager.modules.students.StudentListScreen
import com.example.grademanager.navigation.BottomNavItem
import com.example.grademanager.ui.theme.SchoolGradeRecordManagementSystemTheme
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.grademanager.modules.students.AddStudentScreen
import com.example.grademanager.viewmodel.StudentViewModel
import com.example.grademanager.viewmodel.StudentViewModelFactory
import com.example.grademanager.modules.students.EditStudentScreen
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.grademanager.data.entity.UserRole
import com.example.grademanager.modules.subjects.SubjectListScreen
import com.example.grademanager.modules.users.ManageUsersScreen
import com.example.grademanager.utils.AccessPolicy
import com.example.grademanager.viewmodel.AuthViewModel
import com.example.grademanager.viewmodel.AuthViewModelFactory
import com.example.grademanager.modules.subjects.AddSubjectScreen
import com.example.grademanager.modules.subjects.EditSubjectScreen
import com.example.grademanager.viewmodel.SubjectViewModel
import com.example.grademanager.viewmodel.SubjectViewModelFactory
import com.example.grademanager.modules.grades.GradeListScreen
import com.example.grademanager.modules.grades.AddGradeScreen
import com.example.grademanager.modules.grades.EditGradeScreen
import com.example.grademanager.viewmodel.GradeViewModel
import com.example.grademanager.viewmodel.GradeViewModelFactory
import androidx.compose.runtime.collectAsState
import com.example.grademanager.data.database.DatabaseProvider
import com.example.grademanager.viewmodel.DashboardViewModel
import com.example.grademanager.viewmodel.DashboardViewModelFactory
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.example.grademanager.modules.more.MoreScreen
import com.example.grademanager.modules.reports.ReportsScreen
import com.example.grademanager.modules.reports.ClassReportScreen
import com.example.grademanager.modules.progress.StudentProgressDetailScreen
import com.example.grademanager.ui.theme.PrimaryNavy
import com.example.grademanager.ui.theme.PrimaryNavyContainer
import com.example.grademanager.ui.theme.SurfaceWhite

class MainActivity : ComponentActivity() {

    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            SchoolGradeRecordManagementSystemTheme {

                val context = LocalContext.current

                val studentRepository =
                    AppContainer.provideStudentRepository(
                        context
                    )

                val subjectRepository =
                    AppContainer.provideSubjectRepository(
                        context
                    )

                val gradeRepository =
                    AppContainer.provideGradeRepository(
                        context
                    )

                val database =
                    DatabaseProvider.getDatabase(
                        context
                    )

                val studentViewModel: StudentViewModel =
                    viewModel(
                        factory =
                            StudentViewModelFactory(
                                studentRepository
                            )
                    )

                val subjectViewModel: SubjectViewModel =
                    viewModel(
                        factory =
                            SubjectViewModelFactory(
                                subjectRepository
                            )
                    )

                val gradeViewModel: GradeViewModel =
                    viewModel(
                        factory =
                            GradeViewModelFactory(
                                gradeRepository
                            )
                    )

                val dashboardViewModel: DashboardViewModel =
                    viewModel(
                        factory =
                            DashboardViewModelFactory(
                                database.studentDao(),
                                database.subjectDao(),
                                database.gradeDao()
                            )
                    )

                val authViewModel: AuthViewModel =
                    viewModel(
                        factory =
                            AuthViewModelFactory(
                                AppContainer.provideAuthRepository(
                                    context
                                )
                            )
                    )

                val authState by
                authViewModel.state.collectAsState()

                val currentUser = authState.currentUser

                val isAdmin =
                    currentUser?.role == UserRole.ADMIN

                val navController = rememberNavController()

                val scope = rememberCoroutineScope()

                val items = listOf(
                    BottomNavItem.Dashboard,
                    BottomNavItem.Students,
                    BottomNavItem.Grades,
                    BottomNavItem.More
                )

                val navBackStackEntry by
                navController.currentBackStackEntryAsState()

                val currentRoute =
                    navBackStackEntry?.destination?.route

                // Every login, logout and access decision goes through here.
                // It also covers Android restoring an old screen after the
                // process was killed and the session was lost.
                LaunchedEffect(currentUser, currentRoute) {

                    val route = currentRoute ?: return@LaunchedEffect

                    when {

                        currentUser == null &&
                                !AccessPolicy.isPublic(route) ->
                            navController.navigate("login") {
                                popUpTo(0) {
                                    inclusive = true
                                }
                                launchSingleTop = true
                            }

                        currentUser != null && route == "login" ->
                            navController.navigate("dashboard") {
                                popUpTo("login") {
                                    inclusive = true
                                }
                            }

                        !AccessPolicy.canOpen(
                            currentUser?.role,
                            route
                        ) ->
                            navController.popBackStack()
                    }
                }

                val showBottomBar =
                    currentRoute != "login" &&
                            currentRoute != "splash" &&
                            currentRoute != "add_grade" &&
                            currentRoute != "add_student" &&
                            currentRoute != "add_subject" &&
                            !currentRoute.orEmpty().startsWith(
                                "edit_student"
                            ) &&
                            !currentRoute.orEmpty().startsWith(
                                "edit_subject"
                            )
                            &&
                            !currentRoute.orEmpty().startsWith(
                                "edit_grade"
                            )

                Scaffold(

                    bottomBar = {

                        if (showBottomBar) {

                            HorizontalDivider()

                            NavigationBar(
                                containerColor = SurfaceWhite
                            ) {

                                items.forEach { item ->

                                    NavigationBarItem(

                                        selected =
                                            currentRoute == item.route,

                                        onClick = {

                                            navController.navigate(item.route) {

                                                popUpTo(
                                                    navController.graph.startDestinationId
                                                ) {
                                                    saveState = true
                                                }

                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },

                                        icon = {
                                            Icon(
                                                imageVector = item.icon,
                                                contentDescription = item.title
                                            )
                                        },

                                        label = {
                                            Text(item.title)
                                        },

                                        colors =
                                            NavigationBarItemDefaults.colors(
                                                selectedIconColor =
                                                    PrimaryNavy,

                                                selectedTextColor =
                                                    PrimaryNavy,

                                                indicatorColor =
                                                    PrimaryNavyContainer
                                            )
                                    )
                                }
                            }
                        }
                    }

                ) { innerPadding ->

                    NavHost(
                        navController = navController,
                        startDestination = "splash",
                        modifier = Modifier.padding(innerPadding)
                    ) {

                        composable("splash") {

                            SplashScreen(

                                onNavigateToLogin = {

                                    navController.navigate("login") {

                                        popUpTo("splash") {
                                            inclusive = true
                                        }
                                    }
                                }
                            )
                        }

                        composable("login") {

                            LoginScreen(
                                authViewModel = authViewModel
                            )
                        }

                        composable("dashboard") {

                            DashboardScreen(
                                dashboardViewModel = dashboardViewModel,

                                currentUser = currentUser,

                                onStudentsClick = {
                                    navController.navigate("students")
                                },

                                onSubjectsClick = {
                                    navController.navigate("subjects")
                                },

                                onGradesClick = {
                                    navController.navigate("grades")
                                },

                                onReportsClick = {
                                    navController.navigate("reports")
                                },

                                onSeedData = {
                                    scope.launch {

                                        com.example.grademanager.utils
                                            .DemoDataSeeder.seedData(

                                                studentRepository,
                                                subjectRepository,
                                                gradeRepository
                                            )
                                    }
                                },

                                onLogout = {
                                    authViewModel.logout()
                                }
                            )
                        }

                        composable("students") {

                            StudentListScreen(

                                studentViewModel =
                                    studentViewModel,

                                canManage = isAdmin,

                                onAddStudentClick = {

                                    navController.navigate(
                                        "add_student"
                                    )
                                },

                                onEditStudentClick = { studentId ->

                                    navController.navigate(
                                        "edit_student/$studentId"
                                    )
                                },

                                onStudentClick = { studentId ->

                                    navController.navigate(
                                        "student_progress/$studentId"
                                    )
                                }
                            )
                        }

                        composable("more") {

                            MoreScreen(

                                onSubjectsClick = {
                                    navController.navigate("subjects")
                                },

                                onReportsClick = {
                                    navController.navigate("reports")
                                },

                                onProgressClick = {
                                    navController.navigate("progress")
                                },

                                showManageUsers = isAdmin,

                                onManageUsersClick = {
                                    navController.navigate("manage_users")
                                }
                            )
                        }

                        composable("manage_users") {

                            ManageUsersScreen(
                                authViewModel = authViewModel
                            )
                        }

                        composable("subjects") {

                            SubjectListScreen(

                                subjectViewModel =
                                    subjectViewModel,

                                canManage = isAdmin,

                                onAddSubjectClick = {

                                    navController.navigate(
                                        "add_subject"
                                    )
                                },

                                onEditSubjectClick = { subjectId ->

                                    navController.navigate(
                                        "edit_subject/$subjectId"
                                    )
                                }
                            )
                        }

                        composable("grades") {
                            GradeListScreen(
                                gradeViewModel = gradeViewModel,
                                studentViewModel = studentViewModel,
                                subjectViewModel = subjectViewModel,
                                onAddGradeClick = {
                                    navController.navigate("add_grade")
                                },
                                onEditGradeClick = { gradeId ->
                                    navController.navigate(
                                        "edit_grade/$gradeId"
                                    )
                                }
                            )
                        }

                        composable("add_student") {

                            AddStudentScreen(

                                onSave = { student ->

                                    studentViewModel.addStudent(
                                        student
                                    )

                                    navController.popBackStack()
                                },

                                onCancel = {

                                    navController.popBackStack()
                                }
                            )
                        }

                        composable("add_subject") {

                            AddSubjectScreen(

                                onSave = { subject ->

                                    subjectViewModel.addSubject(
                                        subject
                                    )

                                    navController.popBackStack()
                                },

                                onCancel = {

                                    navController.popBackStack()
                                }
                            )
                        }

                        composable(

                            route =
                                "edit_subject/{subjectId}",

                            arguments = listOf(

                                navArgument(
                                    "subjectId"
                                ) {

                                    type = NavType.IntType
                                }
                            )

                        ) { backStackEntry ->

                            val subjectId =

                                backStackEntry.arguments
                                    ?.getInt("subjectId")
                                    ?: 0

                            var subject by remember {

                                mutableStateOf<com.example.grademanager.data.entity.Subject?>(
                                    null
                                )
                            }

                            LaunchedEffect(subjectId) {

                                subject =
                                    subjectViewModel.getSubjectById(
                                        subjectId
                                    )
                            }

                            subject?.let {

                                EditSubjectScreen(

                                    subject = it,

                                    onSave = { updatedSubject ->

                                        subjectViewModel.updateSubject(
                                            updatedSubject
                                        )

                                        navController.popBackStack()
                                    },

                                    onCancel = {

                                        navController.popBackStack()
                                    }
                                )
                            }
                        }

                        composable(

                            route =
                                "edit_student/{studentId}",

                            arguments = listOf(

                                navArgument(
                                    "studentId"
                                ) {

                                    type = NavType.IntType
                                }
                            )

                        ) { backStackEntry ->

                            val studentId =

                                backStackEntry.arguments
                                    ?.getInt("studentId")
                                    ?: 0

                            var student by remember {

                                mutableStateOf<com.example.grademanager.data.entity.Student?>(
                                    null
                                )
                            }

                            LaunchedEffect(studentId) {

                                student =
                                    studentViewModel.getStudentById(
                                        studentId
                                    )
                            }

                            student?.let {

                                EditStudentScreen(

                                    student = it,

                                    onSave = { updatedStudent ->

                                        studentViewModel.updateStudent(
                                            updatedStudent
                                        )

                                        navController.popBackStack()
                                    },

                                    onCancel = {

                                        navController.popBackStack()
                                    }
                                )
                            }
                        }

                        composable("add_grade") {

                            val students by
                            studentViewModel.students.collectAsState()

                            val subjects by
                            subjectViewModel.subjects.collectAsState()

                            AddGradeScreen(

                                students = students,

                                subjects = subjects,

                                onSave = { grade ->

                                    gradeViewModel.addGrade(
                                        grade
                                    )

                                    navController.popBackStack()
                                },

                                onCancel = {

                                    navController.popBackStack()
                                }
                            )
                        }

                        composable(

                            route =
                                "edit_grade/{gradeId}",

                            arguments = listOf(

                                navArgument(
                                    "gradeId"
                                ) {

                                    type = NavType.IntType
                                }
                            )

                        ) { backStackEntry ->

                            val gradeId =

                                backStackEntry.arguments
                                    ?.getInt("gradeId")
                                    ?: 0

                            val students by
                            studentViewModel.students.collectAsState()

                            val subjects by
                            subjectViewModel.subjects.collectAsState()

                            var grade by remember {

                                mutableStateOf<
                                        com.example.grademanager.data.entity.Grade?
                                        >(null)
                            }

                            LaunchedEffect(
                                gradeId
                            ) {

                                grade =
                                    gradeViewModel.getGradeById(
                                        gradeId
                                    )
                            }

                            grade?.let {

                                EditGradeScreen(

                                    grade = it,

                                    students = students,

                                    subjects = subjects,

                                    onSave = { updatedGrade ->

                                        gradeViewModel.updateGrade(
                                            updatedGrade
                                        )

                                        navController.popBackStack()
                                    },

                                    onCancel = {

                                        navController.popBackStack()
                                    }
                                )
                            }
                        }

                        composable("reports") {

                            ReportsScreen(

                                onClassClick = { className ->

                                    navController.navigate(
                                        "class_report/$className"
                                    )
                                }
                            )
                        }

                        composable(
                            route = "class_report/{className}"
                        ) { backStackEntry ->

                            val className =
                                backStackEntry.arguments
                                    ?.getString("className")
                                    ?: ""

                            ClassReportScreen(
                                className = className,
                                gradeViewModel = gradeViewModel,
                                studentViewModel = studentViewModel,
                                subjectViewModel = subjectViewModel
                            )
                        }

                        composable("progress") {

                            StudentProgressScreen(

                                studentViewModel =
                                    studentViewModel,

                                onStudentClick = { studentId ->

                                    navController.navigate(
                                        "student_progress/$studentId"
                                    )
                                }
                            )
                        }

                        composable(
                            route = "student_progress/{studentId}",

                            arguments = listOf(
                                navArgument("studentId") {
                                    type = NavType.IntType
                                }
                            )
                        ) { backStackEntry ->

                            val studentId =
                                backStackEntry.arguments
                                    ?.getInt("studentId")
                                    ?: 0

                            StudentProgressDetailScreen(
                                studentId = studentId,
                                studentViewModel = studentViewModel,
                                gradeViewModel = gradeViewModel,
                                subjectViewModel = subjectViewModel,

                                onBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}