package com.manuelacastaneda.holocron.di

import com.manuelacastaneda.holocron.data.remote.RetrofitClient
import com.manuelacastaneda.holocron.data.repository.StarWarsRepository

class AppContainer {
    val repository: StarWarsRepository by lazy { StarWarsRepository(RetrofitClient.api) }
}
