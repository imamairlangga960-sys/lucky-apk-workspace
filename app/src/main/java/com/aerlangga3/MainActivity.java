package com.aerlangga3;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.text.InputType;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {

    private static final String PREFS_NAME = "BecakSurabayaPrefs";
    private static final String KEY_MONEY = "money";
    private static final String KEY_DRIVER_NAME = "driver_name";
    private static final String KEY_HUNGER = "hunger";
    private static final String KEY_THIRST = "thirst";
    private static final String KEY_HYGIENE = "hygiene";
    private static final String KEY_ENERGY = "energy";

    private static final class Destination {
        final String name;
        final int fare;

        Destination(String name, int fare) {
            this.name = name;
            this.fare = fare;
        }
    }

    private final List<Destination> destinations = Arrays.asList(
            new Destination("Wonokromo", 15000),
            new Destination("Joyoboyo", 10000),
            new Destination("Tunjungan Plaza", 45000),
            new Destination("Delta Plaza", 40000),
            new Destination("Tanjung Perak", 95000),
            new Destination("Terminal Bratang", 30000),
            new Destination("Pasar Kapasan", 55000),
            new Destination("Pasar Turi", 65000),
            new Destination("Terminal Bungurasih", 85000),
            new Destination("Kebun Binatang", 12000),
            new Destination("City Mall", 35000),
            new Destination("Royal Plaza", 20000),
            new Destination("Stasiun Gubeng", 50000),
            new Destination("Bandara / Jalur Jauh Surabaya", 100000)
    );

    private TextToSpeech tts;
    private boolean ttsReady = false;
    private ToneGenerator toneGenerator;

    // State game
    private boolean isAtHome = false;
    private boolean hasPassenger = false;
    private Destination currentDestination = null;

    private long money = 0;
    private String driverName = "Pak Slamet";
    private int hunger = 70;
    private int thirst = 70;
    private int hygiene = 70;
    private int energy = 70;

    // Komponen UI
    private LinearLayout rootLayout;
    private LinearLayout streetPanel;
    private LinearLayout homePanel;
    private TextView tvHeader;
    private TextView tvMoney;
    private TextView tvStatus;
    private TextView tvLog;
    private Button btnPickPassenger;
    private Button btnDropPassenger;
    private Button btnRenameDriver;

    private GestureDetector twoFingerDetector;
    private float twoFingerStartY = 0f;
    private boolean trackingTwoFinger = false;

    private final Random random = new Random();
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        loadState();

        tts = new TextToSpeech(this, this);
        try {
            toneGenerator = new ToneGenerator(AudioManager.STREAM_MUSIC, 80);
        } catch (RuntimeException ignored) {
            toneGenerator = null;
        }

        buildUi();
        setupTwoFingerGestures();
        refreshUi();

        speakAndLog("Selamat datang di Audio Game Becak Surabaya. Tukang becak " + driverName +
                ". Geser dua jari ke atas untuk pulang ke rumah, geser dua jari ke bawah untuk mencari penumpang.");
    }

    private void buildUi() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        rootLayout = new LinearLayout(this);
        rootLayout.setOrientation(LinearLayout.VERTICAL);
        rootLayout.setPadding(36, 48, 36, 48);
        rootLayout.setBackgroundColor(Color.parseColor("#102027"));
        scrollView.addView(rootLayout);

        tvHeader = createTitleView("");
        rootLayout.addView(tvHeader);

        tvMoney = createInfoView("");
        tvMoney.setTextSize(22f);
        tvMoney.setTextColor(Color.parseColor("#FFD54F"));
        rootLayout.addView(tvMoney);

        tvStatus = createInfoView("");
        rootLayout.addView(tvStatus);

        btnRenameDriver = createActionButton("Ganti Nama Tukang Becak", Color.parseColor("#455A64"));
        btnRenameDriver.setOnClickListener(v -> showRenameDialog());
        rootLayout.addView(btnRenameDriver);

        // Panel Jalan / Mencari Penumpang
        streetPanel = new LinearLayout(this);
        streetPanel.setOrientation(LinearLayout.VERTICAL);
        streetPanel.setPadding(0, 24, 0, 16);

        TextView tvStreetHint = createInfoView("Mode Jalan: Geser 2 jari ke ATAS untuk pulang ke rumah.");
        streetPanel.addView(tvStreetHint);

        btnPickPassenger = createActionButton("Cari & Angkut Penumpang", Color.parseColor("#2E7D32"));
        btnPickPassenger.setOnClickListener(v -> pickPassenger());
        streetPanel.addView(btnPickPassenger);

        btnDropPassenger = createActionButton("Antar & Turunkan Penumpang", Color.parseColor("#1565C0"));
        btnDropPassenger.setOnClickListener(v -> dropPassenger());
        streetPanel.addView(btnDropPassenger);

        rootLayout.addView(streetPanel);

        // Panel Rumah
        homePanel = new LinearLayout(this);
        homePanel.setOrientation(LinearLayout.VERTICAL);
        homePanel.setPadding(0, 24, 0, 16);

        TextView tvHomeHint = createInfoView("Mode Rumah: Geser 2 jari ke BAWAH untuk mencari penumpang.");
        homePanel.addView(tvHomeHint);

        Button btnEat = createActionButton("Makan", Color.parseColor("#EF6C00"));
        btnEat.setOnClickListener(v -> doHomeActivity("makan"));
        homePanel.addView(btnEat);

        Button btnDrink = createActionButton("Minum", Color.parseColor("#0288D1"));
        btnDrink.setOnClickListener(v -> doHomeActivity("minum"));
        homePanel.addView(btnDrink);

        Button btnShower = createActionButton("Mandi", Color.parseColor("#00897B"));
        btnShower.setOnClickListener(v -> doHomeActivity("mandi"));
        homePanel.addView(btnShower);

        Button btnSleep = createActionButton("Tidur", Color.parseColor("#5E35B1"));
        btnSleep.setOnClickListener(v -> doHomeActivity("tidur"));
        homePanel.addView(btnSleep);

        rootLayout.addView(homePanel);

        tvLog = createInfoView("");
        tvLog.setBackgroundColor(Color.parseColor("#1C313A"));
        tvLog.setPadding(24, 24, 24, 24);
        rootLayout.addView(tvLog);

        setContentView(scrollView);
    }

    private TextView createTitleView(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(26f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(Color.WHITE);
        tv.setPadding(0, 0, 0, 16);
        return tv;
    }

    private TextView createInfoView(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(17f);
        tv.setTextColor(Color.parseColor("#ECEFF1"));
        tv.setPadding(0, 8, 0, 16);
        return tv;
    }

    private Button createActionButton(String label, int bgColor) {
        Button btn = new Button(this);
        btn.setText(label);
        btn.setTextSize(18f);
        btn.setTextColor(Color.WHITE);
        btn.setBackgroundColor(bgColor);
        btn.setAllCaps(false);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 10, 0, 10);
        btn.setLayoutParams(params);
        btn.setPadding(24, 32, 24, 32);
        return btn;
    }

    private void setupTwoFingerGestures() {
        twoFingerDetector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            // Cadangan jika dibutuhkan
        });
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        handleTwoFingerSwipe(ev);
        return super.dispatchTouchEvent(ev);
    }

    private void handleTwoFingerSwipe(MotionEvent ev) {
        int pointerCount = ev.getPointerCount();
        int action = ev.getActionMasked();

        if (pointerCount == 2 && (action == MotionEvent.ACTION_POINTER_DOWN || action == MotionEvent.ACTION_MOVE)) {
            float avgY = (ev.getY(0) + ev.getY(1)) / 2f;
            if (!trackingTwoFinger) {
                twoFingerStartY = avgY;
                trackingTwoFinger = true;
            } else {
                float deltaY = avgY - twoFingerStartY;
                float threshold = 180f;
                if (deltaY < -threshold) {
                    // Geser 2 jari ke atas -> Pulang ke rumah
                    trackingTwoFinger = false;
                    goHome();
                } else if (deltaY > threshold) {
                    // Geser 2 jari ke bawah -> Kembali mencari penumpang
                    trackingTwoFinger = false;
                    goToStreet();
                }
            }
        } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL || pointerCount < 2) {
            trackingTwoFinger = false;
        }
    }

    private void pickPassenger() {
        if (isAtHome) {
            speakAndLog("Kamu sedang di rumah. Geser dua jari ke bawah untuk mencari penumpang.");
            return;
        }
        if (hasPassenger) {
            playBeep(ToneGenerator.TONE_PROP_NACK);
            speakAndLog(driverName + " tidak bisa mengangkut penumpang lagi karena masih mengangkut penumpang ke "
                    + currentDestination.name + ". Turunkan dulu penumpang yang ada.");
            return;
        }

        // Hindari index 14 (100.000) terlalu sering atau sertakan semua 13 tujuan utama + 100rb
        Destination picked = destinations.get(random.nextInt(destinations.size()));
        hasPassenger = true;
        currentDestination = picked;

        playBeep(ToneGenerator.TONE_PROP_ACK);
        refreshUi();
        speakAndLog("Penumpang naik! Tujuan ke " + picked.name + ", tarif " + formatRupiah(picked.fare) + ".");
    }

    private void dropPassenger() {
        if (isAtHome) {
            speakAndLog("Kamu sedang di rumah.");
            return;
        }
        if (!hasPassenger || currentDestination == null) {
            playBeep(ToneGenerator.TONE_PROP_NACK);
            speakAndLog("Tidak ada penumpang di becak saat ini.");
            return;
        }

        int fare = currentDestination.fare;
        String destName = currentDestination.name;

        money += fare;
        hasPassenger = false;
        currentDestination = null;

        // Sedikit mengurangi stamina & kebersihan saat mengayuh
        energy = Math.max(0, energy - 10);
        hunger = Math.max(0, hunger - 8);
        thirst = Math.max(0, thirst - 10);
        hygiene = Math.max(0, hygiene - 5);

        saveState();
        refreshUi();

        playBeep(ToneGenerator.TONE_PROP_BEEP2);
        speakAndLog("Penumpang turun di " + destName + ". Pembayaran diterima " + formatRupiah(fare)
                + ". Total uang sekarang " + formatRupiah(money) + ". Becak siap mengangkut penumpang lagi.");
    }

    private void goHome() {
        if (isAtHome) return;
        if (hasPassenger) {
            playBeep(ToneGenerator.TONE_PROP_NACK);
            speakAndLog("Tidak bisa pulang ke rumah sebelum menurunkan penumpang ke " + currentDestination.name + ".");
            return;
        }
        isAtHome = true;
        playBeep(ToneGenerator.TONE_PROP_PROMPT);
        refreshUi();
        speakAndLog("Geser dua jari ke atas terdeteksi. " + driverName + " pulang ke rumah. Silakan makan, minum, mandi, atau tidur.");
    }

    private void goToStreet() {
        if (!isAtHome) return;
        isAtHome = false;
        playBeep(ToneGenerator.TONE_PROP_PROMPT);
        refreshUi();
        speakAndLog("Geser dua jari ke bawah terdeteksi. " + driverName + " kembali ke jalan mencari penumpang.");
    }

    private void doHomeActivity(String activity) {
        if (!isAtHome) {
            speakAndLog("Fitur ini hanya bisa dilakukan di rumah.");
            return;
        }

        String message;
        switch (activity) {
            case "makan":
                hunger = Math.min(100, hunger + 30);
                energy = Math.min(100, energy + 10);
                message = driverName + " sedang makan. Kenyang sekarang " + hunger + " persen.";
                break;
            case "minum":
                thirst = Math.min(100, thirst + 35);
                message = driverName + " sedang minum. Hidrasi sekarang " + thirst + " persen.";
                break;
            case "mandi":
                hygiene = 100;
                energy = Math.min(100, energy + 5);
                message = driverName + " sudah mandi. Kebersihan 100 persen.";
                break;
            case "tidur":
                energy = 100;
                hunger = Math.max(0, hunger - 10);
                thirst = Math.max(0, thirst - 10);
                message = driverName + " selesai tidur. Energi penuh 100 persen.";
                break;
            default:
                message = "Aktivitas tidak dikenal.";
                break;
        }

        saveState();
        refreshUi();
        playBeep(ToneGenerator.TONE_PROP_ACK);
        speakAndLog(message);
    }

    private void showRenameDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Nama Karakter Tukang Becak");

        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        input.setText(driverName);
        builder.setView(input);

        builder.setPositiveButton("Simpan", (dialog, which) -> {
            String newName = input.getText().toString().trim();
            if (!newName.isEmpty()) {
                driverName = newName;
                saveState();
                refreshUi();
                speakAndLog("Nama karakter diubah menjadi " + driverName + ".");
            } else {
                Toast.makeText(this, "Nama tidak boleh kosong", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Batal", null);
        builder.show();
    }

    private void refreshUi() {
        tvHeader.setText(isAtHome ? "RUMAH — " + driverName : "JALAN SURABAYA — " + driverName);
        tvMoney.setText("Uang: " + formatRupiah(money));

        String passengerInfo = hasPassenger
                ? "Mengangkut penumpang ke " + currentDestination.name + " (" + formatRupiah(currentDestination.fare) + ")"
                : "Kosong (Siap angkut penumpang)";

        tvStatus.setText("Status: " + passengerInfo
                + "\nMakan: " + hunger + "% | Minum: " + thirst + "% | Mandi: " + hygiene + "% | Tidur/Energi: " + energy + "%");

        streetPanel.setVisibility(isAtHome ? View.GONE : View.VISIBLE);
        homePanel.setVisibility(isAtHome ? View.VISIBLE : View.GONE);

        btnPickPassenger.setEnabled(!hasPassenger);
        btnDropPassenger.setEnabled(hasPassenger);
    }

    private void speakAndLog(String text) {
        tvLog.setText(text);
        tvLog.setContentDescription(text);
        tvLog.announceForAccessibility(text);
        if (ttsReady && tts != null) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "becak_utterance");
        }
    }

    private void playBeep(int toneType) {
        if (toneGenerator != null) {
            try {
                toneGenerator.startTone(toneType, 160);
            } catch (RuntimeException ignored) {
            }
        }
    }

    private String formatRupiah(long amount) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        nf.setMaximumFractionDigits(0);
        return nf.format(amount);
    }

    private void loadState() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        money = prefs.getLong(KEY_MONEY, 0L);
        driverName = prefs.getString(KEY_DRIVER_NAME, "Pak Slamet");
        hunger = prefs.getInt(KEY_HUNGER, 70);
        thirst = prefs.getInt(KEY_THIRST, 70);
        hygiene = prefs.getInt(KEY_HYGIENE, 70);
        energy = prefs.getInt(KEY_ENERGY, 70);
    }

    private void saveState() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        prefs.edit()
                .putLong(KEY_MONEY, money)
                .putString(KEY_DRIVER_NAME, driverName)
                .putInt(KEY_HUNGER, hunger)
                .putInt(KEY_THIRST, thirst)
                .putInt(KEY_HYGIENE, hygiene)
                .putInt(KEY_ENERGY, energy)
                .apply();
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            int res = tts.setLanguage(new Locale("id", "ID"));
            ttsReady = (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        saveState();
    }

    @Override
    protected void onStop() {
        super.onStop();
        saveState();
    }

    @Override
    protected void onDestroy() {
        saveState();
        handler.removeCallbacksAndMessages(null);
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        if (toneGenerator != null) {
            toneGenerator.release();
        }
        super.onDestroy();
    }
}
 