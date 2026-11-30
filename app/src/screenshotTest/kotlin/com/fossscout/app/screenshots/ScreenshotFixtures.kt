package com.fossscout.app.screenshots

import com.fossscout.core.contribution.ContributionContext
import com.fossscout.core.contribution.ContributionEnvironment
import com.fossscout.core.contribution.ContributionReportBuilder
import com.fossscout.core.contribution.ContributionRequest
import com.fossscout.core.contribution.ReportErrorClass
import com.fossscout.core.contribution.ReportKind
import com.fossscout.core.contribution.ReportOperation
import com.fossscout.core.index.SignatureStatus
import com.fossscout.core.index.SnapshotFreshness
import com.fossscout.core.feature.BuildProfile
import com.fossscout.core.feature.Capability
import com.fossscout.core.feature.FeatureCatalog
import com.fossscout.core.feature.FeatureId
import com.fossscout.core.feature.FeatureRegistry
import com.fossscout.core.feature.FeatureSettingSection
import com.fossscout.core.feature.FeatureState
import com.fossscout.core.matching.ConfidenceLabel
import com.fossscout.core.matching.CoverageSnapshot
import com.fossscout.core.matching.CoverageStatus
import com.fossscout.core.matching.MatchCandidate
import com.fossscout.core.matching.MatchDecision
import com.fossscout.core.matching.MatchLevel
import com.fossscout.core.matching.MatchOutcome
import com.fossscout.core.matching.StoreCoverage
import com.fossscout.core.model.AppKey
import com.fossscout.core.model.AppCollection
import com.fossscout.core.model.Favourite
import com.fossscout.core.model.InstalledState
import com.fossscout.core.model.StoreId
import com.fossscout.core.store.BuiltInStores
import com.fossscout.feature.catalog.data.ProjectCategory
import com.fossscout.feature.catalog.data.ProjectRepository
import com.fossscout.feature.catalog.discover.DiscoverUiState
import com.fossscout.feature.contribution.ContributionUiState
import com.fossscout.feature.favourites.FavouriteStoreOption
import com.fossscout.feature.favourites.FavouritesUiState
import com.fossscout.feature.favourites.CollectionsUiState
import com.fossscout.feature.matching.MatchUiState
import com.fossscout.feature.settings.FeatureSettingValueState
import com.fossscout.feature.settings.FeatureSettingsItem
import com.fossscout.feature.settings.FeatureSettingsUiState

object ScreenshotFixtures {
    private const val TIMESTAMP = 1_790_000_000_000L
    private val fdroid = StoreId(BuiltInStores.FDROID_ID)

    private val projects = ProjectRepository().getAll()
    private val savedIds = setOf("signal", "joplin", "organic-maps", "f-droid")

    fun discover() = DiscoverUiState(
        projects = projects,
        savedIds = savedIds,
        isSavedStateLoading = false,
    )

    fun discoverSearch() = DiscoverUiState(
        projects = projects,
        query = "privacy",
        category = ProjectCategory.PRIVACY,
        savedIds = savedIds,
        isSavedStateLoading = false,
    )

    fun match(): MatchUiState {
        val primary = MatchCandidate(
            appKey = "org.thoughtcrime.securesms",
            level = MatchLevel.L1,
            storeId = BuiltInStores.FDROID_ID,
            storeName = "F-Droid",
            packageName = "org.thoughtcrime.securesms",
            displayName = "Signal",
            summary = "Private messenger with end-to-end encryption.",
            license = "AGPL-3.0",
            sourceUrl = "https://github.com/signalapp/Signal-Android",
            versionName = "7.20.1",
            versionCode = 120001,
            confidence = ConfidenceLabel.HIGH,
            reasons = listOf("Package identity matches exactly"),
            categories = listOf("Internet", "Security"),
            lastSeenEpochMillis = TIMESTAMP,
            signatureStatus = SignatureStatus.VERIFIED,
            snapshotFreshness = SnapshotFreshness.FRESH,
        )
        val coverage = CoverageSnapshot(
            checkedAtEpochMillis = TIMESTAMP,
            stores = listOf(
                StoreCoverage(
                    storeId = BuiltInStores.FDROID_ID,
                    storeName = "F-Droid",
                    status = CoverageStatus.CHECKED,
                ),
                StoreCoverage(
                    storeId = BuiltInStores.IZZY_ON_DROID_ID,
                    storeName = "IzzyOnDroid",
                    status = CoverageStatus.CHECKED,
                ),
            ),
        )
        val decision = MatchDecision(
            appKey = "org.thoughtcrime.securesms",
            label = "Signal",
            packageName = "org.thoughtcrime.securesms",
            level = MatchLevel.L1,
            outcome = MatchOutcome.MATCH,
            confidence = ConfidenceLabel.HIGH,
            primary = primary,
            coverage = coverage,
            reasons = listOf("Package identity matches exactly"),
        )
        return MatchUiState(
            query = "org.thoughtcrime.securesms",
            decision = decision,
        )
    }

