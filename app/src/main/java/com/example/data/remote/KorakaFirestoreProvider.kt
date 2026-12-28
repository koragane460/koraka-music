package com.example.data.remote

import android.content.Context
import com.example.R
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore

private const val AI_STUDIO_PREVIEW_PROJECT_ID = "gen-lang-client-0292330591"

/**
 * Selects the named AI Studio preview database only when running against the
 * AI Studio preview Firebase project. For standalone user Firebase projects
 * (such as `koraka-music`), always uses the `(default)` Firestore database so
 * reads and writes do not fail with NOT_FOUND.
 */
fun korakaFirestoreInstance(context: Context): FirebaseFirestore {
    val appContext = context.applicationContext
    check(FirebaseApp.getApps(appContext).isNotEmpty()) {
        "Firebase belum dikonfigurasi pada build ini."
    }
    val app = FirebaseApp.getInstance()
    val projectId = app.options.projectId.orEmpty()
    val databaseId = runCatching { appContext.getString(R.string.firestore_database_id).trim() }
        .getOrDefault("")

    return if (projectId == AI_STUDIO_PREVIEW_PROJECT_ID && databaseId.isNotBlank()) {
        FirebaseFirestore.getInstance(databaseId)
    } else {
        FirebaseFirestore.getInstance()
    }
}
