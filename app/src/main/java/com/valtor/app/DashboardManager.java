package com.valtor.app;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;

public class DashboardManager {

    public static JSONObject getDashboardData(Context context) {
        JSONObject result = new JSONObject();

        try {
            SharedPreferences prefs = context.getSharedPreferences(
                "VALTOR_DATA",
                Context.MODE_PRIVATE
            );

            JSONArray channels = new JSONArray(
                prefs.getString("channels", "[]")
            );

            int total = channels.length();
            int excellent = 0;
            int suitable = 0;
            int review = 0;
            int low = 0;
            int scored = 0;
            int unscored = 0;
            int approved = 0;
            int rejected = 0;
            int pending = 0;
            int totalScore = 0;

            for (int i = 0; i < total; i++) {
                JSONObject item = channels.optJSONObject(i);
                if (item == null) continue;

                int score = item.optInt("score", 0);
                String status = item.optString("status", "در انتظار بررسی");

                if (score > 0) {
                    scored++;
                    totalScore += score;

                    if (score >= 80) {
                        excellent++;
                    } else if (score >= 60) {
                        suitable++;
                    } else if (score >= 40) {
                        review++;
                    } else {
                        low++;
                    }
                } else {
                    unscored++;
                }

                if ("تأیید شده".equals(status)) {
                    approved++;
                } else if ("رد شده".equals(status)) {
                    rejected++;
                } else {
                    pending++;
                }
            }

            result.put("totalChannels", total);
            result.put("excellentLeads", excellent);
            result.put("suitableLeads", suitable);
            result.put("needsReview", review);
            result.put("lowPriority", low);
            result.put("scoredChannels", scored);
            result.put("unscoredChannels", unscored);
            result.put("approvedChannels", approved);
            result.put("rejectedChannels", rejected);
            result.put("pendingChannels", pending);
            result.put("averageScore", scored > 0 ? totalScore / scored : 0);
            result.put("status", "success");

        } catch (Exception e) {
            try {
                result.put("status", "error");
                result.put("message", e.getMessage() == null
                    ? "خطای نامشخص در محاسبه آمار" : e.getMessage());
            } catch (Exception ignored) {
            }
        }

        return result;
    }
}
