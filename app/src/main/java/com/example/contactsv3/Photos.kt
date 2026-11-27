package com.example.contactsv3

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.ImageView
import java.io.File
import java.io.FileOutputStream

// Dossier privé de l'application où on range les photos (filesDir/photos)
fun dossierPhotos(context: Context): File {
    val dossier = File(context.filesDir, "photos")
    dossier.mkdirs()
    return dossier
}

// Copie une image (galerie ou caméra) dans filesDir, en plus petit.
// Renvoie le chemin de la copie, ou null si l'image est illisible.
fun copierPhoto(context: Context, uri: Uri): String? {
    return try {
        // 1) on lit seulement la taille de l'image
        val options = BitmapFactory.Options()
        options.inJustDecodeBounds = true
        context.contentResolver.openInputStream(uri).use { BitmapFactory.decodeStream(it, null, options) }

        // 2) on divise par 2 tant qu'elle dépasse 600 px (plus légère, liste plus rapide)
        options.inSampleSize = 1
        while (options.outWidth / options.inSampleSize > 600) options.inSampleSize *= 2
        options.inJustDecodeBounds = false

        val image = context.contentResolver.openInputStream(uri).use {
            BitmapFactory.decodeStream(it, null, options)
        } ?: return null

        val fichier = File(dossierPhotos(context), "contact_${System.currentTimeMillis()}.jpg")
        FileOutputStream(fichier).use { image.compress(Bitmap.CompressFormat.JPEG, 85, it) }
        fichier.absolutePath
    } catch (e: Exception) {
        null
    }
}

// Affiche la photo (ou l'avatar par défaut), découpée en rond
fun afficherPhoto(imageView: ImageView, chemin: String?) {
    imageView.clipToOutline = true
    if (chemin != null && File(chemin).exists()) {
        imageView.setImageBitmap(BitmapFactory.decodeFile(chemin))
    } else {
        imageView.setImageResource(R.drawable.ic_avatar)
    }
}
