package com.mkz.tessavar.decoration.domain

sealed class DecorationError(
    message: String,
) : Throwable(message = message) {
    class DecorationDrawOrderNotUnique(
        val drawOrder: Int,
        val decorationIds: List<String>,
    ) : DecorationError("Decorations ${decorationIds.joinToString()} share the draw order $drawOrder")
}
