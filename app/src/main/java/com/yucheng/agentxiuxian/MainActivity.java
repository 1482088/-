package com.yucheng.agentxiuxian;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.webkit.ConsoleMessage;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {

    private WebView webView;
    private static final String TAG = "AgentXiuXian";
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sharedPreferences = getSharedPreferences("agentxiuxian_data", Context.MODE_PRIVATE);

        webView = findViewById(R.id.webview);
        
        // 配置 WebView
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        
        // 安卓 10+ 允许不安全的 http（用于中转站）
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        }

        // 本地存储路径
        String databasePath = getFilesDir().getAbsolutePath();
        settings.setDatabasePath(databasePath);
        settings.setAppCachePath(databasePath + "/cache");
        settings.setAppCacheEnabled(true);

        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onConsoleMessage(ConsoleMessage consoleMessage) {
                Log.d(TAG, "JS: " + consoleMessage.message());
                return true;
            }
        });

        // 注册 JS 桥接对象（玩家 Key 和存档数据本地化）
        webView.addJavascriptInterface(new JavaScriptInterface(sharedPreferences), "AndroidBridge");

        // 加载本地 HTML
        try {
            String htmlContent = loadAssetFile("index.html");
            webView.loadDataWithBaseURL(
                "file:///android_asset/",
                htmlContent,
                "text/html",
                "utf-8",
                null
            );
            
            // 加载后注入 localStorage 拦截脚本（延迟 500ms 确保页面就绪）
            webView.postDelayed(() -> {
                String injectionScript = LocalStorageInjection.getScript();
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                    webView.evaluateJavascript(injectionScript, null);
                } else {
                    webView.loadUrl("javascript:" + injectionScript);
                }
            }, 500);
            
        } catch (IOException e) {
            Log.e(TAG, "Error loading HTML", e);
            webView.loadData("<h1>Failed to load game</h1>", "text/html", "utf-8");
        }
    }

    private String loadAssetFile(String filename) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (InputStream is = getAssets().open(filename);
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
        }
        return sb.toString();
    }

    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (webView != null) {
            webView.destroy();
        }
    }
}
