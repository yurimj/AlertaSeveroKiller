package br.com.alertasreminder;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public final class BootReminderReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) {
            return;
        }

        String action = intent.getAction();
        if (Intent.ACTION_BOOT_COMPLETED.equals(action)
                || Intent.ACTION_LOCKED_BOOT_COMPLETED.equals(action)) {
            ReminderNotifier.showBootReminder(context);
        }
    }
}
