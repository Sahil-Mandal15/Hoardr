package com.sahilarious.hoardr.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HoardrDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLink(linkEntity: LinkEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLinks(linkEntities: List<LinkEntity>)

    @Query("DELETE FROM LinkEntity WHERE id = :id")
    suspend fun deleteLinkById(id: Long)

    @Query("DELETE FROM LinkEntity WHERE isRead = 1")
    suspend fun clearReadLinks()

    @Query("SELECT * FROM LinkEntity")
    fun getAllLinks(): Flow<List<LinkEntity>>

    @Query("SELECT * FROM LinkEntity where id = :id")
    fun getLinkById(id: Long): LinkEntity?

    @Query("SELECT * FROM LinkEntity WHERE isRead = 0 OR LOWER(category) != 'article'")
    fun getUnreadLinks(): Flow<List<LinkEntity>>

    @Query("SELECT * FROM LinkEntity WHERE isPriority = 1")
    fun getPriorityLinks(): Flow<List<LinkEntity>>

    @Query("UPDATE LinkEntity SET isRead = :isRead WHERE id = :id")
    suspend fun updateReadStatus(id: Long, isRead: Boolean)

    @Query("UPDATE LinkEntity SET isPriority = :isPriority WHERE id = :id")
    suspend fun updatePriority(id: Long, isPriority: Boolean)

    @Query("UPDATE LinkEntity SET category = :category WHERE id = :id")
    suspend fun updateCategory(id: Long, category: String)
}
