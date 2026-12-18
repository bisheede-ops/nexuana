
package com.bisheed.nexuana.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface SongDao {

    // Insert multiple songs.
    // If a song already exists, update its information.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSongs(songs: List<SongEntity>)

    // Retrieve all songs.
    @Query("SELECT * FROM songs ORDER BY title COLLATE NOCASE ASC")
    suspend fun getAllSongs(): List<SongEntity>

    // Search songs by title, artist or album.
    @Query("""
        SELECT * FROM songs
        WHERE title LIKE '%' || :query || '%'
        OR artist LIKE '%' || :query || '%'
        OR album LIKE '%' || :query || '%'
        ORDER BY title COLLATE NOCASE ASC
    """)
    suspend fun searchSongs(query: String): List<SongEntity>

    // Retrieve a specific song.
    @Query("SELECT * FROM songs WHERE uri = :uri LIMIT 1")
    suspend fun getSongByUri(uri: String): SongEntity?

    // Delete a specific song.
    @Query("DELETE FROM songs WHERE uri = :uri")
    suspend fun deleteSong(uri: String)

    // Delete songs that no longer exist in the scanned library.
    @Query("DELETE FROM songs WHERE uri NOT IN (:activeUris)")
    suspend fun deleteMissingSongs(activeUris: List<String>)

    // Count all songs.
    @Query("SELECT COUNT(*) FROM songs")
    suspend fun getSongCount(): Int
}
