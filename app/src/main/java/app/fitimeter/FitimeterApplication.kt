package app.fitimeter

import android.app.Application
import app.fitimeter.di.AppContainer

class FitimeterApplication : Application() {
    lateinit var container: AppContainer
        private set

    var startupError: Throwable? = null
        private set

    override fun onCreate() {
        super.onCreate()
        try {
            container = AppContainer(this)
        } catch (error: Throwable) {
            startupError = error
        }
    }
}
