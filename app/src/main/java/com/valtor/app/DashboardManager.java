
package com.valtor.app;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;

public class DashboardManager {

    public static JSONObject getDashboardData(Context context) {

        JSONObject result = new JSONObject();

        try {
            SharedPreferences prefs =
                context.getSharedPreferences(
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
            int totalScore = 0;

            for (int i = 0; i < total; i++) {

                JSONObject item = channels.getJSONObject(i);
                int score = item.optInt("score", 0);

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
            }

            result.put("totalChannels", total);
            result.put("excellentLeads", excellent);
            result.put("suitableLeads", suitable);
            result.put("needsReview", review);
            result.put("lowPriority", low);

            result.put(
                "averageScore",
                total > 0 ? totalScore / total : 0
            );

            result.put("status", "success");

        } catch (Exception e) {

            try {
                result.put("status", "error");
                result.put("message", e.getMessage());
            } catch (Exception ignored) {
            }
        }

        return result;
    }
}
