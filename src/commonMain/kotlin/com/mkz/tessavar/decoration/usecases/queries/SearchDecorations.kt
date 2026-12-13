package com.mkz.tessavar.decoration.usecases.queries

import com.mkz.tessavar.decoration.domain.Decoration
import com.mkz.tessavar.decoration.domain.DecorationRepository

class SearchDecorations(
    private val decorationRepository: DecorationRepository,
) {
    operator fun invoke(): List<Decoration.Dto> = decorationRepository.searchAll().map(Decoration::toDto).sortedBy(Decoration.Dto::drawOrder)
}
