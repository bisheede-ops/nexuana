
package com.bisheed.nexuana.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "songs")
data class SongEntity(

    @PrimaryKey
    val uri: String,

    val title: String,
    val artist: String,
    val album: String,
    val albumArtist: String,

    val duration: Long,
    val trackNumber: Int,
    val totalTracks: Int,

    val genre: String?,
    val year: String?,

    val mimeType: String?,
    val size: Long,

    val folderName: String,

    val dateAdded: Long
)
