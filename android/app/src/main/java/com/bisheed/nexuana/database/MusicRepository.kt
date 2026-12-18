
package com.bisheed.nexuana.database

class MusicRepository(
    private val database: MusicDatabase
) {

    private val songDao = database.songDao()
    private val folderDao = database.musicFolderDao()

    // Save scanned songs.
    suspend fun saveSongs(songs: List<SongEntity>) {
        songDao.insertSongs(songs)
    }

    // Get all saved songs.
    suspend fun getAllSongs(): List<SongEntity> {
        return songDao.getAllSongs()
    }

    // Search the library.
    suspend fun searchSongs(query: String): List<SongEntity> {
        return songDao.searchSongs(query)
    }

    // Get total song count.
    suspend fun getSongCount(): Int {
        return songDao.getSongCount()
    }

    // Save selected music folder.
    suspend fun saveFolder(folder: MusicFolderEntity) {
        folderDao.insertFolder(folder)
    }

    suspend fun getFolderByUri(uri: String): MusicFolderEntity? {
        return folderDao.getFolderByUri(uri)
    }

    // Get selected folders.
    suspend fun getAllFolders(): List<MusicFolderEntity> {
        return folderDao.getAllFolders()
    }

    // Remove a selected folder.
    suspend fun removeFolder(uri: String) {
        folderDao.deleteFolder(uri)
    }
}
