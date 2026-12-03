package dev.wriskit.probe;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;

/** Transport: builds and posts the notification whose extras carry the protocol. */
final class LiveCard {

    static final String CHANNEL = "probe_live";
    static final String TAG = "probe";
    static final int ID = 0x7701;

    private LiveCard() {}

    static void ensureChannel(Context c, NotificationManager nm) {
        if (nm.getNotificationChannel(CHANNEL) != null) return;
        NotificationChannel ch = new NotificationChannel(
                CHANNEL, "probe", NotificationManager.IMPORTANCE_LOW);
        ch.setShowBadge(false);
        nm.createNotificationChannel(ch);
    }

    static void post(Context c, NotificationManager nm,
                     int liveType, int progress, int op, String label) {
        String title = label;
        String body;
        if (progress >= 0) body = progress + "% · 骑手已取餐 预计18:32送达";
        else if (liveType > 0) body = "骑手已取餐 预计18:32送达";
        else body = "普通通知（对照组）";

        Notification.Builder b = new Notification.Builder(c, CHANNEL)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(body)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setCategory(liveType == 3
                        ? Notification.CATEGORY_PROGRESS : Notification.CATEGORY_STATUS);

        Notification n = b.build();
        if (liveType >= 0) n.extras.putAll(LiveExtras.of(liveType, progress, op, title, body));
        nm.notify(TAG, ID, n);
    }

    static void cancel(NotificationManager nm) {
        nm.cancel(TAG, ID);
    }
}
