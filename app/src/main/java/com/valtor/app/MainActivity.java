package com.valtor.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.content.SharedPreferences;
import android.app.AlertDialog;
import android.text.Editable;
import android.text.TextWatcher;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import android.os.Handler;
import android.os.Looper;

public class MainActivity extends Activity {

    private LinearLayout channelList;
    private EditText channelInput;
    private EditText searchInput;
    private Spinner categorySpinner;
    private Spinner filterSpinner;
    private Button sortButton;
    private SharedPreferences storage;
    private JSONArray channels = new JSONArray();
    private boolean sortHighFirst = true;
    private final ExecutorService analyzerExecutor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private final int navy = Color.rgb(17, 27, 48);
    private final int gold = Color.rgb(211, 170, 83);

    private final String[] categories = {
        "پوشاک و مزون",
        "طلا و بدلیجات",
        "مبلمان و دکوراسیون",
        "سایر"
    };

    private final String[] filters = {
        "همه مشتریان",
        "در انتظار بررسی",
        "تأیید شده",
        "رد شده"
    };

    private final String[] scoreTitles = {
        "کیفیت ارائه محصولات",
        "کیفیت تصاویر تبلیغاتی",
        "نظم و فعالیت کانال",
        "ظرفیت همکاری تجاری",
        "راه ارتباطی و دسترسی"
    };

    private final int[] scoreMax = {25, 25, 20, 20, 10};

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
        subtitle.setPadding(0, 10, 0, 15);
        root.addView(subtitle);

