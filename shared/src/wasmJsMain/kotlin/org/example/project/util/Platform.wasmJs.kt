package org.example.project.util

import kotlin.js.Date

actual fun currentTimeMillis(): Long = Date.now().toLong()
