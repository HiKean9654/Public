package com.buivang.game;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.widget.Toast;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;

public class MainActivity extends Activity {
    // Bản debug dùng quảng cáo thử của Google, bản release dùng mã thật.
    private static final String AD_UNIT = BuildConfig.DEBUG
            ? "ca-app-pub-3940256099942544/5224354917"
            : "ca-app-pub-1384490477572099/8919352635";
    private WebView web;
    private RewardedAd ad;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setTextZoom(100);
        web.setBackgroundColor(0xff111a45);
        web.addJavascriptInterface(new Object() {
            @JavascriptInterface public void showRewarded() { runOnUiThread(() -> show()); }
        }, "AndroidAds");
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
        MobileAds.initialize(this, status -> {});
        load();
    }

    private void load() {
        RewardedAd.load(this, AD_UNIT, new AdRequest.Builder().build(), new RewardedAdLoadCallback() {
            @Override public void onAdLoaded(RewardedAd loaded) { ad = loaded; }
            @Override public void onAdFailedToLoad(LoadAdError error) { ad = null; }
        });
    }

    private void show() {
        if (ad == null) {
            Toast.makeText(this, "Quảng cáo chưa sẵn sàng, thử lại sau.", Toast.LENGTH_SHORT).show();
            load();
            return;
        }
        RewardedAd current = ad;
        ad = null;
        current.setFullScreenContentCallback(new FullScreenContentCallback() {
            @Override public void onAdDismissedFullScreenContent() { load(); }
        });
        current.show(this, reward -> web.evaluateJavascript("window.onAdReward()", null));
    }
}
