package com.mkz.tessavar.terrain.domain

import com.mkz.tessavar.terrain.domain.TerrainEvent.TerrainCreated
import kotlin.jvm.JvmInline

@ConsistentCopyVisibility
data class Terrain private constructor(
    private val id: Id,
    private val canBeOccupied: CanBeOccupied,
    private val drawOrder: DrawOrder,
    private val transitionsTo: TransitionsTo,
    private val effectIds: EffectIds,
    private val events: Set<TerrainEvent>,
) {
    companion object {
        fun create(terrain: Terrain.Dto) =
            Terrain(
                Id(terrain.id),
                CanBeOccupied(terrain.canBeOccupied),
                DrawOrder(terrain.drawOrder),
                TransitionsTo(terrain.transitionsTo),
                EffectIds(terrain.effectIds),
                setOf(TerrainCreated(terrainId = terrain.id)),
            )
    }

    fun hasTransitionTo(terrainId: String): Boolean = transitionsTo.value.contains(terrainId)

    fun toDto() =
        Dto(
            id = id.value,
            canBeOccupied = canBeOccupied.value,
            drawOrder = drawOrder.value,
            transitionsTo = transitionsTo.value,
            effectIds = effectIds.value,
        )

    fun pullEvents(): Pair<Set<TerrainEvent>, Terrain> = events to copy(events = emptySet())

    @JvmInline private value class Id(
        val value: String,
    )

    @JvmInline private value class CanBeOccupied(
        val value: Boolean,
    )

    @JvmInline private value class DrawOrder(
        val value: Int,
    )

    @JvmInline private value class TransitionsTo(
        val value: Set<String>,
    )

    @JvmInline private value class EffectIds(
        val value: List<String>,
    )

    data class Dto(
        val id: String,
        val canBeOccupied: Boolean,
        val drawOrder: Int,
        val transitionsTo: Set<String>,
        val effectIds: List<String>,
    )
}
