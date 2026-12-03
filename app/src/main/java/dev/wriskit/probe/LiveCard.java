package dev.wriskit.probe;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;

/** Transport: builds and posts the notification whose extras carry the protocol. */
final class LiveCard {

    static final String CHANNEL = "probe_live";
    /** 对照组用普通消息通道：低优先级/常驻通知常被厂商推送策略过滤掉。 */
    static final String CHANNEL_MSG = "probe_msg";
    static final String TAG = "probe";
    static final int ID = 0x7701;

    private LiveCard() {}

    static void ensureChannel(Context c, NotificationManager nm) {
        if (nm.getNotificationChannel(CHANNEL) == null) {
            NotificationChannel ch = new NotificationChannel(
                    CHANNEL, "实况卡", NotificationManager.IMPORTANCE_LOW);
            ch.setShowBadge(false);
            nm.createNotificationChannel(ch);
        }
        if (nm.getNotificationChannel(CHANNEL_MSG) == null) {
            NotificationChannel ch = new NotificationChannel(
                    CHANNEL_MSG, "普通消息", NotificationManager.IMPORTANCE_HIGH);
            ch.setShowBadge(true);
            nm.createNotificationChannel(ch);
        }
    }

    static void post(Context c, NotificationManager nm,
                     int liveType, int progress, int op, String label) {
        String title = label;
        String body;
        if (progress >= 0) body = progress + "% · 骑手已取餐 预计18:32送达";
        else if (liveType > 0) body = "骑手已取餐 预计18:32送达";
        else body = "普通通知（对照组）";

        // 对照组按「正常消息通知」发：高优先级、非常驻、会响。厂商的推送策略
        // 常把静默/常驻通知过滤掉，那样测不出通道本身通不通。
        boolean control = liveType < 0;

        Notification.Builder b = new Notification.Builder(c, control ? CHANNEL_MSG : CHANNEL)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(body)
                .setWhen(System.currentTimeMillis())
                .setShowWhen(true)
                .setOngoing(!control)
                .setOnlyAlertOnce(!control)
                .setAutoCancel(control)
                .setDefaults(control ? Notification.DEFAULT_ALL : 0)
                .setCategory(control ? Notification.CATEGORY_MESSAGE
                        : liveType == 3 ? Notification.CATEGORY_PROGRESS
                        : Notification.CATEGORY_STATUS);

        Notification n = b.build();
        if (liveType >= 0) n.extras.putAll(LiveExtras.of(liveType, progress, op, title, body));
        nm.notify(TAG, ID, n);
    }

    static void cancel(NotificationManager nm) {
        nm.cancel(TAG, ID);
    }
}
