package com.wanderwildwood.itodenwa.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Telephony

/**
 * Whether a number has texted this phone, for "Always ring: numbers that have texted you". Only
 * the sender column of the messages received is read, never a message itself, and only while a
 * call is being screened with that switch on. Needs READ_SMS, which is asked for when the switch
 * is turned on and at no other time.
 */
object Texts {

    fun allowed(context: Context): Boolean =
        context.checkSelfPermission(Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED

    /** Whether [number] is among the senders of the messages received. Reads the provider: not on the main thread. */
    fun from(context: Context, number: String): Boolean {
        if (!allowed(context)) return false
        val senders = mutableSetOf<String>()
        runCatching {
            context.contentResolver.query(
                Telephony.Sms.Inbox.CONTENT_URI,
                arrayOf(Telephony.Sms.ADDRESS),
                null,
                null,
                null,
            )?.use { c -> while (c.moveToNext()) c.getString(0)?.let { senders += it } }
        }
        return sentBy(senders, number)
    }

    /** Whether one of [senders] is the same number as [number]: the part that needs no phone. */
    fun sentBy(senders: Collection<String>, number: String): Boolean =
        senders.any { Numbers.digits(it).isNotEmpty() && Numbers.same(it, number) }
}
