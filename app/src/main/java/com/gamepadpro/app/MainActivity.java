package com.gamepadpro.app;

import android.app.Activity;
import android.os.Bundle;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.widget.TextView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.graphics.Color;
import android.view.Gravity;
import android.graphics.Typeface;
import android.content.SharedPreferences;
import java.util.HashMap;
import java.util.Map;

public class MainActivity extends Activity {

    TextView status, instruction, mappingView, lastButton;
    String pendingAction = null;
    HashMap<String, String> mappings = new HashMap<>();
    SharedPreferences prefs;

    String[] actions = {
        "Tirer", "Viser", "Sauter",
        "Recharger", "S'accroupir", "Avancer",
        "Courir", "Changer d'arme"
    };

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("gamepad_mappings", MODE_PRIVATE);

        for (String action : actions) {
            String value = prefs.getString(action, null);
            if (value != null) mappings.put(action, value);
        }

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(25, 35, 25, 25);
        layout.setBackgroundColor(Color.rgb(12, 10, 25));

        TextView title = new TextView(this);
        title.setText("GAMEPAD PRO");
        title.setTextSize(30);
        title.setTextColor(Color.rgb(180, 100, 255));
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);

        status = new TextView(this);
        status.setTextColor(Color.WHITE);
        status.setTextSize(18);
        status.setPadding(0, 25, 0, 15);

        instruction = new TextView(this);
        instruction.setText("Choisis une action, puis appuie sur un bouton PS4.");
        instruction.setTextColor(Color.rgb(100, 200, 255));
        instruction.setTextSize(16);
        instruction.setPadding(0, 15, 0, 15);

        lastButton = new TextView(this);
        lastButton.setTextColor(Color.WHITE);
        lastButton.setTextSize(16);

        TextView subtitle = new TextView(this);
        subtitle.setText("\nCONFIGURATION DES TOUCHES");
        subtitle.setTextColor(Color.rgb(180, 100, 255));
        subtitle.setTextSize(20);
        subtitle.setTypeface(null, Typeface.BOLD);

        layout.addView(title);
        layout.addView(status);
        layout.addView(instruction);
        layout.addView(lastButton);
        layout.addView(subtitle);

        for (String action : actions) {
            Button button = new Button(this);
            button.setText("Configurer : " + action);
            button.setOnClickListener(v -> {
                pendingAction = action;
                instruction.setText(
                    "Appuie maintenant sur le bouton PS4 pour : " + action
                );
            });
            layout.addView(button);
        }

        mappingView = new TextView(this);
        mappingView.setTextColor(Color.WHITE);
        mappingView.setTextSize(16);
        mappingView.setPadding(0, 25, 0, 20);
        layout.addView(mappingView);

        Button reset = new Button(this);
        reset.setText("Effacer toutes les associations");
        reset.setOnClickListener(v -> {
            mappings.clear();
            prefs.edit().clear().apply();
            pendingAction = null;
            instruction.setText("Toutes les associations ont été effacées.");
            updateMappings();
        });
        layout.addView(reset);

        setContentView(layout);

        detectController();
        updateMappings();
    }

    private void detectController() {
        boolean found = false;

        for (int id : InputDevice.getDeviceIds()) {
            InputDevice device = InputDevice.getDevice(id);

            if (device != null &&
                ((device.getSources() & InputDevice.SOURCE_GAMEPAD) != 0 ||
                 (device.getSources() & InputDevice.SOURCE_JOYSTICK) != 0)) {

                status.setText("Manette détectée : " + device.getName());
                found = true;
                break;
            }
        }

        if (!found) {
            status.setText("Aucune manette détectée. Connecte ta PS4.");
        }
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        String key = KeyEvent.keyCodeToString(keyCode);

        if (pendingAction != null) {
            mappings.put(pendingAction, key);
            prefs.edit().putString(pendingAction, key).apply();

            instruction.setText(
                pendingAction + " associé à " + key
            );

            pendingAction = null;
            updateMappings();
        } else {
            lastButton.setText("Bouton pressé : " + key);
        }

        return true;
    }

    @Override
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        lastButton.setText(
            "Bouton relâché : " + KeyEvent.keyCodeToString(keyCode)
        );
        return true;
    }

    @Override
    public boolean onGenericMotionEvent(MotionEvent event) {
        if ((event.getSource() & InputDevice.SOURCE_JOYSTICK) != 0) {
            lastButton.setText("Mouvement du joystick détecté !");
            return true;
        }
        return super.onGenericMotionEvent(event);
    }

    private void updateMappings() {
        StringBuilder text = new StringBuilder("\nMES ASSOCIATIONS\n");

        if (mappings.isEmpty()) {
            text.append("Aucune touche configurée.");
        } else {
            for (Map.Entry<String, String> entry : mappings.entrySet()) {
                text.append("\n")
                    .append(entry.getKey())
                    .append(" : ")
                    .append(entry.getValue())
                    .append("\n");
            }
        }

        mappingView.setText(text.toString());
    }
}
