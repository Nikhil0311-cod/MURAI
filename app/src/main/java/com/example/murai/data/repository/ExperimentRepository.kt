package com.example.murai.data.repository

import android.content.Context
import com.example.murai.data.model.Experiment
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Repository for loading and querying Physics Experiments from local assets.
 */
class ExperimentRepository(private val context: Context) {

    private val gson = Gson()
    private var cachedExperiments: List<Experiment>? = null

    suspend fun getExperiments(): List<Experiment> = withContext(Dispatchers.IO) {
        cachedExperiments?.let { return@withContext it }

        try {
            val jsonString = context.assets.open("experiments.json").bufferedReader().use { it.readText() }
            val listType = object : TypeToken<List<Experiment>>() {}.type
            val experiments: List<Experiment> = gson.fromJson(jsonString, listType)
            cachedExperiments = experiments
            experiments
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getExperimentById(id: String): Experiment? {
        return getExperiments().firstOrNull { it.id == id }
    }
}
