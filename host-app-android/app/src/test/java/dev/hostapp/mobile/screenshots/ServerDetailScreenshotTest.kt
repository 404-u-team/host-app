package dev.hostapp.mobile.screenshots

import dev.hostapp.mobile.feature.servers.domain.Server
import dev.hostapp.mobile.feature.servers.ui.detail.ServerDetailMode
import dev.hostapp.mobile.feature.servers.ui.detail.ServerDetailScreen
import dev.hostapp.mobile.feature.servers.ui.detail.ServerDetailUiState
import dev.hostapp.mobile.feature.servers.ui.detail.ServerFormState
import org.junit.Test

class ServerDetailScreenshotTest : ScreenshotTestBase() {

    private val server = Server(
        id = "srv-1",
        hostname = "web-01",
        os = "Ubuntu 22.04 LTS",
        ipv4Addresses = listOf("10.20.4.13", "10.20.4.14"),
        ipv6Addresses = listOf("fe80::1", "2001:db8::42"),
        cpuCores = 8,
        ramGb = 32,
        diskGb = 500,
        createdAt = "2026-01-12T08:00:00Z",
        updatedAt = "2026-01-13T09:30:00Z",
    )

    @Test fun read() = shot("server-detail") {
        ServerDetailScreen(
            state = ServerDetailUiState(mode = ServerDetailMode.READ, server = server, canManage = true),
            onBack = {},
            onRetry = {},
            onEdit = {},
            onCancelEdit = {},
            onHostnameChange = {},
            onIpv4Change = {},
            onIpv6Change = {},
            onCpuChange = {},
            onRamChange = {},
            onDiskChange = {},
            onSave = {},
            onDeleteClick = {},
            onDeleteDismiss = {},
            onDeleteConfirm = {},
            onMessageShown = {},
        )
    }

    @Test fun edit() = shot("server-detail-edit") {
        ServerDetailScreen(
            state = ServerDetailUiState(
                mode = ServerDetailMode.EDIT,
                server = server,
                form = ServerFormState.from(server),
                canManage = true,
            ),
            onBack = {},
            onRetry = {},
            onEdit = {},
            onCancelEdit = {},
            onHostnameChange = {},
            onIpv4Change = {},
            onIpv6Change = {},
            onCpuChange = {},
            onRamChange = {},
            onDiskChange = {},
            onSave = {},
            onDeleteClick = {},
            onDeleteDismiss = {},
            onDeleteConfirm = {},
            onMessageShown = {},
        )
    }
}
