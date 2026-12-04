package com.xnotes.settings

import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class PrivacyPreferencesTest {
    @Test fun mediaConsentPersistsButCannotTravelInBackups() {
        for (mode in listOf("none", "selected", "all")) {
            val p = Preferences(imageAccess = mode, cameraAccess = false)
            assertEquals(mode, Preferences.fromJson(p.toJson()).imageAccess)
            assertFalse(Preferences.fromJson(p.toJson()).cameraAccess)
        }
        assertEquals("selected", Preferences.fromJson(JSONObject().put("image_access", "invalid")).imageAccess)
        val current = Settings(prefs = Preferences(imageAccess = "none", cameraAccess = false)).toJson()
        val incoming = Settings(prefs = Preferences(imageAccess = "all", cameraAccess = true)).toJson()
        val portable = SettingsBackup.portable(incoming).getJSONObject("prefs")
        assertFalse(portable.has("image_access")); assertFalse(portable.has("camera_access"))
        val merged = Settings.fromJson(SettingsBackup.merged(current, incoming)).prefs
        assertEquals("none", merged.imageAccess); assertFalse(merged.cameraAccess)
    }

    @Test fun statusBarVisibilityDefaultsOnAndCanBeSavedOffIndependently() {
        assertTrue(Preferences.fromJson(JSONObject()).showStatusBar)
        val p=Preferences.fromJson(Preferences(showStatusBar=false,startFullscreen=false,penTipDoubleTap=false).toJson())
        assertFalse(p.showStatusBar);assertEquals(false,p.startFullscreen);assertFalse(p.penTipDoubleTap)
    }
    @Test fun rotationDefaultsRightAndRejectsInvalidAngles() {
        assertEquals(1,Preferences.fromJson(JSONObject()).pageRotationTurns)
        for (turns in listOf(1,2,3)) assertEquals(turns,Preferences.fromJson(Preferences(pageRotationTurns=turns).toJson()).pageRotationTurns)
        for (turns in listOf(-1,0,4,90)) assertEquals(1,Preferences.fromJson(JSONObject().put("page_rotation_turns",turns)).pageRotationTurns)
    }
    @Test fun tipIntervalDefaultsShortAndPersistsLong() {
        assertEquals("short",Preferences.fromJson(JSONObject()).penTipTapInterval)
        assertEquals("short",Preferences.fromJson(JSONObject().put("pen_tip_tap_interval","bad")).penTipTapInterval)
        assertEquals("long",Preferences.fromJson(Preferences(penTipTapInterval="long").toJson()).penTipTapInterval)
    }
    @Test fun defaultsToSelectedFilesAndNoteCreation() {
        val p = Preferences.fromJson(JSONObject())
        assertEquals("selected", p.fileAccess)
        assertEquals("note", p.quickCreateKind)
    }
    @Test fun unknownValuesCannotEnableBroadAccess() {
        val p = Preferences.fromJson(JSONObject().put("file_access", "ALLOW_EVERYTHING").put("quick_create_kind", "bad"))
        assertEquals("selected", p.fileAccess)
        assertEquals("note", p.quickCreateKind)
    }
    @Test fun choicesPersistIndependently() {
        for (access in listOf("none", "selected", "all")) {
            val p = Preferences(fileAccess = access, quickCreateKind = "canvas")
            val restored = Preferences.fromJson(p.toJson())
            assertEquals(access, restored.fileAccess)
            assertEquals("canvas", restored.quickCreateKind)
        }
    }
    @Test fun backupsCannotRestoreOrElevateDeviceFilePermissions() {
        val current = Settings(prefs = Preferences(fileAccess = "none")).toJson()
        val incoming = Settings(prefs = Preferences(fileAccess = "all", quickCreateKind = "canvas")).toJson()
        assertFalse(SettingsBackup.portable(incoming).getJSONObject("prefs").has("file_access"))
        val merged = Settings.fromJson(SettingsBackup.merged(current, incoming))
        assertEquals("none", merged.prefs.fileAccess)
        assertEquals("canvas", merged.prefs.quickCreateKind)
    }
}