        Button dashboardButton = new Button(this);
        dashboardButton.setText("ورود به داشبورد مدیریتی");
        dashboardButton.setTextColor(navy);
        dashboardButton.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(gold)
        );
        root.addView(dashboardButton);

        Button discoveryButton = new Button(this);
        discoveryButton.setText("کشف هوشمند کانال‌های ایتا");
        discoveryButton.setTextColor(navy);
        discoveryButton.setBackgroundTintList(android.content.res.ColorStateList.valueOf(gold));
        LinearLayout.LayoutParams discoveryParams = new LinearLayout.LayoutParams(-1, -2);
        discoveryParams.topMargin = 10;
        root.addView(discoveryButton, discoveryParams);
        discoveryButton.setOnClickListener(v -> startActivity(
            new Intent(MainActivity.this, LeadFinderActivity.class)
        ));

        dashboardButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, DashboardActivity.class);
            startActivity(intent);
        });

        TextView scoringInfo = new TextView(this);
        scoringInfo.setText("سیستم ارزیابی مشتریان | امتیاز از ۱۰۰");
        scoringInfo.setTextColor(gold);
        scoringInfo.setTextSize(14);
        scoringInfo.setGravity(Gravity.CENTER);
        scoringInfo.setPadding(0, 15, 0, 20);
        root.addView(scoringInfo);

        TextView categoryTitle = new TextView(this);
        categoryTitle.setText("حوزه فعالیت مشتری");
        categoryTitle.setTextColor(gold);
        categoryTitle.setTextSize(16);
        root.addView(categoryTitle);

        categorySpinner = new Spinner(this);
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
            this, android.R.layout.simple_spinner_item, categories
        );
        categoryAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        );
        categorySpinner.setAdapter(categoryAdapter);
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
        heading.setPadding(0, 16, 0, 6);
        root.addView(heading);

        searchInput = new EditText(this);
        searchInput.setSingleLine(true);
        searchInput.setHint("جست‌وجو در لینک یا حوزه فعالیت...");
        searchInput.setTextColor(Color.WHITE);
        searchInput.setHintTextColor(Color.LTGRAY);
        root.addView(searchInput);

        filterSpinner = new Spinner(this);
        ArrayAdapter<String> filterAdapter = new ArrayAdapter<>(
            this, android.R.layout.simple_spinner_item, filters
        );
        filterAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        );
        filterSpinner.setAdapter(filterAdapter);
        root.addView(filterSpinner);

        sortButton = new Button(this);
        sortButton.setText("مرتب‌سازی: امتیاز بیشتر به کمتر");
        root.addView(sortButton);

        ScrollView scroll = new ScrollView(this);
        channelList = new LinearLayout(this);
        channelList.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(channelList);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                renderChannels();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        filterSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                renderChannels();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        sortButton.setOnClickListener(v -> {
            sortHighFirst = !sortHighFirst;
            sortButton.setText(sortHighFirst
                ? "مرتب‌سازی: امتیاز بیشتر به کمتر"
                : "مرتب‌سازی: امتیاز کمتر به بیشتر");
            renderChannels();
        });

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
            if (item != null && link.equalsIgnoreCase(item.optString("link"))) {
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
            item.put("score", 0);
            item.put("productScore", 0);
            item.put("imageScore", 0);
            item.put("activityScore", 0);
            item.put("potentialScore", 0);
            item.put("contactScore", 0);
            item.put("priority", "امتیازدهی نشده");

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

        String query = searchInput == null
            ? "" : searchInput.getText().toString().trim().toLowerCase();
        String selectedFilter = filterSpinner == null
            ? filters[0] : filterSpinner.getSelectedItem().toString();

        ArrayList<Integer> visibleIndexes = new ArrayList<>();

        for (int i = 0; i < channels.length(); i++) {
            JSONObject item = channels.optJSONObject(i);
            if (item == null) continue;

            String link = item.optString("link", "").toLowerCase();
            String category = item.optString("category", "سایر");
            String status = item.optString("status", "در انتظار بررسی");

            boolean matchesQuery = query.isEmpty()
                || link.contains(query)
                || category.toLowerCase().contains(query);
            boolean matchesStatus = filters[0].equals(selectedFilter)
                || selectedFilter.equals(status);

            if (matchesQuery && matchesStatus) {
                visibleIndexes.add(i);
            }
        }

        Collections.sort(visibleIndexes, new Comparator<Integer>() {
            @Override
            public int compare(Integer first, Integer second) {
                int firstScore = channels.optJSONObject(first).optInt("score", 0);
                int secondScore = channels.optJSONObject(second).optInt("score", 0);
                return sortHighFirst
                    ? Integer.compare(secondScore, firstScore)
                    : Integer.compare(firstScore, secondScore);
            }
        });

        if (channels.length() == 0) {
            showEmptyMessage("هنوز مشتری بالقوه‌ای ثبت نشده است");
            return;
        }

        if (visibleIndexes.isEmpty()) {
            showEmptyMessage("موردی با این جست‌وجو یا فیلتر پیدا نشد");
            return;
        }

        for (Integer indexValue : visibleIndexes) {
            final int index = indexValue;
            JSONObject item = channels.optJSONObject(index);
            if (item == null) continue;

            String link = item.optString("link");
            String category = item.optString("category", "سایر");
            String status = item.optString("status");
            int score = item.optInt("score", 0);
            String priority = item.optString("priority", "امتیازدهی نشده");

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(15, 15, 15, 15);
            card.setBackgroundColor(Color.rgb(35, 49, 72));
            card.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

            TextView info = new TextView(this);
            info.setText(
                "حوزه: " + category +
                "\nوضعیت: " + status +
                "\nامتیاز: " + score + " از ۱۰۰" +
                "\nاولویت: " + priority +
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

            Button scoring = new Button(this);
            scoring.setText("امتیازدهی");

            Button analyze = new Button(this);
            analyze.setText("تحلیل لینک ایتا");

            actions.addView(approve, new LinearLayout.LayoutParams(0, -2, 1));
            actions.addView(reject, new LinearLayout.LayoutParams(0, -2, 1));
            card.addView(actions);

            LinearLayout scoreActions = new LinearLayout(this);
            scoreActions.setOrientation(LinearLayout.HORIZONTAL);
            scoreActions.addView(scoring, new LinearLayout.LayoutParams(0, -2, 1));
            scoreActions.addView(analyze, new LinearLayout.LayoutParams(0, -2, 1));
            card.addView(scoreActions);

            approve.setOnClickListener(v -> updateStatus(index, "تأیید شده"));
            reject.setOnClickListener(v -> updateStatus(index, "رد شده"));
            scoring.setOnClickListener(v -> showScoreDialog(index));
            analyze.setOnClickListener(v -> analyzeChannel(index, analyze));

            LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-1, -2);
            params.setMargins(0, 8, 0, 8);
            channelList.addView(card, params);
        }
    }

    private void analyzeChannel(int index, Button analyzeButton) {
        JSONObject item = channels.optJSONObject(index);
        if (item == null) return;

        String link = item.optString("link", "");
        analyzeButton.setEnabled(false);
        analyzeButton.setText("در حال تحلیل...");

        analyzerExecutor.execute(() -> {
            try {
                JSONObject result = EitaaChannelAnalyzer.analyze(link);
                mainHandler.post(() -> {
                    analyzeButton.setEnabled(true);
                    analyzeButton.setText("تحلیل لینک ایتا");

                    if (!result.optBoolean("success")) {
                        message(result.optString("message", "تحلیل کانال ناموفق بود"));
                        return;
                    }

                    JSONObject current = channels.optJSONObject(index);
                    if (current == null) return;

                    try {
                        current.put("analysis", result.optBoolean("metadataFound")
                            ? "اطلاعات عمومی استخراج شد" : "صفحه بررسی شد؛ فراداده‌ای پیدا نشد");
                        current.put("channelName", result.optString("channelName", ""));
                        current.put("description", result.optString("description", ""));
                        current.put("image", result.optString("image", ""));
                        current.put("resolvedUrl", result.optString("resolvedUrl", link));

                        int members = result.optInt("members", -1);
                        int views = result.optInt("views", -1);
                        int posts = result.optInt("posts", -1);
                        if (members >= 0) current.put("publicMembers", members);
                        if (views >= 0) current.put("publicViews", views);
                        if (posts >= 0) current.put("publicPosts", posts);

                        saveChannels();
                        renderChannels();

                        StringBuilder report = new StringBuilder();
                        String name = result.optString("channelName", "");
                        String description = result.optString("description", "");
                        report.append("نام کانال: ").append(name.isEmpty() ? "در صفحه پیدا نشد" : name);
                        report.append("\\nتوضیحات: ").append(description.isEmpty() ? "در صفحه پیدا نشد" : description);
                        report.append("\\nاعضا: ").append(members >= 0 ? members : "اعلام نشده");
                        report.append("\\nبازدید: ").append(views >= 0 ? views : "اعلام نشده");
                        report.append("\\nتعداد پست: ").append(posts >= 0 ? posts : "اعلام نشده");
                        report.append("\\n\\nتوجه: فقط اطلاعات عمومی قابل مشاهده در صفحه بررسی شده؛ موارد اعلام‌نشده حدس زده نمی‌شوند.");

                        new AlertDialog.Builder(MainActivity.this)
                            .setTitle("گزارش تحلیل اولیه کانال")
                            .setMessage(report.toString())
                            .setPositiveButton("متوجه شدم", null)
                            .show();
                    } catch (Exception e) {
                        message("اطلاعات استخراج شد اما ذخیره آن ناموفق بود");
                    }
                });
            } catch (Exception e) {
                mainHandler.post(() -> {
                    analyzeButton.setEnabled(true);
                    analyzeButton.setText("تحلیل لینک ایتا");
                    message("خطا در اتصال یا خواندن صفحه کانال: " +
                        (e.getMessage() == null ? "خطای نامشخص" : e.getMessage()));
                });
            }
        });
    }

    private void showEmptyMessage(String text) {
        TextView empty = new TextView(this);
        empty.setText(text);
        empty.setTextColor(Color.LTGRAY);
        empty.setPadding(10, 20, 10, 20);
        channelList.addView(empty);
    }

    private void showScoreDialog(int index) {
        JSONObject item = channels.optJSONObject(index);
        if (item == null) return;

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(24, 12, 24, 8);
        layout.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        TextView totalText = new TextView(this);
        totalText.setTextSize(20);
        totalText.setTextColor(navy);
        totalText.setGravity(Gravity.CENTER);
        totalText.setTypeface(null, Typeface.BOLD);
        layout.addView(totalText);

        SeekBar[] bars = new SeekBar[5];
        TextView[] values = new TextView[5];

        int[] oldScores = {
            item.optInt("productScore", 0),
            item.optInt("imageScore", 0),
            item.optInt("activityScore", 0),
            item.optInt("potentialScore", 0),
            item.optInt("contactScore", 0)
        };

        for (int i = 0; i < 5; i++) {
            TextView title = new TextView(this);
            title.setText(scoreTitles[i] + " (حداکثر " + scoreMax[i] + ")");
            title.setTextColor(navy);
            title.setTextSize(14);
            title.setPadding(0, 12, 0, 3);
            layout.addView(title);

            values[i] = new TextView(this);
            values[i].setTextColor(navy);
            layout.addView(values[i]);

            bars[i] = new SeekBar(this);
            bars[i].setMax(scoreMax[i]);
            bars[i].setProgress(Math.max(0, Math.min(scoreMax[i], oldScores[i])));
            layout.addView(bars[i]);
        }

        Runnable updateTotal = () -> {
            int total = 0;
            for (int i = 0; i < 5; i++) {
                int value = bars[i].getProgress();
                values[i].setText("امتیاز: " + value + " از " + scoreMax[i]);
                total += value;
            }
            totalText.setText("امتیاز کل: " + total + " از ۱۰۰");
        };

        for (SeekBar bar : bars) {
            bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    updateTotal.run();
                }

                @Override
                public void onStartTrackingTouch(SeekBar seekBar) {}

                @Override
                public void onStopTrackingTouch(SeekBar seekBar) {}
            });
        }

        updateTotal.run();

        new AlertDialog.Builder(this)
            .setTitle("ارزیابی مشتری بالقوه")
            .setView(layout)
            .setNegativeButton("انصراف", null)
            .setPositiveButton("ذخیره امتیاز", (dialog, which) -> {
                try {
                    int total = 0;
                    String[] keys = {
                        "productScore", "imageScore", "activityScore",
                        "potentialScore", "contactScore"
                    };

                    for (int i = 0; i < 5; i++) {
                        int value = bars[i].getProgress();
                        item.put(keys[i], value);
                        total += value;
                    }

                    item.put("score", total);
                    item.put("priority", getPriority(total));
                    saveChannels();
                    renderChannels();
                    message("امتیاز مشتری ذخیره شد");
                } catch (Exception e) {
                    message("خطا در ذخیره امتیاز");
                }
            })
            .show();
    }

    private String getPriority(int score) {
        if (score >= 75) return "اولویت بالا";
        if (score >= 50) return "اولویت متوسط";
        return "اولویت پایین";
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
        storage.edit().putString("channels", channels.toString()).apply();
    }

    private void loadChannels() {
        try {
            channels = new JSONArray(storage.getString("channels", "[]"));
        } catch (Exception e) {
            channels = new JSONArray();
        }
    }

    private void message(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }
}
