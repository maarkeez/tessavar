package com.mkz.tessavar.screen.adapters.presentation

import korlibs.image.bitmap.Bitmap
import korlibs.image.bitmap.Bitmap32
import korlibs.image.bitmap.sliceWithSize

class TerrainBitmaps(
    private val resourcesLoader: GameSceneResourcesLoader,
) {
    private companion object {
        const val TERRAIN_DIRECTORY = "terrain"
    }

    private val sheets = mutableMapOf<String, List<Bitmap32>>()
    private val tiles = mutableMapOf<Map<Corner, List<TerrainPiece>>, Bitmap>()

    fun piece(
        terrainId: String,
        corners: Int,
    ): Bitmap32 = pieces(terrainId)[corners]

    fun bitmap(terrainId: String): Bitmap = piece(terrainId, TerrainPieces.FULL)

    fun tile(pieces: Map<Corner, List<TerrainPiece>>): Bitmap =
        tiles.getOrPut(pieces) {
            val fullPiece =
                piece(
                    pieces.values
                        .first()
                        .first()
                        .terrainId,
                    TerrainPieces.FULL,
                )
            val pieceSize = fullPiece.height
            val quarterSize = pieceSize / 2
            Bitmap32(pieceSize, pieceSize, premultiplied = fullPiece.premultiplied).apply {
                pieces.forEach { (corner, cornerPieces) ->
                    cornerPieces.forEach { terrainPiece ->
                        val quarter = corner.opposite
                        draw(
                            piece(terrainPiece.terrainId, terrainPiece.corners)
                                .sliceWithSize(quarter.columnOffset * quarterSize, quarter.rowOffset * quarterSize, quarterSize, quarterSize),
                            corner.columnOffset * quarterSize,
                            corner.rowOffset * quarterSize,
                        )
                    }
                }
            }
        }

    private fun pieces(terrainId: String): List<Bitmap32> =
        sheets.getOrPut(terrainId) {
            val sheet =
                resourcesLoader.bitmapOrNull("$TERRAIN_DIRECTORY/$terrainId.png")?.toBMP32IfRequired()
                    ?: throw IllegalStateException("Terrain $terrainId sheet not found")
            val pieceSize = sheet.height
            List(sheet.width / pieceSize) { index -> sheet.crop(index * pieceSize, 0, pieceSize, pieceSize).toBMP32IfRequired() }
        }
}
