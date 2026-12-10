package dev.hostapp.mobile.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import dev.hostapp.mobile.core.auth.Role
import dev.hostapp.mobile.core.auth.UserProfile
import dev.hostapp.mobile.feature.main.MainTabsRoute
import dev.hostapp.mobile.feature.requests.ui.detail.RequestDetailRoute
import dev.hostapp.mobile.feature.requests.ui.form.RequestFormRoute
import dev.hostapp.mobile.feature.servers.ui.detail.SERVER_DETAIL_ID_ARG
import dev.hostapp.mobile.feature.servers.ui.detail.ServerDetailRoute

/**
 * Граф после входа: вкладки (заявки, серверы, аналитика, профиль) и поверх них —
 * детали и формы. Вкладки остаются стартовой точкой, поэтому возврат из любого
 * вложенного экрана сохраняет выбранную вкладку и состояние списков.
 *
 * Ключи `*Refresh` увеличиваются после изменений: `MainTabsRoute` видит новый ключ
 * и перезагружает соответствующий список; `notice` — текст одноразового Snackbar.
 */
@Composable
fun MainNavHost(user: UserProfile, onLogout: () -> Unit) {
    val navController = rememberNavController()
    var requestsRefresh by rememberSaveable { mutableStateOf(0L) }
    var serversRefresh by rememberSaveable { mutableStateOf(0L) }
    var detailRefresh by rememberSaveable { mutableStateOf(0L) }
    var notice by rememberSaveable { mutableStateOf<String?>(null) }

    NavHost(navController = navController, startDestination = Routes.REQUESTS) {
        composable(Routes.REQUESTS) {
            MainTabsRoute(
                user = user,
                onLogout = onLogout,
                onOpenRequest = { requestId ->
                    // Новый экран загрузит карточку сам; ключ перечитывания нужен только
                    // для возврата из формы редактирования в уже открытую карточку.
                    detailRefresh = 0
                    navController.navigate(Routes.requestDetail(requestId))
                },
                onCreateRequest = { navController.navigate(Routes.REQUEST_CREATE) },
                onOpenServer = { serverId -> navController.navigate(Routes.serverDetail(serverId)) },
                requestsRefreshKey = requestsRefresh,
                serversRefreshKey = serversRefresh,
                notice = notice,
                onNoticeShown = { notice = null },
            )
        }

        composable(
            route = Routes.REQUEST_DETAIL,
            arguments = listOf(navArgument(Routes.ARG_REQUEST_ID) { type = NavType.StringType }),
        ) { entry ->
            RequestDetailRoute(
                requestId = entry.arguments?.getString(Routes.ARG_REQUEST_ID).orEmpty(),
                // SET_STATUS в API доступен только ADMIN; остальные правила проверяет бэкенд.
                canManageStatus = user.roles.contains(Role.ADMIN),
                refreshKey = detailRefresh,
                onBack = { navController.popBackStack() },
                onEdit = { request -> navController.navigate(Routes.requestEdit(request.id)) },
                onChanged = { requestsRefresh += 1 },
                onDeleted = {
                    // Экран закрывается сразу, поэтому сообщение показываем уже в списке.
                    requestsRefresh += 1
                    notice = "Заявка удалена навсегда"
                    navController.popBackStack()
                },
            )
        }

        composable(Routes.REQUEST_CREATE) {
            RequestFormRoute(
                onBack = { navController.popBackStack() },
                onSaved = {
                    requestsRefresh += 1
                    notice = "Заявка создана"
                    navController.popBackStack()
                },
            )
        }

        composable(
            route = Routes.REQUEST_EDIT,
            arguments = listOf(navArgument(Routes.ARG_REQUEST_ID) { type = NavType.StringType }),
        ) { entry ->
            RequestFormRoute(
                requestId = entry.arguments?.getString(Routes.ARG_REQUEST_ID).orEmpty(),
                onBack = { navController.popBackStack() },
                onSaved = {
                    // Возвращаемся в карточку и просим её перечитать; список обновится при выходе.
                    requestsRefresh += 1
                    detailRefresh += 1
                    navController.popBackStack()
                },
            )
        }

        composable(
            route = Routes.SERVER_DETAIL,
            arguments = listOf(navArgument(SERVER_DETAIL_ID_ARG) { type = NavType.StringType }),
        ) {
            ServerDetailRoute(
                onBack = { navController.popBackStack() },
                onUpdated = { serversRefresh += 1 },
                onDeleted = {
                    serversRefresh += 1
                    notice = "Сервер удалён"
                    navController.popBackStack()
                },
            )
        }
    }
}
