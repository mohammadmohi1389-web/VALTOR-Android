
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
    private SharedPreferences storage;

    private final int navy = Color.rgb(17, 27, 48);
    private final int gold = Color.rgb(211, 170, 83);

    private JSONArray channels = new JSONArray();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        storage = getSharedPreferences(
                "VALTOR_DATA", MODE_PRIVATE
        );

        getWindow().setStatusBarColor(navy);
        getWindow().setNavigationBarColor(navy);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 35, 24, 24);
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
        subtitle.setTextSize(16);
        subtitle.setTextColor(Color.WHITE);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 10, 0, 30);
        root.addView(subtitle);

        TextView title = new TextView(this);
        title.setText("مدیریت کانال‌های ایتا");
        title.setTextSize(20);
        title.setTextColor(gold);
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);

        channelInput = new EditText(this);
        channelInput.setSingleLine(true);
        channelInput.setHint("لینک کانال ایتا را وارد کنید");
        channelInput.setTextColor(Color.WHITE);
        channelInput.setHintTextColor(Color.LTGRAY);
        root.addView(channelInput);

        Button addButton = new Button(this);
        addButton.setText("افزودن کانال");
        root.addView(addButton);

        TextView reviewTitle = new TextView(this);
        reviewTitle.setText("کانال‌های ذخیره‌شده");
        reviewTitle.setTextSize(18);
        reviewTitle.setTextColor(gold);
        reviewTitle.setPadding(0, 25, 0, 15);
        root.addView(reviewTitle);

        ScrollView scroll = new ScrollView(this);

        channelList = new LinearLayout(this);
        channelList.setOrientation(LinearLayout.VERTICAL);

        scroll.addView(channelList);

        root.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.MATCH_PARENT, 0, 1
        ));

        addButton.setOnClickListener(v -> addChannel());

        loadChannels();

        setContentView(root);
        renderChannels();
    }

    private void addChannel() {

        String link = channelInput.getText()
                .toString().trim();

        if (link.isEmpty()) {
            showMessage("لینک کانال را وارد کنید");
            return;
        }

        if (!(link.startsWith("https://eitaa.com/")
                || link.startsWith("http://eitaa.com/")
                || link.startsWith("eitaa.com/"))) {
            showMessage("لینک معتبر ایتا وارد کنید");
            return;
        }

        for (int i = 0; i < channels.length(); i++) {
            JSONObject item = channels.optJSONObject(i);

            if (item != null &&
                    link.equalsIgnoreCase(
                            item.optString("link"))) {
                showMessage("این کانال قبلاً ثبت شده است");
                return;
            }
        }

        try {
            JSONObject channel = new JSONObject();

            channel.put("link", link);
            channel.put("status", "در انتظار بررسی");

            channels.put(channel);

            saveChannels();
            renderChannels();

            channelInput.setText("");
            showMessage("کانال با موفقیت ذخیره شد");

        } catch (Exception e) {
            showMessage("خطا در ذخیره اطلاعات");
        }
    }

    private void saveChannels() {
        storage.edit()
                .putString("channels", channels.toString())
                .apply();
    }

    private void loadChannels() {
        try {
            String saved = storage.getString(
                    "channels", "[]"
            );

            channels = new JSONArray(saved);

        } catch (Exception e) {
            channels = new JSONArray();
        }
    }

    private void renderChannels() {

        channelList.removeAllViews();

        for (int i = 0; i < channels.length(); i++) {

            JSONObject channel = channels.optJSONObject(i);

            if (channel == null) continue;

            String link = channel.optString("link");
            String status = channel.optString(
                    "status", "در انتظار بررسی"
            );

            TextView item = new TextView(this);

            item.setText(
                    "⏳ " + status + "\n" + link
            );

            item.setTextColor(Color.WHITE);
            item.setTextSize(15);
            item.setPadding(18, 18, 18, 18);
            item.setBackgroundColor(
                    Color.rgb(35, 49, 72)
            );

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            LinearLayout.MATCH_PARENT,
                            LinearLayout.WRAP_CONTENT
                    );

            params.setMargins(0, 8, 0, 8);

            channelList.addView(item, params);
        }
    }

    private void showMessage(String message) {
        Toast.makeText(
                this,
                message,
                Toast.LENGTH_SHORT
        ).show();
    }
}
