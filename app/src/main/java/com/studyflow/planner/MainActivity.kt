package com.studyflow.planner

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.studyflow.planner.ui.StudyViewModel
import com.studyflow.planner.ui.navigation.StudyFlowRoot
import com.studyflow.planner.ui.theme.StudyFlowTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.parseColor("#0B1020"))
        )
        setContent {
            StudyFlowTheme {
                val viewModel: StudyViewModel = viewModel()
                StudyFlowRoot(viewModel = viewModel)
            }
        }
    }
}
