package com.trozovka.gpsserver.core.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppPagesTest {
    @Test
    fun directDownloadBuildOpensTheGithubReleases() {
        assertFalse(AppPages.isPlayBuild("com.trozovka.gpsserver.lite"))
        assertEquals(
            listOf("https://github.com/Trozovka/gps-server-for-opencpn/releases/latest"),
            AppPages.updatePages("com.trozovka.gpsserver.lite"),
        )
    }

    @Test
    fun playBuildOpensItsOwnPlayPageThenTheWebPage() {
        assertTrue(AppPages.isPlayBuild("com.trozovka.gpsserver.play"))
        assertEquals(
            listOf(
                "market://details?id=com.trozovka.gpsserver.play",
                "https://play.google.com/store/apps/details?id=com.trozovka.gpsserver.play",
            ),
            AppPages.updatePages("com.trozovka.gpsserver.play"),
        )
    }

    @Test
    fun onlyAPackageEndingInPlayCountsAsThePlayBuild() {
        assertFalse(AppPages.isPlayBuild("com.trozovka.playground"))
        assertFalse(AppPages.isPlayBuild("com.trozovka.gpsserver.play.debug"))
        assertFalse(AppPages.isPlayBuild(""))
    }

    @Test
    fun supportLineOnlyInTheDirectDownloadBuild() {
        assertEquals("https://captainmunar.com/support/", AppPages.supportPage("com.trozovka.gpsserver.lite"))
        assertNull(AppPages.supportPage("com.trozovka.gpsserver.play"))
    }

    @Test
    fun suggestionMailCarriesAppNameAndVersion() {
        assertEquals("GPS Server for OpenCPN v1.2.3: suggestion", AppPages.suggestionSubject("GPS Server for OpenCPN", "1.2.3"))
        assertEquals(
            "mailto:hello@captainmunar.com?subject=GPS%20Server%20for%20OpenCPN%20v1.2.3%3A%20suggestion",
            AppPages.suggestionMail("GPS Server for OpenCPN", "1.2.3"),
        )
    }

    /** Reads the package name each build really gets from its Gradle file, so a changed name cannot bring the line into the Play build. */
    private fun applicationId(gradleFile: String): String =
        Regex("applicationId\\s*=\\s*\"([^\"]+)\"").find(java.io.File(gradleFile).readText())!!.groupValues[1]

    @Test
    fun supportLineFollowsTheRealPackageNames() {
        assertEquals("https://captainmunar.com/support/", AppPages.supportPage(applicationId("../app/build.gradle.kts")))
        assertNull(AppPages.supportPage(applicationId("../play/build.gradle.kts")))
    }
}
