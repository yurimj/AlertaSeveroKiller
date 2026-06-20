package br.com.alertasreminder;

import android.app.Activity;
import android.os.Bundle;

public final class OpenSettingsActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EmergencyAlertSettingsLauncher.open(this);
        finish();
    }
}
