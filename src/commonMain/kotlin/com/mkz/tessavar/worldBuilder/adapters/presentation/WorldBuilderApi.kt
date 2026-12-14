package com.mkz.tessavar.worldBuilder.adapters.presentation

import com.mkz.tessavar.battlefield.adapters.presentation.BattlefieldApi
import com.mkz.tessavar.shared.domain.EventBus
import com.mkz.tessavar.terrain.adapters.presentation.TerrainApi
import com.mkz.tessavar.worldBuilder.adapters.resources.TomlWorldFileCodec
import com.mkz.tessavar.worldBuilder.adapters.storage.NativeStorageWorldBuilderRepository
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderRepository
import com.mkz.tessavar.worldBuilder.usecases.commands.AddQuest
import com.mkz.tessavar.worldBuilder.usecases.commands.EditQuest
import com.mkz.tessavar.worldBuilder.usecases.commands.EraseTile
import com.mkz.tessavar.worldBuilder.usecases.commands.FillDecoration
import com.mkz.tessavar.worldBuilder.usecases.commands.FillTile
import com.mkz.tessavar.worldBuilder.usecases.commands.FillTrees
import com.mkz.tessavar.worldBuilder.usecases.commands.ImportWorld
import com.mkz.tessavar.worldBuilder.usecases.commands.OpenWorld
import com.mkz.tessavar.worldBuilder.usecases.commands.PaintTile
import com.mkz.tessavar.worldBuilder.usecases.commands.PlaceBattleUnit
import com.mkz.tessavar.worldBuilder.usecases.commands.PlaceBuilding
import com.mkz.tessavar.worldBuilder.usecases.commands.PlaceDecoration
import com.mkz.tessavar.worldBuilder.usecases.commands.PlaceNpc
import com.mkz.tessavar.worldBuilder.usecases.commands.RedoEdit
import com.mkz.tessavar.worldBuilder.usecases.commands.RemoveQuest
import com.mkz.tessavar.worldBuilder.usecases.commands.RenameWorld
import com.mkz.tessavar.worldBuilder.usecases.commands.ResizeWorld
import com.mkz.tessavar.worldBuilder.usecases.commands.RestockNpc
import com.mkz.tessavar.worldBuilder.usecases.commands.SelectTerrain
import com.mkz.tessavar.worldBuilder.usecases.commands.UndoEdit
import com.mkz.tessavar.worldBuilder.usecases.queries.ExportWorld
import com.mkz.tessavar.worldBuilder.usecases.queries.SearchCatalog
import com.mkz.tessavar.worldBuilder.usecases.queries.SearchWorld
import com.mkz.tessavar.worldBuilder.usecases.services.Catalog
import com.mkz.tessavar.worldBuilder.usecases.services.WorldFileCodec
import korlibs.korge.service.storage.IStorage

class WorldBuilderApi(
    terrainApi: TerrainApi,
    battlefieldApi: BattlefieldApi,
    eventBus: EventBus,
    storage: IStorage,
    private val catalog: Catalog,
) {
    private val worldFileCodec: WorldFileCodec = TomlWorldFileCodec(battlefieldApi.parseBattlefield, battlefieldApi.exportBattlefield)
    private val worldBuilderRepository: WorldBuilderRepository =
        NativeStorageWorldBuilderRepository(storage, worldFileCodec, catalog)

    val openWorld = OpenWorld(worldBuilderRepository, eventBus)
    val resizeWorld = ResizeWorld(worldBuilderRepository, eventBus)
    val selectTerrain = SelectTerrain(worldBuilderRepository, eventBus)
    val paintTile = PaintTile(worldBuilderRepository, terrainApi.searchTerrainById, eventBus)
    val fillTile = FillTile(worldBuilderRepository, terrainApi.searchTerrainById, eventBus)
    val placeBuilding = PlaceBuilding(worldBuilderRepository, catalog, terrainApi.searchTerrainById, eventBus)
    val fillTrees = FillTrees(worldBuilderRepository, catalog, terrainApi.searchTerrainById, eventBus)
    val placeBattleUnit = PlaceBattleUnit(worldBuilderRepository, terrainApi.searchTerrainById, eventBus)
    val placeNpc = PlaceNpc(worldBuilderRepository, terrainApi.searchTerrainById, eventBus)
    val placeDecoration = PlaceDecoration(worldBuilderRepository, catalog, eventBus)
    val fillDecoration = FillDecoration(worldBuilderRepository, catalog, eventBus)
    val eraseTile = EraseTile(worldBuilderRepository, catalog, eventBus)
    val restockNpc = RestockNpc(worldBuilderRepository, eventBus)
    val addQuest = AddQuest(worldBuilderRepository, eventBus)
    val removeQuest = RemoveQuest(worldBuilderRepository, eventBus)
    val editQuest = EditQuest(worldBuilderRepository, terrainApi.searchTerrainById, eventBus)
    val importWorld = ImportWorld(worldBuilderRepository, worldFileCodec, catalog, terrainApi.searchTerrainById, eventBus)
    val renameWorld = RenameWorld(worldBuilderRepository, eventBus)
    val undoEdit = UndoEdit(worldBuilderRepository, eventBus)
    val redoEdit = RedoEdit(worldBuilderRepository, eventBus)

    val searchWorld = SearchWorld(worldBuilderRepository)
    val exportWorld = ExportWorld(worldBuilderRepository, worldFileCodec)
    val searchCatalog = SearchCatalog(catalog)

    suspend fun init() {
        catalog.initResources()
    }
}
