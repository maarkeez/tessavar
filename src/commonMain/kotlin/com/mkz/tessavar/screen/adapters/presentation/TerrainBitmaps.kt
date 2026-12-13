package com.mkz.tessavar.screen.adapters.presentation

import korlibs.image.bitmap.Bitmap
import korlibs.image.bitmap.Bitmap32
import korlibs.image.bitmap.sliceWithSize

class TerrainBitmaps(
    private val resourcesLoader: GameSceneResourcesLoader,
) {
    private companion object {
        const val TERRAIN_DIRECTORY = "terrain"
        const val DECORATION_DIRECTORY = "decoration"
    }

    private data class TilePieces(
        val terrain: Map<Corner, List<TerrainPiece>>,
        val decorations: Map<Corner, List<DecorationPiece>>,
    )

    private val sheets = mutableMapOf<String, List<Bitmap32>>()
    private val tiles = mutableMapOf<TilePieces, Bitmap>()

    fun piece(
        terrainId: String,
        corners: Int,
    ): Bitmap32 = pieces(TERRAIN_DIRECTORY, terrainId)[corners]

    fun decorationPiece(
        decorationId: String,
        corners: Int,
    ): Bitmap32 = pieces(DECORATION_DIRECTORY, decorationId)[corners]

    fun bitmap(terrainId: String): Bitmap = piece(terrainId, TerrainPieces.FULL)

    fun tile(
        pieces: Map<Corner, List<TerrainPiece>>,
        decorationPieces: Map<Corner, List<DecorationPiece>> = emptyMap(),
    ): Bitmap =
        tiles.getOrPut(TilePieces(pieces, decorationPieces)) {
            val fullPiece =
                piece(
                    pieces.values
                        .first()
                        .first()
                        .terrainId,
                    TerrainPieces.FULL,
                )
            val pieceSize = fullPiece.height
            Bitmap32(pieceSize, pieceSize, premultiplied = fullPiece.premultiplied).apply {
                pieces.forEach { (corner, cornerPieces) ->
                    cornerPieces.forEach { terrainPiece -> drawQuarter(corner, piece(terrainPiece.terrainId, terrainPiece.corners)) }
                }
                decorationPieces.forEach { (corner, cornerPieces) ->
                    cornerPieces.forEach { decorationPiece -> drawQuarter(corner, decorationPiece(decorationPiece.decorationId, decorationPiece.corners)) }
                }
            }
        }

    private fun Bitmap32.drawQuarter(
        corner: Corner,
        piece: Bitmap32,
    ) {
        val quarterSize = height / 2
        val quarter = corner.opposite
        draw(
            piece.sliceWithSize(quarter.columnOffset * quarterSize, quarter.rowOffset * quarterSize, quarterSize, quarterSize),
            corner.columnOffset * quarterSize,
            corner.rowOffset * quarterSize,
        )
    }

    private fun pieces(
        directory: String,
        id: String,
    ): List<Bitmap32> {
        val path = "$directory/$id.png"
        return sheets.getOrPut(path) {
            val sheet = resourcesLoader.bitmapOrNull(path)?.toBMP32IfRequired() ?: throw IllegalStateException("Sheet $path not found")
            val pieceSize = sheet.height
            List(sheet.width / pieceSize) { index -> sheet.crop(index * pieceSize, 0, pieceSize, pieceSize).toBMP32IfRequired() }
        }
    }
}
