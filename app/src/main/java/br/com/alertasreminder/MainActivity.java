package br.com.alertasreminder;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public final class MainActivity extends Activity {
    private static final int REQUEST_POST_NOTIFICATIONS = 100;

    private TextView notificationStatus;
    private Button permissionButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ReminderNotifier.ensureNotificationChannel(this);
        setContentView(createContentView());
        maybeRequestNotificationPermission();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateNotificationStatus();
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_POST_NOTIFICATIONS) {
            updateNotificationStatus();
        }
    }

    private View createContentView() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setBackgroundColor(getColorCompat(R.color.background));

        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setGravity(Gravity.CENTER_HORIZONTAL);
        container.setPadding(dp(24), dp(32), dp(24), dp(32));
        scrollView.addView(container, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT,
                ScrollView.LayoutParams.WRAP_CONTENT));

        TextView title = new TextView(this);
        title.setText("Alerta Severo Killer");
        title.setTextColor(getColorCompat(R.color.text_primary));
        title.setTextSize(26);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        container.addView(title, matchWidth());

        TextView subtitle = new TextView(this);
        subtitle.setText("Após reiniciar, toque na notificação para conferir os alertas de emergência.");
        subtitle.setTextColor(getColorCompat(R.color.text_secondary));
        subtitle.setTextSize(16);
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subtitleParams = matchWidth();
        subtitleParams.setMargins(0, dp(10), 0, dp(24));
        container.addView(subtitle, subtitleParams);

        notificationStatus = new TextView(this);
        notificationStatus.setTextColor(getColorCompat(R.color.text_secondary));
        notificationStatus.setTextSize(15);
        notificationStatus.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams statusParams = matchWidth();
        statusParams.setMargins(0, 0, 0, dp(16));
        container.addView(notificationStatus, statusParams);

        Button openSettingsButton = primaryButton("Abrir alertas de emergência");
        openSettingsButton.setOnClickListener(v -> EmergencyAlertSettingsLauncher.open(this));
        container.addView(openSettingsButton, buttonParams());

        Button testNotificationButton = secondaryButton("Enviar lembrete agora");
        testNotificationButton.setOnClickListener(v -> {
            if (hasNotificationPermission()) {
                ReminderNotifier.showBootReminder(this);
                Toast.makeText(this, "Lembrete enviado.", Toast.LENGTH_SHORT).show();
            } else {
                maybeRequestNotificationPermission();
            }
        });
        container.addView(testNotificationButton, buttonParams());

        permissionButton = secondaryButton("Permitir notificações");
        permissionButton.setOnClickListener(v -> maybeRequestNotificationPermission());
        container.addView(permissionButton, buttonParams());

        updateNotificationStatus();
        return scrollView;
    }

    private void maybeRequestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                    new String[]{Manifest.permission.POST_NOTIFICATIONS},
                    REQUEST_POST_NOTIFICATIONS);
        }
    }

    private void updateNotificationStatus() {
        if (notificationStatus == null || permissionButton == null) {
            return;
        }

        if (hasNotificationPermission()) {
            notificationStatus.setText("Notificação pós-reinício ativa.");
            permissionButton.setVisibility(View.GONE);
        } else {
            notificationStatus.setText("Permita notificações para receber o lembrete após reiniciar.");
            permissionButton.setVisibility(View.VISIBLE);
        }
    }

    private boolean hasNotificationPermission() {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
                || checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED;
    }

    private Button primaryButton(String text) {
        Button button = new Button(this);
        button.setAllCaps(false);
        button.setText(text);
        button.setTextSize(16);
        button.setTextColor(0xFFFFFFFF);
        button.setBackgroundColor(getColorCompat(R.color.primary));
        return button;
    }

    private Button secondaryButton(String text) {
        Button button = new Button(this);
        button.setAllCaps(false);
        button.setText(text);
        button.setTextSize(16);
        button.setTextColor(getColorCompat(R.color.primary_dark));
        return button;
    }

    private LinearLayout.LayoutParams buttonParams() {
        LinearLayout.LayoutParams params = matchWidth();
        params.setMargins(0, dp(8), 0, 0);
        return params;
    }

    private LinearLayout.LayoutParams matchWidth() {
        return new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private int getColorCompat(int colorRes) {
        return getResources().getColor(colorRes, getTheme());
    }
}
