import buildlogic.createCompileSdkVersion
import buildlogic.versioning.getAppDataDirName
import buildlogic.versioning.getAppName
import buildlogic.versioning.getAppVersionString
import buildlogic.versioning.getApplicationPackageName
import buildlogic.versioning.getAppDeeplinkSchema
import buildlogic.versioning.getAppShortName
import buildlogic.versioning.getPrettifiedAppName


plugins {
    id(MyPlugins.kotlinMultiplatform)
    id(MyPlugins.composeBase)
    id(Plugins.Kotlin.serialization)
    id(Plugins.Android.multiplatformLibrary)
    id(Plugins.buildConfig)
    id(Plugins.ksp)
}
kotlin {
    jvm("desktop")
    android {
        compileSdk {
            version = createCompileSdkVersion(libs.versions.androidCompileSdk)
        }
        namespace = "com.abdownloadmanager.shared"
        minSdk = 26
    }
    sourceSets {
        commonMain.dependencies {
            api(libs.compose.runtime)
            api(libs.compose.foundation)
            api(libs.compose.ui)

            api(project(":downloader:core"))
            api(project(":downloader:monitor"))

            api(project(":shared:config"))
            api(project(":shared:utils"))
            api(project(":shared:compose-utils"))
            api(project(":shared:resources"))
            api(project(":shared:auto-start"))
            api(project(":shared:updater"))

            api(libs.kotlin.coroutines.core)
            api(libs.kotlin.serialization.json)

            api(libs.decompose)
            api(libs.essenty.lifecycleCoroutines)
            api(libs.koin.core)

            api(libs.androidx.datastore)

            implementation(libs.okhttp.dnsoverhttps)

            implementation(libs.kotlinFileWatcher)

            //because we don't have material design, but we use ripple effect
            implementation(libs.compose.material.rippleEffect)

            api(libs.schemakt)

            // multiplatform scrollbars
            api(libs.fastscroller.core)
            api(libs.markdownRenderer.core)
            api(libs.compose.reorderable)
            api(libs.qrose.qr)
            api(project(":integration:core"))
            api(libs.uri.kmp)
        }
        androidMain {
            dependencies {
                api(libs.androidx.core.ktx)
                api(libs.androidx.activity.compose)
            }
        }
        val androidMain = getByName("androidMain")
        val desktopMain = getByName("desktopMain")
        desktopMain.dependencies {
            implementation(libs.nucleus.darkmodeDetector)
        }
    }
}


dependencies {
    add("kspAndroid", libs.arrow.opticKsp)
    add("kspDesktop", libs.arrow.opticKsp)
}

/**
 * "owner/repo" that this build belongs to. The in-app updater reads releases from here.
 * GitHub Actions provides GITHUB_REPOSITORY, so a fork's builds follow the fork's own releases.
 * The fallback can't be a real account (GitHub names have no underscore), so local builds never
 * update themselves from somebody else's repository.
 */
val projectRepository: String = providers.gradleProperty("flix.repository")
    .orElse(providers.environmentVariable("GITHUB_REPOSITORY"))
    .getOrElse("_unset_/flix-download-manager")
val projectUrl = "https://github.com/$projectRepository"
val extensionUrl = "$projectUrl/releases/latest"
// the page of the project, served by GitHub Pages from docs/
val websiteUrl = "https://${projectRepository.substringBefore("/").lowercase()}.github.io/${projectRepository.substringAfter("/")}/"

// generate a file with these constants
buildConfig {
    packageName = "com.abdownloadmanager.shared"
    buildConfigField(
        "PACKAGE_NAME",
        provider {
            getApplicationPackageName()
        }
    )
    buildConfigField(
        "APP_DISPLAY_NAME",
        provider { getPrettifiedAppName() }
    )
    buildConfigField(
        "APP_SHORT_NAME",
        provider { getAppShortName() }
    )
    buildConfigField(
        "DATA_DIR_NAME",
        provider { getAppDataDirName() }
    )
    buildConfigField(
        "APP_VERSION",
        provider { getAppVersionString() }
    )
    buildConfigField(
        "APP_NAME",
        provider { getAppName() }
    )
    buildConfigField(
        "DEEPLINK_SCHEME",
        provider { getAppDeeplinkSchema() }
    )
    buildConfigField(
        "PROJECT_WEBSITE",
        provider {
            websiteUrl
        }
    )
    buildConfigField(
        "PROJECT_SOURCE_CODE",
        provider {
            projectUrl
        }
    )
    buildConfigField(
        "DONATE_LINK",
        provider {
            "https://abdownloadmanager.com/donate"
        }
    )
    buildConfigField(
        "PROJECT_GITHUB_OWNER",
        provider {
            projectRepository.substringBefore("/")
        }
    )
    buildConfigField(
        "PROJECT_GITHUB_REPO",
        provider {
            projectRepository.substringAfter("/")
        }
    )
    buildConfigField(
        "PROJECT_TRANSLATIONS",
        provider {
            "https://crowdin.com/project/ab-download-manager"
        }
    )
    buildConfigField(
        "INTEGRATION_CHROME_LINK",
        provider {
            extensionUrl
        }
    )
    buildConfigField(
        "INTEGRATION_FIREFOX_LINK",
        provider {
            extensionUrl
        }
    )
    buildConfigField(
        "INTEGRATION_FIREFOX_EXTENSION_ID",
        provider {
            "flix-download-manager@flixdm.local"
        }
    )
    buildConfigField(
        "INTEGRATION_CHROME_EXTENSION_ID",
        provider {
            "chrome-extension://lofpembkagoccmlmbmndjdodiiljbhgj/"
        }
    )
    buildConfigField(
        "TELEGRAM_GROUP",
        provider {
            "https://t.me/abdownloadmanager_discussion"
        }
    )
    buildConfigField(
        "TELEGRAM_CHANNEL",
        provider {
            "https://t.me/abdownloadmanager"
        }
    )
}
