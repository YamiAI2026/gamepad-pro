package com.gamepadpro.app;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.view.KeyEvent;
import android.view.InputDevice;
import android.view.accessibility.AccessibilityEvent;
import android.content.SharedPreferences;
import android.os.Build;

public class GamepadAccessibilityService extends AccessibilityService {

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        // Aucun suivi du contenu affiché à l'écran.
    }

    @Override
    public void onInterrupt() {
    }

    @Override
    protected boolean onKeyEvent(KeyEvent event) {
        InputDevice device = event.getDevice();

        if (device != null &&
            ((device.getSources() & InputDevice.SOURCE_GAMEPAD) != 0 ||
             (device.getSources() & InputDevice.SOURCE_JOYSTICK) != 0)) {

            SharedPreferences prefs =
                getSharedPreferences("gamepad_mappings", MODE_PRIVATE);

            prefs.edit()
                .putString("last_background_button",
                    KeyEvent.keyCodeToString(event.getKeyCode()))
                .putString("last_background_action",
                    event.getAction() == KeyEvent.ACTION_DOWN ? "PRESSÉ" : "RELÂCHÉ")
                .apply();
        }

        return false;
    }

    public void tap(float x, float y) {
        if (Build.VERSION.SDK_INT >= 24) {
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
}
