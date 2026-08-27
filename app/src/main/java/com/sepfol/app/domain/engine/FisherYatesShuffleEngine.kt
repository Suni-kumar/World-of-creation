package com.sepfol.app.domain.engine

import java.security.SecureRandom
import java.util.Random

object FisherYatesShuffleEngine {

    private val secureRandom: Random by lazy {
        try {
            SecureRandom()
        } catch (e: Exception) {
            Random(System.currentTimeMillis())
        }
    }

    /**
     * Performs an in-place-style Fisher-Yates shuffle returning a new list.
     * Guaranteed O(N) linear time complexity and uniform distribution.
     */
    fun <T> List<T>.fisherYatesShuffle(): List<T> {
        if (size <= 1) return this
        val mutable = this.toMutableList()
        for (i in mutable.indices.reversed()) {
            val j = secureRandom.nextInt(i + 1)
            val temp = mutable[i]
            mutable[i] = mutable[j]
            mutable[j] = temp
        }
        return mutable
    }

    /**
     * Generates a random permutation of index integers from 0 until size.
     */
    fun generateShuffledIndices(size: Int): List<Int> {
        if (size <= 0) return emptyList()
        val indices = (0 until size).toMutableList()
        for (i in indices.indices.reversed()) {
            val j = secureRandom.nextInt(i + 1)
            val temp = indices[i]
            indices[i] = indices[j]
            indices[j] = temp
        }
        return indices
    }
}
