package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.content.CuratedContent
import com.example.data.model.ContentCategory
import com.example.data.model.ContentType
import com.example.data.model.LibraryItem
import com.example.i18n.LocalNoorStrings
import com.example.i18n.localized
import com.example.ui.components.ArabicTextBlock
import com.example.ui.components.EditorialCard
import com.example.ui.viewmodel.SakinaUiState

@Composable
fun LibraryScreen(
    state: SakinaUiState,
    onSelectType: (ContentType?) -> Unit,
    onSelectCategory: (ContentCategory) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleBookmarksOnly: (Boolean) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOpenItem: (LibraryItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalNoorStrings.current
    val lang = state.preferences.language

    val filteredItems = remember(
        lang,
        state.selectedLibraryType,
        state.selectedLibraryCategory,
        state.librarySearchQuery,
        state.showBookmarksOnly,
        state.bookmarkedIds
    ) {
        val query = state.librarySearchQuery.trim().lowercase()
        CuratedContent.libraryItems.map { it.localized(lang) }.filter { item ->
            val matchType = state.selectedLibraryType == null || item.type == state.selectedLibraryType
            val matchCat = state.selectedLibraryCategory == ContentCategory.ALL ||
                item.category == state.selectedLibraryCategory
            val matchSaved = !state.showBookmarksOnly || state.bookmarkedIds.contains(item.id)
            val matchQuery = query.isEmpty() ||
                item.titleRu.lowercase().contains(query) ||
                item.subtitleRu.lowercase().contains(query) ||
                item.bodyRu.lowercase().contains(query) ||
                s.categoryTitle(item.category).lowercase().contains(query)
            matchType && matchCat && matchSaved && matchQuery
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 720.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = s.libraryKicker,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.tertiary
                )
                Text(
                    text = s.libraryTitle,
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = s.librarySub,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DailyPickMiniCard(
                    badge = s.hadithOfDay,
                    title = state.dailyHadith.titleRu,
                    container = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                    accent = MaterialTheme.colorScheme.tertiary,
                    onClick = { onOpenItem(state.dailyHadith) }
                )
                DailyPickMiniCard(
                    badge = s.duaOfDay,
                    title = state.dailyDua.titleRu,
                    container = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                    accent = MaterialTheme.colorScheme.primary,
                    onClick = { onOpenItem(state.dailyDua) }
                )
                DailyPickMiniCard(
                    badge = s.articleOfDay,
                    title = state.dailyArticle.titleRu,
                    container = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.75f),
                    accent = MaterialTheme.colorScheme.secondary,
                    onClick = { onOpenItem(state.dailyArticle) }
                )
            }
        }

        item {
            OutlinedTextField(
                value = state.librarySearchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("library_search_input"),
                placeholder = { Text(s.searchPlaceholder) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = stringResource(R.string.cd_search),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingIcon = {
                    if (state.librarySearchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Clear,
                                contentDescription = stringResource(R.string.cd_clear_search)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                )
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = state.selectedLibraryType == null && !state.showBookmarksOnly,
                    onClick = {
                        onSelectType(null)
                        onToggleBookmarksOnly(false)
                    },
                    label = { Text("${s.filterAll} (${CuratedContent.libraryItems.size})") }
                )
                ContentType.entries.forEach { type ->
                    val typeCount = remember(type) { CuratedContent.libraryItems.count { it.type == type } }
                    FilterChip(
                        selected = state.selectedLibraryType == type,
                        onClick = { onSelectType(if (state.selectedLibraryType == type) null else type) },
                        label = { Text("${s.contentTypeTitle(type)} ($typeCount)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.testTag("library_type_${type.name.lowercase()}")
                    )
                }
                FilterChip(
                    selected = state.showBookmarksOnly,
                    onClick = { onToggleBookmarksOnly(!state.showBookmarksOnly) },
                    leadingIcon = {
                        Icon(
                            imageVector = if (state.showBookmarksOnly) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text(s.savedCount(state.bookmarkedIds.size)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ContentCategory.entries.forEach { category ->
                    FilterChip(
                        selected = state.selectedLibraryCategory == category,
                        onClick = { onSelectCategory(category) },
                        label = { Text(s.categoryTitle(category)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ),
                        modifier = Modifier.testTag("library_cat_${category.name.lowercase()}")
                    )
                }
            }
        }

        if (filteredItems.isEmpty()) {
            item {
                EditorialCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(text = s.emptyTitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text(
                            text = s.emptySub,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(filteredItems, key = { it.id }) { item ->
                LibraryItemCard(
                    item = item,
                    isBookmarked = state.bookmarkedIds.contains(item.id),
                    onToggleBookmark = { onToggleBookmark(item.id) },
                    onClick = { onOpenItem(item) }
                )
            }
        }
    }
}

@Composable
private fun DailyPickMiniCard(
    badge: String,
    title: String,
    container: Color,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(210.dp)
            .height(104.dp),
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = container,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.22f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Rounded.AutoAwesome, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(5.dp))
                Text(text = badge, style = MaterialTheme.typography.labelSmall, color = accent)
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun LibraryItemCard(
    item: LibraryItem,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onClick: () -> Unit
) {
    val s = LocalNoorStrings.current
    val badgeBg = when (item.type) {
        ContentType.HADITH -> MaterialTheme.colorScheme.tertiaryContainer
        ContentType.DUA -> MaterialTheme.colorScheme.primaryContainer
        ContentType.ARTICLE -> MaterialTheme.colorScheme.secondaryContainer
    }
    val badgeFg = when (item.type) {
        ContentType.HADITH -> MaterialTheme.colorScheme.onTertiaryContainer
        ContentType.DUA -> MaterialTheme.colorScheme.onPrimaryContainer
        ContentType.ARTICLE -> MaterialTheme.colorScheme.onSecondaryContainer
    }

    EditorialCard(onClick = onClick, modifier = Modifier.testTag("library_item_${item.id}")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(999.dp), color = badgeBg) {
                    Text(
                        text = s.contentTypeTitle(item.type),
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeFg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(text = s.categoryTitle(item.category), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onToggleBookmark) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = if (isBookmarked) stringResource(R.string.cd_remove_favorite)
                    else stringResource(R.string.cd_favorite),
                    tint = if (isBookmarked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Text(text = item.titleRu, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.height(4.dp))
        Text(text = item.subtitleRu, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (!item.arabic.isNullOrBlank()) {
            Spacer(Modifier.height(10.dp))
            ArabicTextBlock(text = item.arabic, fontSizeSp = 20, textAlign = TextAlign.End)
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = item.source, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (item.type == ContentType.ARTICLE) {
                Text(text = s.minRead(item.readTimeMinutes), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            } else if (item.type == ContentType.DUA && item.recommendedCount > 1) {
                Text(text = s.repeatCount(item.recommendedCount), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryReaderSheet(
    item: LibraryItem,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalNoorStrings.current
    val context = LocalContext.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
                .padding(bottom = 32.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(shape = RoundedCornerShape(999.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                    Text(
                        text = "${s.contentTypeTitle(item.type)} · ${s.categoryTitle(item.category)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                Row {
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = if (isBookmarked) stringResource(R.string.cd_remove_favorite)
                            else stringResource(R.string.cd_favorite),
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                    }
                    IconButton(onClick = {
                        val shareText = buildString {
                            append(item.titleRu)
                            append("\n\n")
                            if (!item.arabic.isNullOrBlank()) {
                                append(item.arabic)
                                append("\n\n")
                            }
                            append(item.bodyRu)
                            append("\n\n— ${item.source}\n${s.shareFooter}")
                        }
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            putExtra(Intent.EXTRA_TEXT, shareText)
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(sendIntent, s.shareTitle))
                    }) {
                        Icon(imageVector = Icons.Rounded.Share, contentDescription = stringResource(R.string.cd_share), tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Text(text = item.titleRu, style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(4.dp))
            Text(text = item.subtitleRu, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            if (!item.arabic.isNullOrBlank()) {
                Spacer(Modifier.height(18.dp))
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        ArabicTextBlock(text = item.arabic, fontSizeSp = 26)
                        if (!item.transliteration.isNullOrBlank()) {
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = item.transliteration,
                                style = MaterialTheme.typography.bodyMedium,
                                fontStyle = FontStyle.Italic,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            Text(text = item.bodyRu, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)

            if (!item.takeawayRu.isNullOrBlank()) {
                Spacer(Modifier.height(18.dp))
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Rounded.Spa,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp).padding(top = 2.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(text = s.reflectionTitle, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSecondaryContainer)
                            Spacer(Modifier.height(2.dp))
                            Text(text = item.takeawayRu, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(text = s.sourceLabel(item.source), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
