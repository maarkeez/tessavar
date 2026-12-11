package com.mkz.tessavar.battlefield.domain

sealed class BattlefieldError(
    message: String,
) : Throwable(message = message) {
    class TileIsOccupied : BattlefieldError("Tile is occupied")

    class TileNotFound : BattlefieldError("Tile not found")

    class InvalidBattlefieldFormat(
        reason: String?,
    ) : BattlefieldError("The text is not a battlefield: $reason")
}
