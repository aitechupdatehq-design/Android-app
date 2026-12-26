package com.aitechupdate.tv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.aitechupdate.tv.ui.AITechUpdateTvApp
import com.aitechupdate.tv.ui.theme.AITechUpdateTvTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AITechUpdateTvTheme {
                AITechUpdateTvApp()
            }
        }
    }
}
