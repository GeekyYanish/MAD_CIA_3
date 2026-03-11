package com.example.taskmanagerapp.navigation

sealed class Screen(val route: String) {
    object TaskList : Screen("task_list")
    object ManageTasks : Screen("manage_tasks")
    object AddTask : Screen("add_task")
    object EditTask : Screen("edit_task/{taskId}") {
        fun createRoute(taskId: Int) = "edit_task/$taskId"
    }
    object CompletedTasks : Screen("completed_tasks")
    object PendingTasks : Screen("pending_tasks")
}
