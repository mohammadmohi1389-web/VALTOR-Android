
package com.valtor.app;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;

public class DashboardManager {

    public static JSONObject getDashboardData(Context context) {

        JSONObject result = new JSONObject();

        try {
            JSONArray channels = ChannelStorage.getChannels(context);

            int total = channels.length();
            int excellent = 0;
            int suitable = 0;
            int review = 0;
            int low = 0;
            int totalScore = 0;

            for (int i = 0; i < total; i++) {

                JSONObject channel = channels.getJSONObject(i);

                int score = channel.optInt("score", 0);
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

            int average = total > 0
                    ? totalScore / total : 0;

            result.put("totalChannels", total);
            result.put("excellentLeads", excellent);
            result.put("suitableLeads", suitable);
            result.put("needsReview", review);
            result.put("lowPriority", low);
            result.put("averageScore", average);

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
