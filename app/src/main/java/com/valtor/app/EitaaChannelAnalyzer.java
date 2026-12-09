package com.valtor.app;

import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class EitaaChannelAnalyzer {

    public static JSONObject analyze(String channelLink) throws Exception {
        JSONObject result = new JSONObject();
        String normalized = normalizeLink(channelLink);

        HttpURLConnection connection = (HttpURLConnection)
            new URL(normalized).openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(12000);
        connection.setReadTimeout(12000);
        connection.setInstanceFollowRedirects(true);
        connection.setRequestProperty("User-Agent",
            "Mozilla/5.0 (Linux; Android 10) AppleWebKit/537.36 Chrome/120 Mobile Safari/537.36");
        connection.setRequestProperty("Accept",
            "text/html,application/xhtml+xml");

        try {
            int code = connection.getResponseCode();
            result.put("httpStatus", code);
            if (code < 200 || code >= 400) {
                result.put("success", false);
                result.put("message", "صفحه کانال با پاسخ HTTP " + code + " در دسترس نبود.");
                return result;
            }

            StringBuilder html = new StringBuilder();
            try (InputStream input = connection.getInputStream();
                 BufferedReader reader = new BufferedReader(
                     new InputStreamReader(input, StandardCharsets.UTF_8))) {
                char[] buffer = new char[4096];
                int count;
                int total = 0;
                while ((count = reader.read(buffer)) != -1 && total < 600000) {
                    html.append(buffer, 0, count);
                    total += count;
                }
            }

            String page = html.toString();
            String title = metaContent(page, "og:title");
            String description = metaContent(page, "og:description");
            String image = metaContent(page, "og:image");

            if (title.isEmpty()) title = htmlTitle(page);
            title = clean(title);
            description = clean(description);

            result.put("success", true);
            result.put("channelName", title);
            result.put("description", description);
            result.put("image", image);
            result.put("publicContact", findPublicContact(page));
            result.put("publicManagerName", findPublicManagerName(page));
            result.put("resolvedUrl", connection.getURL().toString());
            result.put("metadataFound",
                !title.isEmpty() || !description.isEmpty() || !image.isEmpty());

            // Public pages may expose these values in their visible HTML.
            result.put("members", findCount(page,
                "(?:اعضا|دنبال.?کننده|members|subscribers)\\D{0,30}([\\d,٬.]+)"));
            result.put("views", findCount(page,
                "(?:بازدید|views)\\D{0,30}([\\d,٬.]+)"));
            result.put("posts", findCount(page,
                "(?:پست|ارسال|posts)\\D{0,30}([\\d,٬.]+)"));

            if (!result.optBoolean("metadataFound")) {
                result.put("message",
                    "صفحه باز شد، اما اطلاعات عمومی قابل استخراج در HTML پیدا نشد.");
            }
            return result;
        } finally {
            connection.disconnect();
        }
    }

    private static String normalizeLink(String link) throws Exception {
        String value = link == null ? "" : link.trim();
        if (!value.startsWith("https://") && !value.startsWith("http://")) {
            value = "https://" + value;
        }
        URL url = new URL(value);
        String host = url.getHost();
        if (host == null || !(host.equalsIgnoreCase("eitaa.com")
            || host.equalsIgnoreCase("www.eitaa.com"))) {
            throw new IllegalArgumentException("فقط لینک عمومی eitaa.com مجاز است.");
        }
        if (url.getPath() == null || url.getPath().equals("/")
            || url.getPath().contains("..")) {
            throw new IllegalArgumentException("شناسه کانال معتبر نیست.");
        }
        return "https://eitaa.com" + url.getPath();
    }

    private static String metaContent(String html, String property) {
        Pattern p = Pattern.compile(
            "<meta[^>]+(?:property|name)=[\\\"']" + Pattern.quote(property)
            + "[\\\"'][^>]+content=[\\\"']([^\\\"']*)[\\\"'][^>]*>",
            Pattern.CASE_INSENSITIVE);
        Matcher m = p.matcher(html);
        if (m.find()) return decode(m.group(1));

        p = Pattern.compile(
            "<meta[^>]+content=[\\\"']([^\\\"']*)[\\\"'][^>]+(?:property|name)=[\\\"']"
            + Pattern.quote(property) + "[\\\"'][^>]*>",
            Pattern.CASE_INSENSITIVE);
        m = p.matcher(html);
        return m.find() ? decode(m.group(1)) : "";
    }

    private static String htmlTitle(String html) {
        Matcher m = Pattern.compile("<title[^>]*>(.*?)</title>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL).matcher(html);
        return m.find() ? decode(m.group(1).trim()) : "";
    }

    private static int findCount(String html, String regex) {
        Matcher m = Pattern.compile(regex, Pattern.CASE_INSENSITIVE).matcher(
            html.replaceAll("<[^>]+>", " "));
        if (!m.find()) return -1;
        try {
            return Integer.parseInt(m.group(1).replaceAll("[^0-9]", ""));
        } catch (Exception e) {
            return -1;
        }
    }


    private static String findPublicContact(String html) {
        String visible = html.replaceAll("(?is)<script.*?</script>|<style.*?</style>", " ")
            .replaceAll("<[^>]+>", " ").replace("&amp;", "&").replaceAll("\\s+", " ");
        Matcher m = Pattern.compile("(?i)(?:ارتباط|تماس|سفارش|پشتیبانی|مدیر|ادمین)[^@]{0,100}(@[A-Za-z0-9_]{5,})").matcher(visible);
        return m.find() ? m.group(1) : "";
    }

    private static String findPublicManagerName(String html) {
        String visible = html.replaceAll("(?is)<script.*?</script>|<style.*?</style>", " ")
            .replaceAll("<[^>]+>", " ").replace("&nbsp;", " ").replaceAll("\\s+", " ");
        Matcher m = Pattern.compile("(?i)(?:مدیر\\s*کانال|مدیر|ادمین)\\s*[:：-]\\s*([\\p{L}\\p{M} ._-]{2,35})").matcher(visible);
        return m.find() ? m.group(1).trim() : "";
    }

    private static String clean(String value) {
        return value == null ? "" : value.replaceAll("\\s+", " ").trim();
    }

    private static String decode(String value) {
        return value == null ? "" : value
            .replace("&amp;", "&").replace("&quot;", "\"")
            .replace("&#39;", "'").replace("&lt;", "<")
            .replace("&gt;", ">").replace("&nbsp;", " ").trim();
    }
}
