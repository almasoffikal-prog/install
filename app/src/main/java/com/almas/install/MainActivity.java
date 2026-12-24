package com.almas.install;

import android.app.Activity;
import android.app.PendingIntent;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class MainActivity extends Activity {
    private static final String TARGET_PACKAGE_NAME = "kz.qazter";
    private static final String RELEASE_API =
            "https://api.github.com/repos/almasoffikal-prog/qazter/releases/latest";
    private static final String RELEASE_DOWNLOAD_PREFIX =
            "https://github.com/almasoffikal-prog/qazter/releases/download/";
    private static final int BLACK = Color.rgb(0, 0, 0);
    private static final int CARD = Color.rgb(31, 31, 31);
    private static final int SURFACE = Color.rgb(40, 41, 44);
    private static final int WHITE = Color.rgb(255, 255, 255);
    private static final int MUTED = Color.rgb(160, 160, 168);
    private static final int PINK = Color.rgb(244, 63, 94);
    private static final int GREEN = Color.rgb(52, 211, 153);

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private int step = 1;
    private boolean downloading = false;
    private String statusMessage = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(BLACK);
        getWindow().setNavigationBarColor(BLACK);
        render();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (step == 4) {
            render();
        }
    }

    @Override
    protected void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }

    private void render() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BLACK);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(28), dp(42), dp(28), dp(28));
        scroll.addView(page);
        setContentView(scroll);

        addText(page, step + " / 4", 14, MUTED, false);
        addGap(page, 8);

        if (step == 1) {
            renderPlayMarketStep(page);
        } else if (step == 2) {
            renderProfileStep(page);
        } else if (step == 3) {
            renderProtectStep(page);
        } else {
            renderPermissionStep(page);
        }
    }

    private void renderPlayMarketStep(LinearLayout page) {
        addText(page, "Play Market-ті ашыңыз", 27, WHITE, true);
        addGap(page, 24);

        LinearLayout card = card();
        card.setGravity(Gravity.CENTER);
        card.setPadding(dp(24), dp(34), dp(24), dp(34));

        TextView play = addText(card, "▶", 46, GREEN, true);
        play.setGravity(Gravity.CENTER);
        GradientDrawable ring = rounded(SURFACE, dp(25), PINK, dp(3));
        play.setBackground(ring);
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(104), dp(104));
        iconParams.gravity = Gravity.CENTER_HORIZONTAL;
        // Keep the icon in a fixed square, matching the reference layout.
        play.setLayoutParams(iconParams);
        addGap(card, 14);
        addText(card, "Play Market", 18, WHITE, false).setGravity(Gravity.CENTER);
        page.addView(card, matchWidth());

        addGap(page, 28);
        addButton(page, "Play Market-ті ашу", false, this::openPlayMarket);
        addGap(page, 10);
        addButton(page, "Келесі →", true, () -> {
            step = 2;
            render();
        });
    }

    private void renderProfileStep(LinearLayout page) {
        addText(page, "Профиль суретін басыңыз", 27, WHITE, true);
        addGap(page, 28);

        LinearLayout search = new LinearLayout(this);
        search.setOrientation(LinearLayout.HORIZONTAL);
        search.setGravity(Gravity.CENTER_VERTICAL);
        search.setPadding(dp(18), dp(14), dp(14), dp(14));
        search.setBackground(rounded(SURFACE, dp(32), Color.TRANSPARENT, 0));

        TextView searchIcon = makeText("⌕", 27, MUTED, false);
        searchIcon.setGravity(Gravity.CENTER);
        search.addView(searchIcon, new LinearLayout.LayoutParams(dp(30), dp(34)));
        TextView label = makeText("Іздеу", 16, MUTED, false);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(0, -2, 1f);
        labelParams.leftMargin = dp(8);
        search.addView(label, labelParams);

        TextView bell = makeText("♧", 23, MUTED, false);
        bell.setGravity(Gravity.CENTER);
        search.addView(bell, new LinearLayout.LayoutParams(dp(34), dp(36)));

        TextView avatar = makeText("A", 17, WHITE, true);
        avatar.setGravity(Gravity.CENTER);
        avatar.setBackground(rounded(Color.rgb(83, 66, 220), dp(24), PINK, dp(3)));
        LinearLayout.LayoutParams avatarParams = new LinearLayout.LayoutParams(dp(48), dp(48));
        avatarParams.leftMargin = dp(8);
        search.addView(avatar, avatarParams);

        LinearLayout frame = card();
        frame.setPadding(dp(14), dp(14), dp(14), dp(14));
        frame.addView(search, matchWidth());
        page.addView(frame, matchWidth());

        addGap(page, 22);
        addText(page, "Play Market ішіндегі профиль белгішесін табыңыз. Бұл экран — бағыттаушы үлгі.", 15, MUTED, false);
        addGap(page, 26);
        addBackNext(page, 1, 3);
    }

    private void renderProtectStep(LinearLayout page) {
        addText(page, "Play Protect қосулы қалсын", 27, WHITE, true);
        addGap(page, 24);

        LinearLayout safeCard = card();
        safeCard.setPadding(dp(20), dp(22), dp(20), dp(22));
        addText(safeCard, "✓", 36, GREEN, true);
        addGap(safeCard, 8);
        addText(safeCard, "Қорғанысты өшіру қажет емес", 19, WHITE, true);
        addGap(safeCard, 10);
        addText(safeCard,
                "Google Play Protect қолданбаларды тексеруді жалғастырады. Бұл орнатқыш оның сканерлеуін немесе басқа қауіпсіздік баптауларын өзгертпейді.",
                15, MUTED, false);
        page.addView(safeCard, matchWidth());

        addGap(page, 24);
        addBackNext(page, 2, 4);
    }

    private void renderPermissionStep(LinearLayout page) {
        addText(page, "Орнатуға рұқсат беріңіз", 27, WHITE, true);
        addGap(page, 20);

        LinearLayout card = card();
        card.setPadding(dp(18), dp(20), dp(18), dp(20));
        addText(card, "Тек осы қолданбаға арналған рұқсат", 18, WHITE, true);
        addGap(card, 10);
        addText(card,
                "Android баптауында ALMAS Install үшін «Осы көзден қолданбаларды орнатуға рұқсат беру» параметрін қосыңыз. Файлдарға жалпы рұқсат сұралмайды.",
                15, MUTED, false);
        addGap(card, 16);

        boolean allowed = canInstallPackages();
        TextView state = addText(card,
                allowed ? "Күйі: рұқсат берілген" : "Күйі: рұқсат әлі берілмеген",
                14, allowed ? GREEN : PINK, true);
        page.addView(card, matchWidth());

        addGap(page, 18);
        addButton(page, allowed ? "Рұқсат баптауы ашық" : "Рұқсат беру баптауын ашу",
                false, this::openInstallPermissionSettings);
        addGap(page, 10);

        Button install = addButton(page, downloading ? "Жүктелуде..." : "QazTer-ді жүктеу және орнату",
                true, this::beginDownload);
        install.setEnabled(allowed && !downloading);
        if (!install.isEnabled()) {
            install.setAlpha(0.55f);
        }

        if (!statusMessage.isEmpty()) {
            addGap(page, 14);
            addText(page, statusMessage, 14, MUTED, false);
        }
        addGap(page, 18);
        addButton(page, "← Артқа", false, () -> {
            if (!downloading) {
                step = 3;
                statusMessage = "";
                render();
            }
        });
    }

    private void addBackNext(LinearLayout page, int backStep, int nextStep) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        Button back = button("←", false, () -> {
            step = backStep;
            render();
        });
        row.addView(back, new LinearLayout.LayoutParams(dp(72), dp(54)));

        Button next = button("Келесі →", true, () -> {
            step = nextStep;
            render();
        });
        LinearLayout.LayoutParams nextParams = new LinearLayout.LayoutParams(0, dp(54), 1f);
        nextParams.leftMargin = dp(10);
        row.addView(next, nextParams);
        page.addView(row, matchWidth());
    }

    private void openPlayMarket() {
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_APP_MARKET);
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException ex) {
            Toast.makeText(this, "Бұл құрылғыда Play Market табылмады.", Toast.LENGTH_LONG).show();
        }
    }

    private void openInstallPermissionSettings() {
        if (Build.VERSION.SDK_INT < 26) {
            return;
        }
        try {
            Intent intent = new Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:" + getPackageName())
            );
            startActivity(intent);
        } catch (ActivityNotFoundException ex) {
            Toast.makeText(this, "Android орнату рұқсатының баптауын аша алмады.", Toast.LENGTH_LONG).show();
        }
    }

    private boolean canInstallPackages() {
        return Build.VERSION.SDK_INT < 26 || getPackageManager().canRequestPackageInstalls();
    }

    private void beginDownload() {
        if (downloading) {
            return;
        }
        if (!canInstallPackages()) {
            Toast.makeText(this, "Алдымен осы қолданбаға орнату рұқсатын беріңіз.", Toast.LENGTH_LONG).show();
            openInstallPermissionSettings();
            return;
        }

        downloading = true;
        statusMessage = "GitHub релизі тексеріліп жатыр...";
        render();

        executor.execute(() -> {
            try {
                ReleaseAsset asset = fetchLatestReleaseAsset();
                File apk = downloadAndVerify(asset);
                verifyTargetPackage(apk);
                stageInstall(apk);
                mainHandler.post(() -> {
                    downloading = false;
                    statusMessage = "APK тексерілді. Android растау терезесін күтіңіз.";
                    render();
                });
            } catch (Exception ex) {
                mainHandler.post(() -> {
                    downloading = false;
                    statusMessage = "Қате: " + safeMessage(ex);
                    render();
                });
            }
        });
    }

    private ReleaseAsset fetchLatestReleaseAsset() throws Exception {
        String json = readText(RELEASE_API, 2 * 1024 * 1024);
        JSONObject release = new JSONObject(json);
        JSONArray assets = release.getJSONArray("assets");
        String tag = release.optString("tag_name", "latest");

        for (int i = 0; i < assets.length(); i++) {
            JSONObject item = assets.getJSONObject(i);
            String name = item.optString("name", "");
            String url = item.optString("browser_download_url", "");
            String digest = item.optString("digest", "");
            long size = item.optLong("size", -1L);

            if (name.toLowerCase(Locale.ROOT).endsWith(".apk")
                    && !name.toLowerCase(Locale.ROOT).endsWith(".apk.sha256")) {
                if (!url.startsWith(RELEASE_DOWNLOAD_PREFIX)) {
                    throw new SecurityException("APK жүктеу мекенжайы рұқсат етілмеген.");
                }
                if (!digest.matches("sha256:[0-9a-fA-F]{64}")) {
                    throw new SecurityException("GitHub релизінде жарамды SHA-256 хэші жоқ.");
                }
                if (size <= 0 || size > 100L * 1024L * 1024L) {
                    throw new SecurityException("APK көлемі жарамсыз.");
                }
                return new ReleaseAsset(name, url, digest.substring("sha256:".length()), size, tag);
            }
        }
        throw new IllegalStateException("Соңғы релизден APK табылмады.");
    }

    private File downloadAndVerify(ReleaseAsset asset) throws Exception {
        File temp = new File(getCacheDir(), "qazter-download.apk.part");
        File apk = new File(getCacheDir(), asset.name);
        if (temp.exists() && !temp.delete()) {
            throw new IllegalStateException("Уақытша файлды тазалау мүмкін болмады.");
        }

        HttpURLConnection connection = (HttpURLConnection) new URL(asset.url).openConnection();
        connection.setInstanceFollowRedirects(true);
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(30000);
        connection.setRequestProperty("User-Agent", "ALMAS-Install-Android");
        connection.connect();

        try {
            int code = connection.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) {
                throw new IllegalStateException("GitHub APK жүктеуді қайтарды: HTTP " + code);
            }

            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            long total = 0;
            byte[] buffer = new byte[32 * 1024];

            try (InputStream input = connection.getInputStream();
                 FileOutputStream output = new FileOutputStream(temp)) {
                int count;
                while ((count = input.read(buffer)) != -1) {
                    total += count;
                    if (total > 100L * 1024L * 1024L) {
                        throw new IllegalStateException("APK рұқсат етілген көлемнен үлкен.");
                    }
                    digest.update(buffer, 0, count);
                    output.write(buffer, 0, count);
                }
                output.flush();
                output.getFD().sync();
            }
            if (total != asset.size) {
                throw new SecurityException("Жүктелген файл өлшемі релиз дерегімен сәйкес емес.");
            }

            String actual = toHex(digest.digest());
            if (!actual.equalsIgnoreCase(asset.sha256)) {
                throw new SecurityException("SHA-256 тексеруі өтпеді. Орнату тоқтатылды.");
            }

            if (apk.exists() && !apk.delete()) {
                throw new IllegalStateException("Ескі APK файлын ауыстыру мүмкін болмады.");
            }
            if (!temp.renameTo(apk)) {
                throw new IllegalStateException("Тексерілген APK файлын сақтау мүмкін болмады.");
            }
            return apk;
        } finally {
            connection.disconnect();
            if (temp.exists()) {
                //noinspection ResultOfMethodCallIgnored
                temp.delete();
            }
        }
    }

    @SuppressWarnings("deprecation")
    private void verifyTargetPackage(File apk) throws Exception {
        PackageInfo info = getPackageManager().getPackageArchiveInfo(apk.getAbsolutePath(), 0);
        if (info == null || !TARGET_PACKAGE_NAME.equals(info.packageName)) {
            String actual = info == null ? "анықталмады" : info.packageName;
            throw new SecurityException(
                    "Бұл APK QazTer емес. Күтілген пакет: " + TARGET_PACKAGE_NAME
                            + ", алынғаны: " + actual
            );
        }
    }

    private void stageInstall(File apk) throws Exception {
        PackageInstaller installer = getPackageManager().getPackageInstaller();
        PackageInstaller.SessionParams params =
                new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);
        params.setAppPackageName(TARGET_PACKAGE_NAME);
        int sessionId = installer.createSession(params);

        try (PackageInstaller.Session session = installer.openSession(sessionId)) {
            try (FileInputStream input = new FileInputStream(apk);
                 OutputStream output = session.openWrite("base.apk", 0, apk.length())) {
                byte[] buffer = new byte[32 * 1024];
                int count;
                while ((count = input.read(buffer)) != -1) {
                    output.write(buffer, 0, count);
                }
                session.fsync(output);
            }

            Intent callback = new Intent(this, InstallStatusReceiver.class);
            callback.setAction(InstallStatusReceiver.ACTION_PREFIX + sessionId);
            int flags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= 31) {
                flags |= PendingIntent.FLAG_MUTABLE;
            }
            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    this, sessionId, callback, flags
            );
            session.commit(pendingIntent.getIntentSender());
        } finally {
            // The package installer has its own staged copy after commit.
            //noinspection ResultOfMethodCallIgnored
            apk.delete();
        }
    }

    private String readText(String address, int maxBytes) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        connection.setConnectTimeout(12000);
        connection.setReadTimeout(20000);
        connection.setRequestProperty("Accept", "application/vnd.github+json");
        connection.setRequestProperty("User-Agent", "ALMAS-Install-Android");
        try {
            int code = connection.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) {
                throw new IllegalStateException("GitHub API қатесі: HTTP " + code);
            }
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int total = 0;
            try (InputStream input = connection.getInputStream()) {
                int count;
                while ((count = input.read(buffer)) != -1) {
                    total += count;
                    if (total > maxBytes) {
                        throw new IllegalStateException("GitHub жауабы тым үлкен.");
                    }
                    output.write(buffer, 0, count);
                }
            }
            return output.toString(StandardCharsets.UTF_8.name());
        } finally {
            connection.disconnect();
        }
    }

    private static String toHex(byte[] bytes) {
        StringBuilder result = new StringBuilder(bytes.length * 2);
        for (byte value : bytes) {
            result.append(String.format(Locale.ROOT, "%02x", value & 0xff));
        }
        return result.toString();
    }

    private static String safeMessage(Exception ex) {
        String message = ex.getMessage();
        if (message == null || message.trim().isEmpty()) {
            return "Белгісіз қате. Интернетті және релиз деректерін тексеріңіз.";
        }
        return message.length() > 150 ? message.substring(0, 150) : message;
    }

    private LinearLayout card() {
        LinearLayout view = new LinearLayout(this);
        view.setOrientation(LinearLayout.VERTICAL);
        view.setBackground(rounded(CARD, dp(22), Color.TRANSPARENT, 0));
        return view;
    }

    private TextView makeText(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setGravity(Gravity.CENTER_VERTICAL);
        if (bold) {
            view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }
        return view;
    }

    private TextView addText(LinearLayout parent, String value, int size, int color, boolean bold) {
        TextView view = makeText(value, size, color, bold);
        parent.addView(view, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        return view;
    }

    private Button addButton(LinearLayout parent, String label, boolean primary, Runnable action) {
        Button button = button(label, primary, action);
        parent.addView(button, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(56)
        ));
        return button;
    }

    private Button button(String label, boolean primary, Runnable action) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextSize(16);
        button.setAllCaps(false);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setTextColor(primary ? BLACK : WHITE);
        button.setPadding(dp(12), 0, dp(12), 0);
        button.setBackground(rounded(primary ? WHITE : SURFACE, dp(16), Color.TRANSPARENT, 0));
        button.setOnClickListener(view -> action.run());
        return button;
    }

    private void addGap(LinearLayout parent, int height) {
        View gap = new View(this);
        parent.addView(gap, new LinearLayout.LayoutParams(1, dp(height)));
    }

    private GradientDrawable rounded(int color, int radius, int strokeColor, int strokeWidth) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        if (strokeWidth > 0) {
            drawable.setStroke(strokeWidth, strokeColor);
        }
        return drawable;
    }

    private LinearLayout.LayoutParams matchWidth() {
        return new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private static final class ReleaseAsset {
        final String name;
        final String url;
        final String sha256;
        final long size;
        final String tag;

        ReleaseAsset(String name, String url, String sha256, long size, String tag) {
            this.name = name;
            this.url = url;
            this.sha256 = sha256;
            this.size = size;
            this.tag = tag;
        }
    }
}
