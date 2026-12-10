package dev.lssoftware.bookclub.core.di

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.auth.FirebaseAuth
import dev.gitlive.firebase.auth.auth
import dev.gitlive.firebase.firestore.FirebaseFirestore
import dev.gitlive.firebase.firestore.firestore
import org.koin.dsl.module

/**
 * Shared building blocks for every feature. Firebase instances are provided here and injected into data sources,
 * never created inside business code (ADR-0002). Firestore keeps its default persistent offline cache.
 */
val coreModule = module {
    single<FirebaseAuth> { Firebase.auth }
    single<FirebaseFirestore> { Firebase.firestore }
}
