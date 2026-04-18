package com.example.gam_10

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        createNotificationChannel("default_channel")
        solicitarPermisoNotificacion()

        val btnBasica: Button = findViewById(R.id.btnBasica)
        val btnExtendida: Button = findViewById(R.id.btnExtendida)
        val btnIntent: Button = findViewById(R.id.btnIntent)
        val btnAccion: Button = findViewById(R.id.btnAccion)
        val btnSalir: Button = findViewById(R.id.btnRegresar)

        btnBasica.setOnClickListener {
            NotificacionBasica(this, "Titulo básico", "Mensaje básico", "default_channel")
        }
        btnExtendida.setOnClickListener {
            notificacionExtendida(this, "Titulo extendido", "Mensaje extendido", "Mensaje extendido", "default_channel")
        }
        btnIntent.setOnClickListener {
            NotificationIntent(this, "Titulo con intent", "Mensaje con intent", "default_channel")
        }
        btnAccion.setOnClickListener {
            NotificacionBoton(this, "Titulo con acción", "Mensaje con acción", "default_channel")
        }
        btnSalir.setOnClickListener {
            val intent = Intent(this, MenuActivity::class.java)
            startActivity(intent)
            finish()
        }

    }
    private fun createNotificationChannel(channelId: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Nombre"
            val descriptionText = "Descripción"
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(channelId, name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
    private fun solicitarPermisoNotificacion() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1)
            }
        }
    }
    private fun NotificacionBasica(context: Context, title: String, message: String, channelId: String) {
        val notificationID = 1

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.icon) // Ícono de la notificación
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT) // Prioridad

        // Mostrar la notificación
        with(NotificationManagerCompat.from(context)) {
            if (ActivityCompat.checkSelfPermission(
                this@MainActivity,
                    android.Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
                ) {
                solicitarPermisoNotificacion()
                return
            }
            notify(notificationID, builder.build())
        }
    }
    private fun notificacionExtendida(context: Context, title: String, message: String, mensajeExtendido: String, channelId: String) {
        val notificationId = 2

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.icon)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(
                "Las notificaciones proporcionan información breve y oportuna sobre eventos de la app"
            ))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)

        // Mostrar la notificación
        with(NotificationManagerCompat.from(context)) {
            if (ActivityCompat.checkSelfPermission(
                this@MainActivity,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
                ) {
                solicitarPermisoNotificacion()
                return
            }
            notify(notificationId, builder.build())
        }
    }
    private fun NotificationIntent(context: Context, title: String, message: String, channelId: String) {
        val intent = Intent(this, NotiIntent::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent: PendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)
        val notificationId = 1

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.icon)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        // Mostrar la notificación
        with(NotificationManagerCompat.from(context)) {
            if (ActivityCompat.checkSelfPermission(
                this@MainActivity,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
                ) {
                solicitarPermisoNotificacion()
                return
            }
            notify(notificationId, builder.build())
        }
    }
    private fun NotificacionBoton(context: Context, title: String, message: String, channelId: String) {
        val accion = "INTERACTUA"
        val accionIntent = Intent(this, NotiBtn::class.java).apply {
            action = accion
            putExtra(NotificationCompat.EXTRA_NOTIFICATION_ID, 0)
        }
        val accionPendingIntent: PendingIntent = PendingIntent.getActivity(this, 0, accionIntent, PendingIntent.FLAG_IMMUTABLE)
        val notificationId = 4
        val builder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.icon)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .addAction(R.drawable.icon, "Click aquí", accionPendingIntent)

        // Mostrar la notificación
        with(NotificationManagerCompat.from(context)) {
            if (ActivityCompat.checkSelfPermission(
                    this@MainActivity,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                solicitarPermisoNotificacion()
                return
            }
            notify(notificationId, builder.build())
        }
    }
}