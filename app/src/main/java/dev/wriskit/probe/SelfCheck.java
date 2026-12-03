package dev.wriskit.probe;

import android.app.NotificationManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.provider.Settings;

/** Prints the state that decides whether anything can reach the watch. */
final class SelfCheck {

    private SelfCheck() {}

    static String report(Context c) {
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        StringBuilder sb = new StringBuilder();

        sb.append("通知权限: ").append(hasPostPermission(c) ? "OK" : "缺失 → 去系统设置允许通知")
          .append('\n');
        sb.append("通知总开关: ").append(nm != null && nm.areNotificationsEnabled() ? "开" : "关")
          .append('\n');

        boolean ours = present(nm);
        sb.append("本应用通知在通知栏: ").append(ours ? "在（说明已发出）" : "不在（没发成功或被清掉）")
          .append('\n');

        String host = hostVersion(c);
        sb.append("华为运动健康: ").append(host)
          .append('\n');

        sb.append("运动健康有通知使用权: ").append(listenerAccess(c) ? "是" : "否 → 必须去开启，否则它读不到任何通知")
          .append('\n');

        sb.append("SDK: ").append(Build.VERSION.SDK_INT)
          .append("  ").append(Build.MANUFACTURER).append(' ').append(Build.MODEL)
          .append('\n');
        sb.append('\n').append("若「本应用通知在通知栏」不是“在”，先解决这一条。");
        return sb.toString();
    }

    private static boolean hasPostPermission(Context c) {
        if (Build.VERSION.SDK_INT < 33) return true;
        return c.checkSelfPermission("android.permission.POST_NOTIFICATIONS")
                == PackageManager.PERMISSION_GRANTED;
    }

    private static boolean present(NotificationManager nm) {
        if (nm == null) return false;
        try {
            for (android.service.notification.StatusBarNotification s : nm.getActiveNotifications()) {
                if (LiveCard.TAG.equals(s.getTag()) && s.getId() == LiveCard.ID) return true;
            }
        } catch (RuntimeException ignored) {
            // some ROMs throw here; treat as unknown
        }
        return false;
    }

    private static String hostVersion(Context c) {
        try {
            android.content.pm.PackageInfo i = c.getPackageManager().getPackageInfo("com.huawei.health", 0);
            return "已安装 " + (i.versionName == null ? "?" : i.versionName);
        } catch (RuntimeException | PackageManager.NameNotFoundException e) {
            return "未安装或不可见";
        }
    }

    private static boolean listenerAccess(Context c) {
        try {
            String s = Settings.Secure.getString(c.getContentResolver(),
                    "enabled_notification_listeners");
            return s != null && s.contains("com.huawei.health");
        } catch (RuntimeException e) {
            return false;
        }
    }
}
