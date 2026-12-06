plugins {
    id(ThunderbirdPlugins.Library.android)
}

android {
    namespace = "net.thunderbird.feature.syncwakeup"

    defaultConfig {
        consumerProguardFiles("consumer-rules.pro")
    }
}

dependencies {
    implementation(projects.feature.syncWakeup.api)
    implementation(projects.feature.account.api)
    implementation(projects.feature.mail.account.api)
    implementation(projects.core.android.account)
    implementation(projects.legacy.message)

    implementation(libs.androidx.work.runtime)
    implementation(libs.unifiedpush.connector)

    testImplementation(projects.feature.account.fake)
    testImplementation(projects.core.android.account.fake)
}

codeCoverage {
    branchCoverage = 0
    lineCoverage = 0
}
