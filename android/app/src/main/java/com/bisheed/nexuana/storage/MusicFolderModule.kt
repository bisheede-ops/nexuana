
package com.bisheed.nexuana.storage

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import android.database.Cursor
import android.provider.DocumentsContract.Document
import com.facebook.react.bridge.ActivityEventListener
import com.facebook.react.bridge.Arguments
import com.facebook.react.bridge.Promise
import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.bridge.ReactContextBaseJavaModule
import com.facebook.react.bridge.ReactMethod
import android.media.MediaMetadataRetriever
import android.util.Base64
import com.bisheed.nexuana.database.MusicDatabase
import com.bisheed.nexuana.database.MusicRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import com.bisheed.nexuana.database.SongEntity
import com.facebook.react.bridge.ReadableMap
import com.bisheed.nexuana.database.MusicFolderEntity

class MusicFolderModule(
    private val context: ReactApplicationContext
) : ReactContextBaseJavaModule(context), ActivityEventListener {

    companion object {
        private const val REQUEST_PICK_FOLDER = 1001

        private val SUPPORTED_EXTENSIONS = setOf("mp3", "opus")
    }

    private var folderPromise: Promise? = null
    private val moduleScope = CoroutineScope(
        SupervisorJob() + Dispatchers.IO
    )   

    private val repository by lazy {
        MusicRepository(
            MusicDatabase.getDatabase(context)
        )
    }

    init {
        context.addActivityEventListener(this)
    }

    override fun getName(): String = "MusicFolder"

    // MARK: Folder selection

    @ReactMethod
    fun pickFolder(promise: Promise) {

        if (folderPromise != null) {
            promise.reject("PICKER_BUSY", "Folder picker already open")
            return
        }

        val activity = context.currentActivity

        if (activity == null) {
            promise.reject("NO_ACTIVITY", "No active Android activity")
            return
        }

        try {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
                addFlags(
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
                )
            }

            folderPromise = promise

            activity.startActivityForResult(
                intent,
                REQUEST_PICK_FOLDER
            )

        } catch (e: Exception) {
            folderPromise = null
            promise.reject("PICKER_ERROR", e.message, e)
        }
    }

        
    override fun onActivityResult(
        activity: Activity,
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        if (requestCode != REQUEST_PICK_FOLDER) return

        val promise = folderPromise ?: return
        folderPromise = null

        if (resultCode != Activity.RESULT_OK || data?.data == null) {
            promise.resolve(null)
            return
        }

        val uri: Uri = data.data!!

        moduleScope.launch {
            try {
                val flags = data.flags and
                    (Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION)

                context.contentResolver.takePersistableUriPermission(
                    uri,
                    flags
                )

                val name = try {
                    DocumentsContract.getTreeDocumentId(uri)
                        .substringAfterLast('/')
                        .substringAfter(':')
                } catch (_: Exception) {
                    "Music folder"
                }

                val existingFolder = repository.getFolderByUri(uri.toString())
                val currentTime = System.currentTimeMillis()

                val folder = MusicFolderEntity(
                    uri = uri.toString(),
                    folderName = name,
                    dateAdded = existingFolder?.dateAdded ?: currentTime,
                    lastScanned = existingFolder?.lastScanned ?: 0L
                )

                repository.saveFolder(folder)

                val result = Arguments.createMap().apply {
                    putString("uri", uri.toString())
                    putString("name", name)
                }

                promise.resolve(result)

            } catch (e: Exception) {
                promise.reject("FOLDER_SAVE_ERROR", e.message, e)
            }
        }
    }


    //retrieve saved songs
    @ReactMethod
    fun getSavedSongs(promise: Promise) {
        moduleScope.launch {
            try {
                val songs = repository.getAllSongs()
                val result = Arguments.createArray()

                songs.forEach { song ->
                    val map = Arguments.createMap().apply {
                        putString("uri", song.uri)
                        putString("title", song.title)
                        putString("artist", song.artist)
                        putString("album", song.album)
                        putString("albumArtist", song.albumArtist)
                        putDouble("duration", song.duration.toDouble())
                        putInt("trackNumber", song.trackNumber)
                        putInt("totalTracks", song.totalTracks)
                        putString("genre", song.genre)
                        putString("year", song.year)
                        putString("mimeType", song.mimeType)
                        putDouble("size", song.size.toDouble())
                        putString("folderName", song.folderName)
                    }

                    result.pushMap(map)
                }

                promise.resolve(result)

            } catch (e: Exception) {
                promise.reject("DATABASE_ERROR", e.message, e)
            }
        }
    }


    // MARK: Retrieve selected folders

    @ReactMethod
    fun getFolders(promise: Promise) {
        try {
            val folders = Arguments.createArray()

            context.contentResolver.persistedUriPermissions
                .filter { it.isReadPermission }
                .forEach { permission ->

                    val uri = permission.uri

                    val name = try {
                        DocumentsContract.getTreeDocumentId(uri)
                            .substringAfterLast('/')
                            .substringAfter(':')
                    } catch (_: Exception) {
                        "Music folder"
                    }

                    val folder = Arguments.createMap().apply {
                        putString("uri", uri.toString())
                        putString("name", name)
                    }

                    folders.pushMap(folder)
                }

            promise.resolve(folders)

        } catch (e: Exception) {
            promise.reject("FOLDER_ERROR", e.message, e)
        }
    }

    // MARK: Remove folder

   
    @ReactMethod
    fun removeFolder(uriString: String, promise: Promise) {
        moduleScope.launch {
            try {
                val uri = Uri.parse(uriString)

                // Release Android folder access.
                try {
                    context.contentResolver.releasePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (e: Exception) {
                    // Continue removing the database record
                    // even if the permission was already released.
                }

                // Delete the folder record from Room.
                repository.removeFolder(uriString)

                promise.resolve(true)

            } catch (e: Exception) {
                promise.reject("REMOVE_ERROR", e.message, e)
            }
        }
    }


    // MARK: Check folder permission

    @ReactMethod
    fun checkFolderAccess(uriString: String, promise: Promise) {
        try {
            val uri = Uri.parse(uriString)

            val hasAccess =
                context.contentResolver.persistedUriPermissions.any {
                    it.uri == uri && it.isReadPermission
                }

            promise.resolve(hasAccess)

        } catch (e: Exception) {
            promise.resolve(false)
        }
    }

    // MARK: Music scanning

    @ReactMethod
    fun scanMusicFiles(promise: Promise) {
        moduleScope.launch {
            try {
                val allTracks = Arguments.createArray()

                val folders = context.contentResolver.persistedUriPermissions
                    .filter { it.isReadPermission }

                val scannedDocuments = mutableSetOf<String>()

                folders.forEach { permission ->
                    val treeUri = permission.uri

                    val folderName = try {
                        DocumentsContract.getTreeDocumentId(treeUri)
                            .substringAfterLast('/')
                            .substringAfter(':')
                    } catch (_: Exception) {
                        "Music folder"
                    }

                    val rootDocumentId =
                        DocumentsContract.getTreeDocumentId(treeUri)

                    scanDirectory(
                        treeUri = treeUri,
                        documentId = rootDocumentId,
                        folderName = folderName,
                        results = allTracks,
                        scannedDocuments = scannedDocuments
                    )
                }

                // Convert scanned tracks into database entities.
                val songs = mutableListOf<SongEntity>()

                for (index in 0 until allTracks.size()) {
                    val track: ReadableMap =
                        allTracks.getMap(index) ?: continue

                    songs.add(
                        SongEntity(
                            uri = track.getString("uri") ?: continue,
                            title = track.getString("title") ?: "Unknown",
                            artist = track.getString("artist") ?: "Unknown artist",
                            album = track.getString("album") ?: "Unknown album",
                            albumArtist = track.getString("albumArtist")
                                ?: "Unknown artist",
                            duration = track.getDouble("duration").toLong(),
                            trackNumber = track.getInt("trackNumber"),
                            totalTracks = track.getInt("totalTracks"),
                            genre = if (
                                track.hasKey("genre") &&
                                !track.isNull("genre")
                            ) track.getString("genre") else null,
                            year = if (
                                track.hasKey("year") &&
                                !track.isNull("year")
                            ) track.getString("year") else null,
                            mimeType = if (
                                track.hasKey("mimeType") &&
                                !track.isNull("mimeType")
                            ) track.getString("mimeType") else null,
                            size = track.getDouble("size").toLong(),
                            folderName = track.getString("folderName")
                                ?: "Music folder",
                            dateAdded = System.currentTimeMillis()
                        )
                    )
                }

                // Save scanned songs into Room.
                repository.saveSongs(songs)

                // Update last-scanned timestamp for every successfully scanned folder.
                val scanTime = System.currentTimeMillis()

                for (permission in folders) {
                    repository.updateFolderLastScanned(
                        uri = permission.uri.toString(),
                        timestamp = scanTime
                    )
                }

                // Return the original scanner result to React Native.
                promise.resolve(allTracks)

            } catch (e: Exception) {
                promise.reject("SCAN_ERROR", e.message, e)
            }
        }
    }

    @ReactMethod
    fun getSavedSongCount(promise: Promise) {
        moduleScope.launch {
            try {
                val count = repository.getSongCount()
                promise.resolve(count)
            } catch (e: Exception) {
                promise.reject("DATABASE_ERROR", e.message, e)
            }
        }
    }
    private fun scanDirectory(
        treeUri: Uri,
        documentId: String,
        folderName: String,
        results: com.facebook.react.bridge.WritableArray,
        scannedDocuments: MutableSet<String>
    ) {
        // Prevent scanning the same directory repeatedly.
        if (!scannedDocuments.add(documentId)) return

        val childrenUri =
            DocumentsContract.buildChildDocumentsUriUsingTree(
                treeUri,
                documentId
            )

        val projection = arrayOf(
            Document.COLUMN_DOCUMENT_ID,
            Document.COLUMN_DISPLAY_NAME,
            Document.COLUMN_MIME_TYPE,
            Document.COLUMN_SIZE
        )

        val cursor: Cursor? = context.contentResolver.query(
            childrenUri,
            projection,
            null,
            null,
            null
        )

        cursor?.use {

            val idColumn =
                it.getColumnIndex(Document.COLUMN_DOCUMENT_ID)

            val nameColumn =
                it.getColumnIndex(Document.COLUMN_DISPLAY_NAME)

            val mimeColumn =
                it.getColumnIndex(Document.COLUMN_MIME_TYPE)

            val sizeColumn =
                it.getColumnIndex(Document.COLUMN_SIZE)

            while (it.moveToNext()) {

                val childId = it.getString(idColumn)
                val name = it.getString(nameColumn) ?: continue
                val mimeType = it.getString(mimeColumn)

                // Enter subdirectories.
                if (mimeType == Document.MIME_TYPE_DIR) {

                    scanDirectory(
                        treeUri = treeUri,
                        documentId = childId,
                        folderName = folderName,
                        results = results,
                        scannedDocuments = scannedDocuments
                    )

                    continue
                }

                // Check supported audio extensions.
                val extension = name
                    .substringAfterLast('.', "")
                    .lowercase()

                if (extension !in SUPPORTED_EXTENSIONS) continue

                val fileUri =
                    DocumentsContract.buildDocumentUriUsingTree(
                        treeUri,
                        childId
                    )

                val size = if (
                    sizeColumn >= 0 && !it.isNull(sizeColumn)
                ) {
                    it.getLong(sizeColumn)
                } else {
                    0L
                }

                results.pushMap(
                    extractTrackMetadata(
                        fileUri = fileUri,
                        name = name,
                        folderName = folderName,
                        mimeType = mimeType,
                        size = size
                    )
                )
            }
        }
    }

    @ReactMethod
    fun getSavedFolders(promise: Promise) {
        moduleScope.launch {
            try {
                val folders = repository.getAllFolders()
                val result = Arguments.createArray()

                folders.forEach { folder ->
                    val map = Arguments.createMap().apply {
                        putString("uri", folder.uri)
                        putString("name", folder.folderName)
                        putDouble("dateAdded", folder.dateAdded.toDouble())
                        putDouble("lastScanned", folder.lastScanned.toDouble())
                    }

                    result.pushMap(map)
                }

                promise.resolve(result)

            } catch (e: Exception) {
                promise.reject("DATABASE_ERROR", e.message, e)
            }
        }
    }
    


private fun extractTrackMetadata(
    fileUri: Uri,
    name: String,
    folderName: String,
    mimeType: String?,
    size: Long
): com.facebook.react.bridge.WritableMap {

    val retriever = MediaMetadataRetriever()

    val track = Arguments.createMap()

    // Default values if metadata is unavailable.
    val fallbackTitle = name.substringBeforeLast('.')

    var title = fallbackTitle
    var artist = "Unknown artist"
    var album = "Unknown album"
    var albumArtist = "Unknown artist"
    var duration = 0L
    var trackNumber = 0
    var totalTracks = 0
    var genre: String? = null
    var year: String? = null
    var artworkBase64: String? = null

    try {
        retriever.setDataSource(context, fileUri)

        title = retriever.extractMetadata(
            MediaMetadataRetriever.METADATA_KEY_TITLE
        )?.takeIf { it.isNotBlank() } ?: fallbackTitle

        artist = retriever.extractMetadata(
            MediaMetadataRetriever.METADATA_KEY_ARTIST
        )?.takeIf { it.isNotBlank() } ?: "Unknown artist"

        album = retriever.extractMetadata(
            MediaMetadataRetriever.METADATA_KEY_ALBUM
        )?.takeIf { it.isNotBlank() } ?: "Unknown album"

        albumArtist = retriever.extractMetadata(
            MediaMetadataRetriever.METADATA_KEY_ALBUMARTIST
        )?.takeIf { it.isNotBlank() } ?: artist

        duration = retriever.extractMetadata(
            MediaMetadataRetriever.METADATA_KEY_DURATION
        )?.toLongOrNull() ?: 0L

        val trackInfo = retriever.extractMetadata(
            MediaMetadataRetriever.METADATA_KEY_CD_TRACK_NUMBER
        )

        if (trackInfo != null) {
            val parts = trackInfo.split("/")

            trackNumber = parts.getOrNull(0)?.toIntOrNull() ?: 0
            totalTracks = parts.getOrNull(1)?.toIntOrNull() ?: 0
        }

        genre = retriever.extractMetadata(
            MediaMetadataRetriever.METADATA_KEY_GENRE
        )

        year = retriever.extractMetadata(
            MediaMetadataRetriever.METADATA_KEY_YEAR
        )

        // Retrieve embedded album artwork.
        val artwork = retriever.embeddedPicture

        if (artwork != null) {
            artworkBase64 = Base64.encodeToString(
                artwork,
                Base64.NO_WRAP
            )
        }

    } catch (e: Exception) {
        // Keep the fallback metadata if extraction fails.
        android.util.Log.e(
            "MusicFolder",
            "Metadata extraction failed for $name",
            e
        )
    } finally {
        try {
            retriever.release()
        } catch (_: Exception) {
            // Ignore release errors.
        }
    }

    track.apply {
        putString("uri", fileUri.toString())
        putString("name", name)
        putString("folderName", folderName)
        putString("mimeType", mimeType)
        putDouble("size", size.toDouble())

        putString("title", title)
        putString("artist", artist)
        putString("album", album)
        putString("albumArtist", albumArtist)

        putDouble("duration", duration.toDouble())
        putInt("trackNumber", trackNumber)
        putInt("totalTracks", totalTracks)

        if (genre != null) putString("genre", genre)
        if (year != null) putString("year", year)
        if (artworkBase64 != null) {
            putString("artworkBase64", artworkBase64)
        }
    }

    return track
}


    override fun onNewIntent(intent: Intent) {
        // Not required.
    }
}
