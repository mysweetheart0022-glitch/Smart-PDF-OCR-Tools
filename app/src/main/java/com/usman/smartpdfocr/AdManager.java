package com.usman.smartpdfocr;

import android.app.Activity;
import android.content.Context;

import androidx.annotation.NonNull;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;

public class AdManager {
    // Official Google Test Interstitial Ad Unit ID (Replace before release)
    private static final String TEST_INTERSTITIAL_ID = "ca-app-pub-3940256099942544/1033173712";
    private static InterstitialAd mInterstitialAd;
    private static long lastAdShownTime = 0;
    private static final long COOLDOWN_MS = 2 * 60 * 1000; // 2 minutes gap

    public static void loadInterstitial(Context context) {
        AdRequest adRequest = new AdRequest.Builder().build();
        InterstitialAd.load(context, TEST_INTERSTITIAL_ID, adRequest, new InterstitialAdLoadCallback() {
            @Override
            public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                mInterstitialAd = interstitialAd;
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                mInterstitialAd = null;
            }
        });
    }

    public static void showInterstitialIfReady(Activity activity, Runnable onComplete) {
        long now = System.currentTimeMillis();
        if (mInterstitialAd != null && (now - lastAdShownTime) >= COOLDOWN_MS) {
            mInterstitialAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                @Override
                public void onAdDismissedFullScreenContent() {
                    mInterstitialAd = null;
                    lastAdShownTime = System.currentTimeMillis();
                    loadInterstitial(activity);
                    if (onComplete != null) onComplete.run();
                }
            });
            mInterstitialAd.show(activity);
        } else {
            if (mInterstitialAd == null) {
                loadInterstitial(activity);
            }
            if (onComplete != null) onComplete.run();
        }
    }
}
