package com.sarotech.studyorganiser.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ExamDao {
    @Query("SELECT * FROM exams ORDER BY examDateMillis ASC") fun observeAll(): Flow<List<ExamEntity>>
    @Insert suspend fun insert(item: ExamEntity): Long
    @Update suspend fun update(item: ExamEntity)
    @Delete suspend fun delete(item: ExamEntity)
}

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks WHERE dueDate = :date ORDER BY dueTime, id") fun observeForDate(date: String): Flow<List<TaskEntity>>
    @Query("SELECT * FROM tasks ORDER BY dueDate DESC, id DESC") fun observeAll(): Flow<List<TaskEntity>>
    @Insert suspend fun insert(item: TaskEntity): Long
    @Update suspend fun update(item: TaskEntity)
    @Delete suspend fun delete(item: TaskEntity)
    @Query("SELECT * FROM tasks WHERE dueDate < :today AND status IN ('PENDING','IN_PROGRESS')") suspend fun findOverdue(today: String): List<TaskEntity>
    @Query("UPDATE tasks SET status = 'MISSED' WHERE dueDate < :today AND status IN ('PENDING','IN_PROGRESS')") suspend fun markOverdueMissed(today: String)
    @Query("SELECT COUNT(*) FROM tasks WHERE dueDate = :date AND status = 'COMPLETED'") fun completedCount(date: String): Flow<Int>
    @Query("SELECT COUNT(*) FROM tasks WHERE dueDate = :date") fun totalCount(date: String): Flow<Int>
    @Query("SELECT * FROM tasks WHERE dueDate = :date ORDER BY dueTime, id") suspend fun getForDate(date: String): List<TaskEntity>
    @Transaction
    suspend fun rolloverOverdueAtomically(today: String) {
        val overdue = findOverdue(today)
        overdue.forEach { old ->
            update(old.copy(status = "MISSED"))
            insert(old.copy(id = 0, dueDate = today, status = "PENDING", completedAt = null, sourceTaskId = old.id))
        }
    }
}

@Dao
interface RoutineDao {
    @Query("SELECT * FROM routines WHERE enabled = 1 ORDER BY startTime") fun observeAll(): Flow<List<RoutineEntity>>
    @Insert suspend fun insert(item: RoutineEntity): Long
    @Update suspend fun update(item: RoutineEntity)
    @Delete suspend fun delete(item: RoutineEntity)
}

@Dao
interface DocumentDao {
    @Query("SELECT * FROM documents ORDER BY addedAt DESC") fun observeAll(): Flow<List<DocumentEntity>>
    @Insert suspend fun insert(item: DocumentEntity): Long
    @Delete suspend fun delete(item: DocumentEntity)
}
