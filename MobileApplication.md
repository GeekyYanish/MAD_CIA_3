General Instructions
 Verify the Course code/Course title & number of pages of questions in the question^ paper.
 Make sure your mobile phone is switched off and placed at the designated place in the hall.
 Malpractices will be viewed very seriously.
 All programs are mandatory.
 After completion, students must upload the PDF and Source code to Google Classroom
(GCR) and GitHub
 A single PDF file that includes: Screenshots of the executed outputs and the source code
for each question (pasted or inserted clearly)
 A ZIP file containing all source code files (e.g., .html, .js, .css, .jsx, etc.)
 PDF and Zip file must be named using your Roll Number (e.g., 2547123.zip)

Course Outcomes(Cos): The students will able to
CO1: Design interactive Android apps with effective UI/UX and navigation.
CO2: Analyze Activity and Fragment lifecycles for performance optimization.
CO3 :Evaluate data storage and network communication for efficient handling.
CO4: Implement asynchronous programming for responsiveness and background tasks.
CO5: Assess Android security and best practices for scalable, secure apps

Q. No Questions CO RBT
1 Case Study: Personal Task Manager App
You are required to develop a simple Android Mobile Application using Kotlin and
Jetpack Compose to manage daily tasks. The application should allow users to
add, view, update, and delete tasks and store them using the Room Database.

The application must follow the MVVM (Model–View–ViewModel) architecture
and include modern Android UI components such as Top App Bar, Bottom
Navigation, and Floating Action Button (FAB).
Functional Requirements
1. Top App Bar (3 Marks)
 Add a Top App Bar (TopBar) displaying the title “Task Manager”.
 Include an icon on the TopBar (e.g., menu or settings icon).
 The TopBar should remain visible across all screens.

CO1,
CO2,
CO3,
CO
L
2. Room Database with MVVM Architecture (10 Marks)
Implement the Room Database using MVVM architecture.

Model Layer
Create a Task Entity with the following attributes:
Field Type
taskId Int (Primary Key – AutoGenerate)
title String
description String
dueDate String

DAO Layer
Implement the following CRUD operations:
 Insert a new task
 Retrieve all tasks
 Update an existing task
 Delete a task
The retrieve operation should return data using Flow or LiveData.

Repository Layer
Create a Repository class that:
 Acts as an intermediary between DAO and ViewModel
 Handles database operations
 Exposes task data to the ViewModel.

ViewModel Layer
Create a TaskViewModel that:
 Interacts with the Repository
 Provides task data to the UI
 Handles insert, update, and delete operations
 Observes data using Flow or LiveData.

3. Floating Action Button (FAB) – Add Task (2 Marks)
 Add a Floating Action Button (FAB) at the bottom-right corner.
 When clicked:
o Navigate to a screen or dialog to add a new task.
o Save the task using the ViewModel, which communicates with
the Repository and Room database.
4. Bottom Navigation (3 Marks)
Add Bottom Navigation with two tabs:
Tasks
 Displays the list of tasks retrieved through ViewModel. Completed /
Manage

 Display a simple message “Manage Tasks Here”
OR
 Provide options to delete tasks.
5. Task Display and Operations (2 Marks)
 Display all tasks using LazyColumn / RecyclerView.
 Observe the data using Flow or LiveData from the ViewModel.
 Provide options to:
o Update task
o Delete task
The UI should automatically update when the database changes.

Evaluation Rubric ( 20 Marks)
Top App Bar Implementation: 3 Marks
Room Database with MVVM (Entity + DAO + Repository + ViewModel): 10 Marks
Floating Action Button (Add Task): 2 Marks
Bottom Navigation: 3 Marks
Task Display & Update/Delete using ViewModel: 2 Marks
Revised Bloom’s Taxonomy (RBT)Levels:
L 1– Remembering L 2–Understanding L 3–Applying
L 4– Analyzing L 5–Evaluating L 6- Creating