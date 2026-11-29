package com.sarotech.studyorganiser.data

import kotlinx.coroutines.flow.Flow

class StudyRepository(private val db: AppDatabase) {
    val exams: Flow<List<ExamEntity>> = db.examDao().observeAll()
    val routines: Flow<List<RoutineEntity>> = db.routineDao().observeAll()
    val documents: Flow<List<DocumentEntity>> = db.documentDao().observeAll()
    fun tasksFor(date: String) = db.taskDao().observeForDate(date)
    fun allTasks() = db.taskDao().observeAll()
    suspend fun addExam(name: String, dateMillis: Long) = db.examDao().insert(ExamEntity(name = name, examDateMillis = dateMillis))
    suspend fun addTask(title: String, subject: String, date: String, time: String) =
        db.taskDao().insert(TaskEntity(title = title, subject = subject, dueDate = date, dueTime = time))
    suspend fun setTaskStatus(task: TaskEntity, status: String) {
        db.taskDao().update(task.copy(status = status, completedAt = if (status == "COMPLETED") System.currentTimeMillis() else null))
    }
    suspend fun addRoutine(title: String, subject: String, start: String, end: String) =
        db.routineDao().insert(RoutineEntity(title = title, subject = subject, startTime = start, endTime = end))
    suspend fun addDocument(item: DocumentEntity) = db.documentDao().insert(item)
    suspend fun deleteDocument(item: DocumentEntity) = db.documentDao().delete(item)
    suspend fun rolloverMissedTasks(today: String) = db.taskDao().rolloverOverdueAtomically(today)
}
