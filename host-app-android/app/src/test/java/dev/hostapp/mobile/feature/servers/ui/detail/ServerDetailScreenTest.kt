package dev.hostapp.mobile.feature.servers.ui.detail

import android.app.Application
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.hostapp.mobile.core.ui.error.ErrorBanner
import dev.hostapp.mobile.core.ui.theme.PearlTheme
import dev.hostapp.mobile.feature.servers.domain.Server
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h891dp-xxhdpi")
class ServerDetailScreenTest {

    @get:Rule val composeRule = createComposeRule()

    private val server = Server(
        id = "srv-1",
        hostname = "web-01",
        os = "Ubuntu 22.04",
        ipv4Addresses = listOf("10.20.4.13"),
        ipv6Addresses = listOf("fe80::1"),
        cpuCores = 8,
        ramGb = 32,
        diskGb = 500,
        createdAt = "2026-01-12T08:00:00Z",
        updatedAt = "2026-01-13T09:30:00Z",
    )

    private fun setContent(
        state: ServerDetailUiState,
        onSave: () -> Unit = {},
        onCancelEdit: () -> Unit = {},
        onDeleteClick: () -> Unit = {},
        onDeleteConfirm: () -> Unit = {},
        onRetry: () -> Unit = {},
    ) {
        composeRule.setContent {
            PearlTheme {
                ServerDetailScreen(
                    state = state,
                    onBack = {},
                    onRetry = onRetry,
                    onEdit = {},
                    onCancelEdit = onCancelEdit,
                    onHostnameChange = {},
                    onIpv4Change = {},
                    onIpv6Change = {},
                    onCpuChange = {},
                    onRamChange = {},
                    onDiskChange = {},
                    onSave = onSave,
                    onDeleteClick = onDeleteClick,
                    onDeleteDismiss = {},
                    onDeleteConfirm = onDeleteConfirm,
                    onMessageShown = {},
                )
            }
        }
    }

    @Test fun `чтение показывает hostname ОС адреса и действия админа`() {
        setContent(ServerDetailUiState(mode = ServerDetailMode.READ, server = server, canManage = true))

        composeRule.onNodeWithText("web-01").assertExists()
        composeRule.onNodeWithText("Ubuntu 22.04").assertExists()
        composeRule.onNodeWithText("IPv4".uppercase()).assertExists()
        composeRule.onNodeWithContentDescription("10.20.4.13, Копировать").assertExists()
        composeRule.onNodeWithText("Редактировать").assertExists()
        composeRule.onNodeWithText("Удалить").assertExists()
    }

    @Test fun `просмотр без прав не показывает редактирование и удаление`() {
        setContent(ServerDetailUiState(mode = ServerDetailMode.READ, server = server, canManage = false))

        composeRule.onNodeWithText("web-01").assertExists()
        composeRule.onNodeWithText("Редактировать").assertDoesNotExist()
        composeRule.onNodeWithText("Удалить").assertDoesNotExist()
    }

    @Test fun `правка вызывает сохранение и отмену`() {
        var saved = 0
        var cancelled = 0
        setContent(
            state = ServerDetailUiState(
                mode = ServerDetailMode.EDIT,
                server = server,
                form = ServerFormState.from(server),
                canManage = true,
            ),
            onSave = { saved++ },
            onCancelEdit = { cancelled++ },
        )

        composeRule.onNodeWithText("Сохранить").performClick()
        composeRule.onNodeWithText("Отмена").performClick()

        assertEquals(1, saved)
        assertEquals(1, cancelled)
    }

    @Test fun `диалог удаления предупреждает о связанных заявках`() {
        var confirmed = 0
        setContent(
            state = ServerDetailUiState(
                mode = ServerDetailMode.READ,
                server = server,
                canManage = false,
                deleteDialogVisible = true,
            ),
            onDeleteConfirm = { confirmed++ },
        )

        composeRule.onNodeWithText("Удалить сервер?").assertExists()
        composeRule.onNodeWithText(
            "Сервер web-01 и все связанные заявки будут удалены безвозвратно. Это действие нельзя отменить.",
        ).assertExists()
        composeRule.onNodeWithText("Удалить").performClick()
        assertEquals(1, confirmed)
    }

    @Test fun `404 показывает возврат к списку`() {
        setContent(
            ServerDetailUiState(
                mode = ServerDetailMode.ERROR,
                notFound = true,
                banner = ErrorBanner("Сервер не найден", "Возможно, его удалили."),
            ),
        )

        composeRule.onNodeWithText("К списку").assertExists()
        composeRule.onNodeWithText("Повторить").assertDoesNotExist()
    }
}
