package com.unab.chocapp

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import com.unab.chocapp.di.AppModule

/** Application class — inicializa el módulo de DI y los canales de notificación. */
class ChocApp : Application() {

    override fun onCreate() {
        super.onCreate()
        AppModule.init(this)
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        val manager = getSystemService(NotificationManager::class.java)
        listOf(
            NotificationChannel("channel_documents",   "Documentos",   NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Alertas de vencimiento de SOAT, Tecnomecánica y Licencia"
            },
            NotificationChannel("channel_incidents",   "Accidentes",   NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Actualizaciones sobre reportes de accidentes"
            },
            NotificationChannel("channel_maintenance", "Mantenimiento", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Recordatorios de mantenimiento vehicular"
            },
            NotificationChannel("channel_general",     "General",      NotificationManager.IMPORTANCE_DEFAULT)
        ).forEach { manager.createNotificationChannel(it) }
    }
}
