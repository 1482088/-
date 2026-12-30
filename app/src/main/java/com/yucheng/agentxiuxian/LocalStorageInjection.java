package com.yucheng.agentxiuxian;

/**
 * 本地存储拦截脚本
 * 注入到 WebView，让 JS 的 localStorage 读写自动转向 AndroidBridge（SharedPreferences）
 */
public class LocalStorageInjection {
    public static String getScript() {
        return "(function(){\n" +
                "  if (!window.localStorage) {\n" +
                "    const bridge = window.AndroidBridge || {};\n" +
                "    const store = {};\n" +
                "    window.localStorage = {\n" +
                "      setItem: function(k, v) { \n" +
                "        store[k] = String(v); \n" +
                "        if (bridge.saveData) bridge.saveData(k, String(v));\n" +
                "      },\n" +
                "      getItem: function(k) { \n" +
                "        if (bridge.getData) {\n" +
                "          const v = bridge.getData(k);\n" +
                "          if (v) { store[k] = v; return v; }\n" +
                "        }\n" +
                "        return store[k] || null;\n" +
                "      },\n" +
                "      removeItem: function(k) { \n" +
                "        delete store[k];\n" +
                "        if (bridge.removeData) bridge.removeData(k);\n" +
                "      },\n" +
                "      clear: function() { \n" +
                "        for (let k in store) delete store[k];\n" +
                "        if (bridge.clearAllData) bridge.clearAllData();\n" +
                "      },\n" +
                "      get length() { return Object.keys(store).length; },\n" +
                "      key: function(i) { return Object.keys(store)[i] || null; }\n" +
                "    };\n" +
                "  }\n" +
                "})();\n";
    }
}";
        