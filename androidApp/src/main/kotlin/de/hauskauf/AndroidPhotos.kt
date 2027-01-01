package de.hauskauf

import android.app.Activity
import android.content.ContentResolver
import android.content.ContentValues
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

private val localProviders = setOf(
    "com.android.externalstorage.documents",
    "com.android.providers.media.documents",
    "com.android.providers.downloads.documents"
)
private val imageTypes = arrayOf("image/jpeg", "image/png")

private fun Uri.isLocalDocument() = scheme == ContentResolver.SCHEME_CONTENT && authority in localProviders

private fun Uri.isLocalPhoto(): Boolean = isLocalDocument() ||
    (scheme == ContentResolver.SCHEME_CONTENT && authority == MediaStore.AUTHORITY &&
        pathSegments.size == 4 && pathSegments.take(3) == listOf("external", "images", "media") &&
        pathSegments.last().toLongOrNull() != null)

@Composable
internal fun rememberAndroidPhotos(): PhotoAccess {
    val resolver = LocalContext.current.contentResolver
    val read = Intent.FLAG_GRANT_READ_URI_PERMISSION
    var pending by remember { mutableStateOf<Pair<(String) -> Boolean, () -> Unit>?>(null) }
    var pendingCapture by remember { mutableStateOf<Pair<Uri, (String) -> Boolean>?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val (selected, failure) = pending ?: return@rememberLauncherForActivityResult
        pending = null
        if (result.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult
        val uri = result.data?.data
        if (uri == null || !uri.isLocalDocument() ||
            runCatching { resolver.getType(uri) }.getOrNull() !in imageTypes ||
            runCatching { resolver.takePersistableUriPermission(uri, read) }.isFailure
        ) {
            failure()
        } else if (!selected(uri.toString())) {
            runCatching { resolver.releasePersistableUriPermission(uri, read) }
        }
    }
    fun discardEmptyCapture(uri: Uri) {
        runCatching {
            if (uri.isLocalDocument()) android.provider.DocumentsContract.deleteDocument(resolver, uri)
            else resolver.delete(uri, null, null)
        }
        if (uri.isLocalDocument()) runCatching { resolver.releasePersistableUriPermission(uri, read) }
    }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val (uri, selected) = pendingCapture ?: return@rememberLauncherForActivityResult
        pendingCapture = null
        if (success) {
            if (Build.VERSION.SDK_INT >= 29) runCatching {
                resolver.update(uri, ContentValues().apply {
                    put(MediaStore.Images.Media.IS_PENDING, 0)
                }, null, null)
            }
            if (!selected(uri.toString()) && uri.isLocalDocument()) {
                runCatching { resolver.releasePersistableUriPermission(uri, read) }
            }
        } else discardEmptyCapture(uri)
    }
    fun captureAt(uri: Uri, selected: (String) -> Boolean, failure: () -> Unit) {
        pendingCapture = uri to selected
        if (runCatching { camera.launch(uri) }.isFailure) {
            pendingCapture = null
            discardEmptyCapture(uri)
            failure()
        }
    }
    val destination = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val (selected, failure) = pending ?: return@rememberLauncherForActivityResult
        pending = null
        if (result.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult
        val uri = result.data?.data
        if (uri == null || !uri.isLocalDocument()) failure()
        else if (runCatching { resolver.takePersistableUriPermission(uri, read) }.isFailure) {
            discardEmptyCapture(uri)
            failure()
        } else captureAt(uri, selected, failure)
    }
    return PhotoAccess(
        choose = { selected, failure ->
            pending = selected to failure
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "image/*"
                putExtra(Intent.EXTRA_MIME_TYPES, imageTypes)
                putExtra(Intent.EXTRA_LOCAL_ONLY, true)
                addFlags(read or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
            }
            if (runCatching { picker.launch(intent) }.isFailure) {
                pending = null
                failure()
            }
        },
        preview = { reference, targetEdge ->
            withContext(Dispatchers.IO) {
                val uri = Uri.parse(reference)
                if (uri.isLocalPhoto()) {
                    runCatching { preview(resolver, uri, targetEdge)?.asImageBitmap() }.getOrNull()
                } else null
            }
        },
        release = { reference ->
            val uri = Uri.parse(reference)
            if (uri.isLocalDocument()) runCatching { resolver.releasePersistableUriPermission(uri, read) }
        },
        capture = if (Build.VERSION.SDK_INT >= 29) ({ selected, failure ->
            val uri = runCatching {
                resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, "Hauskauf-${System.currentTimeMillis()}.jpg")
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/Hauskauf-Assistent")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                })
            }.getOrNull()
            if (uri == null) failure() else captureAt(uri, selected, failure)
        }) else ({ selected, failure ->
            pending = selected to failure
            val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "image/jpeg"
                putExtra(Intent.EXTRA_LOCAL_ONLY, true)
                putExtra(Intent.EXTRA_TITLE, "Hauskauf-${System.currentTimeMillis()}.jpg")
            }
            if (runCatching { destination.launch(intent) }.isFailure) {
                pending = null
                failure()
            }
        }),
        storageHint = if (Build.VERSION.SDK_INT < 29)
            "Wähle vor der Aufnahme einen lokalen Speicherort für das Foto." else null,
        exportJpeg = { reference, maxEdge ->
            withContext(Dispatchers.IO) {
                val uri = Uri.parse(reference)
                if (!uri.isLocalPhoto()) null
                else runCatching {
                    val decoded = decodeForExport(resolver, uri, maxEdge)
                    val rgb = Bitmap.createBitmap(decoded.width, decoded.height, Bitmap.Config.ARGB_8888)
                    Canvas(rgb).apply {
                        drawColor(Color.WHITE)
                        drawBitmap(decoded, 0f, 0f, Paint(Paint.FILTER_BITMAP_FLAG))
                    }
                    decoded.recycle()
                    ByteArrayOutputStream().use { output ->
                        check(rgb.compress(Bitmap.CompressFormat.JPEG, 88, output))
                        rgb.recycle()
                        output.toByteArray()
                    }
                }.getOrNull()
            }
        }
    )
}

