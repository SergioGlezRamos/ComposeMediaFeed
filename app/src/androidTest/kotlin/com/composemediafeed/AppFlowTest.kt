package com.composemediafeed

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.accessibility.enableAccessibilityChecks
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Recorridos completos sobre la app real, con su base de datos y su reproductor. */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class AppFlowTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private val currentLike = hasContentDescription("Me gusta") and SemanticsMatcher.keyIsDefined(SemanticsProperties.ToggleableState)

    @Test
    fun likingAVideoTogglesItsState() {
        waitFor(currentLike)
        val like = rule.onAllNodes(currentLike).onFirst()
        like.assertIsOff().performClick()
        rule.waitUntilAtLeastOneExists(currentLike and isOnMatcher, TIMEOUT)
        like.assertIsOn().performClick()
        rule.waitUntilDoesNotExist(currentLike and isOnMatcher, TIMEOUT)
    }

    @Test
    fun commentCanBeWrittenAndDeleted() {
        waitFor(hasContentDescription("Comentarios"))
        rule.onAllNodes(hasContentDescription("Comentarios")).onFirst().performClick()
        waitFor(hasSetTextAction())
        rule.onNode(hasSetTextAction()).performTextInput("Comentario de prueba")
        rule.onNodeWithContentDescription("Enviar comentario").performClick()
        waitFor(hasContentDescription("Borrar comentario"))
        rule.onNodeWithText("Comentario de prueba").assertIsDisplayed()
        rule.onNodeWithContentDescription("Borrar comentario").performClick()
        rule.waitUntilDoesNotExist(hasText("Comentario de prueba"), TIMEOUT)
    }

    @Test
    fun followingACreatorFillsTheFollowingFeed() {
        openTab("Amigos")
        waitFor(hasSetTextAction())
        rule.onNode(hasSetTextAction()).performTextInput("ines")
        rule.waitUntilExactlyOneExists(hasText("Seguir"), TIMEOUT)
        rule.onNodeWithText("Seguir").performClick()
        waitFor(hasText("Siguiendo"))
        openTab("Inicio")
        waitFor(hasText("Para ti"))
        rule.onNode(hasText("Siguiendo") and hasRole(Role.Tab)).performClick()
        waitFor(hasText("@inescodifica"))
    }

    @Test
    fun signInValidatesAndShowsTheProfile() {
        openTab("Perfil")
        waitFor(hasText("Iniciar sesión"))
        rule.onNodeWithText("Iniciar sesión").performClick()
        waitFor(hasText("Continuar"))
        rule.onNodeWithText("Continuar").performClick()
        waitFor(hasText("Escribe un correo válido, como ana@correo.es."))
        rule.onNode(hasSetTextAction() and hasText("Correo electrónico")).performTextInput("ana@correo.es")
        rule.onNode(hasSetTextAction() and hasText("Contraseña")).performTextInput("prueba1234")
        rule.onNodeWithText("Continuar").performClick()
        waitFor(hasText("@ana"))
    }

    @Test
    fun mainScreensPassAccessibilityChecks() {
        waitFor(hasText("Amigos"))
        rule.enableAccessibilityChecks()
        openTab("Amigos")
        waitFor(hasText("Seguir"))
        openTab("Bandeja")
        waitFor(hasText("Seguir también"))
        openTab("Perfil")
        waitFor(hasContentDescription("Ajustes"))
        rule.onNodeWithContentDescription("Ajustes").performClick()
        waitFor(hasText("Como el sistema"))
        rule.onNodeWithText("Como el sistema").assertIsSelected().performClick()
    }

    private val isOnMatcher = androidx.compose.ui.test.isOn()

    private fun hasRole(role: Role) = SemanticsMatcher.expectValue(SemanticsProperties.Role, role)

    private fun openTab(label: String) {
        waitFor(hasText(label))
        rule.onNode(hasText(label) and hasRole(Role.Tab)).performClick()
    }

    private fun waitFor(matcher: SemanticsMatcher) = rule.waitUntilAtLeastOneExists(matcher, TIMEOUT)

    private companion object {
        const val TIMEOUT = 15_000L
    }
}
