package dev.wriskit.probe;

import android.app.Notification;
import android.os.Bundle;

/** notification.live.* extras — verbatim copy of WristKit's XiaomiLiveRelay.send(). */
final class LiveExtras {

    /** Live View Kit only accepts enum values (DELIVERY/TAXI/FLIGHT/...). */
    static final String EVENT = "DELIVERY";

    private LiveExtras() {}

    static Bundle of(int liveType, int progress, int op, String title, String body) {
        String shown = withProgress(body, progress);

        Bundle e = new Bundle();
        e.putCharSequence(Notification.EXTRA_TITLE, title);
        e.putCharSequence(Notification.EXTRA_TEXT, shown);
        e.putString("notification.live.titleOverlay", title);
        e.putString("notification.live.contentOverlay", shown);
        e.putInt("notification.live.operation", op);
        e.putInt("notification.live.type", liveType);
        e.putString("notification.live.event", EVENT);

        Bundle capsule = new Bundle();
        capsule.putInt("notification.live.capsuleStatus", 1);
        capsule.putInt("notification.live.capsuleType", 1);
        capsule.putString("notification.live.capsuleTitle", clip(title, 24));
        capsule.putString("notification.live.capsuleContent",
                withProgress(clip(body, 40), progress));
        e.putBundle("notification.live.capsule", capsule);

        if (progress >= 0 && progress <= 100) {
            Bundle f = new Bundle();
            f.putInt("notification.live.feature.progressType", 1);
            f.putInt("notification.live.feature.progress", progress);
            f.putInt("notification.live.feature.progressColor", 0xFF3D7EFF);
            f.putInt("notification.live.feature.progressBgColor", 0x333D7EFF);
            f.putString("notification.live.feature.titleText", clip(title, 24));
            f.putString("notification.live.feature.contentText", clip(shown, 60));
            e.putBundle("notification.live.feature", f);
        }

        e.putLong("notification.live.keepTime", 60_000L);
        return e;
    }

    static String withProgress(String text, int progress) {
        if (progress < 0 || progress > 100) return text;
        String pct = progress + "%";
        if (text == null || text.isEmpty()) return pct;
        if (text.contains(pct)) return text;
        return pct + " · " + text;
    }

    static String clip(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max);
    }
}
