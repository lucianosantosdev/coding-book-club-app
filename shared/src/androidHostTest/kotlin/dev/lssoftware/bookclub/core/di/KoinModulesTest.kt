package dev.lssoftware.bookclub.core.di

import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.test.verify.verify
import kotlin.test.Test

@OptIn(KoinExperimentalAPI::class)
class KoinModulesTest {

    @Test
    fun `every app module can resolve its dependencies`() {
        appModules.forEach { it.verify() }
    }
}
