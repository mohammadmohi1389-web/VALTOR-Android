
package com.valtor.app;

public class ChannelAnalyzer {

    public static int calculateScore(
            int members,
            int views,
            int posts,
            boolean hasProducts,
            boolean hasContact
    ) {
        int score = 0;

        if (members >= 500) score += 20;
        else if (members >= 100) score += 10;

        if (views >= 300) score += 25;
        else if (views >= 100) score += 15;

        if (posts >= 10) score += 15;
        else if (posts >= 5) score += 10;

        if (hasProducts) score += 25;
        if (hasContact) score += 15;

        return Math.min(score, 100);
    }

    public static String getCategory(int score) {
        if (score >= 80) return "مشتری بسیار مناسب";
        if (score >= 60) return "مشتری مناسب";
        if (score >= 40) return "نیازمند بررسی";
        return "اولویت پایین";
    }
}
