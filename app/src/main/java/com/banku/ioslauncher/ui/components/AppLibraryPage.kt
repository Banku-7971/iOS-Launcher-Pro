package com.banku.ioslauncher.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.banku.ioslauncher.model.AppCategory
import com.banku.ioslauncher.model.AppInfo

@Composable
fun AppLibraryPage(
    apps: List<AppInfo>,
    onLaunchApp: (AppInfo) -> Unit,
    onOpenSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val grouped = remember(apps) {
        AppCategory.entries
            .map { cat -> cat to apps.filter { it.category == cat } }
            .filter { it.second.isNotEmpty() }
    }

    var expandedCategory by remember { mutableStateOf<Pair<AppCategory, List<AppInfo>>?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            // Authentic iOS App Library Search Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0x3DFFFFFF))
                    .border(0.6.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(14.dp))
                    .clickable { onOpenSearch() }
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search",
                    tint = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = "App Library",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Normal
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(bottom = 48.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(grouped, key = { it.first.name }) { pair ->
                    val (category, categoryApps) = pair
                    val topThree = categoryApps.take(3)
                    val overflow = categoryApps.drop(3)

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(30.dp))
                                .background(Color(0x38FFFFFF))
                                .border(0.75.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(30.dp))
                                .clickable { expandedCategory = pair }
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Row 1: Slot 0 & Slot 1
                            Row(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                LibraryIconSlot(
                                    app = topThree.getOrNull(0),
                                    modifier = Modifier.weight(1f).fillMaxSize(),
                                    onLaunchApp = onLaunchApp
                                )
                                LibraryIconSlot(
                                    app = topThree.getOrNull(1),
                                    modifier = Modifier.weight(1f).fillMaxSize(),
                                    onLaunchApp = onLaunchApp
                                )
                            }

                            // Row 2: Slot 2 & (Slot 3 or 2x2 Mini-Cluster)
                            Row(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                LibraryIconSlot(
                                    app = topThree.getOrNull(2),
                                    modifier = Modifier.weight(1f).fillMaxSize(),
                                    onLaunchApp = onLaunchApp
                                )

                                if (overflow.size <= 1) {
                                    LibraryIconSlot(
                                        app = overflow.firstOrNull(),
                                        modifier = Modifier.weight(1f).fillMaxSize(),
                                        onLaunchApp = onLaunchApp
                                    )
                                } else {
                                    // Authentic iOS 4th-slot 2x2 mini-icon cluster
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxSize()
                                            .clickable { expandedCategory = pair }
                                            .padding(2.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        for (r in 0..1) {
                                            Row(
                                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                for (c in 0..1) {
                                                    val miniApp = overflow.getOrNull(r * 2 + c)
                                                    Box(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .fillMaxSize()
                                                            .clip(RoundedCornerShape(percent = 24))
                                                    ) {
                                                        if (miniApp != null) {
                                                            AppIconContent(app = miniApp)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(7.dp))
                        Text(
                            text = category.title,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Expanded iOS Category Folder Modal
        AnimatedVisibility(
            visible = expandedCategory != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            expandedCategory?.let { (cat, catApps) ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xCC000000))
                        .clickable { expandedCategory = null }
                        .padding(horizontal = 24.dp, vertical = 64.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = false) {},
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = cat.title,
                            color = Color.White,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(bottom = 20.dp)
                        )
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            contentPadding = PaddingValues(18.dp),
                            verticalArrangement = Arrangement.spacedBy(18.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(32.dp))
                                .background(Color(0x44FFFFFF))
                                .border(0.75.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(32.dp))
                        ) {
                            items(catApps, key = { "${it.packageName}/${it.activityName}" }) { app ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.clickable {
                                        expandedCategory = null
                                        onLaunchApp(app)
                                    }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(RoundedCornerShape(percent = 23))
                                    ) {
                                        AppIconContent(app = app)
                                    }
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Text(
                                        text = app.label,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LibraryIconSlot(
    app: AppInfo?,
    modifier: Modifier = Modifier,
    onLaunchApp: (AppInfo) -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(percent = 23))
            .clickable(enabled = app != null) { app?.let(onLaunchApp) },
        contentAlignment = Alignment.Center
    ) {
        if (app != null) {
            AppIconContent(app = app)
        }
    }
}

@Composable
fun AppIconContent(app: AppInfo, modifier: Modifier = Modifier) {
    val coreType = remember(app.packageName, app.label) { matchIosCoreIcon(app) }
    if (coreType != null) {
        IosStyledCoreIcon(type = coreType, modifier = modifier.fillMaxSize())
    } else if (app.icon != null) {
        Image(
            bitmap = app.icon,
            contentDescription = app.label,
            modifier = modifier.fillMaxSize()
        )
    } else {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color(0xFF2C2C2E)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Apps,
                contentDescription = app.label,
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}
