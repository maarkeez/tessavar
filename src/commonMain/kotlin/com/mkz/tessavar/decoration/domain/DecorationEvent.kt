package com.mkz.tessavar.decoration.domain

import com.mkz.tessavar.shared.domain.DomainEvent

sealed interface DecorationEvent : DomainEvent {
    data class DecorationPlaced(
        val decorationId: String,
    ) : DecorationEvent

    object RequestPlaceDecorations : DecorationEvent
}
