
package com.bisheed.nexuana.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "music_folders")
data class MusicFolderEntity(

    @PrimaryKey
    val uri: String,

    val folderName: String,

    val dateAdded: Long,

    val lastScanned: Long
)
