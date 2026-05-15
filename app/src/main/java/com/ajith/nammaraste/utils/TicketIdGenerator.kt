package com.ajith.nammaraste.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

object TicketIdGenerator {
    fun generate(): String {
        val datePart = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())
        val uuidFragment = UUID.randomUUID().toString().take(6).uppercase(Locale.getDefault())
        return "NR-$datePart-$uuidFragment"
    }
}
