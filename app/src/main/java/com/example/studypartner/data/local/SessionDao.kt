package com.example.studypartner.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.example.studypartner.domain.model.Session
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionDao {

    @Insert
    suspend fun insertSession(session: Session)

    @Delete
    suspend fun deleteSession(session: Session)

    @Query("""
    SELECT * FROM Session
    ORDER BY date DESC
""")
    fun getAllSessions(): Flow<List<Session>>

    @Query("""
    SELECT * FROM Session
    ORDER BY date DESC
    LIMIT 5
""")
    fun getRecentFiveSessions(): Flow<List<Session>>

    @Query("""
    SELECT * FROM Session
    WHERE sessionSubjectId = :subjectId
    ORDER BY date DESC
    LIMIT 10
""")
    fun getRecentTenSessionsForSubject(subjectId: Int): Flow<List<Session>>

    @Query("SELECT * FROM Session WHERE sessionSubjectId = :subjectId")
    fun getRecentSessionsForSubject(subjectId: Int) : Flow<List<Session>>

    @Query("SELECT SUM(duration) FROM SESSION")
    fun getTotalSessionDuration(): Flow<Long>

    @Query("SELECT SUM(duration) FROM session WHERE sessionSubjectId = :subjectId")
    fun getTotalSessionDurationBySubject(subjectId: Int): Flow<Long>

    @Query("DELETE FROM session WHERE sessionSubjectId = :subjectId")
    fun deleteSessionBySubjectId(subjectId: Int)



}