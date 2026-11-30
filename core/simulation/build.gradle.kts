plugins {
    alias(libs.plugins.kotlin.jvm)
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation(project(":core:domain"))
    implementation(project(":core:contracts"))
    testImplementation(libs.junit)
    testImplementation(project(":game:systems"))
}
