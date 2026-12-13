package com.example.murai.data.repository

import android.content.Context
import com.example.murai.data.model.ResourceItem
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Repository for loading and querying Physics Reference Resources from local assets.
 */
class ResourceRepository(private val context: Context) {

    private val gson = Gson()
    private var cachedResources: List<ResourceItem>? = null

    suspend fun getResources(): List<ResourceItem> = withContext(Dispatchers.IO) {
        cachedResources?.let { return@withContext it }

        try {
            val jsonString = context.assets.open("resources.json").bufferedReader().use { it.readText() }
            val listType = object : TypeToken<List<ResourceItem>>() {}.type
            val resources: List<ResourceItem> = gson.fromJson(jsonString, listType)
            cachedResources = resources
            resources
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getResourceById(id: String): ResourceItem? {
        return getResources().firstOrNull { it.id == id }
    }
}
