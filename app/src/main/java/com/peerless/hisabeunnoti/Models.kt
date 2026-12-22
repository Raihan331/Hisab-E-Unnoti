package com.peerless.hisabeunnoti

data class Account(
    val id: Long,
    val name: String,
    val phone: String,
    val isPaused: Boolean,
    val totalGave: Double,
    val totalGot: Double
) {
    // দিলাম (খরচ) এর চেয়ে পেলাম (জমা) কম হলে বাকি দেখাবে, নাহলে ০
    val due: Double get() = if (totalGave > totalGot) totalGave - totalGot else 0.0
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
