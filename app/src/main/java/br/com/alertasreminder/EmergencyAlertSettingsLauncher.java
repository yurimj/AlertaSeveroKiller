package br.com.alertasreminder;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.provider.Settings;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public final class EmergencyAlertSettingsLauncher {
    private static final String ACTION_WEA_SETTINGS =
            "android.settings.WIRELESS_EMERGENCY_ALERTS_SETTINGS";
    private static final String ACTION_CELL_BROADCAST_SETTINGS =
            "android.settings.CELL_BROADCAST_SETTINGS";
    private static final String ACTION_NOTIFICATION_SETTINGS =
            "android.settings.NOTIFICATION_SETTINGS";

    private EmergencyAlertSettingsLauncher() {
    }

    public static void open(Context context) {
        for (Intent candidate : buildCandidates()) {
            if (!(context instanceof Activity)) {
                candidate.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }

            try {
                context.startActivity(candidate);
                return;
            } catch (ActivityNotFoundException | SecurityException ignored) {
                // Try the next known route. OEMs expose this page differently.
            }
        }

        Toast.makeText(context, R.string.settings_not_found, Toast.LENGTH_LONG).show();
    }

    private static List<Intent> buildCandidates() {
        List<Intent> intents = new ArrayList<>();

        addCellBroadcastSettings(intents, "com.google.android.cellbroadcastreceiver");
        addCellBroadcastSettings(intents, "com.android.cellbroadcastreceiver");

        intents.add(new Intent(ACTION_WEA_SETTINGS));
        intents.add(new Intent(ACTION_CELL_BROADCAST_SETTINGS));
        intents.add(new Intent(ACTION_NOTIFICATION_SETTINGS));
        intents.add(new Intent(Settings.ACTION_SECURITY_SETTINGS));
        intents.add(new Intent(Settings.ACTION_WIRELESS_SETTINGS));
        intents.add(new Intent(Settings.ACTION_SETTINGS));

        return intents;
    }

    private static void addCellBroadcastSettings(List<Intent> intents, String packageName) {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setComponent(new ComponentName(
                packageName,
                "com.android.cellbroadcastreceiver.CellBroadcastSettings"));
        intents.add(intent);
    }
}
