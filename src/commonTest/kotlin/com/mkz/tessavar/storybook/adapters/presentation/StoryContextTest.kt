package com.mkz.tessavar.storybook.adapters.presentation

import com.mkz.tessavar.ability.adapters.resources.ResourcesAbilityLoader
import com.mkz.tessavar.screen.adapters.presentation.AbilityInfoMapper
import com.mkz.tessavar.screen.adapters.presentation.GameSceneResourcesLoaderMother.loadedResourcesLoader
import com.mkz.tessavar.screen.adapters.presentation.MessagesMother
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.maps.shouldContainExactly
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class StoryContextTest {
    @Test
    fun `StoryContext should give every ability the theme of its file when it reads the game resources`() =
        runTest {
            // Given
            val abilities = ResourcesAbilityLoader().also { loader -> loader.initResources() }.loadAbilities()
            val context = StoryContext(loadedResourcesLoader(), MessagesMother.messages())
            // When
            val themes = context.abilityIds().associateWith(context::abilityTheme)
            // Then
            abilities.shouldNotBeEmpty()
            themes.shouldContainExactly(abilities.associate { ability -> ability.id to AbilityInfoMapper.theme(ability.theme) })
        }
}
