plugins {
    id("org.jetbrains.kotlin.jvm")
}

java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}

kotlin {
    jvmToolchain(11)
}

dependencies {
    // Coroutines for suspend functions in use-cases and repository interface
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.9.0")
    // JSR-330 @Inject annotation (used in GetPostsUseCase constructor)
    implementation("javax.inject:javax.inject:1")
}
