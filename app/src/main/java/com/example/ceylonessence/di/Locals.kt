package com.example.ceylonessence.di

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.ceylonessence.data.remote.ApiService

val LocalApi = staticCompositionLocalOf<ApiService?> { null }
