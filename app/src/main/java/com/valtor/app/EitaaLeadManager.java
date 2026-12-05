
package com.valtor.app;

import android.content.Context;
import android.net.Uri;

public class EitaaLeadManager {

    public static boolean registerChannel(
            Context context,
            String channelLink,
            String channelName,
            int members,
            int views,
            int posts,
            boolean hasProducts,
            boolean hasContact
    ) {

        if (context == null || channelLink == null) {
            return false;
        }

        Uri uri = Uri.parse(channelLink.trim());

        String host = uri.getHost();

        if (host == null ||
                !(host.equalsIgnoreCase("eitaa.com")
                || host.equalsIgnoreCase("www.eitaa.com"))) {
            return false;
        }

        String channelId = uri.getPath();

        if (channelId == null || channelId.equals("/")) {
            return false;
        }

        channelId = channelId.replace("/", "");

        int score = ChannelAnalyzer.calculateScore(
                members,
                views,
                posts,
                hasProducts,
                hasContact
        );

        return ChannelStorage.saveChannel(
                context,
                channelId,
                channelName,
                score
        );
    }

    public static int getTotalLeads(Context context) {
        return ChannelStorage.getChannelCount(context);
    }
}
