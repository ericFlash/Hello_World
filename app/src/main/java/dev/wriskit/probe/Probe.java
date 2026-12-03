package dev.wriskit.probe;

import android.app.NotificationManager;
import android.content.Context;
import android.os.Handler;

/** Probe actions: single shot, progress loop, end frame. */
final class Probe {

    /** Callback into the Activity for the status line. */
    interface Status { void show(String text); }

    private static Runnable tick;
    private static Handler ui;

    private Probe() {}

    static void bind(Handler handler) {
        ui = handler;
    }

    static void send(Context c, NotificationManager nm, Status st,
                     int liveType, int progress, int op, String label) {
        LiveCard.post(c, nm, liveType, progress, op, label);
        st.show("已发 " + label + (liveType >= 0 ? " type=" + liveType : " 无 extras"));
    }

    static void loop(Context c, NotificationManager nm, final Status st) {
        stop();
        final int[] p = {5};
        tick = () -> {
            send(c, nm, st, 3, p[0], p[0] == 5 ? 0 : 1, "循环");
            p[0] += 10;
            if (p[0] <= 100 && ui != null) ui.postDelayed(tick, 1500L);
            else tick = null;
        };
        if (ui != null) ui.post(tick);
    }

    static void finish(Context c, NotificationManager nm, Status st) {
        stop();
        send(c, nm, st, 1, -1, 2, "已结束");
        if (ui != null) ui.postDelayed(() -> LiveCard.cancel(nm), 1200L);
    }

    static void stop() {
        if (tick != null && ui != null) ui.removeCallbacks(tick);
        tick = null;
    }
}
