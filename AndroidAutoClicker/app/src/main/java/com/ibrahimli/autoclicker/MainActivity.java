package com.ibrahimli.autoclicker;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/** Settings screen: interval, click count, enabling the service. */
public class MainActivity extends Activity {

    static final String PREFS = "cfg";
    static final String KEY_INTERVAL = "interval";
    static final String KEY_LIMIT = "limit";
    static final int MIN_INTERVAL = 20;

    private TextView status;
    private Button overlayBtn;
    private EditText intervalEdit, limitEdit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);

        // Own header instead of the ActionBar: on Android 15 the window draws under the system bars,
        // so the padding comes from WindowInsets.
        LinearLayout screen = new LinearLayout(this);
        screen.setOrientation(LinearLayout.VERTICAL);

        TextView header = new TextView(this);
        header.setText(R.string.app_name);
        header.setTextSize(22);
        header.setTextColor(Color.WHITE);
        header.setBackgroundColor(0xFF212121);
        header.setPadding(pad, pad, pad, pad);
        screen.addView(header);

        ScrollView scroll = new ScrollView(this);
        screen.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);
        scroll.addView(root);

        screen.setOnApplyWindowInsetsListener((v, insets) -> {
            int top, bottom, left, right;
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets i = insets.getInsets(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.ime());
                top = i.top; bottom = i.bottom; left = i.left; right = i.right;
            } else {
                top = insets.getSystemWindowInsetTop();
                bottom = insets.getSystemWindowInsetBottom();
                left = insets.getSystemWindowInsetLeft();
                right = insets.getSystemWindowInsetRight();
            }
            header.setPadding(pad + left, pad + top, pad + right, pad);
            scroll.setPadding(left, 0, right, bottom);
            return insets;
        });

        status = new TextView(this);
        status.setTextSize(16);
        status.setPadding(0, 0, 0, pad);
        root.addView(status);

        root.addView(label("Interval between clicks, ms (min. " + MIN_INTERVAL + "):"));
        intervalEdit = number(prefs.getInt(KEY_INTERVAL, 500));
        root.addView(intervalEdit);

        root.addView(label("Number of clicks (0 = unlimited):"));
        limitEdit = number(prefs.getInt(KEY_LIMIT, 0));
        root.addView(limitEdit);

        Button save = new Button(this);
        save.setText("Save");
        save.setOnClickListener(v -> save());
        root.addView(save);

        Button access = new Button(this);
        access.setText("Enable in Accessibility settings");
        access.setOnClickListener(v ->
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        root.addView(access);

        overlayBtn = new Button(this);
        overlayBtn.setText("Show panel");
        overlayBtn.setOnClickListener(v -> {
            save();
            if (ClickService.instance != null) {
                ClickService.instance.showOverlay();
                moveTaskToBack(true);
            }
        });
        root.addView(overlayBtn);

        TextView help = label("\nHow to use:\n"
                + "1. Turn on \"AutoClicker\" in Accessibility settings.\n"
                + "2. Drag the red target to where you want to tap.\n"
                + "3. Press ▶ on the panel. ■ stops, ✥ drags the panel, ⚙ opens settings, ✕ hides it.\n\n"
                + "If the switch is greyed out on Android 13+: Settings → Apps → "
                + "AutoClicker → ⋮ → \"Allow restricted settings\".");
        root.addView(help);

        root.addView(label("\n" + getString(R.string.author)));

        setContentView(screen);
    }

    @Override
    protected void onResume() {
        super.onResume();
        boolean on = ClickService.instance != null;
        status.setText(on ? "Service is on ✔" : "Service is off — turn it on in Accessibility settings");
        overlayBtn.setEnabled(on);
    }

    private void save() {
        int interval = parse(intervalEdit, 500);
        if (interval < MIN_INTERVAL) {
            interval = MIN_INTERVAL;
            intervalEdit.setText(String.valueOf(interval));
        }
        int limit = Math.max(0, parse(limitEdit, 0));
        getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                .putInt(KEY_INTERVAL, interval)
                .putInt(KEY_LIMIT, limit)
                .apply();
        Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
    }

    private int parse(EditText e, int def) {
        try {
            return Integer.parseInt(e.getText().toString().trim());
        } catch (NumberFormatException ex) {
            return def;
        }
    }

    private TextView label(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        return t;
    }

    private EditText number(int value) {
        EditText e = new EditText(this);
        e.setInputType(InputType.TYPE_CLASS_NUMBER);
        e.setText(String.valueOf(value));
        return e;
    }
}
