package com.aerlangga3;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "becak_surabaya_prefs";
    private static final String KEY_NAME = "char_name";
    private static final String KEY_MONEY = "money";
    private static final String KEY_ENERGY = "energy";
    private static final String KEY_AT_HOME = "at_home";
    private static final String KEY_HAS_PASSENGER = "has_passenger";
    private static final String KEY_ROUTE_IDX = "route_idx";
    private static final String KEY_PROGRESS_M = "progress_m";

    private static class Route {
        final String origin;
        final String destination;
        final int distanceMeters;
        final long fare;

        Route(String origin, String destination, int distanceMeters, long fare) {
            this.origin = origin;
            this.destination = destination;
            this.distanceMeters = distanceMeters;
            this.fare = fare;
        }
    }

    private final List<Route> routes = new ArrayList<>();
    private final Random random = new Random();

    // UI Components
    private EditText etName;
    private TextView tvDestination;
    private TextView tvMoney;
    private TextView tvPedal;
    private TextView tvTurnLeft;
    private TextView tvTurnRight;
    private TextView tvBrake;
    private TextView tvPickPassenger;
    private TextView tvEnergy;
    private TextView tvStatusBanner;

    // Game State
    private String characterName = "Pak Kumis";
    private long money = 0;
    private int energy = 100;
    private boolean atHome = false;
    private boolean hasPassenger = false;
    private boolean isMoving = false;
    private String heading = "Lurus";
    private int currentRouteIndex = 0;
    private int distanceTraveledMeters = 0;

    // Audio & Loop
    private TextToSpeech tts;
    private boolean ttsReady = false;
    private ToneGenerator toneGen;
    private final Handler gameHandler = new Handler(Looper.getMainLooper());
    private boolean isUpdatingNameFromPrefs = false;

    // Two-finger swipe tracking
    private boolean twoFingerActive = false;
    private float twoFingerStartX = 0f;
    private boolean twoFingerTriggered = false;

    private final Runnable pedalLoop = new Runnable() {
        @Override
        public void run() {
            if (!isMoving || atHome) {
                isMoving = false;
                return;
            }
            if (energy <= 0) {
                isMoving = false;
                energy = 0;
                updateUI();
                speak("Energi habis! Geser dua jari ke kanan untuk pulang ke rumah.");
                return;
            }

            Route r = routes.get(currentRouteIndex);
            int stepMeters = hasPassenger ? 100 : 125;
            distanceTraveledMeters = Math.min(r.distanceMeters, distanceTraveledMeters + stepMeters);

            // Konsumsi energi bertahap
            if (random.nextInt(100) < (hasPassenger ? 35 : 20)) {
                energy = Math.max(0, energy - 1);
            }

            // Suasana perkotaan Surabaya sesekali
            if (random.nextInt(100) < 25) {
                playCityTone(ToneGenerator.TONE_PROP_BEEP);
            }

            if (distanceTraveledMeters >= r.distanceMeters) {
                isMoving = false;
                if (hasPassenger) {
                    speak("Tiba di " + r.destination + ". Ketuk dua kali Angkut Penumpang untuk menurunkan penumpang dan menerima tarif.");
                } else {
                    speak("Tiba di " + r.origin + ". Siap mengambil penumpang.");
                }
            } else {
                int sisa = r.distanceMeters - distanceTraveledMeters;
                if (hasPassenger) {
                    speak("Menuju " + r.destination + ", sisa " + sisa + " meter.");
                }
            }

            updateUI();
            saveState();

            if (isMoving) {
                gameHandler.postDelayed(this, 1600);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        initRoutes();
        loadState();
        initAudio();
        buildProgrammaticUI();
        updateUI();

        speak("Selamat datang di audio game Becak Surabaya, " + characterName + ".");
    }

    private void initRoutes() {
        routes.add(new Route("Wonokromo", "Terminal Joyoboyo", 500, 20000));
        routes.add(new Route("Joyoboyo", "Wonokromo", 500, 20000));
        routes.add(new Route("Joyoboyo", "Tunjungan Plaza", 1000, 30000));
        routes.add(new Route("Tunjungan Plaza", "Joyoboyo", 1000, 30000));
        routes.add(new Route("Wonokromo", "Delta Plaza", 1000, 35000));
        routes.add(new Route("Delta Plaza", "Wonokromo", 1000, 35000));
        routes.add(new Route("Wonokromo", "Tanjung Perak", 2000, 50000));
        routes.add(new Route("Tanjung Perak", "Wonokromo", 2000, 50000));
        routes.add(new Route("Tunjungan Plaza", "Tanjung Perak", 1000, 25000));
        routes.add(new Route("Tanjung Perak", "Tunjungan Plaza", 1000, 25000));
    }

    private void initAudio() {
        try {
            toneGen = new ToneGenerator(AudioManager.STREAM_MUSIC, 50);
        } catch (Exception ignored) {
            toneGen = null;
        }

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int res = tts.setLanguage(new Locale("id", "ID"));
                ttsReady = (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED);
            }
        });
    }

    private void playCityTone(int toneType) {
        if (toneGen != null) {
            try {
                toneGen.startTone(toneType, 120);
            } catch (Exception ignored) {
            }
        }
    }

    private void speak(String text) {
        if (ttsReady && tts != null) {
            Bundle params = new Bundle();
            params.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f);
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, params, "becak_utt");
        }
    }

    private void buildProgrammaticUI() {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.parseColor("#101820"));
        root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        // Intercept 2-finger swipe anywhere on screen
        root.setOnTouchListener((v, event) -> handleTwoFingerTouch(event));

        int pad = dp(10);

        // --- TOP BAR (Kiri: Edit Nama, Tengah: Tujuan, Kanan: Uang) ---
        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(pad, dp(28), pad, pad);
        FrameLayout.LayoutParams topParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP
        );
        root.addView(topBar, topParams);

        etName = new EditText(this);
        etName.setHint("Nama karakter");
        etName.setTextColor(Color.WHITE);
        etName.setHintTextColor(Color.LTGRAY);
        etName.setBackgroundColor(Color.parseColor("#1E2D3D"));
        etName.setPadding(dp(8), dp(8), dp(8), dp(8));
        etName.setSingleLine(true);
        etName.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        etName.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        etName.setContentDescription("Edit nama karakter");
        LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        nameParams.rightMargin = dp(6);
        topBar.addView(etName, nameParams);

        tvDestination = makePadView("Tujuan: -", "#223843", 13);
        tvDestination.setContentDescription("Tujuan penumpang");
        LinearLayout.LayoutParams destParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.2f);
        destParams.rightMargin = dp(6);
        topBar.addView(tvDestination, destParams);

        tvMoney = makePadView("Rp0", "#1B4332", 13);
        tvMoney.setContentDescription("Nominal uang terkumpul");
        LinearLayout.LayoutParams moneyParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        topBar.addView(tvMoney, moneyParams);

        // Status banner kecil di bawah topBar
        tvStatusBanner = new TextView(this);
        tvStatusBanner.setTextColor(Color.parseColor("#F4D35E"));
        tvStatusBanner.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tvStatusBanner.setGravity(Gravity.CENTER);
        tvStatusBanner.setPadding(pad, dp(4), pad, dp(4));
        FrameLayout.LayoutParams bannerParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP
        );
        bannerParams.topMargin = dp(82);
        root.addView(tvStatusBanner, bannerParams);

        // --- TENGAH LAYAR: PEDAL (Double-tap jalan maju) ---
        tvPedal = makePadView("PEDAL\n(Ketuk 2x Maju)", "#2B59C3", 20);
        tvPedal.setContentDescription("Perintah pedal, ketuk dua kali untuk berjalan maju");
        FrameLayout.LayoutParams pedalParams = new FrameLayout.LayoutParams(dp(185), dp(130), Gravity.CENTER);
        root.addView(tvPedal, pedalParams);
        attachDoubleTap(tvPedal, this::onPedalDoubleTap);

        // --- KIRI LAYAR: BELOK KIRI (Double-tap belok kiri) ---
        tvTurnLeft = makePadView("BELOK\nKIRI\n(2x)", "#3A5A40", 15);
        tvTurnLeft.setContentDescription("Perintah belok kiri, ketuk dua kali untuk belok kiri");
        FrameLayout.LayoutParams leftParams = new FrameLayout.LayoutParams(dp(95), dp(150), Gravity.LEFT | Gravity.CENTER_VERTICAL);
        leftParams.leftMargin = pad;
        root.addView(tvTurnLeft, leftParams);
        attachDoubleTap(tvTurnLeft, this::onTurnLeftDoubleTap);

        // --- KANAN LAYAR: BELOK KANAN (Double-tap belok kanan) ---
        tvTurnRight = makePadView("BELOK\nKANAN\n(2x)", "#3A5A40", 15);
        tvTurnRight.setContentDescription("Perintah belok kanan, ketuk dua kali untuk belok kanan");
        FrameLayout.LayoutParams rightParams = new FrameLayout.LayoutParams(dp(95), dp(150), Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        rightParams.rightMargin = pad;
        root.addView(tvTurnRight, rightParams);
        attachDoubleTap(tvTurnRight, this::onTurnRightDoubleTap);

        // --- BOTTOM BAR (Bawah Kiri: Rem, Bawah Tengah: Angkut Penumpang, Bawah Kanan: Energi %) ---
        LinearLayout bottomBar = new LinearLayout(this);
        bottomBar.setOrientation(LinearLayout.HORIZONTAL);
        bottomBar.setGravity(Gravity.CENTER_VERTICAL);
        bottomBar.setPadding(pad, pad, pad, dp(24));
        FrameLayout.LayoutParams bottomParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM
        );
        root.addView(bottomBar, bottomParams);

        tvBrake = makePadView("REM\n(2x Stop)", "#9B2226", 14);
        tvBrake.setContentDescription("Perintah rem, ketuk dua kali untuk berhenti");
        LinearLayout.LayoutParams brakeParams = new LinearLayout.LayoutParams(0, dp(92), 1.0f);
        brakeParams.rightMargin = dp(6);
        bottomBar.addView(tvBrake, brakeParams);
        attachDoubleTap(tvBrake, this::onBrakeDoubleTap);

        tvPickPassenger = makePadView("ANGKUT\nPENUMPANG\n(2x)", "#D97706", 13);
        tvPickPassenger.setContentDescription("Perintah angkut penumpang, ketuk dua kali agar penumpang naik");
        LinearLayout.LayoutParams pickParams = new LinearLayout.LayoutParams(0, dp(92), 1.3f);
        pickParams.rightMargin = dp(6);
        bottomBar.addView(tvPickPassenger, pickParams);
        attachDoubleTap(tvPickPassenger, this::onPassengerDoubleTap);

        tvEnergy = makePadView("ENERGI\n100%", "#264653", 14);
        tvEnergy.setContentDescription("Persentase energi tukang becak");
        LinearLayout.LayoutParams energyParams = new LinearLayout.LayoutParams(0, dp(92), 1.0f);
        bottomBar.addView(tvEnergy, energyParams);

        // Listener nama karakter
        etName.setText(characterName);
        etName.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (isUpdatingNameFromPrefs) return;
                characterName = s.toString().trim().isEmpty() ? "Tukang Becak" : s.toString().trim();
                saveState();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        setContentView(root);
    }

    private TextView makePadView(String text, String bgHex, int sp) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(Color.WHITE);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        tv.setGravity(Gravity.CENTER);
        tv.setBackgroundColor(Color.parseColor(bgHex));
        tv.setPadding(dp(8), dp(8), dp(8), dp(8));
        return tv;
    }

    private void attachDoubleTap(View view, Runnable onDoubleTap) {
        GestureDetector detector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDown(MotionEvent e) {
                return true;
            }

            @Override
            public boolean onDoubleTap(MotionEvent e) {
                onDoubleTap.run();
                return true;
            }
        });
        view.setOnTouchListener((v, event) -> detector.onTouchEvent(event));
    }

    private boolean handleTwoFingerTouch(MotionEvent event) {
        int pointerCount = event.getPointerCount();
        int action = event.getActionMasked();

        if (pointerCount >= 2 && (action == MotionEvent.ACTION_POINTER_DOWN || action == MotionEvent.ACTION_DOWN)) {
            twoFingerActive = true;
            twoFingerTriggered = false;
            twoFingerStartX = (event.getX(0) + event.getX(1)) / 2f;
            return true;
        }

        if (twoFingerActive && pointerCount >= 2 && action == MotionEvent.ACTION_MOVE && !twoFingerTriggered) {
            float currentX = (event.getX(0) + event.getX(1)) / 2f;
            float deltaX = currentX - twoFingerStartX;
            float threshold = dp(110);

            if (deltaX > threshold) {
                twoFingerTriggered = true;
                onSwipeTwoFingersRightHome();
                return true;
            } else if (deltaX < -threshold) {
                twoFingerTriggered = true;
                onSwipeTwoFingersLeftPullBecak();
                return true;
            }
        }

        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL || pointerCount < 2) {
            twoFingerActive = false;
            twoFingerTriggered = false;
        }
        return false;
    }

    // --- AKSI PERINTAH ---

    private void onPedalDoubleTap() {
        if (atHome) {
            speak("Becak masih di rumah. Geser dua jari ke kiri untuk menarik becak kembali.");
            return;
        }
        if (energy <= 0) {
            speak("Energi habis. Geser dua jari ke kanan untuk pulang ke rumah.");
            return;
        }
        if (!isMoving) {
            isMoving = true;
            playCityTone(ToneGenerator.TONE_PROP_ACK);
            speak("Becak berjalan maju.");
            gameHandler.removeCallbacks(pedalLoop);
            gameHandler.post(pedalLoop);
            updateUI();
        }
    }

    private void onTurnLeftDoubleTap() {
        if (atHome) {
            speak("Sedang di rumah.");
            return;
        }
        heading = "Belok Kiri";
        playCityTone(ToneGenerator.TONE_PROP_BEEP2);
        speak("Becak belok kiri.");
        updateUI();
    }

    private void onTurnRightDoubleTap() {
        if (atHome) {
            speak("Sedang di rumah.");
            return;
        }
        heading = "Belok Kanan";
        playCityTone(ToneGenerator.TONE_PROP_BEEP2);
        speak("Becak belok kanan.");
        updateUI();
    }

    private void onBrakeDoubleTap() {
        isMoving = false;
        gameHandler.removeCallbacks(pedalLoop);
        playCityTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD);
        speak("Rem ditekan, becak berhenti.");
        updateUI();
    }

    private void onPassengerDoubleTap() {
        if (atHome) {
            speak("Tidak bisa angkut penumpang saat di rumah. Geser dua jari ke kiri untuk menarik becak.");
            return;
        }
        Route currentRoute = routes.get(currentRouteIndex);

        if (hasPassenger) {
            // Cek apakah sudah sampai tujuan
            if (distanceTraveledMeters < currentRoute.distanceMeters) {
                int sisa = currentRoute.distanceMeters - distanceTraveledMeters;
                speak("Masih ada penumpang. Perjalanan ke " + currentRoute.destination + " masih sisa " + sisa + " meter.");
                return;
            }
            // Turunkan penumpang & terima ongkos
            money += currentRoute.fare;
            hasPassenger = false;
            isMoving = false;
            gameHandler.removeCallbacks(pedalLoop);

            String msg = "Penumpang turun di " + currentRoute.destination + ". Ongkos " + formatRupiah(currentRoute.fare) + " diterima.";
            speak(msg);
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();

            // Siapkan rute berikutnya dari lokasi saat ini
            currentRouteIndex = pickNextRouteFrom(currentRoute.destination);
            distanceTraveledMeters = 0;
            saveState();
            updateUI();
        } else {
            // Ambil penumpang baru
            hasPassenger = true;
            distanceTraveledMeters = 0;
            Route r = routes.get(currentRouteIndex);
            String msg = "Penumpang naik di " + r.origin + ". Tujuan " + r.destination + ", jarak " + r.distanceMeters + " meter, tarif " + formatRupiah(r.fare) + ".";
            speak(msg);
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
            saveState();
            updateUI();
        }
    }

    private int pickNextRouteFrom(String origin) {
        List<Integer> candidates = new ArrayList<>();
        for (int i = 0; i < routes.size(); i++) {
            if (routes.get(i).origin.equalsIgnoreCase(origin)) {
                candidates.add(i);
            }
        }
        if (candidates.isEmpty()) {
            return random.nextInt(routes.size());
        }
        return candidates.get(random.nextInt(candidates.size()));
    }

    private void onSwipeTwoFingersRightHome() {
        if (hasPassenger) {
            speak("Tidak bisa pulang saat masih ada penumpang.");
            return;
        }
        isMoving = false;
        gameHandler.removeCallbacks(pedalLoop);
        atHome = true;
        saveState();
        updateUI();
        speak("Pulang ke rumah. Pilih tidur, minum, makan, atau mandi.");

        String[] options = {"Tidur (+40% energi)", "Minum (+15% energi)", "Makan (+30% energi)", "Mandi (+20% energi)"};
        new AlertDialog.Builder(this)
                .setTitle("Di Rumah - " + characterName)
                .setItems(options, (dialog, which) -> {
                    int gain = 0;
                    String actionName = "";
                    switch (which) {
                        case 0:
                            gain = 40;
                            actionName = "Tidur";
                            break;
                        case 1:
                            gain = 15;
                            actionName = "Minum";
                            break;
                        case 2:
                            gain = 30;
                            actionName = "Makan";
                            break;
                        case 3:
                            gain = 20;
                            actionName = "Mandi";
                            break;
                    }
                    energy = Math.min(100, energy + gain);
                    saveState();
                    updateUI();
                    speak(characterName + " selesai " + actionName + ". Energi sekarang " + energy + " persen.");
                })
                .setCancelable(true)
                .show();
    }

    private void onSwipeTwoFingersLeftPullBecak() {
        atHome = false;
        saveState();
        updateUI();
        speak(characterName + " menarik becak kembali ke jalanan Surabaya.");
    }

    private void updateUI() {
        Route r = routes.get(currentRouteIndex);

        if (atHome) {
            tvDestination.setText("Di Rumah");
        } else if (hasPassenger) {
            tvDestination.setText("Tujuan: " + r.destination + "\n(" + distanceTraveledMeters + "/" + r.distanceMeters + " m)");
        } else {
            tvDestination.setText("Cari Penumpang\n(" + r.origin + ")");
        }

        tvMoney.setText(formatRupiah(money));
        tvEnergy.setText("ENERGI\n" + energy + "%");

        if (hasPassenger) {
            tvPickPassenger.setText("ADA PENUMPANG\n(Turun: 2x)");
            tvPickPassenger.setBackgroundColor(Color.parseColor("#6C757D"));
        } else {
            tvPickPassenger.setText("ANGKUT\nPENUMPANG\n(2x)");
            tvPickPassenger.setBackgroundColor(Color.parseColor("#D97706"));
        }

        String status = (atHome ? "STATUS: DI RUMAH" : (isMoving ? "STATUS: MELAJU" : "STATUS: BERHENTI"))
                + " | Arah: " + heading
                + " | Rute: " + r.origin + " -> " + r.destination + " (" + formatRupiah(r.fare) + ")";
        tvStatusBanner.setText(status);
    }

    private String formatRupiah(long amount) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        nf.setMaximumFractionDigits(0);
        return nf.format(amount);
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics()));
    }

    // --- PENYIMPANAN OTOMATIS ---

    private void saveState() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        prefs.edit()
                .putString(KEY_NAME, characterName)
                .putLong(KEY_MONEY, money)
                .putInt(KEY_ENERGY, energy)
                .putBoolean(KEY_AT_HOME, atHome)
                .putBoolean(KEY_HAS_PASSENGER, hasPassenger)
                .putInt(KEY_ROUTE_IDX, currentRouteIndex)
                .putInt(KEY_PROGRESS_M, distanceTraveledMeters)
                .apply();
    }

    private void loadState() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        characterName = prefs.getString(KEY_NAME, "Pak Kumis");
        money = prefs.getLong(KEY_MONEY, 0L);
        energy = prefs.getInt(KEY_ENERGY, 100);
        atHome = prefs.getBoolean(KEY_AT_HOME, false);
        hasPassenger = prefs.getBoolean(KEY_HAS_PASSENGER, false);
        currentRouteIndex = prefs.getInt(KEY_ROUTE_IDX, 0);
        distanceTraveledMeters = prefs.getInt(KEY_PROGRESS_M, 0);

        if (currentRouteIndex < 0 || currentRouteIndex >= routes.size()) {
            currentRouteIndex = 0;
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        isMoving = false;
        gameHandler.removeCallbacks(pedalLoop);
        saveState();
    }

    @Override
    protected void onStop() {
        super.onStop();
        saveState();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        isMoving = false;
        gameHandler.removeCallbacks(pedalLoop);
        saveState();
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        if (toneGen != null) {
            toneGen.release();
        }
    }
}
 