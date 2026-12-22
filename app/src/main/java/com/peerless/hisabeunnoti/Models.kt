package com.peerless.hisabeunnoti

data class Account(
    val id: Long,
    val name: String,
    val phone: String,
    val isPaused: Boolean,
    val totalGave: Double,
    val totalGot: Double
) {
    // দিলাম - পেলাম (ধনাত্মক বা ঋণাত্মক যা আসবে তাই দেখাবে)
    val due: Double get() = totalGave - totalGot
    val net: Double get() = totalGot - totalGave
}

data class Transaction(
    val id: Long,
    val accountId: Long,
    val gave: Double,
    val got: Double,
    val date: String,
    val time: String,
    val note: String
)
