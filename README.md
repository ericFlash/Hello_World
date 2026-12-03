# 实况窗协议探针（probe-live）

只验证一个问题：**普通应用自己发的通知，带上华为 `notification.live.*` extras，
华为运动健康会不会原生地当「实况窗」下发到手表？**

## 为什么这件事决定一切

WristKit 的下发链路是宿主进程内反射调用私有方法：

```java
Class.forName("crt")                                        // 宿主混淆类
handler.getDeclaredMethod("b", StatusBarNotification.class) // crt.b(sbn)
forward.invoke(handler, packet);                            // 下发到手表
```

即：实况窗必须由宿主进程内的 `crt.b()` 下发 → 无 root 就必须重打包宿主。

**如果本测试证明「带 live extras 的通知走原生通道也能变实况窗」**，那整条注入链路都不需要：
不 root、不重打包、不 hook，独立应用发通知即可。

## 构建（本机无 JDK/SDK，走 GitHub Actions）

仓库自带 `.github/workflows/build.yml`（配方同 CaffeineTracker）：
`setup-java 17 → android-actions/setup-android@v3 → gradle wrapper 8.9 → ./gradlew assembleDebug`

推送后到 `Actions → Build APK → Artifacts` 下载 `probe-live-apk.zip`，解压得 `app-debug.apk`。

本工程零第三方依赖（纯 Java + 系统 API，无 AndroidX / Kotlin），构建面最小。

## 测试协议与判定

见 [docs/TEST.md](docs/TEST.md)。

## 代码结构

| 文件 | 作用 |
| --- | --- |
| `app/src/main/java/dev/wriskit/probe/MainActivity.java` | 界面与五个测试按钮 |
| `app/src/main/java/dev/wriskit/probe/LiveCard.java` | 通知与 `notification.live.*` extras（逐字照抄 `XiaomiLiveRelay.send()`） |

## 注意

- 本目录历史来自 `ericFlash/Hello_World`（2017 年的 `Initial commit`），其原始 README 内容保留在
  `docs/HelloWorld-2017-README.md`。
- 源码含中文字符串，`app/build.gradle.kts` 已显式固定 `options.encoding = "UTF-8"`。
