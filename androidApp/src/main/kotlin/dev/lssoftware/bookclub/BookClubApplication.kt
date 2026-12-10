package dev.lssoftware.bookclub

import android.app.Application
import dev.lssoftware.bookclub.core.di.initKoin
import org.koin.android.ext.koin.androidContext

/**
 * Android startup. Firebase initialises itself from google-services.json (Google services plugin),
 * so only Koin needs starting here.
 */
class BookClubApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@BookClubApplication)
        }
    }
}
