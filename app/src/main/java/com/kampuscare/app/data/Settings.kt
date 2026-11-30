package com.kampuscare.app.data

import android.content.Context

enum class SortOrder(val key: String) { NEWEST("newest"), OLDEST("oldest") }

/** Menyimpan pilihan urutan daftar di SharedPreferences. */
class SettingsStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("kampuscare_prefs", Context.MODE_PRIVATE)

    var sortOrder: SortOrder
        get() = if (prefs.getString(KEY_SORT, SortOrder.NEWEST.key) == SortOrder.OLDEST.key)
            SortOrder.OLDEST else SortOrder.NEWEST
        set(value) { prefs.edit().putString(KEY_SORT, value.key).apply() }

    private companion object { const val KEY_SORT = "sort_order" }
}
