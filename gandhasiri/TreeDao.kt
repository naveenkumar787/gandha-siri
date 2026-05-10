package com.example.gandhasiri

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface TreeDao {
    @Insert
    suspend fun insertTree(tree: TreeEntity)

    // This is the missing function MainActivity needs to load your trees
    @Query("SELECT * FROM tree_table")
    fun getAllTreesDirectly(): List<TreeEntity>
}