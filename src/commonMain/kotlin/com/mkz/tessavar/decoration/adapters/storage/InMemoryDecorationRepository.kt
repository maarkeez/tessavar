package com.mkz.tessavar.decoration.adapters.storage

import com.mkz.tessavar.decoration.domain.Decoration
import com.mkz.tessavar.decoration.domain.DecorationRepository

class InMemoryDecorationRepository : DecorationRepository {
    private val decorations = mutableMapOf<String, Decoration>()

    override fun save(decoration: Decoration) {
        decorations[decoration.toDto().id] = decoration
    }

    override fun searchById(id: String) = decorations[id]

    override fun searchAll() = decorations.values.toList()
}
