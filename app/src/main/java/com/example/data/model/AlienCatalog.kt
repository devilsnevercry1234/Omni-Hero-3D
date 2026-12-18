package com.example.data.model

object AlienCatalog {
    val ALL_ALIENS: List<AlienDefinition> = CLASSIC_ALIENS + ALIEN_FORCE_ALIENS + ULTIMATE_ALIENS + OMNIVERSE_ALIENS

    private val byId: Map<String, AlienDefinition> = ALL_ALIENS.associateBy { it.id }

    fun getById(id: String): AlienDefinition = byId[id] ?: CLASSIC_ALIENS.first()

    fun getByEra(era: SeriesEra): List<AlienDefinition> = ALL_ALIENS.filter { it.era == era }

    val DEFAULT_CLASSIC_IDS: List<String> = CLASSIC_ALIENS.map { it.id }
}
