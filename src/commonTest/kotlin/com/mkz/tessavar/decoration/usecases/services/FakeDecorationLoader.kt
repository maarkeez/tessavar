package com.mkz.tessavar.decoration.usecases.services

import com.mkz.tessavar.decoration.domain.Decoration

class FakeDecorationLoader(
    private val decorations: List<Decoration.Dto> = emptyList(),
) : DecorationLoader {
    override fun loadDecorations(): List<Decoration.Dto> = decorations
}
