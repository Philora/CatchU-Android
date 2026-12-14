package com.catchu.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BuildInfoTest {
    @Test
    fun `mock flavor is detected`() {
        assertTrue(BuildInfo(backend = "mock", versionName = "0.1.0-mock").isMockBackend)
    }

    @Test
    fun `prod flavor is not mock`() {
        assertFalse(BuildInfo(backend = "prod", versionName = "0.1.0").isMockBackend)
    }

    @Test
    fun `current build reads the flavor from BuildConfig`() {
        assertEquals(BuildConfig.FLAVOR, BuildInfo.current().backend)
    }
}
