
package com.valtor.app;

import android.net.Uri;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Set;

public class EitaaChannelDiscovery {

    public static ArrayList<String> extractChannels(String text) {

        Set<String> uniqueChannels = new LinkedHashSet<>();

        if (text == null || text.trim().isEmpty()) {
            return new ArrayList<>();
        }

        String[] items = text.split("\\s+");

        for (String item : items) {

            String link = item.trim();

            link = link.replaceAll("^[\\[\\(<]+", "");
            link = link.replaceAll("[\\]\\)>،,؛;.!؟]+$", "");

            if (!link.contains("eitaa.com")) {
                continue;
            }

            if (!link.startsWith("http://")
                    && !link.startsWith("https://")) {
                link = "https://" + link;
            }

            try {
                Uri uri = Uri.parse(link);
                String host = uri.getHost();

                if (host == null ||
                        !(host.equalsIgnoreCase("eitaa.com")
                        || host.equalsIgnoreCase("www.eitaa.com"))) {
                    continue;
                }

                String path = uri.getPath();

                if (path == null || path.equals("/")) {
                    continue;
                }

                String channel = path.replace("/", "").trim();

                if (!channel.isEmpty()) {
                    uniqueChannels.add(
                            "https://eitaa.com/" + channel
                    );
                }

            } catch (Exception ignored) {
            }
        }

        return new ArrayList<>(uniqueChannels);
    }

    public static int getChannelCount(String text) {
        return extractChannels(text).size();
    }
}
