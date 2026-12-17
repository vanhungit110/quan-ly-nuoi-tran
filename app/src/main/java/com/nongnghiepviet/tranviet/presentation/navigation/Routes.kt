package com.nongnghiepviet.tranviet.presentation.navigation

sealed class Routes(val route: String) {
    // Entry
    data object Splash : Routes("splash")
    data object Onboarding : Routes("onboarding")

    // Main Tabs
    data object Home : Routes("home")
    data object PythonList : Routes("python_list")
    data object Schedule : Routes("schedule")
    data object Operations : Routes("operations") // Inventory + Finance
    data object Statistics : Routes("statistics")

    // Python Module (4 screens)
    data object PythonDetail : Routes("python_detail/{pythonId}") {
        fun create(pythonId: Long) = "python_detail/$pythonId"
    }
    data object PythonForm : Routes("python_form?pythonId={pythonId}") {
        fun create(pythonId: Long = 0L) = "python_form?pythonId=$pythonId"
    }
    data object PythonHistory : Routes("python_history/{pythonId}") {
        fun create(pythonId: Long) = "python_history/$pythonId"
    }

    // Enclosure Module (4 screens)
    data object EnclosureList : Routes("enclosure_list")
    data object EnclosureDetail : Routes("enclosure_detail/{enclosureId}") {
        fun create(enclosureId: Long) = "enclosure_detail/$enclosureId"
    }
    data object EnclosureForm : Routes("enclosure_form?enclosureId={enclosureId}") {
        fun create(enclosureId: Long = 0L) = "enclosure_form?enclosureId=$enclosureId"
    }
    data object EnclosureHistory : Routes("enclosure_history/{enclosureId}") {
        fun create(enclosureId: Long) = "enclosure_history/$enclosureId"
    }

    // Breeding Module (4 screens)
    data object BreedingList : Routes("breeding_list")
    data object BreedingDetail : Routes("breeding_detail/{batchId}") {
        fun create(batchId: Long) = "breeding_detail/$batchId"
    }
    data object BreedingForm : Routes("breeding_form?batchId={batchId}") {
        fun create(batchId: Long = 0L) = "breeding_form?batchId=$batchId"
    }
    data object BreedingHistory : Routes("breeding_history/{batchId}") {
        fun create(batchId: Long) = "breeding_history/$batchId"
    }

    // Encyclopedia, Inventory direct, Finance direct, Global Search, Settings
    data object Encyclopedia : Routes("encyclopedia")
    data object GlobalSearch : Routes("global_search")
    data object Settings : Routes("settings")
    data object About : Routes("about")
    data object PrivacyPolicy : Routes("privacy_policy")
}

