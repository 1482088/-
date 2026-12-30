# Agent修仙 APK 编译指南

## 快速开始（3步）

### 1️⃣ 推送到 GitHub

```bash
cd agent-xiuxian-android
git init
git add .
git commit -m "Initial Agent修仙 APK project"
git remote add origin https://github.com/YOUR_USERNAME/agent-xiuxian-android.git
git push -u origin main
```

### 2️⃣ 启用 GitHub Actions

- 进入 GitHub repo → **Actions** 标签页
- 点击 "I understand my workflows, go ahead and enable them"
- 自动触发工作流

### 3️⃣ 下载 APK

- 等待构建完成（约 5-10 分钟）
- **Actions** → **Build APK** → **Artifacts** → 下载 `app-debug.apk`

---

## 本地编译替代方案

如果你有 Android Studio 或已安装 SDK：

```bash
cd agent-xiuxian-android

# 生成 Gradle Wrapper
gradle wrapper --gradle-version 8.1

# 编译 APK
./gradlew assembleDebug

# APK 位置
# app/build/outputs/apk/debug/app-debug.apk
```

---

## 安装到手机

```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

---

## 项目结构

```
agent-xiuxian-android/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/yucheng/agentxiuxian/
│   │   │   │   ├── MainActivity.java          # WebView 容器
│   │   │   │   ├── JavaScriptInterface.java   # JS 桥接
│   │   │   │   └── LocalStorageInjection.java # localStorage 拦截
│   │   │   ├── assets/
│   │   │   │   ├── index.html                 # 游戏主文件（已修复 API 兼容性）
│   │   │   │   ├── Alpha宇宙音乐.mp3
│   │   │   │   ├── bgm-handpan.mp3
│   │   │   │   ├── bgm-universe.mp3
│   │   │   │   └── handpan音乐.mp3
│   │   │   ├── res/
│   │   │   │   └── values/themes.xml          # Material NoActionBar 主题
│   │   │   └── AndroidManifest.xml
│   │   └── test/
│   ├── build.gradle
│   └── ...
├── build.gradle
├── settings.gradle
├── gradle.properties
└── .github/workflows/build-apk.yml
```

---

## 关键特性

✅ **API 兼容性修复**（7 个函数处理中转站格式）
✅ **数据本地化**（SharedPreferences + localStorage 桥接）
✅ **完全离线**（所有资源打包在 APK 内）
✅ **支持自定义 API**（测试连接按钮）

---

## 验证清单

部署 APK 后，测试以下功能：

- [ ] 应用成功安装
- [ ] 游戏界面正常加载
- [ ] 能输入 API Key 并保存
- [ ] 能加载用户存档
- [ ] 能听音乐（4 个 MP3 文件）
- [ ] 离线状态下数据仍保留
