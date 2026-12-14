package com.mkz.tessavar.worldBuilder.domain

import com.mkz.tessavar.shared.domain.DomainEvent

sealed interface WorldBuilderEvent : DomainEvent {
    data class WorldOpened(
        val rows: Int,
        val columns: Int,
    ) : WorldBuilderEvent

    data class WorldResized(
        val rows: Int,
        val columns: Int,
    ) : WorldBuilderEvent

    data class TerrainSelected(
        val terrainId: String,
    ) : WorldBuilderEvent

    data class TilePainted(
        val row: Int,
        val column: Int,
        val terrainId: String,
    ) : WorldBuilderEvent

    data class AreaFilled(
        val row: Int,
        val column: Int,
        val terrainId: String,
        val tileCount: Int,
    ) : WorldBuilderEvent

    data class EditUndone(
        val rows: Int,
        val columns: Int,
    ) : WorldBuilderEvent

    data class EditRedone(
        val rows: Int,
        val columns: Int,
    ) : WorldBuilderEvent

    data class WorldRenamed(
        val name: String,
        val author: String,
    ) : WorldBuilderEvent

    data class WorldImported(
        val rows: Int,
        val columns: Int,
    ) : WorldBuilderEvent

    data class WorldImportRejected(
        val reason: Reason,
        val terrainId: String? = null,
        val occupantId: String? = null,
        val decorationId: String? = null,
        val questId: String? = null,
    ) : WorldBuilderEvent {
        enum class Reason {
            NOT_A_WORLD,
            OTHER_WORLD_VERSION,
            SIZE_OUT_OF_RANGE,
            UNKNOWN_TERRAIN,
            UNKNOWN_OCCUPANT,
            WRONG_TABLE,
            DUPLICATE_OCCUPANT,
            MISPLACED_OCCUPANT,
            UNKNOWN_DECORATION,
            DECORATION_OUT_OF_WORLD,
            BLOCKED_QUEST_TILE,
        }
    }

    data class OccupantPlaced(
        val occupantId: String,
        val row: Int,
        val column: Int,
    ) : WorldBuilderEvent

    data class OccupantPlaceRejected(
        val row: Int,
        val column: Int,
        val reason: Reason,
        val terrainId: String? = null,
    ) : WorldBuilderEvent {
        enum class Reason {
            OUT_OF_WORLD,
            NOT_OCCUPIABLE,
            NOT_VACANT,
            QUEST_TILE,
        }
    }

    data class TreesFilled(
        val buildingId: String,
        val row: Int,
        val column: Int,
        val treeCount: Int,
    ) : WorldBuilderEvent

    data class OccupantErased(
        val occupantId: String,
        val row: Int,
        val column: Int,
    ) : WorldBuilderEvent

    data class DecorationPlaced(
        val decorationId: String,
        val row: Int,
        val column: Int,
    ) : WorldBuilderEvent

    data class DecorationFilled(
        val decorationId: String,
        val row: Int,
        val column: Int,
        val tileCount: Int,
    ) : WorldBuilderEvent

    data class DecorationErased(
        val decorationId: String,
        val row: Int,
        val column: Int,
    ) : WorldBuilderEvent

    data class NpcRestocked(
        val npcId: String,
        val stock: List<String>,
    ) : WorldBuilderEvent

    data class OccupiedTilePaintRejected(
        val row: Int,
        val column: Int,
        val terrainId: String,
    ) : WorldBuilderEvent

    data class QuestTilePaintRejected(
        val row: Int,
        val column: Int,
        val terrainId: String,
    ) : WorldBuilderEvent

    data class QuestAdded(
        val questId: String,
    ) : WorldBuilderEvent

    data class QuestRemoved(
        val questId: String,
    ) : WorldBuilderEvent

    data class QuestEdited(
        val questId: String,
    ) : WorldBuilderEvent

    data class QuestRejected(
        val reason: Reason,
    ) : WorldBuilderEvent {
        enum class Reason {
            MAIN_QUEST_TAKEN,
            BLOCKED_TILE,
        }
    }
}
