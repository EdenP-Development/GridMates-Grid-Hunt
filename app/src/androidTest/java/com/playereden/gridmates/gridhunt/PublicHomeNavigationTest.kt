package com.playereden.gridmates.gridhunt

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.playereden.gridhunt.core.*
import org.junit.Rule
import org.junit.Test

class PublicHomeNavigationTest {
    @get:Rule val compose = createComposeRule()

    @Test fun publicHomeUsesOneAtlasEntryAndPreservesResumeAndAcademyOrigin() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        fun prefs(name: String) = context.getSharedPreferences(name, Context.MODE_PRIVATE)
        val first = prefs(WoodlandExpedition.saveName)
        val second = prefs(WoodlandSupplyExpedition.saveName)
        val third = prefs(WoodlandReturnExpedition.saveName)
        val academy = prefs(ExplorerAcademy.saveName)
        val stores = listOf(first, second, third, academy,
            prefs("gridhunt_campaign_earned_v1"), prefs("gridhunt_world_selection_v1"),
            prefs("gridhunt_visual_lab_v1"), prefs("gridhunt_ui_preferences"), prefs("gridhunt_music_v1"))
        val originals = stores.map { it.all.toMap() }
        fun restore(store: SharedPreferences, snapshot: Map<String, *>) {
            val edit = store.edit().clear()
            snapshot.forEach { (k,v) ->
                when(v) {
                    is Boolean -> edit.putBoolean(k,v)
                    is Int -> edit.putInt(k,v)
                    is Long -> edit.putLong(k,v)
                    is Float -> edit.putFloat(k,v)
                    is String -> edit.putString(k,v)
                    is Set<*> -> edit.putStringSet(k,v.filterIsInstance<String>().toSet())
                }
            }
            check(edit.commit())
        }
        fun click(tag: String) = compose.onNodeWithTag(tag).performScrollTo().performClick()
        lateinit var music: GridHuntMusic
        val visible = androidx.compose.runtime.mutableStateOf(true)
        try {
            stores.forEach { check(it.edit().clear().commit()) }
            check(first.edit().putInt("step",4).commit())
            check(second.edit().putInt("step",1).commit())
            check(academy.edit()
                .putStringSet("earned",ExplorerAcademy.exercises.map { it.id }.toSet())
                .putStringSet("graduation",ExplorerAcademy.graduation.map { it.id }.toSet())
                .putStringSet("qualifications",setOf(ExplorerAcademy.qualificationId)).commit())
            InstrumentationRegistry.getInstrumentation().runOnMainSync { music = GridHuntMusic(context) }
            compose.setContent {
                if (visible.value) GridHuntScreen(music, allowQaRoutes = false)
            }
            compose.onNodeWithTag("openAtlas").assertDoesNotExist()
            compose.onNodeWithTag("openAdventure").assertExists()
            compose.onNodeWithTag("resumeAdventure").assertExists()
            click("openAdventure")
            compose.onNodeWithTag("explorerAtlas").assertExists()
            compose.onNodeWithTag("classicAdventure").assertDoesNotExist()
            val world = PublishedWorlds.selection.destinations.single()
            click("atlasOpen_"+world.world.id)
            compose.onNodeWithTag("regionGameplayHub").assertExists()
            click("regionBack")
            click("atlasBack")
            click("resumeAdventure")
            compose.onNodeWithText("The Lost Supplies").assertExists()
            compose.onNodeWithTag("mixedProgress").assertTextEquals("1 of 4 clues solved")
            compose.onNodeWithTag("mixedHome").performClick()
            compose.onNodeWithTag("explorerAtlas").assertExists()
            click("atlasBack")
            click("openAcademy")
            click("academyContinueSchool")
            click("academyExploreAdventure")
            compose.onNodeWithTag("explorerAtlas").assertExists()
            click("atlasBack")
            compose.onNodeWithTag("academyHome").assertExists()
            compose.onNodeWithTag("academyQualification").assertExists()
            check(first.getInt("step",0) == 4)
            check(second.getInt("step",0) == 1)
            check(third.getInt("step",0) == 0)
        } finally {
            compose.runOnIdle { visible.value = false; music.close() }
            stores.zip(originals).forEach { (store,snapshot) -> restore(store,snapshot) }
        }
    }
}
