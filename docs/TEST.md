# 测试协议

## 准备

1. 安装 `app-debug.apk`，打开后允许通知权限。
2. 手机进 **华为运动健康 → 设备 → 你的手表 → 消息通知**，把「实况窗探针」加入允许列表。
   （找不到该应用时，先打开探针点一次 ①，再回来刷新列表。）
3. 戴好手表，确认手表已连上手机。

## 操作顺序

| 顺序 | 按钮 | 观察点 |
| --- | --- | --- |
| ① | 对照组：普通通知 | 基准线——记住手表上普通消息通知长什么样 |
| ② | 文本卡 type=1 | 是普通通知，还是持续存在的卡片？ |
| ③ | 进度卡 type=3（65%） | 有没有进度条？ |
| ④ | 循环 5%→100% | 进度条会不会跟着走（每 1.5 秒一帧）？ |
| ⑤ | 结束 operation=2 | 卡片是收起/消失，还是只当通知被删？ |

也可以用 adb 免点击触发：

```bash
adb shell am start -n dev.wriskit.probe/.MainActivity --es mode progress
# mode: plain | text | progress | loop | cancel
```

## 判定表

| 观察到 | 结论 | 后续方案 |
| --- | --- | --- |
| ③ 是带进度条的持续卡片，④ 进度条会动 | ✅ **零注入方案成立** | 腕刻改成独立应用发通知，不需要 root / 重打包 / hook |
| ③ 是普通通知，①②③④ 表现一致 | ❌ 宿主原生通道只做通知推送 | 实况窗只能靠宿主内 hook（需 root 或重打包），或放弃 |
| 手表上什么都没有 | ⚠️ 测试条件不成立 | 检查白名单、手表连接、`keepTime` 是否被接受 |

## 结果回报格式

```
手机型号 / 系统版本：
手表型号 / 固件：
① 对照组在手表上显示为：
② 文本卡在手表上显示为：
③ 进度卡在手表上显示为：
④ 循环进度条是否跟随：
⑤ 结束卡片是否收起：
```

## extras 字段（照抄 WristKit 实机验证过的包）

```
notification.live.type              1=基础文本模板, 3=进度可视化模板
notification.live.event             Live View Kit 合法枚举：DELIVERY/TAXI/FLIGHT/...
notification.live.titleOverlay
notification.live.contentOverlay
notification.live.operation         0=创建, 1=更新, 2=结束
notification.live.keepTime          驻留时长（毫秒）
notification.live.capsule           {capsuleStatus, capsuleType, capsuleTitle, capsuleContent}
notification.live.feature           {progressType, progress, progressColor, progressBgColor,
                                     titleText, contentText}   仅 progress>=0 时写入
```
