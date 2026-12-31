package br.com.painelneutro;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public final class MainActivity extends Activity {
    private boolean awaitingOverlay;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 80, 32, 32);
        layout.setBackgroundColor(Color.rgb(244, 242, 250));
        TextView title = new TextView(this);
        title.setText("Painel para jogos"); title.setTextSize(26); title.setTextColor(Color.rgb(80, 40, 135));
        layout.addView(title);
        TextView detail = new TextView(this);
        detail.setText("Abra o Free Fire com um pequeno painel flutuante. Não precisa de root. Não inclui aimbot, ESP ou leitura do jogo.");
        detail.setTextSize(16); detail.setPadding(0, 24, 0, 32); layout.addView(detail);
        Button play = new Button(this); play.setText("Abrir Free Fire e painel");
        play.setOnClickListener(v -> begin()); layout.addView(play);
        Button stop = new Button(this); stop.setText("Fechar painel");
        stop.setOnClickListener(v -> stopService(new Intent(this, PanelService.class))); layout.addView(stop);
        setContentView(layout);
    }
    private void begin() {
        Intent game = findGame();
        if (game == null) { Toast.makeText(this, "Free Fire não encontrado neste celular.", Toast.LENGTH_LONG).show(); return; }
        if (!Settings.canDrawOverlays(this)) {
            awaitingOverlay = true;
            try { startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()))); }
            catch (ActivityNotFoundException e) { awaitingOverlay = false; Toast.makeText(this, "Não foi possível abrir a permissão de sobreposição.", Toast.LENGTH_LONG).show(); }
            return;
        }
        openGame(game);
    }
    @Override protected void onResume() {
        super.onResume();
        if (awaitingOverlay) {
            awaitingOverlay = false;
            if (Settings.canDrawOverlays(this)) {
                Intent game = findGame();
                if (game != null) openGame(game);
            } else Toast.makeText(this, "Permita a sobreposição para mostrar o painel.", Toast.LENGTH_LONG).show();
        }
    }
    private Intent findGame() {
        for (String name : new String[]{"com.dts.freefireth", "com.dts.freefiremax"}) {
            Intent launch = getPackageManager().getLaunchIntentForPackage(name);
            if (launch != null) return launch;
        }
        return null;
    }
    private void openGame(Intent game) {
        try {
            startForegroundService(new Intent(this, PanelService.class));
            startActivity(game);
        } catch (RuntimeException e) {
            stopService(new Intent(this, PanelService.class));
            Toast.makeText(this, "Não foi possível abrir o jogo ou o painel.", Toast.LENGTH_LONG).show();
        }
    }
}
