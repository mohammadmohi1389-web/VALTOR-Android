
package com.valtor.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends Activity {

    private LinearLayout channelList;
    private EditText channelInput;
    private Spinner categorySpinner;
    private SharedPreferences storage;
    private JSONArray channels = new JSONArray();

    private final int navy = Color.rgb(17, 27, 48);
    private final int gold = Color.rgb(211, 170, 83);

    private final String[] categories = {
        "پوشاک و مزون",
        "طلا و بدلیجات",
        "مبلمان و دکوراسیون",
        "سایر"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        storage = getSharedPreferences("VALTOR_DATA", MODE_PRIVATE);
        loadChannels();

        getWindow().setStatusBarColor(navy);
        getWindow().setNavigationBarColor(navy);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 30, 24, 20);
        root.setBackgroundColor(navy);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        TextView logo = new TextView(this);
        logo.setText("VALTOR");
        logo.setTextSize(32);
        logo.setTextColor(gold);
        logo.setTypeface(null, Typeface.BOLD);
        logo.setGravity(Gravity.CENTER);
        root.addView(logo);

        TextView subtitle = new TextView(this);
        subtitle.setText("دستیار هوشمند مشتری‌یابی");
        subtitle.setTextColor(Color.WHITE);
        subtitle.setTextSize(16);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 10, 0, 25);
        root.addView(subtitle);

        TextView categoryTitle = new TextView(this);
        categoryTitle.setText("حوزه فعالیت مشتری");
        categoryTitle.setTextColor(gold);
        categoryTitle.setTextSize(16);
        root.addView(categoryTitle);

        categorySpinner = new Spinner(this);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            this,
            android.R.layout.simple_spinner_item,
            categories
        );

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        );

        categorySpinner.setAdapter(adapter);
        root.addView(categorySpinner);

        channelInput = new EditText(this);
        channelInput.setSingleLine(true);
        channelInput.setHint("لینک کانال ایتا");
        channelInput.setTextColor(Color.WHITE);
        channelInput.setHintTextColor(Color.LTGRAY);
        root.addView(channelInput);

        Button addButton = new Button(this);
        addButton.setText("ثبت مشتری بالقوه");
        root.addView(addButton);

        TextView heading = new TextView(this);
        heading.setText("فهرست مشتریان بالقوه");
        heading.setTextColor(gold);
        heading.setTextSize(19);
        heading.setPadding(0, 20, 0, 15);
        root.addView(heading);

        ScrollView scroll = new ScrollView(this);
        channelList = new LinearLayout(this);
        channelList.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(channelList);

        root.addView(scroll, new LinearLayout.LayoutParams(
            -1, 0, 1
        ));

        addButton.setOnClickListener(v -> addChannel());

        setContentView(root);
        renderChannels();
    }

    private void addChannel() {

        String link = channelInput.getText().toString().trim();
        String category = categorySpinner.getSelectedItem().toString();

        if (link.isEmpty()) {
            message("لینک کانال را وارد کن");
            return;
        }

        if (!(link.startsWith("https://eitaa.com/")
            || link.startsWith("http://eitaa.com/")
            || link.startsWith("eitaa.com/"))) {
            message("لینک معتبر ایتا وارد کن");
            return;
        }

        for (int i = 0; i < channels.length(); i++) {
            JSONObject item = channels.optJSONObject(i);

            if (item != null &&
                link.equalsIgnoreCase(item.optString("link"))) {
                message("این کانال قبلاً ثبت شده است");
                return;
            }
        }

        try {
            JSONObject item = new JSONObject();
            item.put("link", link);
            item.put("category", category);
            item.put("status", "در انتظار بررسی");
            item.put("analysis", "تحلیل نشده");

            channels.put(item);

            saveChannels();
            channelInput.setText("");
            renderChannels();

            message("مشتری بالقوه ثبت شد");

        } catch (Exception e) {
            message("خطا در ذخیره اطلاعات");
        }
    }

    private void renderChannels() {

        channelList.removeAllViews();

        if (channels.length() == 0) {
            TextView empty = new TextView(this);
            empty.setText("هنوز مشتری بالقوه‌ای ثبت نشده است");
            empty.setTextColor(Color.LTGRAY);
            empty.setPadding(10, 20, 10, 20);
            channelList.addView(empty);
            return;
        }

        for (int i = 0; i < channels.length(); i++) {

            final int index = i;
            JSONObject item = channels.optJSONObject(i);

            if (item == null) continue;

            String link = item.optString("link");
            String category = item.optString("category", "سایر");
            String status = item.optString("status");
            String analysis = item.optString("analysis", "تحلیل نشده");

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(15, 15, 15, 15);
            card.setBackgroundColor(Color.rgb(35, 49, 72));

            TextView info = new TextView(this);
            info.setText(
                "حوزه: " + category +
                "\nوضعیت: " + status +
                "\nتحلیل: " + analysis +
                "\n\n" + link
            );
            info.setTextColor(Color.WHITE);
            info.setTextSize(14);
            card.addView(info);

            LinearLayout actions = new LinearLayout(this);
            actions.setOrientation(LinearLayout.HORIZONTAL);

            Button approve = new Button(this);
            approve.setText("تأیید");

            Button reject = new Button(this);
            reject.setText("رد کانال");

            actions.addView(approve,
                new LinearLayout.LayoutParams(0, -2, 1));

            actions.addView(reject,
                new LinearLayout.LayoutParams(0, -2, 1));

            approve.setOnClickListener(v ->
                updateStatus(index, "تأیید شده"));

            reject.setOnClickListener(v ->
                updateStatus(index, "رد شده"));

            card.addView(actions);

            LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-1, -2);

            params.setMargins(0, 8, 0, 8);

            channelList.addView(card, params);
        }
    }

    private void updateStatus(int index, String status) {

        JSONObject item = channels.optJSONObject(index);
        if (item == null) return;

        try {
            item.put("status", status);
            saveChannels();
            renderChannels();
            message("وضعیت تغییر کرد");
        } catch (Exception e) {
            message("خطا در تغییر وضعیت");
        }
    }

    private void saveChannels() {
        storage.edit()
            .putString("channels", channels.toString())
            .apply();
    }

    private void loadChannels() {
        try {
            channels = new JSONArray(
                storage.getString("channels", "[]")
            );
        } catch (Exception e) {
            channels = new JSONArray();
        }
    }

    private void message(String text) {
        Toast.makeText(
            this,
            text,
            Toast.LENGTH_SHORT
        ).show();
    }
}
