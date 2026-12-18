
package com.bisheed.nexuana.storage

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import com.facebook.react.bridge.ActivityEventListener
import com.facebook.react.bridge.Arguments
import com.facebook.react.bridge.Promise
import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.bridge.ReactContextBaseJavaModule
import com.facebook.react.bridge.ReactMethod

class MusicFolderModule(
    private val context: ReactApplicationContext
) : ReactContextBaseJavaModule(context), ActivityEventListener {

    companion object {
        private const val REQUEST_PICK_FOLDER = 1001
    }

    private var folderPromise: Promise? = null

    init {
        context.addActivityEventListener(this)
    }

    override fun getName(): String = "MusicFolder"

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

        try {
            val uri: Uri = data.data!!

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

            val result = Arguments.createMap().apply {
                putString("uri", uri.toString())
                putString("name", name)
            }

            promise.resolve(result)

        } catch (e: Exception) {
            promise.reject("PERMISSION_ERROR", e.message, e)
        }
    }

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

    @ReactMethod
    fun removeFolder(uriString: String, promise: Promise) {
        try {
            val uri = Uri.parse(uriString)

            context.contentResolver.releasePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )

            promise.resolve(true)

        } catch (e: Exception) {
            promise.reject("REMOVE_ERROR", e.message, e)
        }
    }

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

    override fun onNewIntent(intent: Intent) {
        // Not required.
    }
}
