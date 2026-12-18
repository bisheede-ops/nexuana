
package com.bisheed.nexuana.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface MusicFolderDao {

    // Save a selected folder.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFolder(folder: MusicFolderEntity)

    // Save multiple folders.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFolders(folders: List<MusicFolderEntity>)

    // Get all selected folders.
    @Query("SELECT * FROM music_folders ORDER BY folderName COLLATE NOCASE ASC")
    suspend fun getAllFolders(): List<MusicFolderEntity>

    // Get a specific folder.
    @Query("SELECT * FROM music_folders WHERE uri = :uri LIMIT 1")
    suspend fun getFolderByUri(uri: String): MusicFolderEntity?

    // Update the last scanned time.
    @Query("UPDATE music_folders SET lastScanned = :timestamp WHERE uri = :uri")
    suspend fun updateLastScanned(uri: String, timestamp: Long)

    // Remove a selected folder.
    @Query("DELETE FROM music_folders WHERE uri = :uri")
    suspend fun deleteFolder(uri: String)

    // Count selected folders.
    @Query("SELECT COUNT(*) FROM music_folders")
    suspend fun getFolderCount(): Int
}
