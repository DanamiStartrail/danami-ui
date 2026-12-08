package com.danami.ui.ui.screen

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.danami.ui.data.AppRepository
import com.danami.ui.data.PreferencesRepository
import com.danami.ui.model.ALL_APPS_CATEGORY
import com.danami.ui.model.AppItem
import com.danami.ui.model.UiPrefs
import com.danami.ui.ui.components.AnimationSettingsDialog
import com.danami.ui.ui.components.CategoryEditDialog
import com.danami.ui.ui.components.CategoryManagerDialog
import com.danami.ui.ui.components.ClockHeader
import com.danami.ui.ui.components.CommandMenuDialog
import com.danami.ui.ui.components.SearchBarSection
import com.danami.ui.ui.components.ThemeSettingsDialog
import com.danami.ui.ui.components.TriDockBar
import com.danami.ui.ui.components.UiSettingsDialog
import com.danami.ui.ui.components.WallpaperSettingsDialog
import com.danami.ui.ui.theme.BackgroundDark
import com.danami.ui.ui.theme.DanamiTheme
import com.danami.ui.ui.theme.TextAppItem
import com.danami.ui.ui.theme.TextCategory
import com.danami.ui.ui.theme.TextMuted
import com.danami.ui.ui.theme.TextSubtle
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LauncherHomeScreen(isHomeLauncher: Boolean = true) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }
    val allApps = remember { AppRepository.loadInstalledApps(context) }

    var uiPrefs by remember { mutableStateOf(PreferencesRepository.loadUiPrefs(context)) }
    var categories by remember { mutableStateOf(PreferencesRepository.loadCategories(context)) }
    var customAssignments by remember {
        mutableStateOf(PreferencesRepository.loadCustomAssignments(context, categories))
    }

    var searchMode by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var appBeingEdited by remember { mutableStateOf<AppItem?>(null) }

    var isCommandMenuOpen by remember { mutableStateOf(false) }
    var isUiSettingsOpen by remember { mutableStateOf(false) }
    var isThemeDialogOpen by remember { mutableStateOf(false) }
    var isAnimationDialogOpen by remember { mutableStateOf(false) }
    var isWallpaperDialogOpen by remember { mutableStateOf(false) }
    var isCategoryManagerOpen by remember { mutableStateOf(false) }

    val homeCategories = remember(categories) { categories + ALL_APPS_CATEGORY }
    val isSearchActive = searchMode || searchQuery.isNotBlank()
    val hasSubUiDialog = isThemeDialogOpen || isAnimationDialogOpen || isWallpaperDialogOpen
    val hasOpenDialog = hasSubUiDialog || isUiSettingsOpen || isCommandMenuOpen || isCategoryManagerOpen

    val categorySpacing = if (uiPrefs.theme.spaciousList) 16.dp else 11.dp
    val appItemSpacing = if (uiPrefs.theme.spaciousList) 14.dp else 9.dp
    val accentColor = uiPrefs.theme.accent.color
    val fadeDuration = if (uiPrefs.fadeEnabled) uiPrefs.fadeSpeed.durationMillis else 0

    fun updateUiPrefs(transform: (UiPrefs) -> UiPrefs) {
        val updated = transform(uiPrefs)
        uiPrefs = updated
        PreferencesRepository.saveUiPrefs(context, updated)
    }

    val wallpaperPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            updateUiPrefs {
                it.copy(
                    useCustomWallpaper = true,
                    wallpaperUri = uri.toString()
                )
            }
        }
    }

    val wallpaperBitmap = remember(uiPrefs.useCustomWallpaper, uiPrefs.wallpaperUri) {
        val uriString = uiPrefs.wallpaperUri
        if (!uiPrefs.useCustomWallpaper || uriString.isNullOrBlank()) {
            null
        } else {
            runCatching {
                context.contentResolver.openInputStream(Uri.parse(uriString))?.use { stream ->
                    BitmapFactory.decodeStream(stream)?.asImageBitmap()
                }
            }.getOrNull()
        }
    }

    LaunchedEffect(searchMode) {
        if (searchMode) {
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }

    BackHandler(enabled = isSearchActive) {
        searchQuery = ""
        searchMode = false
        keyboardController?.hide()
    }

    BackHandler(enabled = !isSearchActive && hasOpenDialog) {
        when {
            isThemeDialogOpen -> isThemeDialogOpen = false
            isAnimationDialogOpen -> isAnimationDialogOpen = false
            isWallpaperDialogOpen -> isWallpaperDialogOpen = false
            isUiSettingsOpen -> isUiSettingsOpen = false
            isCategoryManagerOpen -> isCategoryManagerOpen = false
            isCommandMenuOpen -> isCommandMenuOpen = false
        }
    }

    BackHandler(enabled = !isSearchActive && !hasOpenDialog && selectedCategory != null) {
        selectedCategory = null
    }

    BackHandler(
        enabled = !isSearchActive && !hasOpenDialog && selectedCategory == null && isHomeLauncher
    ) {
        // Sengaja dikosongkan agar tidak memicu animasi berulang di Home
    }

    val filteredApps = remember(searchQuery, selectedCategory, allApps, customAssignments) {
        val trimmed = searchQuery.trim().lowercase(Locale.getDefault())
        if (trimmed.isNotEmpty()) {
            allApps.filter { app ->
                app.label.lowercase(Locale.getDefault()).contains(trimmed) ||
                        app.packageName.lowercase(Locale.getDefault()).contains(trimmed)
            }
        } else {
            when (selectedCategory) {
                null -> emptyList()
                ALL_APPS_CATEGORY -> allApps
                else -> {
                    val targetCategory = selectedCategory
                    allApps.filter { app ->
                        val effectiveCategory = customAssignments[app.packageName]
                            ?: AppRepository.defaultCategoryForApp(app)
                        effectiveCategory == targetCategory
                    }
                }
            }
        }
    }

    fun addCategory(name: String) {
        val updatedCategories = categories + name
        categories = updatedCategories
        PreferencesRepository.saveCategories(context, updatedCategories)
    }

    fun renameCategory(oldName: String, newName: String) {
        val updatedCategories = categories.map { if (it == oldName) newName else it }
        val updatedAssignments = customAssignments.mapValues { (_, assigned) ->
            if (assigned == oldName) newName else assigned
        }
        categories = updatedCategories
        customAssignments = updatedAssignments
        PreferencesRepository.saveCategories(context, updatedCategories)
        PreferencesRepository.saveCustomAssignments(context, updatedAssignments)
        if (selectedCategory == oldName) {
            selectedCategory = newName
        }
    }

    fun deleteCategory(targetName: String) {
        val updatedCategories = categories.filterNot { it == targetName }
        val updatedAssignments = customAssignments.filterValues { it != targetName }
        categories = updatedCategories
        customAssignments = updatedAssignments
        PreferencesRepository.saveCategories(context, updatedCategories)
        PreferencesRepository.saveCustomAssignments(context, updatedAssignments)
        if (selectedCategory == targetName) {
            selectedCategory = null
        }
    }

    val centerViewKey = when {
        isSearchActive -> "search"
        selectedCategory == null -> "home"
        else -> "category:$selectedCategory"
    }

    DanamiTheme(accent = uiPrefs.theme.accent) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundDark)
        ) {
            if (wallpaperBitmap != null) {
                Image(
                    bitmap = wallpaperBitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(BackgroundDark.copy(alpha = uiPrefs.scrimAlpha))
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ClockHeader()

                Spacer(modifier = Modifier.height(32.dp))

                Crossfade(
                    targetState = centerViewKey,
                    animationSpec = tween(durationMillis = fadeDuration),
                    label = "center_view_fade",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) { viewKey ->
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        when {
                            viewKey == "search" -> {
                                Text(
                                    text = "Pencarian",
                                    color = TextMuted,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(bottom = 16.dp)
                                )

                                if (filteredApps.isEmpty()) {
                                    Box(
                                        modifier = Modifier.weight(1f),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (searchQuery.isBlank()) "Ketik nama aplikasi..." else "Aplikasi tidak ditemukan",
                                            color = TextSubtle,
                                            fontSize = 15.sp
                                        )
                                    }
                                } else {
                                    LazyColumn(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        items(filteredApps, key = { it.packageName }) { app ->
                                            Text(
                                                text = app.label,
                                                color = TextAppItem,
                                                fontSize = 17.sp,
                                                modifier = Modifier
                                                    .padding(vertical = appItemSpacing)
                                                    .combinedClickable(
                                                        onClick = {
                                                            keyboardController?.hide()
                                                            AppRepository.launchApp(context, app.packageName)
                                                        },
                                                        onLongClick = { appBeingEdited = app }
                                                    )
                                            )
                                        }
                                    }
                                }
                            }

                            viewKey == "home" -> {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    homeCategories.forEach { category ->
                                        Text(
                                            text = category,
                                            color = TextCategory,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier
                                                .padding(vertical = categorySpacing)
                                                .clickable { selectedCategory = category }
                                        )
                                    }
                                }
                            }

                            else -> {
                                Text(
                                    text = selectedCategory ?: "",
                                    color = TextMuted,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(bottom = 16.dp)
                                )

                                LazyColumn(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    items(filteredApps, key = { it.packageName }) { app ->
                                        Text(
                                            text = app.label,
                                            color = TextAppItem,
                                            fontSize = 17.sp,
                                            modifier = Modifier
                                                .padding(vertical = appItemSpacing)
                                                .combinedClickable(
                                                    onClick = { AppRepository.launchApp(context, app.packageName) },
                                                    onLongClick = { appBeingEdited = app }
                                                )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (isSearchActive) {
                    SearchBarSection(
                        query = searchQuery,
                        isActive = isSearchActive,
                        accentColor = accentColor,
                        focusRequester = focusRequester,
                        onQueryChange = { searchQuery = it },
                        onClearQuery = { searchQuery = "" },
                        onSearchAction = {
                            if (filteredApps.size == 1) {
                                keyboardController?.hide()
                                AppRepository.launchApp(context, filteredApps.first().packageName)
                            } else {
                                keyboardController?.hide()
                            }
                        }
                    )
                } else {
                    TriDockBar(
                        onSearchClick = { searchMode = true },
                        onMenuClick = { isCommandMenuOpen = true },
                        onSettingsClick = { AppRepository.openSystemSettings(context) }
                    )
                }
            }
        }
    }

    if (isCommandMenuOpen) {
        CommandMenuDialog(
            accentColor = accentColor,
            onOpenUiSettings = { isUiSettingsOpen = true },
            onOpenCategoryManager = { isCategoryManagerOpen = true },
            onOpenSearch = { searchMode = true },
            onOpenSystemSettings = { AppRepository.openSystemSettings(context) },
            onDismiss = { isCommandMenuOpen = false }
        )
    }

    if (isUiSettingsOpen && !hasSubUiDialog) {
        UiSettingsDialog(
            uiPrefs = uiPrefs,
            accentColor = accentColor,
            onOpenThemeSettings = { isThemeDialogOpen = true },
            onOpenAnimationSettings = { isAnimationDialogOpen = true },
            onOpenWallpaperSettings = { isWallpaperDialogOpen = true },
            onDismiss = { isUiSettingsOpen = false }
        )
    }

    if (isThemeDialogOpen) {
        ThemeSettingsDialog(
            themePrefs = uiPrefs.theme,
            onSelectAccent = { option ->
                updateUiPrefs { it.copy(theme = it.theme.copy(accent = option)) }
            },
            onToggleSpacious = { spacious ->
                updateUiPrefs { it.copy(theme = it.theme.copy(spaciousList = spacious)) }
            },
            onDismiss = { isThemeDialogOpen = false }
        )
    }

    if (isAnimationDialogOpen) {
        AnimationSettingsDialog(
            fadeEnabled = uiPrefs.fadeEnabled,
            fadeSpeed = uiPrefs.fadeSpeed,
            accentColor = accentColor,
            onToggleFade = { enabled ->
                updateUiPrefs { it.copy(fadeEnabled = enabled) }
            },
            onSelectSpeed = { speed ->
                updateUiPrefs { it.copy(fadeSpeed = speed) }
            },
            onDismiss = { isAnimationDialogOpen = false }
        )
    }

    if (isWallpaperDialogOpen) {
        WallpaperSettingsDialog(
            useCustomWallpaper = uiPrefs.useCustomWallpaper,
            wallpaperUri = uiPrefs.wallpaperUri,
            scrimAlpha = uiPrefs.scrimAlpha,
            accentColor = accentColor,
            onPickImage = { wallpaperPickerLauncher.launch(arrayOf("image/*")) },
            onUsePlainDark = {
                updateUiPrefs { it.copy(useCustomWallpaper = false) }
            },
            onClearCustomWallpaper = {
                updateUiPrefs {
                    it.copy(
                        useCustomWallpaper = false,
                        wallpaperUri = null
                    )
                }
            },
            onScrimChange = { alpha ->
                updateUiPrefs { it.copy(scrimAlpha = alpha.coerceIn(0f, 0.9f)) }
            },
            onDismiss = { isWallpaperDialogOpen = false }
        )
    }

    if (isCategoryManagerOpen) {
        CategoryManagerDialog(
            categories = categories,
            accentColor = accentColor,
            onAddCategory = ::addCategory,
            onRenameCategory = ::renameCategory,
            onDeleteCategory = ::deleteCategory,
            onDismiss = { isCategoryManagerOpen = false }
        )
    }

    appBeingEdited?.let { targetApp ->
        CategoryEditDialog(
            targetApp = targetApp,
            categories = categories,
            currentAssignedCategory = customAssignments[targetApp.packageName],
            accentColor = accentColor,
            onSelectCategory = { cat ->
                val updated = customAssignments.toMutableMap().apply {
                    put(targetApp.packageName, cat)
                }
                customAssignments = updated
                PreferencesRepository.saveCustomAssignments(context, updated)
                appBeingEdited = null
            },
            onResetCategory = {
                val updated = customAssignments.toMutableMap().apply {
                    remove(targetApp.packageName)
                }
                customAssignments = updated
                PreferencesRepository.saveCustomAssignments(context, updated)
                appBeingEdited = null
            },
            onDismiss = { appBeingEdited = null }
        )
    }
}
