package com.example.carenest.di

import android.content.Context
import com.example.carenest.data.BloodTestRepository
import com.example.carenest.data.RoomBloodTestRepository
import com.example.carenest.data.local.CareNestDatabase

/**
 * Minimal manual dependency container, created once by
 * [com.example.carenest.CareNestApplication].
 */
class AppContainer(context: Context) {

    private val database: CareNestDatabase by lazy { CareNestDatabase.create(context) }

    val bloodTestRepository: BloodTestRepository by lazy {
        RoomBloodTestRepository(database.bloodTestDao())
    }
}
