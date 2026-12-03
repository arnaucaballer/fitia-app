package app.fitimeter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import app.fitimeter.R
import app.fitimeter.design.FitimeterSpace
import app.fitimeter.design.FitimeterTheme
import app.fitimeter.navigation.FitimeterApp

@Composable
private fun StartupError(error: Throwable) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(FitimeterSpace.page()),
        verticalArrangement = Arrangement.spacedBy(FitimeterSpace.stack),
    ) {
        Text(text = stringResource(R.string.startup_failed))
        Text(text = error.message ?: error.javaClass.simpleName)
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FitimeterTheme {
                val startupError = (application as FitimeterApplication).startupError
                Surface(modifier = Modifier.fillMaxSize()) {
                    if (startupError != null) {
                        StartupError(startupError)
                    } else {
                        FitimeterApp()
                    }
                }
            }
        }
    }
}
