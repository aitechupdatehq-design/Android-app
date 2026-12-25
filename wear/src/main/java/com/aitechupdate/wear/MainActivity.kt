package com.aitechupdate.wear

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.aitechupdate.wear.ui.AITechUpdateWearApp
import com.aitechupdate.wear.ui.theme.AITechUpdateWearTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AITechUpdateWearTheme {
                AITechUpdateWearApp()
            }
        }
    }
}
