package dev.wriskit.probe;

import android.app.Activity;
import android.app.NotificationManager;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** UI shell. Test protocol lives in README / docs/TEST.md. */
public final class MainActivity extends Activity implements Probe.Status {

    private NotificationManager nm;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private TextView status;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        nm = getSystemService(NotificationManager.class);
        LiveCard.ensureChannel(this, nm);
        Probe.bind(ui);

        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);

        root.addView(Ui.text(this, "实况窗协议探针", 20));

        Ui.button(this, root, "① 对照组 普通通知", v -> send(-1, -1, 0, "对照组"));
        Ui.button(this, root, "② 文本卡 type=1", v -> send(1, -1, 0, "文本卡"));
        Ui.button(this, root, "③ 进度卡 type=3 65%", v -> send(3, 65, 0, "进度卡"));
        Ui.button(this, root, "④ 循环 5%→100%", v -> Probe.loop(this, nm, this));
        Ui.button(this, root, "⑤ 结束 operation=2", v -> Probe.finish(this, nm, this));
        Ui.button(this, root, "⑦ Android16 promoted 常驻", v -> promoted());
        Ui.button(this, root, "⑥ 自检状态", v -> show(SelfCheck.report(this)));

        status = Ui.text(this, "等待操作…", 13);
        status.setPadding(0, pad, 0, 0);
        root.addView(status);

        ScrollView sv = new ScrollView(this);
        sv.addView(root);
        setContentView(sv);

        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
        }
        handle(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handle(intent);
    }

    /** adb: --es mode plain|text|progress|loop|cancel */
    private void handle(Intent intent) {
        String mode = intent == null ? null : intent.getStringExtra("mode");
        if (mode == null) return;
        if ("plain".equals(mode)) send(-1, -1, 0, "adb-对照");
        else if ("text".equals(mode)) send(1, -1, 0, "adb-文本卡");
        else if ("progress".equals(mode)) send(3, 65, 0, "adb-进度卡");
        else if ("loop".equals(mode)) Probe.loop(this, nm, this);
        else if ("cancel".equals(mode)) Probe.finish(this, nm, this);
        else if ("promoted".equals(mode)) promoted();
        else if ("check".equals(mode)) show(SelfCheck.report(this));
    }

    private void send(int liveType, int progress, int op, String label) {
        Probe.send(this, nm, this, liveType, progress, op, label);
    }

    /** ⑦ Android 16 原生 promoted 常驻通知（不带任何华为私有 extras） */
    private void promoted() {
        boolean ok = LiveCard.postPromoted(this, nm, 65);
        show(ok ? "已发 promoted 常驻通知（FLAG 已设置）→ 看手表"
                : "该设备/系统没有 FLAG_PROMOTED_ONGOING，或权限未授予");
    }

    @Override
    public void show(String message) {
        if (status != null) status.setText(message);
    }

    @Override
    protected void onDestroy() {
        Probe.stop();
        super.onDestroy();
    }
}
