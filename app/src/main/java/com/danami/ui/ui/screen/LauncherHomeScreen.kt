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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.danami.ui.data.AppRepository
import com.danami.ui.data.PreferencesRepository
import com.danami.ui.model.AppItem
import com.danami.ui.model.HOME_CATEGORIES
import com.danami.ui.ui.components.CategoryEditDialog
import com.danami.ui.ui.components.ClockHeader
import com.danami.ui.ui.components.SearchBarSection
import com.danami.ui.ui.theme.BackgroundDark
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
    val allApps = remember { AppRepository.loadInstalledApps(context) }

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var customAssignments by remember { mutableStateOf(PreferencesRepository.loadCustomAssignments(context)) }
    var appBeingEdited by remember { mutableStateOf<AppItem?>(null) }

    val isSearching = searchQuery.isNotBlank()

    BackHandler(enabled = isSearching) {
        searchQuery = ""
        keyboardController?.hide()
    }

    BackHandler(enabled = !isSearching && selectedCategory != null) {
        selectedCategory = null
    }

    BackHandler(enabled = !isSearching && selectedCategory == null && isHomeLauncher) {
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
                "Semua Aplikasi" -> allApps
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

            if (isSearching) {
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
                            text = "Aplikasi tidak ditemukan",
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
                                    .padding(vertical = 10.dp)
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
                    HOME_CATEGORIES.forEach { category ->
                        Text(
                            text = category,
                            color = TextCategory,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .padding(vertical = 12.dp)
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
                                .padding(vertical = 10.dp)
                                .combinedClickable(
                                    onClick = { AppRepository.launchApp(context, app.packageName) },
                                    onLongClick = { appBeingEdited = app }
                                )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            SearchBarSection(
                query = searchQuery,
                isSearching = isSearching,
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
        }
    }

    appBeingEdited?.let { targetApp ->
        CategoryEditDialog(
            targetApp = targetApp,
            currentAssignedCategory = customAssignments[targetApp.packageName],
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
