package br.com.painelneutro;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.IBinder;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class PanelService extends Service {
    private WindowManager manager;
    private LinearLayout panel;
    @Override public void onCreate() {
        super.onCreate();
        NotificationManager notifications = getSystemService(NotificationManager.class);
        notifications.createNotificationChannel(new NotificationChannel("painel", "Painel flutuante", NotificationManager.IMPORTANCE_LOW));
        Notification notification = new Notification.Builder(this, "painel")
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .setContentTitle("Painel ativo").setContentText("Toque em Fechar no painel para encerrar.").build();
        startForeground(1, notification);
        manager = (WindowManager) getSystemService(WINDOW_SERVICE);
        panel = new LinearLayout(this); panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(18, 12, 18, 12); panel.setBackgroundColor(0xEE542B86);
        TextView text = new TextView(this); text.setText("Painel ativo"); text.setTextColor(Color.WHITE); text.setTextSize(16); panel.addView(text);
        Button close = new Button(this); close.setText("Fechar"); close.setOnClickListener(v -> stopSelf()); panel.addView(close);
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.END; params.x = 12; params.y = 80;
        try { manager.addView(panel, params); } catch (RuntimeException e) { panel = null; stopSelf(); }
    }
    @Override public int onStartCommand(Intent i, int flags, int id) { return START_NOT_STICKY; }
    @Override public void onDestroy() { if (panel != null) { try { manager.removeView(panel); } catch (RuntimeException ignored) {} panel = null; } super.onDestroy(); }
    @Override public IBinder onBind(Intent intent) { return null; }
}
