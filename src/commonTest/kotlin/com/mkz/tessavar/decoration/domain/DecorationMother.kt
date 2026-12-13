package com.mkz.tessavar.decoration.domain

import com.mkz.tessavar.decoration.domain.Decoration.Dto.TileDto

object DecorationMother {
    fun decoration(
        id: String = "grass-tufts",
        drawOrder: Int = 0,
        tiles: List<TileDto> = listOf(TileDto(row = 0, column = 0)),
    ): Decoration = Decoration.place(Decoration.Dto(id = id, drawOrder = drawOrder, tiles = tiles))
}
