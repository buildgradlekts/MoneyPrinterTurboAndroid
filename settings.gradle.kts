pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "MoneyPrinterTurboAndroid"

include(":app")
include(":core")
include(":ai")
include(":script")
include(":media")
include(":audio")
include(":subtitles")
include(":rendering")
include(":storage")
