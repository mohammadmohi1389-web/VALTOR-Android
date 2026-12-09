package com.valtor.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import org.json.JSONObject;

public class DashboardActivity extends Activity {

    private final int BACKGROUND = Color.rgb(17, 27, 48);
    private final int GOLD = Color.rgb(211, 170, 83);
    private final int WHITE = Color.WHITE;
    private final int MUTED = Color.rgb(190, 198, 210);
    private final int CARD = Color.rgb(35, 49, 72);

    private LinearLayout container;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(BACKGROUND);
        getWindow().setNavigationBarColor(BACKGROUND);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BACKGROUND);

        container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(24, 30, 24, 28);
        container.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        scroll.addView(container);
        setContentView(scroll);

        createDashboard();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (container != null) {
            createDashboard();
        }
    }

    private void createDashboard() {
        container.removeAllViews();

        TextView title = new TextView(this);
        title.setText("VALTOR");
        title.setTextSize(32);
        title.setTextColor(GOLD);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        container.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("SMART LEAD MANAGEMENT");
        subtitle.setTextColor(WHITE);
        subtitle.setTextSize(12);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 4, 0, 18);
        container.addView(subtitle);

        TextView heading = new TextView(this);
        heading.setText("داشبورد مدیریت مشتریان");
        heading.setTextSize(21);
        heading.setTextColor(GOLD);
        heading.setGravity(Gravity.RIGHT);
        heading.setTypeface(null, Typeface.BOLD);
        container.addView(heading);

        addSpace(8);

        JSONObject data = DashboardManager.getDashboardData(this);

        if (!"success".equals(data.optString("status"))) {
            addCard("وضعیت داشبورد", "خطا در خواندن آمار");
            TextView error = new TextView(this);
            error.setText(data.optString("message", "لطفاً دوباره تلاش کنید."));
            error.setTextColor(MUTED);
            error.setTextSize(13);
            error.setPadding(4, 8, 4, 8);
            container.addView(error);
            return;
        }

        addSectionTitle("نمای کلی");
        addCard("تعداد کل مشتریان بالقوه", data.optString("totalChannels", "0"));
        addCard("میانگین امتیاز مشتریان ارزیابی‌شده",
                data.optString("averageScore", "0") + " از ۱۰۰");

        addSectionTitle("وضعیت بررسی");
        addCard("تأییدشده", data.optString("approvedChannels", "0"));
        addCard("در انتظار بررسی", data.optString("pendingChannels", "0"));
        addCard("ردشده", data.optString("rejectedChannels", "0"));

        addSectionTitle("وضعیت امتیازدهی");
        addCard("امتیازدهی‌شده", data.optString("scoredChannels", "0"));
        addCard("امتیازدهی‌نشده", data.optString("unscoredChannels", "0"));

        addSectionTitle("کیفیت مشتریان ارزیابی‌شده");
        addCard("مشتریان بسیار مناسب", data.optString("excellentLeads", "0"));
        addCard("مشتریان مناسب", data.optString("suitableLeads", "0"));
        addCard("نیازمند بررسی", data.optString("needsReview", "0"));
        addCard("اولویت پایین", data.optString("lowPriority", "0"));

        addSpace(18);

        TextView footer = new TextView(this);
        footer.setText("POWERED BY VALTOR");
        footer.setTextColor(GOLD);
        footer.setTextSize(11);
        footer.setGravity(Gravity.CENTER);
        container.addView(footer);
    }

    private void addSectionTitle(String label) {
        TextView heading = new TextView(this);
        heading.setText(label);
        heading.setTextColor(GOLD);
        heading.setTextSize(16);
        heading.setTypeface(null, Typeface.BOLD);
        heading.setGravity(Gravity.RIGHT);
        heading.setPadding(0, 16, 0, 4);
        container.addView(heading);
    }

    private void addCard(String label, String value) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(18, 14, 18, 14);
        card.setBackgroundColor(CARD);
        card.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(0, 6, 0, 6);

        TextView name = new TextView(this);
        name.setText(label);
        name.setTextColor(WHITE);
        name.setTextSize(14);
        name.setGravity(Gravity.RIGHT);

        TextView number = new TextView(this);
        number.setText(value);
        number.setTextColor(GOLD);
        number.setTextSize(25);
        number.setTypeface(null, Typeface.BOLD);
        number.setGravity(Gravity.RIGHT);
        number.setPadding(0, 4, 0, 0);

        card.addView(name);
        card.addView(number);
        container.addView(card, params);
    }

    private void addSpace(int height) {
        TextView space = new TextView(this);
        space.setHeight(height);
        container.addView(space);
    }
}
