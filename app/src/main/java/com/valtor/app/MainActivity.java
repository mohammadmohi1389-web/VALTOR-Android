
package com.valtor.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private LinearLayout channelList;
    private EditText channelInput;

    private final int navy = Color.rgb(17, 27, 48);
    private final int gold = Color.rgb(211, 170, 83);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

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
        logo.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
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
        channelInput.setPadding(15, 15, 15, 15);

        root.addView(channelInput);

        Button addButton = new Button(this);
        addButton.setText("افزودن به فهرست بررسی");
        root.addView(addButton);

        TextView reviewTitle = new TextView(this);
        reviewTitle.setText("کانال‌های در انتظار بررسی");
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

        setContentView(root);
    }

    private void addChannel() {
        String link = channelInput.getText().toString().trim();

        if (link.isEmpty()) {
            Toast.makeText(this,
                    "لطفاً لینک کانال را وارد کنید",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (!(link.startsWith("https://eitaa.com/")
                || link.startsWith("http://eitaa.com/")
                || link.startsWith("eitaa.com/"))) {
            Toast.makeText(this,
                    "لطفاً لینک معتبر ایتا وارد کنید",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        TextView item = new TextView(this);
        item.setText("⏳ در انتظار تأیید شما\n" + link);
        item.setTextColor(Color.WHITE);
        item.setTextSize(15);
        item.setPadding(18, 18, 18, 18);
        item.setBackgroundColor(Color.rgb(35, 49, 72));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.MATCH_PARENT,
                        LinearLayout.WRAP_CONTENT
                );
        params.setMargins(0, 8, 0, 8);

        channelList.addView(item, params);
        channelInput.setText("");

        Toast.makeText(this,
                "کانال به فهرست بررسی اضافه شد",
                Toast.LENGTH_SHORT).show();
    }
}
