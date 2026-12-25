package com.banku.ioslauncher.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.banku.ioslauncher.model.AppInfo
import com.banku.ioslauncher.model.NotificationItem
import com.banku.ioslauncher.system.PermissionStatus
import com.banku.ioslauncher.ui.components.AppLibraryPage
import com.banku.ioslauncher.ui.components.ControlCenterOverlay
import com.banku.ioslauncher.ui.components.IosHomeWidgetsRow
import com.banku.ioslauncher.ui.components.IosLockScreenOverlay
import com.banku.ioslauncher.ui.components.IosStatusBar
import com.banku.ioslauncher.ui.components.IosWallpaperBackground
import com.banku.ioslauncher.ui.components.PermissionSetupSheet
import com.banku.ioslauncher.ui.components.SpotlightSearchOverlay
import com.banku.ioslauncher.ui.theme.IosBlue

@Composable
fun LauncherScreen(
    allApps: List<AppInfo>,
    dockApps: List<AppInfo>,
    notifications: List<NotificationItem>,
    permissionStatus: PermissionStatus,
    wallpaperIndex: Int,
    dynamicIslandOverlayEnabled: Boolean,
    showPermissionSheet: Boolean,
    onDismissPermissionSheet: () -> Unit,
    onOpenPermissionSheet: () -> Unit,
    onToggleDynamicIslandOverlay: (Boolean) -> Unit,
    onRequestRuntimePermissions: () -> Unit,
    onCycleWallpaper: () -> Unit,
    onLaunchApp: (AppInfo) -> Unit,
    onUninstallApp: (AppInfo) -> Unit
) {
    var showControlCenter by remember { mutableStateOf(false) }
    var showSpotlight by remember { mutableStateOf(false) }
    var showLockScreen by remember { mutableStateOf(false) }
    var jiggleMode by remember { mutableStateOf(false) }

    // Exclude dock apps from home pages so icons aren't duplicated
    val dockPackages = remember(dockApps) { dockApps.map { it.packageName }.toSet() }
    val gridApps = remember(allApps, dockPackages) {
        allApps.filterNot { it.packageName in dockPackages }
    }

    // Page 0 has widgets (12 apps), subsequent pages hold 20 apps each
    val homePages = remember(gridApps) {
        val pages = mutableListOf<List<AppInfo>>()
        val firstPageCount = 12
        pages.add(gridApps.take(firstPageCount))
        val remaining = gridApps.drop(firstPageCount)
        if (remaining.isNotEmpty()) {
            pages.addAll(remaining.chunked(20))
        }
        pages
    }

    // Total pages = homePages + 1 App Library page at the end
    val totalPageCount = homePages.size + 1
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { totalPageCount })
    val isAppLibraryPage = pagerState.currentPage == homePages.size

    val infiniteTransition = rememberInfiniteTransition(label = "jiggle")
    val jiggleAngle by infiniteTransition.animateFloat(
        initialValue = -2.2f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 120),
            repeatMode = RepeatMode.Reverse
        ),
        label = "jiggleAngle"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                var totalDrag = 0f
                var startX = 0f
                detectVerticalDragGestures(
                    onDragStart = { offset ->
                        totalDrag = 0f
                        startX = offset.x
                    },
                    onVerticalDrag = { _, dragAmount ->
                        totalDrag += dragAmount
                    },
                    onDragEnd = {
                        if (totalDrag > 75f) {
                            if (startX > size.width * 0.55f) {
                                com.banku.ioslauncher.system.IosAccessibilityService.instance?.dismissNotificationShade()
                                showControlCenter = true
                            } else {
                                showSpotlight = true
                            }
                        }
                    }
                )
            }
    ) {
        IosWallpaperBackground(wallpaperIndex = wallpaperIndex)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 8.dp)
                .navigationBarsPadding()
        ) {
            // Top iOS Status Bar + Dynamic Island Pill
            IosStatusBar(
                latestNotification = notifications.firstOrNull(),
                onOpenControlCenter = { showControlCenter = true },
                onOpenLockScreen = { showLockScreen = true },
                onTapDynamicIsland = { showControlCenter = true }
            )

            // Jiggle Mode Top Bar
            if (jiggleMode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = "Done",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.28f))
                            .clickable { jiggleMode = false }
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }

            // Horizontal Sliding iOS Pages + App Library
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { pageIndex ->
                if (pageIndex < homePages.size) {
                    val pageApps = homePages[pageIndex]
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (pageIndex == 0) {
                            IosHomeWidgetsRow(
                                grantedPermissions = permissionStatus.grantedCount,
                                totalPermissions = permissionStatus.totalCount,
                                onOpenPermissions = onOpenPermissionSheet,
                                onCycleWallpaper = onCycleWallpaper
                            )
                        }

                        val rows = pageApps.chunked(4)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            rows.forEach { rowApps ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    for (slot in 0..3) {
                                        val app = rowApps.getOrNull(slot)
                                        Box(
                                            modifier = Modifier.weight(1f),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (app != null) {
                                                IosAppIconTile(
                                                    app = app,
                                                    showLabel = true,
                                                    jiggleMode = jiggleMode,
                                                    jiggleRotation = if (slot % 2 == 0) jiggleAngle else -jiggleAngle,
                                                    onClick = {
                                                        if (jiggleMode) {
                                                            jiggleMode = false
                                                        } else {
                                                            onLaunchApp(app)
                                                        }
                                                    },
                                                    onLongClick = { jiggleMode = !jiggleMode },
                                                    onRemoveClick = { onUninstallApp(app) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    AppLibraryPage(
                        apps = allApps,
                        onLaunchApp = onLaunchApp,
                        onOpenSearch = { showSpotlight = true }
                    )
                }
            }

            // Bottom Area: Search / Page Indicator Pill + Frosted Glass iOS Dock
            if (!isAppLibraryPage) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // iOS Search Pill & Page Dots
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.2f))
                            .border(0.5.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                            .clickable { showSpotlight = true }
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Search",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        repeat(totalPageCount) { idx ->
                            val selected = idx == pagerState.currentPage
                            Box(
                                modifier = Modifier
                                    .size(if (selected) 7.dp else 5.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) Color.White else Color.White.copy(alpha = 0.45f)
                                    )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // iOS Frosted Glass Dock
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
                            .clip(RoundedCornerShape(30.dp))
                            .background(Color(0x4DFFFFFF))
                            .border(0.75.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(30.dp))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        dockApps.forEachIndexed { idx, app ->
                            IosAppIconTile(
                                app = app,
                                showLabel = false,
                                jiggleMode = jiggleMode,
                                jiggleRotation = if (idx % 2 == 0) jiggleAngle else -jiggleAngle,
                                onClick = {
                                    if (jiggleMode) jiggleMode = false else onLaunchApp(app)
                                },
                                onLongClick = { jiggleMode = !jiggleMode },
                                onRemoveClick = { onUninstallApp(app) }
                            )
                        }
                    }
                }
            }
        }

        // Control Center Overlay
        AnimatedVisibility(
            visible = showControlCenter,
            enter = fadeIn(tween(180)) + slideInVertically(tween(220)) { -it / 4 },
            exit = fadeOut(tween(160)) + slideOutVertically(tween(180)) { -it / 4 }
        ) {
            ControlCenterOverlay(
                onDismiss = { showControlCenter = false },
                onOpenPermissions = {
                    showControlCenter = false
                    onOpenPermissionSheet()
                }
            )
        }

        // Spotlight Search Overlay
        AnimatedVisibility(
            visible = showSpotlight,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(150))
        ) {
            SpotlightSearchOverlay(
                apps = allApps,
                onLaunchApp = onLaunchApp,
                onDismiss = { showSpotlight = false }
            )
        }

        // iOS Lock Screen Overlay
        AnimatedVisibility(
            visible = showLockScreen,
            enter = fadeIn(tween(200)),
            exit = fadeOut(tween(200)) + slideOutVertically(tween(220)) { -it }
        ) {
            IosLockScreenOverlay(
                wallpaperIndex = wallpaperIndex,
                notifications = notifications,
                onUnlock = { showLockScreen = false }
            )
        }

        // Guided All-Permissions Setup Sheet
        AnimatedVisibility(
            visible = showPermissionSheet,
            enter = fadeIn(tween(200)) + slideInVertically(tween(240)) { it / 3 },
            exit = fadeOut(tween(180)) + slideOutVertically(tween(200)) { it / 3 }
        ) {
            PermissionSetupSheet(
                status = permissionStatus,
                dynamicIslandOverlayEnabled = dynamicIslandOverlayEnabled,
                onToggleDynamicIslandOverlay = onToggleDynamicIslandOverlay,
                onRequestRuntimePermissions = onRequestRuntimePermissions,
                onDismiss = onDismissPermissionSheet
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun IosAppIconTile(
    app: AppInfo,
    showLabel: Boolean,
    jiggleMode: Boolean,
    jiggleRotation: Float,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onRemoveClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(74.dp)
            .graphicsLayer {
                rotationZ = if (jiggleMode) jiggleRotation else 0f
            }
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
    ) {
        Box(contentAlignment = Alignment.TopStart) {
            // iOS Squircle Icon Mask
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .shadow(6.dp, RoundedCornerShape(16.dp), clip = false)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.14f))
                    .border(0.5.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (app.icon != null) {
                    Image(
                        bitmap = app.icon,
                        contentDescription = app.label,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Apps,
                        contentDescription = app.label,
                        tint = IosBlue,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            if (jiggleMode) {
                Box(
                    modifier = Modifier
                        .offset(x = (-5).dp, y = (-5).dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color(0xDDFFFFFF))
                        .clickable { onRemoveClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Uninstall",
                        tint = Color.Black,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = app.label,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
