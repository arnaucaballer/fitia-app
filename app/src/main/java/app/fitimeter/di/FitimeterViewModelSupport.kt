package app.fitimeter.di

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import app.fitimeter.FitimeterApplication

fun Context.fitimeterContainer(): AppContainer =
    (applicationContext as FitimeterApplication).container

fun <T : ViewModel> fitimeterViewModelFactory(
    container: AppContainer,
    create: (AppContainer) -> T,
): ViewModelProvider.Factory {
    return object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <VM : ViewModel> create(modelClass: Class<VM>): VM {
            return create(container) as VM
        }
    }
}
