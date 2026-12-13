package com.mkz.tessavar.decoration.usecases.services

import com.mkz.tessavar.decoration.domain.Decoration

interface DecorationLoader {
    suspend fun initResources() {}

    fun loadDecorations(): List<Decoration.Dto>
}
