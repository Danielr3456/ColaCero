package com.damb.colacero.service;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.damb.colacero.R;
import com.damb.colacero.ui.PedirTurnoActivity;
public class ColaCeroFCMService extends FirebaseMessagingService {

    private static final String CHANNEL_ID = "colacero_turnos";
    private static final String CHANNEL_NAME = "Turnos ColaCero";
    private static final int NOTIFICATION_ID = 1001;

    //Se llama cuando llega una notificacion push.
    //El backend envia "TITULO = "ES TU TURNO"", MENSAJE = "PASA A LA VENTANILLA 6 PARA TU TRAMITE A1" EJEMPLOO

    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);

        String titulo = "ColaCero";
        String mensaje = "Revisa el estado de tu turno";

        if(remoteMessage.getNotification() != null){
            if (remoteMessage.getNotification().getTitle() != null)
                titulo = remoteMessage.getNotification().getTitle();
            if (remoteMessage.getNotification().getBody() != null)
                mensaje = remoteMessage.getNotification().getBody();
        }

        mostrarNotificacion(titulo, mensaje);
    }

    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);
    }

    private void mostrarNotificacion(String titulo, String mensaje) {
        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        crearCanalSiNecesario(manager);

        Intent intent = new Intent(this, PedirTurnoActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, intent, PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(titulo)
                .setContentText(mensaje)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(mensaje))
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent);

        manager.notify(NOTIFICATION_ID, builder.build());

    }

    private void crearCanalSiNecesario(NotificationManager manager) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
            NotificationChannel canal = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH);

            canal.setDescription("Canal de notificaciones de turnos de ColaCero");
            manager.createNotificationChannel(canal);
        }
    }
}
