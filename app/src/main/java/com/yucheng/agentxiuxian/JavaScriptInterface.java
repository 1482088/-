package com.yucheng.agentxiuxian;

import android.content.SharedPreferences;
import android.webkit.JavascriptInterface;

/**
 * JS 与原生通信桥接
 * 所有玩家数据（API Key、存档、设置）都存在 SharedPreferences（本地加密存储）
 */
public class JavaScriptInterface {
    private SharedPreferences prefs;

    public JavaScriptInterface(SharedPreferences prefs) {
        this.prefs = prefs;
    }

    /**
     * 保存玩家数据（通常是 localStorage 整体序列化后的 JSON）
     */
    @JavascriptInterface
    public void saveData(String key, String value) {
        try {
            prefs.edit().putString(key, value).apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 读取玩家数据
     */
    @JavascriptInterface
    public String getData(String key) {
        try {
            return prefs.getString(key, "");
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    /**
     * 删除指定 key
     */
    @JavascriptInterface
    public void removeData(String key) {
        try {
            prefs.edit().remove(key).apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 清空所有数据（重置游戏）
     */
    @JavascriptInterface
    public void clearAllData() {
        try {
            prefs.edit().clear().apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 获取版本号（给游戏显示）
     */
    @JavascriptInterface
    public String getAppVersion() {
        return "1.9.8-android";
    }
}
