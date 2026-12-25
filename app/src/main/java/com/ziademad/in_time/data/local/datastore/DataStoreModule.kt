package com.ziademad.in_time.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

private const val DATASTORE_NAME = "in_time_preferences"

val Context.inTimeDataStore: DataStore<Preferences> by preferencesDataStore(
    name = DATASTORE_NAME
)
