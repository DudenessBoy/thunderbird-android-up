plugins {
    id(ThunderbirdPlugins.Library.android)
}

android {
    namespace = "net.thunderbird.feature.syncwakeup.api"
}

dependencies {
    api(projects.feature.account.api)
}

codeCoverage {
    branchCoverage = 0
    lineCoverage = 0
}
