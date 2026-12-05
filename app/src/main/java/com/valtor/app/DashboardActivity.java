
package com.valtor.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import org.json.JSONObject;

public class DashboardActivity extends Activity {

    private final int BACKGROUND = Color.rgb(15, 15, 18);
    private final int GOLD = Color.rgb(220, 175, 75);
    private final int WHITE = Color.WHITE;
    private LinearLayout container;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BACKGROUND);

        container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(24, 35, 24, 30);

        scroll.addView(container);
        setContentView(scroll);

        createDashboard();
    }

    private void createDashboard() {

        TextView title = new TextView(this);
        title.setText("VALTOR");
        title.setTextSize(34);
        title.setTextColor(GOLD);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);

        container.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("SMART LEAD MANAGEMENT");
        subtitle.setTextColor(WHITE);
        subtitle.setTextSize(12);
        subtitle.setGravity(Gravity.CENTER);
        container.addView(subtitle);

        addSpace();

        TextView heading = new TextView(this);
        heading.setText("داشبورد مدیریت مشتریان");
        heading.setTextSize(21);
        heading.setTextColor(GOLD);
        heading.setGravity(Gravity.RIGHT);
        heading.setTypeface(null, Typeface.BOLD);

        container.addView(heading);

        addSpace();

        JSONObject data =
                DashboardManager.getDashboardData(this);

        addCard("تعداد کل کانال‌ها",
                data.optString("totalChannels", "0"));

        addCard("مشتریان بسیار مناسب",
                data.optString("excellentLeads", "0"));

        addCard("مشتریان مناسب",
                data.optString("suitableLeads", "0"));

        addCard("نیازمند بررسی",
                data.optString("needsReview", "0"));

        addCard("اولویت پایین",
                data.optString("lowPriority", "0"));

        addCard("میانگین امتیاز",
                data.optString("averageScore", "0") + " / 100");

        addSpace();

        TextView footer = new TextView(this);
        footer.setText("POWERED BY VALTOR AI");
        footer.setTextColor(GOLD);
        footer.setTextSize(11);
        footer.setGravity(Gravity.CENTER);

        container.addView(footer);
    }

    private void addCard(String label, String value) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(20, 18, 20, 18);
        card.setBackgroundColor(Color.rgb(32, 32, 37));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        -1, -2);

        params.setMargins(0, 8, 0, 8);

        TextView name = new TextView(this);
        name.setText(label);
        name.setTextColor(WHITE);
        name.setTextSize(15);
        name.setGravity(Gravity.RIGHT);

        TextView number = new TextView(this);
        number.setText(value);
        number.setTextColor(GOLD);
        number.setTextSize(27);
        number.setTypeface(null, Typeface.BOLD);
        number.setGravity(Gravity.RIGHT);

        card.addView(name);
        card.addView(number);

        container.addView(card, params);
    }

    private void addSpace() {
        TextView space = new TextView(this);
        space.setHeight(24);
        container.addView(space);
    }
}
