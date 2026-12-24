package com.example.myfirebase.view.controllNavigasi

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myfirebase.view.DetailSiswaScreen
import com.example.myfirebase.view.EditSiswaScreen
import com.example.myfirebase.view.EntrySiswaScreen
import com.example.myfirebase.view.HomeScreen
import com.example.myfirebase.view.route.DestinasiDetail
import com.example.myfirebase.view.route.DestinasiEdit
import com.example.myfirebase.view.route.DestinasiEntry
import com.example.myfirebase.view.route.DestinasiHome

/* Durasi animasi pindah halaman (default NavHost 700ms terasa lambat) */
private const val DURASI_ANIMASI = 250

@Composable
fun DataSiswaApp(navController: NavHostController = rememberNavController(), modifier:
    Modifier = Modifier){
    HostNavigasi(navController = navController)
}

/* Kembali ke Home yang sudah ada di back stack, bukan membuat Home baru.
   Aman walau tombol ditekan berkali-kali. */
private fun NavHostController.kembaliKeHome() {
    popBackStack(DestinasiHome.route, inclusive = false)
}

@Composable
fun HostNavigasi(
    navController: NavHostController,
    modifier: Modifier = Modifier
){
    NavHost(
        navController = navController,
        startDestination = DestinasiHome.route,
        modifier = Modifier,
        enterTransition = {
            slideInHorizontally(tween(DURASI_ANIMASI)) { it / 4 } + fadeIn(tween(DURASI_ANIMASI))
        },
        exitTransition = { fadeOut(tween(DURASI_ANIMASI)) },
        popEnterTransition = { fadeIn(tween(DURASI_ANIMASI)) },
        popExitTransition = {
            slideOutHorizontally(tween(DURASI_ANIMASI)) { it / 4 } + fadeOut(tween(DURASI_ANIMASI))
        }
    ){
        composable(DestinasiHome.route) {
            HomeScreen(navigateToItemEntry = {
                navController.navigate(DestinasiEntry.route) { launchSingleTop = true }
            },
                navigateToItemUpdate = {
                    navController.navigate("${DestinasiDetail.route}/${it}") {
                        launchSingleTop = true
                    }
                })
        }
        composable(DestinasiEntry.route){
            EntrySiswaScreen(navigateBack = { navController.kembaliKeHome() })
        }
        composable(
            DestinasiDetail.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetail.itemIdArg) {
                type = NavType.StringType
            })
        ) {
            DetailSiswaScreen(
                navigateToEditItem = {
                    navController.navigate("${DestinasiEdit.route}/$it") { launchSingleTop = true }
                },
                navigateBack = { navController.kembaliKeHome() }
            )
        }
        composable(
            DestinasiEdit.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEdit.itemIdArg) {
                type = NavType.StringType
            })
        ) {
            EditSiswaScreen(
                navigateBack = { navController.kembaliKeHome() },
                onNavigateUp = { navController.navigateUp() }
            )
        }
    }
}
