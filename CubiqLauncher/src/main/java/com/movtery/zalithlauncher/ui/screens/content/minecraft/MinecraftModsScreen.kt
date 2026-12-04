/*
 * Cubiq Launcher
 * Minecraft PC Launcher Content & Mods Hub (Integrated Real Zalith Downloaders)
 */

package com.movtery.zalithlauncher.ui.screens.content.minecraft

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.ui.components.LiquidGlassCardTint
import com.movtery.zalithlauncher.ui.components.LiquidGlassSettings
import com.movtery.zalithlauncher.ui.components.liquidGlass
import androidx.compose.ui.graphics.Shape
import com.movtery.zalithlauncher.game.versioninfo.MinecraftVersion
import com.movtery.zalithlauncher.game.versioninfo.MinecraftVersions
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.movtery.zalithlauncher.ui.components.MinecraftButton
import com.movtery.zalithlauncher.ui.components.MinecraftButtonStyle
import com.movtery.zalithlauncher.ui.screens.content.navigateToDownload
import com.movtery.zalithlauncher.ui.theme.MinecraftFontFamily
import com.movtery.zalithlauncher.viewmodel.ScreenBackStackViewModel

data class ContentCategory(
    val title: String,
    val subtitle: String,
    val iconRes: Int,
    val badge: String,
    val onClick: () -> Unit
)