    fun favourites(): FavouritesUiState {
        val favourites = listOf(
            Favourite(
                appKey = AppKey("signal"),
                displayName = "Signal",
                preferredStoreId = fdroid,
                tags = setOf("privacy"),
                createdAtEpochMillis = TIMESTAMP,
                updatedAtEpochMillis = TIMESTAMP,
            ),
            Favourite(
                appKey = AppKey("joplin"),
                displayName = "Joplin",
                note = "Check the sync settings before switching.",
                tags = setOf("notes"),
                createdAtEpochMillis = TIMESTAMP,
                updatedAtEpochMillis = TIMESTAMP,
            ),
            Favourite(
                appKey = AppKey("organic-maps"),
                displayName = "Organic Maps",
                preferredStoreId = fdroid,
                tags = setOf("offline"),
                createdAtEpochMillis = TIMESTAMP,
                updatedAtEpochMillis = TIMESTAMP,
            ),
            Favourite(
                appKey = AppKey("f-droid"),
                displayName = "F-Droid",
                tags = setOf("offline", "privacy"),
                createdAtEpochMillis = TIMESTAMP,
                updatedAtEpochMillis = TIMESTAMP,
            ),
        )
        return FavouritesUiState(
            favourites = favourites,
            storeOptions = listOf(
                FavouriteStoreOption(fdroid, "F-Droid"),
                FavouriteStoreOption(StoreId(BuiltInStores.IZZY_ON_DROID_ID), "IzzyOnDroid"),
            ),
            installedStates = mapOf(
                AppKey("signal") to InstalledState.INSTALLED,
                AppKey("joplin") to InstalledState.NOT_INSTALLED,
                AppKey("organic-maps") to InstalledState.INSTALLED,
                AppKey("f-droid") to InstalledState.INSTALLED,
            ),
            isInstalledStateLoading = false,
            isLoading = false,
        )
    }

    fun collections(): CollectionsUiState {
        val collections = listOf(
            AppCollection(
                id = "privacy-toolkit",
                name = "Privacy toolkit",
                description = "Everyday apps that keep data on the device.",
                itemKeys = listOf(AppKey("signal"), AppKey("f-droid")),
                createdAtEpochMillis = TIMESTAMP,
                updatedAtEpochMillis = TIMESTAMP,
            ),
            AppCollection(
                id = "offline-essentials",
                name = "Offline essentials",
                description = "Useful without a connection.",
                itemKeys = listOf(
                    AppKey("joplin"),
                    AppKey("organic-maps"),
                    AppKey("kiwix"),
                ),
                createdAtEpochMillis = TIMESTAMP,
                updatedAtEpochMillis = TIMESTAMP,
            ),
        )
        return CollectionsUiState(
            collections = collections,
            favourites = favourites().favourites,
            isLoading = false,
        )
    }

    fun contributionPreview(): ContributionUiState {
        val report = ContributionReportBuilder().build(
            ContributionRequest(
                environment = ContributionEnvironment(
                    appVersionName = "0.1.1",
                    appVersionCode = 2,
                    profile = "playstore",
                ),
                context = ContributionContext(
                    kind = ReportKind.WRONG_MATCH,
                    featureId = FeatureId.MATCHING,
                    operation = ReportOperation.MATCH_APP,
                    packageName = "org.thoughtcrime.securesms",
                    expectedStore = "Signal",
                    observedResult = "Matched to a different app",
                    errorClass = ReportErrorClass.MATCH,
                ),
                createdAtEpochMillis = TIMESTAMP,
            ),
        )
        return ContributionUiState(preview = report)
    }

    fun settings(): FeatureSettingsUiState {
        val profile = BuildProfile(
            name = "playstore",
            capabilities = setOf(
                Capability.MANUAL_PACKAGE_SELECTION,
                Capability.STORE_INDEX_NETWORK,
                Capability.SHARE_IMPORT_EXPORT,
                Capability.CUSTOM_STORE_ADAPTERS,
            ),
        )
        val registry = FeatureRegistry(profile, FeatureCatalog.all)
        val states = FeatureCatalog.all.map { registry.state(it.id) }
        val available = states.filter(FeatureState::available)
        val basicItems = available.map { state ->
            FeatureSettingsItem(
                state = state,
                settings = settingValues(state, FeatureSettingSection.BASIC),
                showToggle = state.descriptor.id != FeatureId.SETTINGS,
                isModified = isModified(state),
            )
        }
        val advancedItems = available.mapNotNull { state ->
            val settings = settingValues(state, FeatureSettingSection.ADVANCED)
            if (settings.isEmpty()) {
                null
            } else {
                FeatureSettingsItem(
                    state = state,
                    settings = settings,
                    showToggle = false,
                    isModified = isModified(state),
                )
            }
        }
        return FeatureSettingsUiState(
            states = states,
            basicItems = basicItems,
            advancedItems = advancedItems,
            unavailableStates = states.filterNot(FeatureState::available),
            isLoading = false,
        )
    }

    private fun settingValues(
        state: FeatureState,
        section: FeatureSettingSection,
    ): List<FeatureSettingValueState> =
        state.descriptor.settings
            .filter { it.section == section }
            .map { setting ->
                FeatureSettingValueState(
                    setting = setting,
                    value = state.settingValues[setting.key] ?: setting.defaultValue,
                )
            }

    private fun isModified(state: FeatureState): Boolean =
        state.enabled != state.descriptor.defaultEnabled ||
            state.descriptor.settings.any { setting ->
                (state.settingValues[setting.key] ?: setting.defaultValue) != setting.defaultValue
            }
}
