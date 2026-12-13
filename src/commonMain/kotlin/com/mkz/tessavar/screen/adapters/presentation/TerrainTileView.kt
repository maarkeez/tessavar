package com.mkz.tessavar.screen.adapters.presentation

import korlibs.image.bitmap.Bitmap32
import korlibs.image.bitmap.slice
import korlibs.korge.view.Container
import korlibs.korge.view.Image
import korlibs.korge.view.image

class TerrainTileView(
    private val terrainBitmaps: TerrainBitmaps,
) : Container() {
    internal val terrainImage: Image =
        image(Bitmap32(1, 1)) {
            smoothing = false
        }

    internal var displayedPieces: Map<Corner, List<TerrainPiece>> = emptyMap()
        private set

    internal var displayedDecorationPieces: Map<Corner, List<DecorationPiece>> = emptyMap()
        private set

    fun display(
        pieces: Map<Corner, List<TerrainPiece>>,
        decorationPieces: Map<Corner, List<DecorationPiece>> = emptyMap(),
    ) {
        val bitmap = terrainBitmaps.tile(pieces, decorationPieces)
        terrainImage.bitmap = bitmap.slice()
        terrainImage.scale = BattlefieldView.tileFillingScale(bitmap)
        displayedPieces = pieces
        displayedDecorationPieces = decorationPieces
    }
}
