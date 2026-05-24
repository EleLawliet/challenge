package com.grupopulpo.challengearcana.ui.common

import com.grupopulpo.challengearcana.data.model.Character
import com.grupopulpo.challengearcana.data.model.Episode
import com.grupopulpo.challengearcana.data.model.LocationRef

// Helpers de datos sintéticos sólo para @Preview. No se usan en runtime,
// pero quedan en main por simplicidad — en un proyecto más grande iría
// a src/debug/ para no incluirlo en el APK de release.

fun sampleCharacter(
    id: Int = 1,
    name: String = "Rick Sanchez",
    status: String = "Alive",
    species: String = "Human",
    type: String = "",
    gender: String = "Male",
    origin: String = "Earth (C-137)",
    location: String = "Citadel of Ricks",
    image: String = "https://rickandmortyapi.com/api/character/avatar/1.jpeg",
): Character = Character(
    id = id,
    name = name,
    status = status,
    species = species,
    type = type,
    gender = gender,
    origin = LocationRef(name = origin, url = ""),
    location = LocationRef(name = location, url = ""),
    image = image,
    episode = List(3) { "https://rickandmortyapi.com/api/episode/${it + 1}" },
    created = "2017-11-04T18:48:46.250Z",
)

fun sampleCharacters(): List<Character> = listOf(
    sampleCharacter(id = 1, name = "Rick Sanchez", status = "Alive"),
    sampleCharacter(id = 2, name = "Morty Smith", status = "Alive"),
    sampleCharacter(id = 3, name = "Summer Smith", status = "Alive", gender = "Female"),
    sampleCharacter(id = 4, name = "Beth Smith", status = "Alive", gender = "Female"),
    sampleCharacter(id = 5, name = "Birdperson", status = "Dead", species = "Bird-Person"),
    sampleCharacter(id = 6, name = "Alien sin nombre", status = "unknown", species = "Alien"),
)

fun sampleEpisode(
    id: Int = 1,
    name: String = "Pilot",
    airDate: String = "December 2, 2013",
    code: String = "S01E01",
): Episode = Episode(
    id = id,
    name = name,
    airDate = airDate,
    episode = code,
)

fun sampleEpisodes(): List<Episode> = listOf(
    sampleEpisode(1, "Pilot", "December 2, 2013", "S01E01"),
    sampleEpisode(2, "Lawnmower Dog", "December 9, 2013", "S01E02"),
    sampleEpisode(3, "Anatomy Park", "December 16, 2013", "S01E03"),
)
