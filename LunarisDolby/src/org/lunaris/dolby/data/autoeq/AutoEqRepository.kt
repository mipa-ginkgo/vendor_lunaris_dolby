/*
 * Copyright (C) 2024-2026 Lunaris AOSP
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lunaris.dolby.data.autoeq

import android.content.Context
import android.util.LruCache
import org.lunaris.dolby.DolbyConstants
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class AutoEqRepository(context: Context) {
    private val cache = AutoEqCache(context)
    private val api = AutoEqApi(AutoEqDownloader(context))
    
    private val memoryCache = LruCache<String, AutoEqProfile>(50)
    @Volatile
    private var cachedIndex: List<IndexEntry> = emptyList()
    private val downloadMutex = Mutex()

    suspend fun initialize() = withContext(Dispatchers.IO) {
        try {
            cachedIndex = cache.loadIndex()?.profiles?.distinctBy { it.id } ?: emptyList()

            downloadMutex.withLock {
                val localMeta = cache.loadMetadata()
                val remoteMetaString = api.getMetadata()

                if (remoteMetaString != null) {
                    val remoteMeta = AutoEqMetadata.fromJson(remoteMetaString)

                    if (localMeta?.indexHash != remoteMeta.indexHash || cachedIndex.isEmpty()) {
                        val remoteIndexString = api.getIndex()
                        if (remoteIndexString != null) {
                            val newIndex = AutoEqIndex.fromJson(remoteIndexString)
                            val deduped = newIndex.profiles.distinctBy { it.id }
                            cache.saveIndex(newIndex.copy(profiles = deduped))
                            cache.saveMetadata(remoteMeta)
                            cachedIndex = deduped
                        }
                    }
                }
            }
        } catch (e: Exception) {
            DolbyConstants.dlog("AutoEqRepository", "Error initializing AutoEQ: ${e.message}")
        }
    }

    fun search(query: String): List<IndexEntry> {
        return AutoEqSearch.search(query, cachedIndex)
    }

    suspend fun getProfile(id: String): AutoEqProfile? = withContext(Dispatchers.IO) {
        try {
            memoryCache.get(id)?.let { return@withContext it }

            val diskProfile = cache.loadProfile(id)
            if (diskProfile != null) {
                memoryCache.put(id, diskProfile)
                return@withContext diskProfile
            }

            downloadMutex.withLock {
                val remoteString = api.getProfile(id) ?: return@withContext null
                val profile = AutoEqProfile.fromJson(remoteString)

                cache.saveProfile(profile)
                memoryCache.put(id, profile)

                return@withContext profile
            }
        } catch (e: Exception) {
            DolbyConstants.dlog("AutoEqRepository", "Error loading AutoEQ profile $id: ${e.message}")
            return@withContext null
        }
    }
}