@Composable
internal fun rememberAndroidDocuments(): DocumentAccess {
    val resolver = LocalContext.current.contentResolver
    val read = Intent.FLAG_GRANT_READ_URI_PERMISSION
    var pending by remember { mutableStateOf<Pair<(String) -> Boolean, () -> Unit>?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val (selected, failure) = pending ?: return@rememberLauncherForActivityResult
        pending = null
        if (result.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult
        val uri = result.data?.data
        if (uri == null || !uri.isLocalDocument() ||
            runCatching { resolver.takePersistableUriPermission(uri, read) }.isFailure
        ) {
            failure()
        } else if (!selected(uri.toString())) {
            runCatching { resolver.releasePersistableUriPermission(uri, read) }
        }
    }
    return DocumentAccess(
        choose = { selected, failure ->
            pending = selected to failure
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "*/*"
                putExtra(Intent.EXTRA_LOCAL_ONLY, true)
                addFlags(read or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
            }
            if (runCatching { picker.launch(intent) }.isFailure) {
                pending = null
                failure()
            }
        },
        release = { reference ->
            val uri = Uri.parse(reference)
            if (uri.isLocalDocument()) runCatching { resolver.releasePersistableUriPermission(uri, read) }
        }
    )
}

@Composable
internal fun rememberAndroidBackups(): BackupAccess {
    val resolver = LocalContext.current.contentResolver
    var pendingSave by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }
    var pendingOpen by remember { mutableStateOf<Pair<(String) -> Unit, () -> Unit>?>(null) }
    var pendingArchive by remember { mutableStateOf<Pair<Map<String, ByteArray>, () -> Unit>?>(null) }
    val create = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val (content, failure) = pendingSave ?: return@rememberLauncherForActivityResult
        pendingSave = null
        if (result.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult
        val uri = result.data?.data
        val success = uri != null && uri.isLocalDocument() && runCatching {
            resolver.openOutputStream(uri, "wt")?.use { it.write(content.toByteArray(Charsets.UTF_8)) }
                ?: error("Backup destination is unavailable")
        }.isSuccess
        if (!success) {
            if (uri != null && uri.isLocalDocument()) runCatching {
                android.provider.DocumentsContract.deleteDocument(resolver, uri)
            }
            failure()
        }
    }
    val open = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val (selected, failure) = pendingOpen ?: return@rememberLauncherForActivityResult
        pendingOpen = null
        if (result.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult
        val uri = result.data?.data
        val content = if (uri != null && uri.isLocalDocument()) runCatching {
            resolver.openInputStream(uri)?.use { it.readBytes().decodeToString(throwOnInvalidSequence = true) }
                ?: error("Backup file is unavailable")
        }.getOrNull() else null
        if (content == null) failure() else selected(content)
    }
    val createArchive = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val (entries, failure) = pendingArchive ?: return@rememberLauncherForActivityResult
        pendingArchive = null
        if (result.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult
        val uri = result.data?.data
        val success = uri != null && uri.isLocalDocument() && runCatching {
            resolver.openOutputStream(uri, "wt")?.use { raw ->
                ZipOutputStream(raw).use { zip ->
                    entries.forEach { (name, bytes) ->
                        zip.putNextEntry(ZipEntry(name))
                        zip.write(bytes)
                        zip.closeEntry()
                    }
                }
            } ?: error("ZIP destination unavailable")
        }.isSuccess
        if (!success) {
            if (uri != null && uri.isLocalDocument()) runCatching {
                android.provider.DocumentsContract.deleteDocument(resolver, uri)
            }
            failure()
        }
    }
    return BackupAccess(
        save = { fileName, content, failure ->
            pendingSave = content to failure
            val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "application/json"
                putExtra(Intent.EXTRA_TITLE, fileName)
                putExtra(Intent.EXTRA_LOCAL_ONLY, true)
            }
            if (runCatching { create.launch(intent) }.isFailure) {
                pendingSave = null
                failure()
            }
        },
        open = { selected, failure ->
            pendingOpen = selected to failure
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "application/json"
                putExtra(Intent.EXTRA_LOCAL_ONLY, true)
            }
            if (runCatching { open.launch(intent) }.isFailure) {
                pendingOpen = null
                failure()
            }
        },
        saveArchive = { fileName, entries, failure ->
            pendingArchive = entries to failure
            val archiveIntent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "application/zip"
                putExtra(Intent.EXTRA_TITLE, fileName)
                putExtra(Intent.EXTRA_LOCAL_ONLY, true)
            }
            if (runCatching { createArchive.launch(archiveIntent) }.isFailure) {
                pendingArchive = null
                failure()
            }
        }
    )
}

