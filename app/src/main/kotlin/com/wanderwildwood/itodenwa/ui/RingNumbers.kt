package com.wanderwildwood.itodenwa.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mudita.mmd.components.text.TextMMD
import com.wanderwildwood.itodenwa.R
import com.wanderwildwood.itodenwa.data.Lookup
import com.wanderwildwood.itodenwa.data.Patterns
import com.wanderwildwood.itodenwa.data.RingList

/**
 * A number or pattern as it is typed in the add dialogs. The phone's keypad has no `?`, so its
 * `.` key types one: swapped as it is typed, one sign for one, so the cursor stays where it is.
 */
internal fun typedPattern(raw: String): String = raw.replace('.', '?')

/** What a line of a list says under it: nothing for a whole number, else what the pattern means. */
@Composable
internal fun patternNote(line: String): String? = when {
    !Patterns.isPattern(line) -> null
    Patterns.isPrefix(line) -> stringResource(R.string.blocked_prefix_note, line.trimEnd('*'))
    else -> stringResource(R.string.pattern_note)
}

/**
 * Always ring these numbers: whole numbers and patterns that ring past every rule, a pattern on
 * the block list included. A press on a line removes it, asking first by changing what it says.
 */
@Composable
fun RingNumbersScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val list = remember { RingList(context) }
    var v by remember { mutableIntStateOf(0) }
    var adding by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf<String?>(null) }
    val lines = remember(v) { list.lines() }

    SettingsPage(stringResource(R.string.ring_numbers), onBack, notice = notice, onNoticeSeen = { notice = null }) {
        item(key = "add") { SettingRow(stringResource(R.string.ring_add), onPress = { adding = true }) }
        lines.forEach { line ->
            item(key = "l:$line") {
                val (armed, press) = rememberArmed(line) { list.remove(line); v++ }
                val shown = if (Patterns.isPattern(line)) line else Lookup.display(context, line)
                PlainRow(
                    title = if (armed) stringResource(R.string.ring_remove_armed) else shown,
                    note = if (armed) shown else patternNote(line),
                    bold = armed,
                    onPress = press,
                )
            }
        }
        if (lines.isEmpty()) {
            item(key = "empty") {
                SettingRow(stringResource(R.string.ring_numbers_empty), titleLines = 4, opens = false, onPress = null)
            }
        }
    }

    if (adding) {
        var typed by remember { mutableStateOf("") }
        val already = stringResource(R.string.ring_already)
        EInkDialog(onDismiss = { adding = false }) {
            TextMMD(text = stringResource(R.string.ring_add), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            BareField(typed, { typed = typedPattern(it) }, Modifier.fillMaxWidth(), keyboard = KeyboardType.Phone, hint = stringResource(R.string.blocked_add_hint), focusNow = true)
            Spacer(Modifier.height(6.dp))
            TextMMD(text = stringResource(R.string.ring_add_note), style = MaterialTheme.typography.labelSmall)
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth()) {
                FootButton(stringResource(R.string.cancel), Modifier.weight(1f)) { adding = false }
                Spacer(Modifier.width(12.dp))
                FootButton(stringResource(R.string.ring_add_button), Modifier.weight(1f), enabled = Patterns.tidy(typed) != null) {
                    if (list.has(typed)) notice = already else list.add(typed)
                    adding = false
                    v++
                }
            }
        }
    }
}
