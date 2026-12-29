package lv.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Settings
import lv.Labels

fun MainTab.label() = when(this) {
    MainTab.Library -> Labels.library; MainTab.Browse -> Labels.browse
    MainTab.History -> Labels.history; MainTab.Settings -> Labels.settings
}
fun MainTab.icon(selected: Boolean) = when(this) {
    MainTab.Library -> if(selected) Icons.AutoMirrored.Filled.LibraryBooks else Icons.AutoMirrored.Outlined.LibraryBooks
    MainTab.Browse -> if(selected) Icons.Filled.Explore else Icons.Outlined.Explore
    MainTab.History -> if(selected) Icons.Filled.History else Icons.Outlined.History
    MainTab.Settings -> if(selected) Icons.Filled.Settings else Icons.Outlined.Settings
}