@Composable
fun MinecraftModsScreen(
    currentVersion: Version?,
    backStackViewModel: ScreenBackStackViewModel,
    navigateToVersions: (Version) -> Unit,
    onBackClick: () -> Unit
) {
    val installedVersions by VersionsManager.versions.collectAsStateWithLifecycle()
    val officialVersions by MinecraftVersions.allVersions.collectAsStateWithLifecycle()
    val latestReleases = officialVersions
        .filter { it.type == MinecraftVersion.Type.Release }
        .sortedDescending()
        .take(4)
    val context = androidx.compose.ui.platform.LocalContext.current
    val versionScope = rememberCoroutineScope()
    var versionsLoading by remember { mutableStateOf(false) }
    var versionsError by remember { mutableStateOf<String?>(null) }
    val reloadVersions: (Boolean) -> Unit = { force ->
        versionScope.launch {
            versionsLoading = true
            versionsError = null
            try {
                MinecraftVersions.refreshVersions(force = force)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                versionsError = "Could not load versions: ${e.message ?: "unknown error"}"
            } finally {
                versionsLoading = false
            }
        }
    }
    LaunchedEffect(Unit) { reloadVersions(false) }
    val categories = listOf(
        ContentCategory(
            title = "Modpacks",
            subtitle = "Browse & install CurseForge and Modrinth modpacks",
            iconRes = R.drawable.ic_package_2_outlined,
            badge = "Modrinth / CF",
            onClick = {
                backStackViewModel.navigateToDownload(backStackViewModel.downloadModPackScreen)
            }
        ),
        ContentCategory(
            title = "Mods",
            subtitle = "Search, download and auto-install Fabric & Forge mods",
            iconRes = R.drawable.ic_extension_outlined,
            badge = "Mods Hub",
            onClick = {
                backStackViewModel.navigateToDownload(backStackViewModel.downloadModScreen)
            }
        ),
        ContentCategory(
            title = "Shader Packs",
            subtitle = "Enhance visuals with Iris, BSL, Complementary & more",
            iconRes = R.drawable.ic_lightbulb,
            badge = "Shaders",
            onClick = {
                backStackViewModel.navigateToDownload(backStackViewModel.downloadShadersScreen)
            }
        ),
        ContentCategory(
            title = "Resource Packs",
            subtitle = "Transform block textures, models, fonts and UI sounds",
            iconRes = R.drawable.ic_format_paint_outlined,
            badge = "Textures",
            onClick = {
                backStackViewModel.navigateToDownload(backStackViewModel.downloadResourcePackScreen)
            }
        ),
        ContentCategory(
            title = "Worlds & Saves",
            subtitle = "Download adventure maps, survival worlds and creations",
            iconRes = R.drawable.ic_public,
            badge = "Maps",
            onClick = {
                backStackViewModel.navigateToDownload(backStackViewModel.downloadSavesScreen)
            }
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF141414))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .cardSurface(RoundedCornerShape(4.dp))
                .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CONTENT & MODS HUB",
                            color = Color.White,
                            fontFamily = MinecraftFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "Download modpacks, shaders, mods & resource packs directly from official repositories",
                            color = Color(0xFFAAAAAA),
                            fontFamily = MinecraftFontFamily,
                            fontSize = 11.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    MinecraftButton(
                        onClick = {
                            backStackViewModel.navigateToDownload(backStackViewModel.downloadModScreen)
                        },
                        style = MinecraftButtonStyle.GREEN,
                        text = "FULL BROWSER",
                        fontSize = 10.sp,
                        modifier = Modifier
                            .width(110.dp)
                            .height(34.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Installed versions, listed at the top (e.g. 26.3)
            Text(
                text = "VERSIONS",
                color = Color(0xFFAAAAAA),
                fontFamily = MinecraftFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (installedVersions.isEmpty()) {
                Text(
                    text = "No versions installed yet. Install one from Installations.",
                    color = Color(0xFFAAAAAA),
                    fontFamily = MinecraftFontFamily,
                    fontSize = 11.sp
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    installedVersions.forEach { version ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .cardSurface(RoundedCornerShape(3.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = version.getVersionName(),
                                    color = Color.White,
                                    fontFamily = MinecraftFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Installed",
                                    color = Color(0xFFAAAAAA),
                                    fontFamily = MinecraftFontFamily,
                                    fontSize = 10.5.sp
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            MinecraftButton(
                                onClick = { navigateToVersions(version) },
                                style = MinecraftButtonStyle.GREEN,
                                text = "MANAGE",
                                fontSize = 10.5.sp,
                                modifier = Modifier
                                    .width(84.dp)
                                    .height(32.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "AVAILABLE",
                color = Color(0xFFAAAAAA),
                fontFamily = MinecraftFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (latestReleases.isNotEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    latestReleases.forEach { official ->
                        val id = official.version.id
                        val alreadyInstalled = installedVersions.any { it.getVersionName() == id }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .cardSurface(RoundedCornerShape(3.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = id,
                                    color = Color.White,
                                    fontFamily = MinecraftFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Release",
                                    color = Color(0xFFAAAAAA),
                                    fontFamily = MinecraftFontFamily,
                                    fontSize = 10.5.sp
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            if (alreadyInstalled) {
                                Text(
                                    text = "INSTALLED",
                                    color = Color(0xFFAAAAAA),
                                    fontFamily = MinecraftFontFamily,
                                    fontSize = 10.5.sp
                                )
                            } else {
                                MinecraftButton(
                                    onClick = {
                                        InstallationDownloadManager.startInstallation(
                                            context = context,
                                            name = id,
                                            version = id,
                                            loader = "Vanilla",
                                            iconRes = R.drawable.img_old_grass_block
                                        )
                                    },
                                    style = MinecraftButtonStyle.GREEN,
                                    text = "INSTALL",
                                    fontSize = 10.5.sp,
                                    modifier = Modifier
                                        .width(84.dp)
                                        .height(32.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (versionsLoading) "Loading versions..." else (versionsError ?: "No versions loaded yet."),
                        color = Color(0xFFAAAAAA),
                        fontFamily = MinecraftFontFamily,
                        fontSize = 11.sp
                    )
                    if (!versionsLoading) {
                        MinecraftButton(
                            onClick = { reloadVersions(true) },
                            style = MinecraftButtonStyle.STONE,
                            text = "RETRY",
                            fontSize = 10.5.sp,
                            modifier = Modifier
                                .width(100.dp)
                                .height(32.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Current Version Manager Card (if version selected)
            if (currentVersion != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF1A241C))
                        .border(BorderStroke(1.dp, Color(0xFF3C8527)), RoundedCornerShape(4.dp))
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ACTIVE: ${currentVersion.getVersionName()}",
                                color = Color(0xFFFFFFFF),
                                fontFamily = MinecraftFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Manage installed mods, shaders, and configs for this version",
                                color = Color(0xFFCCCCCC),
                                fontFamily = MinecraftFontFamily,
                                fontSize = 10.5.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        MinecraftButton(
                            onClick = {
                                navigateToVersions(currentVersion)
                            },
                            style = MinecraftButtonStyle.GREEN,
                            text = "MANAGE",
                            fontSize = 10.5.sp,
                            modifier = Modifier
                                .width(84.dp)
                                .height(32.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
            }

            // Categories Section Title
            Text(
                text = "DOWNLOAD CATEGORIES",
                color = Color(0xFFAAAAAA),
                fontFamily = MinecraftFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Grid of categories
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { item ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .cardSurface(RoundedCornerShape(3.dp))
                            .clickable(onClick = item.onClick)
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Icon Box
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(Color(0xFF28282B))
                                    .border(BorderStroke(1.dp, Color(0xFF444444)), RoundedCornerShape(3.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(item.iconRes),
                                    contentDescription = item.title,
                                    tint = Color(0xFFFFFFFF),
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = item.title,
                                        color = Color.White,
                                        fontFamily = MinecraftFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(Color(0xFF2E382E))
                                            .padding(horizontal = 5.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = item.badge,
                                            color = Color(0xFFFFFFFF),
                                            fontFamily = MinecraftFontFamily,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(2.dp))

                                Text(
                                    text = item.subtitle,
                                    color = Color(0xFF888888),
                                    fontFamily = MinecraftFontFamily,
                                    fontSize = 10.5.sp
                                )
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            Icon(
                                painter = painterResource(R.drawable.ic_keyboard_arrow_right),
                                contentDescription = null,
                                tint = Color(0xFF666666),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

/** Card surface for the Mods page: liquid glass when it is on, otherwise the flat dark card. */
private fun Modifier.cardSurface(shape: Shape): Modifier =
    if (LiquidGlassSettings.enabled) {
        this.liquidGlass(shape, tint = LiquidGlassCardTint)
    } else {
        this.clip(shape)
            .background(Color(0xFF1E1E20))
            .border(BorderStroke(1.dp, Color(0xFF333333)), shape)
    }
