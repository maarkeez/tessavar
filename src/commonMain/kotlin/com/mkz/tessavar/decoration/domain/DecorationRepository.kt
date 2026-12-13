package com.mkz.tessavar.decoration.domain

interface DecorationRepository {
    fun save(decoration: Decoration)

    fun searchById(id: String): Decoration?

    fun searchAll(): List<Decoration>
}
