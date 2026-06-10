package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.auth.AuthScreen
import com.example.ui.localization.ProvideLocalizedApp
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.CyberBlack
import com.example.ui.vault.VaultDashboardScreen
import com.example.ui.vault.VaultViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Setup edge to edge fullscreen view
        enableEdgeToEdge()
        
        setContent {
            MyApplicationTheme {
                val vm: VaultViewModel = viewModel()
                val currentLanguage by vm.currentLanguage
                val currentUser by vm.currentUser.collectAsState()
                
                // Advanced Security: Dynamic Screenshot Protection
                val screenshotProtected by vm.screenshotProtectionEnabled.collectAsState()
                androidx.compose.runtime.LaunchedEffect(screenshotProtected) {
                    if (screenshotProtected) {
                        window.setFlags(
                            android.view.WindowManager.LayoutParams.FLAG_SECURE,
                            android.view.WindowManager.LayoutParams.FLAG_SECURE
                        )
                    } else {
                        window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
                    }
                }

                // Inject in-app localization state dynamically down the tree
                ProvideLocalizedApp(currentLanguage = currentLanguage) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = CyberBlack
                    ) {
                        // Secure routing based on User state and Email/Phone verification condition
                        if (currentUser != null && currentUser?.isVerified == true) {
                            VaultDashboardScreen(
                                viewModel = vm,
                                onLogOut = { }
                            )
                        } else {
                            AuthScreen(
                                viewModel = vm,
                                onAuthSuccess = { }
                            )
                        }
                    }
                }
            }
        }
    }
}
