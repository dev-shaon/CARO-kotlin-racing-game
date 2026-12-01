package com.caro.racing

import android.app.Application
import com.caro.racing.data.repository.GameRepository

class CaroApp : Application() {
    lateinit var repository: GameRepository
        private set

    override fun onCreate() {
        super.onCreate()
        repository = GameRepository(applicationContext)
    }
}
