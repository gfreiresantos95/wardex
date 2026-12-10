package com.gabrielfreire.wardex.testutil

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.gabrielfreire.wardex.data.local.WardexDatabase

/** Banco Room em memória para testes com Robolectric. */
fun inMemoryDatabase(): WardexDatabase = Room
    .inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), WardexDatabase::class.java)
    .allowMainThreadQueries()
    .build()
