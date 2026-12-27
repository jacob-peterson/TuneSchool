plugins {
    id("tuneschool.kotlin.multiplatform.library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.model)
        }
    }
}
