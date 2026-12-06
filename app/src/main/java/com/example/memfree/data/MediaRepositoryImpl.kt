package com.example.memfree.data

import android.content.ContentResolver
import android.content.ContentUris
import android.content.IntentSender
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.MediaStore.Files.FileColumns
import com.example.memfree.domain.model.MediaItem
import com.example.memfree.domain.model.MediaType
import com.example.memfree.domain.repository.DeleteRequest
import com.example.memfree.domain.repository.MediaRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

/** Platform-backed [DeleteRequest]: wraps the system confirmation dialog's [IntentSender]. */
class IntentSenderDeleteRequest(val intentSender: IntentSender) : DeleteRequest

class MediaRepositoryImpl(
    private val resolver: ContentResolver,
    private val io: CoroutineDispatcher,
) : MediaRepository {

    override suspend fun largest(limit: Int): List<MediaItem> = withContext(io) {
        val files = MediaStore.Files.getContentUri("external")
        val projection = arrayOf(FileColumns._ID, FileColumns.DISPLAY_NAME, FileColumns.SIZE, FileColumns.MEDIA_TYPE)
        val selection = "${FileColumns.MEDIA_TYPE} IN (${FileColumns.MEDIA_TYPE_IMAGE},${FileColumns.MEDIA_TYPE_VIDEO})"
        val result = ArrayList<MediaItem>(limit)

        resolver.query(files, projection, selection, null, "${FileColumns.SIZE} DESC")?.use { c ->
            while (c.moveToNext() && result.size < limit) {
                val type = if (c.getInt(3) == FileColumns.MEDIA_TYPE_VIDEO) MediaType.VIDEO else MediaType.IMAGE
                val base = if (type == MediaType.VIDEO) {
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                } else {
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                }
                result += MediaItem(
                    uri = ContentUris.withAppendedId(base, c.getLong(0)).toString(),
                    name = c.getString(1).orEmpty(),
                    sizeBytes = c.getLong(2),
                    type = type,
                )
            }
        }
        result
    }

    override fun createDeleteRequest(uris: List<String>): DeleteRequest? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null
        val sender = MediaStore.createDeleteRequest(resolver, uris.map(Uri::parse)).intentSender
        return IntentSenderDeleteRequest(sender)
    }
}
