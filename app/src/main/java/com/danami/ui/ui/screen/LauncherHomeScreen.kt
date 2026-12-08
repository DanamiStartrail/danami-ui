package com.danami.ui.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.danami.ui.data.AppRepository
import com.danami.ui.data.PreferencesRepository
import com.danami.ui.model.ALL_APPS_CATEGORY
import com.danami.ui.model.AppItem
import com.danami.ui.model.ThemePrefs
import com.danami.ui.ui.components.CategoryEditDialog
import com.danami.ui.ui.components.CategoryManagerDialog
import com.danami.ui.ui.components.ClockHeader
import com.danami.ui.ui.components.CommandMenuDialog
import com.danami.ui.ui.components.SearchBarSection
import com.danami.ui.ui.components.ThemeSettingsDialog
import com.danami.ui.ui.components.TriDockBar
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

    var themePrefs by remember { mutableStateOf(PreferencesRepository.loadThemePrefs(context)) }
    var categories by remember { mutableStateOf(PreferencesRepository.loadCategories(context)) }
    var customAssignments by remember {
        mutableStateOf(PreferencesRepository.loadCustomAssignments(context, categories))
    }

    var searchMode by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var appBeingEdited by remember { mutableStateOf<AppItem?>(null) }
    var isCommandMenuOpen by remember { mutableStateOf(false) }
    var isThemeDialogOpen by remember { mutableStateOf(false) }
    var isCategoryManagerOpen by remember { mutableStateOf(false) }

    val homeCategories = remember(categories) { categories + ALL_APPS_CATEGORY }
    val isSearchActive = searchMode || searchQuery.isNotBlank()
    val hasOpenDialog = isThemeDialogOpen || isCommandMenuOpen || isCategoryManagerOpen
    val categorySpacing = if (themePrefs.spaciousList) 16.dp else 11.dp
    val appItemSpacing = if (themePrefs.spaciousList) 14.dp else 9.dp
    val accentColor = themePrefs.accent.color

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

    fun updateTheme(transform: (ThemePrefs) -> ThemePrefs) {
        val updated = transform(themePrefs)
        themePrefs = updated
        PreferencesRepository.saveThemePrefs(context, updated)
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

    DanamiTheme(accent = themePrefs.accent) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundDark)
                .imePadding()
                .padding(horizontal = 24.dp, vertical = 36.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ClockHeader()

                Spacer(modifier = Modifier.height(32.dp))

                if (isSearchActive) {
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
                } else if (selectedCategory == null) {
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
                } else {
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
            onOpenThemeSettings = { isThemeDialogOpen = true },
            onOpenCategoryManager = { isCategoryManagerOpen = true },
            onOpenSearch = { searchMode = true },
            onOpenSystemSettings = { AppRepository.openSystemSettings(context) },
            onDismiss = { isCommandMenuOpen = false }
        )
    }

    if (isThemeDialogOpen) {
        ThemeSettingsDialog(
            themePrefs = themePrefs,
            onSelectAccent = { option -> updateTheme { it.copy(accent = option) } },
            onToggleSpacious = { spacious -> updateTheme { it.copy(spaciousList = spacious) } },
            onDismiss = { isThemeDialogOpen = false }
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
