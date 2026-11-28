package com.mkz.tessavar.recipe.adapters.resources

import com.mkz.tessavar.recipe.domain.Recipe
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.string.shouldContain
import korlibs.io.file.std.MemoryVfsMix
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class ResourcesRecipeLoaderTest {
    @Test
    fun `should load one recipe per toml file, named by its dish, when recipe resources are initialised`() =
        runTest {
            // Given
            val recipeRoot =
                MemoryVfsMix(
                    "recipe/bat-wing-skewer.toml" to
                        """
                        [[ingredients]]
                        lootableItemId = "bat-wing"
                        count = 2
                        """.trimIndent(),
                    "recipe/rat-stew.toml" to
                        """
                        [[ingredients]]
                        lootableItemId = "rat-meat"
                        count = 2

                        [[ingredients]]
                        lootableItemId = "bat-wing"
                        count = 1
                        """.trimIndent(),
                )["recipe"]
            val loader = ResourcesRecipeLoader(recipeRoot = recipeRoot)
            // When
            loader.initResources()
            // Then
            loader.loadRecipes().shouldContainExactly(
                Recipe.Dto(dishId = "bat-wing-skewer", ingredients = mapOf("bat-wing" to 2)),
                Recipe.Dto(dishId = "rat-stew", ingredients = mapOf("rat-meat" to 2, "bat-wing" to 1)),
            )
        }

    @Test
    fun `should fail with the file when an ingredient has no count`() =
        runTest {
            // Given
            val recipeRoot = MemoryVfsMix("recipe/rat-stew.toml" to "[[ingredients]]\nlootableItemId = \"rat-meat\"\n")["recipe"]
            val loader = ResourcesRecipeLoader(recipeRoot = recipeRoot)
            // When
            val exception = shouldThrow<IllegalStateException> { loader.initResources() }
            // Then
            exception.message shouldContain "rat-stew.toml"
        }
}
