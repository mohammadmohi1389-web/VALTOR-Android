
package com.valtor.app;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

public class ChannelStorage {

    private static final String PREF_NAME = "valtor_channels";
    private static final String KEY_CHANNELS = "saved_channels";

    public static boolean saveChannel(
            Context context,
            String channelId,
            String channelName,
            int score
    ) {
        try {
            SharedPreferences prefs =
                    context.getSharedPreferences(
                            PREF_NAME, Context.MODE_PRIVATE);

            JSONArray channels = new JSONArray(
                    prefs.getString(KEY_CHANNELS, "[]"));

            for (int i = 0; i < channels.length(); i++) {
                JSONObject item = channels.getJSONObject(i);

                if (item.getString("id").equals(channelId)) {
                    return false;
                }
            }

            JSONObject channel = new JSONObject();
            channel.put("id", channelId);
            channel.put("name", channelName);
            channel.put("score", score);
            channel.put("category",
                    ChannelAnalyzer.getCategory(score));
            channel.put("savedAt", System.currentTimeMillis());

            channels.put(channel);

            prefs.edit()
                    .putString(KEY_CHANNELS, channels.toString())
                    .apply();

            return true;

        } catch (Exception e) {
            return false;
        }
    }

    public static JSONArray getChannels(Context context) {
        SharedPreferences prefs =
                context.getSharedPreferences(
                        PREF_NAME, Context.MODE_PRIVATE);

        String data = prefs.getString(KEY_CHANNELS, "[]");

        try {
            return new JSONArray(data);
        } catch (Exception e) {
            return new JSONArray();
        }
    }

    public static int getChannelCount(Context context) {
        return getChannels(context).length();
    }

    public static void clearChannels(Context context) {
        SharedPreferences prefs =
                context.getSharedPreferences(
                        PREF_NAME, Context.MODE_PRIVATE);

        prefs.edit().remove(KEY_CHANNELS).apply();
    }
}
