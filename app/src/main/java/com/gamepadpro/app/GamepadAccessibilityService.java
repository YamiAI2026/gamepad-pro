
package com.gamepadpro.app;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.view.KeyEvent;
import android.view.InputDevice;
import android.view.accessibility.AccessibilityEvent;
import android.content.SharedPreferences;
import android.os.Build;

import java.util.HashSet;
import java.util.Set;

public class GamepadAccessibilityService extends AccessibilityService {

    private SharedPreferences prefs;
    private final Set<Integer> pressedButtons = new HashSet<>();

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        prefs = getSharedPreferences("gamepad_mappings", MODE_PRIVATE);
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        // Aucun suivi du contenu affiché à l'écran.
    }

    @Override
    public void onInterrupt() {
        pressedButtons.clear();
    }

    @Override
    protected boolean onKeyEvent(KeyEvent event) {
        InputDevice device = event.getDevice();

        if (device == null ||
            ((device.getSources() & InputDevice.SOURCE_GAMEPAD) == 0 &&
             (device.getSources() & InputDevice.SOURCE_JOYSTICK) == 0)) {
            return false;
        }

        if (prefs == null) {
            prefs = getSharedPreferences("gamepad_mappings", MODE_PRIVATE);
        }

        int keyCode = event.getKeyCode();

        if (event.getAction() == KeyEvent.ACTION_UP) {
            pressedButtons.remove(keyCode);
            return false;
        }

        if (event.getAction() != KeyEvent.ACTION_DOWN ||
            event.getRepeatCount() > 0 ||
            !pressedButtons.add(keyCode)) {
            return false;
        }

        String key = KeyEvent.keyCodeToString(keyCode);

        prefs.edit()
            .putString("last_background_button", key)
            .putString("last_background_action", "PRESSÉ")
            .apply();

        for (String action : new String[]{
            "Tirer", "Viser", "Sauter", "Recharger",
            "S'accroupir", "Avancer", "Courir", "Changer d'arme"
        }) {
            String assignedKey = prefs.getString(action, null);

            if (key.equals(assignedKey)) {
                float x = prefs.getFloat(action + "_x", -1);
                float y = prefs.getFloat(action + "_y", -1);

                if (x >= 0 && x <= 1 && y >= 0 && y <= 1) {
                    tap(
                        x * getResources().getDisplayMetrics().widthPixels,
                        y * getResources().getDisplayMetrics().heightPixels
                    );
                }
                break;
            }
        }

        return false;
    }

    public void tap(float x, float y) {
        if (Build.VERSION.SDK_INT < 24) return;

        Path path = new Path();
        path.moveTo(x, y);

        GestureDescription.StrokeDescription stroke =
            new GestureDescription.StrokeDescription(path, 0, 100);

        GestureDescription gesture =
            new GestureDescription.Builder()
                .addStroke(stroke)
                .build();

        dispatchGesture(gesture, null, null);
    }
}
