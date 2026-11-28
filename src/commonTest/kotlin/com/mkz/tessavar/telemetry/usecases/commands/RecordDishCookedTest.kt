package com.mkz.tessavar.telemetry.usecases.commands

import com.mkz.tessavar.telemetry.domain.FakeTelemetryRepository
import com.mkz.tessavar.telemetry.domain.TelemetryEvent.ProductEventRecorded.Name
import com.mkz.tessavar.telemetry.usecases.services.RecordProductEvent
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import kotlin.test.Test

class RecordDishCookedTest {
    @Test
    fun `RecordDishCooked should create a dish cooked product event when consent is given`() {
        // Given
        val telemetryRepository = FakeTelemetryRepository(FakeTelemetryRepository.consented())
        // When
        RecordDishCooked(RecordProductEvent(telemetryRepository) { 1_000.0 })(lootableItemId = "rat-stew")
        // Then
        val productEvent = telemetryRepository.recorded.shouldHaveSize(1).single()
        productEvent.name shouldBe Name.DISH_COOKED
        productEvent.occurredAt shouldBe 1_000.0
        productEvent.lootableItemId shouldBe "rat-stew"
    }

    @Test
    fun `RecordDishCooked should create nothing when consent is declined`() {
        // Given
        val telemetryRepository = FakeTelemetryRepository(FakeTelemetryRepository.consented().declineConsent(decidedAt = 0.0))
        // When
        RecordDishCooked(RecordProductEvent(telemetryRepository) { 1_000.0 })(lootableItemId = "rat-stew")
        // Then
        telemetryRepository.recorded.shouldBeEmpty()
    }
}
