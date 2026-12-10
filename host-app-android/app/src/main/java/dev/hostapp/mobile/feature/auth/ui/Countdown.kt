package dev.hostapp.mobile.feature.auth.ui

/** 899 -> «14:59». */
fun formatCountdown(seconds: Int): String = "%d:%02d".format(seconds / 60, seconds % 60)
