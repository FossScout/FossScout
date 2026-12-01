package com.fossscout.app.screenshots

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import com.fossscout.app.profile.ProfileFeatures
import com.fossscout.core.feature.Capability
import com.fossscout.feature.catalog.discover.DiscoverScreen
import com.fossscout.feature.contribution.ContributionScreen
import com.fossscout.feature.favourites.CollectionsScreen
import com.fossscout.feature.favourites.FavouritesScreen
import com.fossscout.feature.matching.MatchScreen
import com.fossscout.feature.settings.FeatureSettingsScreen

@PreviewTest
@Preview(widthDp = 411, heightDp = 891)
@Composable
fun DiscoverLight() {
    ScreenshotFrame(NavDestination.DISCOVER) { modifier ->
        DiscoverScreen(
            state = ScreenshotFixtures.discover(),
            savedOnly = false,
            onQueryChange = {},
            onCategorySelected = {},
            onToggleSaved = {},
            onClearFilters = {},
            onOpenProject = {},
            modifier = modifier,
        )
    }
}

@PreviewTest
@Preview(widthDp = 411, heightDp = 891)
@Composable
fun DiscoverSearch() {
    ScreenshotFrame(NavDestination.DISCOVER) { modifier ->
        DiscoverScreen(
            state = ScreenshotFixtures.discoverSearch(),
            savedOnly = false,
            onQueryChange = {},
            onCategorySelected = {},
            onToggleSaved = {},
            onClearFilters = {},
            onOpenProject = {},
            modifier = modifier,
        )
    }
}

@PreviewTest
@Preview(widthDp = 411, heightDp = 891)
@Composable
fun MatchExact() {
    ScreenshotFrame(NavDestination.INVENTORY) { modifier ->
        MatchScreen(
            state = ScreenshotFixtures.match(),
            onQueryChange = {},
            onCheck = {},
            onSelectCandidate = {},
            onOpenSource = {},
            onHideAlternative = {},
            onUndoHide = {},
            onDismissError = {},
            modifier = modifier,
            onBack = {},
            onReportWrongMatch = {},
            showTrustBadges = Capability.STORE_TRUST_BADGES in ProfileFeatures.profile.capabilities,
        )
    }
}

@PreviewTest
@Preview(widthDp = 411, heightDp = 891)
@Composable
fun SavedFavourites() {
    ScreenshotFrame(NavDestination.SAVED) { modifier ->
        FavouritesScreen(
            state = ScreenshotFixtures.favourites(),
            onRemove = {},
            onEditNote = {},
            onNoteDraftChange = {},
            onTagDraftChange = {},
            onAddTag = {},
            onRemoveTag = {},
            onPreferredStoreSelected = {},
            onSaveNote = {},
            onDismissEditor = {},
            onQueryChange = {},
            onTagSelected = {},
            onClearFilters = {},
            onRefreshInstalled = {},
            onRetry = {},
            onDismissError = {},
            showSharing = true,
            modifier = modifier,
        )
    }
}

@PreviewTest
@Preview(widthDp = 411, heightDp = 891)
@Composable
fun CollectionsOverview() {
    ScreenshotFrame(NavDestination.SAVED) { modifier ->
        CollectionsScreen(
            state = ScreenshotFixtures.collections(),
            showSharing = true,
            onBack = {},
            onOpenCollection = {},
            onCloseCollection = {},
            onStartCreate = {},
            onStartEdit = {},
            onEditorNameChange = {},
            onEditorDescriptionChange = {},
            onSaveEditor = {},
            onDismissEditor = {},
            onRequestDelete = {},
            onConfirmDelete = {},
            onDismissDelete = {},
            onMoveItem = { _, _, _ -> },
            onRemoveItem = { _, _ -> },
            onOpenPicker = {},
            onDismissPicker = {},
            onAddItem = { _, _ -> },
            onShareCollection = {},
            onShareAll = {},
            onImport = {},
            onRetry = {},
            onDismissError = {},
            modifier = modifier,
        )
    }
}

@PreviewTest
@Preview(widthDp = 411, heightDp = 1000)
@Composable
fun ContributionPreview() {
    ScreenshotFrame(NavDestination.SETTINGS) { modifier ->
        ContributionScreen(
            state = ScreenshotFixtures.contributionPreview(),
            onBack = {},
            onKindSelected = {},
            onDraftChange = {},
            onPreview = {},
            onDismissPreview = {},
            onCopy = {},
            onShare = {},
            onOpenIssue = {},
            onCopyJson = {},
            onShareJson = {},
            onDismissError = {},
            modifier = modifier,
        )
    }
}

@PreviewTest
@Preview(widthDp = 411, heightDp = 900)
@Composable
fun SettingsBasic() {
    ScreenshotFrame(NavDestination.SETTINGS) { modifier ->
        FeatureSettingsScreen(
            uiState = ScreenshotFixtures.settings(),
            onToggle = { _, _ -> },
            onSettingValueChange = { _, _, _ -> },
            onResetFeature = {},
            onResetAll = {},
            onToggleAdvanced = {},
            onDismissError = {},
            modifier = modifier,
            onOpenBackup = {},
            onOpenContribution = {},
        )
    }
}
