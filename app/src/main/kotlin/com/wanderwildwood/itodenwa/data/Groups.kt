package com.wanderwildwood.itodenwa.data

import android.content.Context
import android.provider.ContactsContract
import android.provider.ContactsContract.CommonDataKinds.GroupMembership

/** A contact group as Blocking offers it: one title, and every group by that title in any account. */
data class ContactGroup(val title: String, val ids: Set<Long>)

/**
 * The contact groups, the ones a person makes (in Connections or any contacts app): the
 * accounts' own system groups, such as "My Contacts", are left out. Read with READ_CONTACTS,
 * which Handset already holds. Groups by the same title in two accounts are one choice.
 */
object Groups {

    /** Every group a person made, by title, A to Z; empty when the contacts may not be read. */
    fun all(context: Context): List<ContactGroup> {
        val byTitle = LinkedHashMap<String, MutableSet<Long>>()
        runCatching {
            context.contentResolver.query(
                ContactsContract.Groups.CONTENT_URI,
                arrayOf(ContactsContract.Groups._ID, ContactsContract.Groups.TITLE),
                "${ContactsContract.Groups.DELETED} = 0 AND ${ContactsContract.Groups.SYSTEM_ID} IS NULL",
                null,
                null,
            )?.use { c ->
                while (c.moveToNext()) {
                    val title = c.getString(1)?.trim()?.takeIf { it.isNotEmpty() } ?: continue
                    byTitle.getOrPut(title) { mutableSetOf() } += c.getLong(0)
                }
            }
        }
        return group(byTitle.map { (t, ids) -> t to ids })
    }

    /** Titles folded together, A to Z: the part that needs no phone. */
    fun group(rows: List<Pair<String, Collection<Long>>>): List<ContactGroup> {
        val byTitle = LinkedHashMap<String, MutableSet<Long>>()
        rows.forEach { (t, ids) -> byTitle.getOrPut(t.trim()) { mutableSetOf() } += ids }
        return byTitle.map { (t, ids) -> ContactGroup(t, ids) }.sortedBy { it.title.lowercase() }
    }

    /** The ids of the groups [contactId] is in; empty when none, or when they cannot be read. */
    fun of(context: Context, contactId: Long): Set<Long> {
        val out = mutableSetOf<Long>()
        runCatching {
            context.contentResolver.query(
                ContactsContract.Data.CONTENT_URI,
                arrayOf(GroupMembership.GROUP_ROW_ID),
                "${ContactsContract.Data.CONTACT_ID} = ? AND ${ContactsContract.Data.MIMETYPE} = ?",
                arrayOf(contactId.toString(), GroupMembership.CONTENT_ITEM_TYPE),
                null,
            )?.use { c -> while (c.moveToNext()) out += c.getLong(0) }
        }
        return out
    }

    /** Whether someone in [memberOf] is in one of the [chosen] groups. */
    fun rings(chosen: Set<Long>, memberOf: Set<Long>): Boolean = chosen.any { it in memberOf }
}
