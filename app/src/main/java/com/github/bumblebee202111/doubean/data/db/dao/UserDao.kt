package com.github.bumblebee202111.doubean.data.db.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.github.bumblebee202111.doubean.data.db.model.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Upsert
    suspend fun insertUser(user: UserEntity)

    @Upsert
    suspend fun insertUsers(users: List<UserEntity>)

    @Query("SELECT * FROM users WHERE id = :userId")
    fun observeUser(userId: String): Flow<UserEntity?>

    @Query(
        """
        DELETE FROM users
        WHERE (:keepUserId IS NULL OR id != :keepUserId)
          AND id NOT IN (SELECT author_id FROM topics)
        """
    )
    suspend fun pruneUnreferencedUsers(keepUserId: String?)
}