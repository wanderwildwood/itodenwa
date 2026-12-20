package com.wanderwildwood.itodenwa.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wanderwildwood.itodenwa.R
import com.wanderwildwood.itodenwa.data.ContactGroup
import com.wanderwildwood.itodenwa.data.Groups
import com.wanderwildwood.itodenwa.data.Prefs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * The summary for Blocking's "Contact groups" row: the chosen groups by name, or "None". A chosen
 * group that has since been deleted is simply not named.
 */
internal fun ringGroupsSummary(groups: List<ContactGroup>, chosen: Set<Long>, none: String): String =
    groups.filter { g -> g.ids.any { it in chosen } }.joinToString(", ") { it.title }.ifEmpty { none }

/**
 * Contact groups that always ring: one switch a group, the groups made in Connections or any
 * contacts app. A member of a group switched on rings past the rules for unknown numbers, as a
 * favourite does.
 */
@Composable
fun RingGroupsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { Prefs(context) }
    var v by remember { mutableIntStateOf(0) }
    var groups by remember { mutableStateOf<List<ContactGroup>?>(null) }
    LaunchedEffect(Unit) { groups = withContext(Dispatchers.IO) { Groups.all(context) } }
    val rules = remember(v) { prefs.rules }

    SettingsPage(stringResource(R.string.blocking_groups), onBack) {
        item(key = "top") { Spacer(Modifier.height(8.dp)) }
        val list = groups
        when {
            list == null -> Unit
            list.isEmpty() -> item(key = "none") {
                SettingRow(stringResource(R.string.blocking_groups_empty), titleLines = 4, opens = false, onPress = null)
            }
            else -> list.forEach { g ->
                item(key = "g:${g.title}") {
                    SwitchRow(g.title, g.ids.any { it in rules.ringGroups }) { on ->
                        prefs.rules = rules.copy(ringGroups = if (on) rules.ringGroups + g.ids else rules.ringGroups - g.ids)
                        v++
                    }
                }
            }
        }
    }
}