private fun preview(resolver: ContentResolver, uri: Uri, targetEdge: Int): android.graphics.Bitmap? {
    if (Build.VERSION.SDK_INT >= 28) {
        return ImageDecoder.decodeBitmap(ImageDecoder.createSource(resolver, uri)) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val maxEdge = maxOf(info.size.width, info.size.height)
            decoder.setTargetSampleSize(
                ((maxEdge.toLong() + targetEdge - 1) / targetEdge).toInt().coerceAtLeast(1)
            )
        }
    }
    val size = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, size) }
    if (size.outWidth <= 0 || size.outHeight <= 0) return null
    val options = BitmapFactory.Options().apply {
        while (maxOf(size.outWidth, size.outHeight) / inSampleSize.coerceAtLeast(1) > targetEdge) {
            inSampleSize = inSampleSize.coerceAtLeast(1) * 2
        }
    }
    return resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
}

private fun decodeForExport(resolver: ContentResolver, uri: Uri, maxEdge: Int): Bitmap {
    if (Build.VERSION.SDK_INT >= 28) {
        return ImageDecoder.decodeBitmap(ImageDecoder.createSource(resolver, uri)) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val edge = maxOf(info.size.width, info.size.height)
            decoder.setTargetSampleSize(((edge.toLong() + maxEdge - 1) / maxEdge).toInt().coerceAtLeast(1))
        }
    }
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    check(bounds.outWidth > 0 && bounds.outHeight > 0)
    val sample = ((maxOf(bounds.outWidth, bounds.outHeight).toLong() + maxEdge - 1) / maxEdge)
        .toInt().coerceAtLeast(1)
    val decoded = requireNotNull(resolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
    })
    val orientation = resolver.openInputStream(uri)?.use { ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL) }
        ?: ExifInterface.ORIENTATION_NORMAL
    if (orientation == ExifInterface.ORIENTATION_NORMAL) return decoded
    val swap = orientation in setOf(ExifInterface.ORIENTATION_TRANSPOSE, ExifInterface.ORIENTATION_ROTATE_90,
        ExifInterface.ORIENTATION_TRANSVERSE, ExifInterface.ORIENTATION_ROTATE_270)
    val outWidth = if (swap) decoded.height else decoded.width
    val outHeight = if (swap) decoded.width else decoded.height
    val sourcePixels = IntArray(decoded.width * decoded.height)
    decoded.getPixels(sourcePixels, 0, decoded.width, 0, 0, decoded.width, decoded.height)
    val targetPixels = IntArray(outWidth * outHeight)
    for (y in 0 until outHeight) for (x in 0 until outWidth) {
        val (sx, sy) = when (orientation) {
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> decoded.width - 1 - x to y
            ExifInterface.ORIENTATION_ROTATE_180 -> decoded.width - 1 - x to decoded.height - 1 - y
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> x to decoded.height - 1 - y
            ExifInterface.ORIENTATION_TRANSPOSE -> y to x
            ExifInterface.ORIENTATION_ROTATE_90 -> y to decoded.height - 1 - x
            ExifInterface.ORIENTATION_TRANSVERSE -> decoded.width - 1 - y to decoded.height - 1 - x
            ExifInterface.ORIENTATION_ROTATE_270 -> decoded.width - 1 - y to x
            else -> x to y
        }
        targetPixels[y * outWidth + x] = sourcePixels[sy * decoded.width + sx]
    }
    decoded.recycle()
    return Bitmap.createBitmap(targetPixels, outWidth, outHeight, Bitmap.Config.ARGB_8888)
}
