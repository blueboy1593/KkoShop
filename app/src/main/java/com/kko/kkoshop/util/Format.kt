package com.kko.kkoshop.util

import java.text.NumberFormat
import java.util.Locale

private val wonFormat = NumberFormat.getNumberInstance(Locale.KOREA)

fun Int.toWon(): String = "${wonFormat.format(this)}원"
