package com.example.studypartner.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.studypartner.domain.model.Subject
import kotlinx.coroutines.flow.Flow

@Dao
interface SubjectDao {

    @Upsert
   suspend fun upsertSubject(subject: Subject)

    //count of every row from subjects
    @Query("SELECT COUNT(*) FROM SUBJECT")
    fun getTotalSubjectCount(): Flow<Int>

    @Query("SELECT SUM(goalHours) FROM SUBJECT")
    fun getTotalGoalHours(): Flow<Float>

    @Query("SELECT * FROM Subject WHERE subjectId = :subjectId")
   suspend fun getSubjectById(subjectId: Int): Subject?

    @Query("DELETE FROM subject WHERE subjectId = :subjectId")
  suspend fun deleteSubject(subjectId: Int)

    @Query("SELECT * FROM subject")
    fun getAllSubjects(): Flow<List<Subject>>
}

/*
 suspend -> one-time operation
Examples: insert, delete

 Flow -> continuous data stream
Examples: list of items, count
 UI updates automatically without manual refresh
 */