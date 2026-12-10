package dev.lssoftware.bookclub.core.di

import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.KoinAppDeclaration

/** Every Koin module of the app. Each feature adds its own module here. */
val appModules: List<Module> = listOf(coreModule)

/**
 * Starts Koin with [appModules]. Called once from each platform entry point, after Firebase is initialised.
 * [config] adds platform-specific setup, such as the Android context.
 */
fun initKoin(config: KoinAppDeclaration = {}): KoinApplication = startKoin {
    config()
    modules(appModules)
}
