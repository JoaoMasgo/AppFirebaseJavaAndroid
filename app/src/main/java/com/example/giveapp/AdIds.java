package com.example.giveapp;

public class AdIds {

    public static final boolean USE_TEST_ADS = false;

    private static final String TEST_BANNER =
            "ca-app-pub-3940256099942544/6300978111";

    private static final String TEST_INTERSTITIAL =
            "ca-app-pub-3940256099942544/1033173712";

    private static final String TEST_REWARDED =
            "ca-app-pub-3940256099942544/5224354917";

    private static final String PROD_BANNER =
            "ca-app-pub-6469880512290630/7142676462";

    private static final String PROD_INTERSTITIAL =
            "ca-app-pub-6469880512290630/8455758136";

    private static final String PROD_REWARDED =
            "ca-app-pub-6469880512290630/2525209379";

    public static String banner() {
        if (USE_TEST_ADS) {
            return TEST_BANNER;
        }

        return PROD_BANNER;
    }

    public static String interstitial() {
        if (USE_TEST_ADS) {
            return TEST_INTERSTITIAL;
        }

        return PROD_INTERSTITIAL;
    }

    public static String rewarded() {
        if (USE_TEST_ADS) {
            return TEST_REWARDED;
        }

        return PROD_REWARDED;
    }
}