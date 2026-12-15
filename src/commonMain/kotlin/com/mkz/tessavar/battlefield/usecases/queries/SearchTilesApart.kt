package com.mkz.tessavar.battlefield.usecases.queries

import kotlin.math.abs

class SearchTilesApart {
    operator fun invoke(
        fromRow: Int,
        fromColumn: Int,
        toRow: Int,
        toColumn: Int,
    ): Int = abs(fromRow - toRow) + abs(fromColumn - toColumn)
}
