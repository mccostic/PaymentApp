package com.mypayment.gh.core.designsystem

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class ThemePreference { LIGHT, DARK, SYSTEM }

interface ThemeStore {
    var preference: ThemePreference
}

class InMemoryThemeStore : ThemeStore {
    override var preference: ThemePreference by mutableStateOf(ThemePreference.SYSTEM)
}
