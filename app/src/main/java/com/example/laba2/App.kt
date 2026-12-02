package com.example.laba2

import android.app.Application
import com.example.laba2.data.di.databaseModule
import com.example.laba2.data.di.preferencesModule
import com.example.laba2.data.di.repositoryModule
import com.example.laba2.data.di.viewModelModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@App)
            modules(
                databaseModule,
                preferencesModule,
                repositoryModule,
                viewModelModule
            )
        }
    }
}
