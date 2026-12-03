package dev.wriskit.probe;

import android.app.Notification;
import android.app.NotificationManager;
import android.content.Context;

/**
 * Android 16+ 原生 Live Updates（promoted ongoing）测试。
 *
 * <p>关键点：官方 API 是<b>请求式</b>的 {@code setRequestPromotedOngoing(true)}，
 * 而不是自己往 {@code Notification.flags} 里 OR 一个 {@code FLAG_PROMOTED_ONGOING}——
 * 裸改 flags 会在入队时被系统忽略，那样测出来"手表没反应"是假的。
 *
 * <p>全部用反射调用，避免为了一个测试把 compileSdk 抬到 36。
 */
final class Promoted {

    private Promoted() {}

    static String post(Context c, NotificationManager nm, int progress) {
        StringBuilder log = new StringBuilder();

        Notification.Builder b = new Notification.Builder(c, LiveCard.CHANNEL_MSG)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("promoted 进度卡")
                .setContentText("骑手已取餐 预计18:32送达")
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setProgress(100, progress, false)
                .setCategory(Notification.CATEGORY_PROGRESS);

        log.append("setRequestPromotedOngoing: ")
                .append(call(b, "setRequestPromotedOngoing", boolean.class, Boolean.TRUE)).append('\n');
        log.append("setShortCriticalText: ")
                .append(call(b, "setShortCriticalText", CharSequence.class, progress + "% 配送中")).append('\n');
        log.append("setStyle(ProgressStyle): ").append(progressStyle(b, progress)).append('\n');

        Notification n;
        try {
            n = b.build();
        } catch (Throwable t) {
            return log.append("build 失败: ").append(t).toString();
        }

        log.append("hasPromotableCharacteristics: ").append(promotable(n)).append('\n');

        int flag = 0;
        try {
            flag = (int) Notification.class.getField("FLAG_PROMOTED_ONGOING").get(null);
        } catch (Throwable ignored) {
            // 该 ROM 没有这个常量
        }
        log.append("FLAG 常量: ").append(flag != 0 ? "存在" : "不存在");

        nm.notify(LiveCard.TAG, LiveCard.ID, n);
        return log.toString();
    }

    private static String call(Object target, String method, Class<?> type, Object arg) {
        try {
            target.getClass().getMethod(method, type).invoke(target, arg);
            return "OK";
        } catch (NoSuchMethodException e) {
            return "系统无此方法";
        } catch (Throwable t) {
            return "失败: " + t.getClass().getSimpleName();
        }
    }

    private static String progressStyle(Notification.Builder b, int progress) {
        try {
            Class<?> ps = Class.forName("android.app.Notification$ProgressStyle");
            Object style = ps.getDeclaredConstructor().newInstance();
            try {
                ps.getMethod("setProgress", int.class).invoke(style, progress);
            } catch (NoSuchMethodException e) {
                ps.getMethod("setProgressPoints", int[].class).invoke(style, (Object) new int[]{0, progress});
            }
            b.setStyle((Notification.Style) style);
            return "OK";
        } catch (Throwable t) {
            return "系统不支持";
        }
    }

    private static String promotable(Notification n) {
        try {
            Object r = n.getClass().getMethod("hasPromotableCharacteristics").invoke(n);
            return String.valueOf(r);
        } catch (NoSuchMethodException e) {
            return "系统无此方法";
        } catch (Throwable t) {
            return "失败";
        }
    }
}
