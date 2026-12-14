package com.catchu.app

/** Which backend this build talks to, read from the `backend` product flavor. */
data class BuildInfo(val backend: String, val versionName: String) {
    val isMockBackend: Boolean get() = backend == MOCK

    companion object {
        const val MOCK = "mock"

        fun current(): BuildInfo = BuildInfo(backend = BuildConfig.FLAVOR, versionName = BuildConfig.VERSION_NAME)
    }
}
