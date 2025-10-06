package com.example.ceylonessence

import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.CompositionLocalProvider
import com.example.ceylonessence.data.TokenStore
import com.example.ceylonessence.data.remote.ApiClient
import com.example.ceylonessence.data.remote.AuthDataRepository
import com.example.ceylonessence.ui.theme.CeylonEssenceTheme
import com.example.ceylonessence.viewmodels.AuthVMFactory
import com.example.ceylonessence.viewmodels.AuthViewModel
import com.example.ceylonessence.di.LocalApi

class MainActivity : FragmentActivity() { //  extends FragmentActivity
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)

        val tokenStore = TokenStore(this)
        var tokenSnapshot: String? = null
        val activity = this //

        val api = ApiClient.create(
            baseUrl = "http://13.51.198.125/",
            tokenProvider = { tokenSnapshot }
        )

        val repo = AuthDataRepository(api, tokenStore)
        val vm = ViewModelProvider(this, AuthVMFactory(repo))[AuthViewModel::class.java]

        setContent {
            CeylonEssenceTheme {
                val state = vm.state.collectAsStateWithLifecycle()

                LaunchedEffect(state.value.user, state.value.ready) {
                    tokenSnapshot = repo.currentToken()
                }

                CompositionLocalProvider(LocalApi provides api) {
                    CeylonEssenceApp(
                        vm = vm,
                        mainActivity = activity //  matches Navigation.kt
                    )
                }


            }
        }
    }
}
