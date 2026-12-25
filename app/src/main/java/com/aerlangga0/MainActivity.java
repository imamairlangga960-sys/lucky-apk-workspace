package com.aerlangga0;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.text.InputType;
import android.view.View;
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
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

public class MainActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {

    private static final String PREFS_NAME = "becak_prefs";
    private static final String KEY_DRIVER_NAME = "driver_name";
    private static final String KEY_MONEY = "money";
    private static final String KEY_TTS_VOL_PCT = "tts_vol_pct";   // 5..100
    private static final String KEY_TTS_RATE_PCT = "tts_rate_pct"; // 30..100
    private static final String KEY_CROWD_ENABLED = "crowd_enabled";

    private enum ScreenMode {
        BECAK,
        HOME,
        GROCERY,
        TTS_SETTINGS
    }

    private static final List<String> LOCATIONS = Arrays.asList(
            "Wonokromo",
            "Joyoboyo",
            "Tunjungan Plaza",
            "Delta Plaza",
            "Tanjung Perak",
            "Terminal Bratang",
            "Pasar Kapasan",
            "Pasar Turi",
            "Terminal Bungurasih",
            "Kebun Binatang",
            "City Mall",
            "Royal Plaza",
            "Stasiun Gubeng"
    );

    private static final Map<String, Long> GROCERY_PRICES = new LinkedHashMap<>();
    static {
        GROCERY_PRICES.put("Garam", 5_000L);
        GROCERY_PRICES.put("Gula Pasir", 10_000L);
        GROCERY_PRICES.put("Minyak Goreng 1L", 12_000L);
        GROCERY_PRICES.put("Beras 1kg", 15_000L);
        GROCERY_PRICES.put("Cabai", 10_000L);
        GROCERY_PRICES.put("Bawang Putih & Merah", 10_000L);
        GROCERY_PRICES.put("Daging Ayam 1 Ekor", 20_000L);
        GROCERY_PRICES.put("Telur Ayam", 2_000L);
        GROCERY_PRICES.put("Sayur Mayur", 10_000L);
        GROCERY_PRICES.put("Bubuk Kopi Hitam", 5_000L);
    }

    private static final List<String> DISH_NAMES = Arrays.asList(
            "Nasi Goreng Telur",
            "Nasi Ayam Pedas",
            "Nasi Sambal Telur",
            "Sayur Asem",
            "Sayur Sop",
            "Soto Ayam"
    );

    private TextToSpeech tts;
    private boolean ttsReady = false;
    private boolean welcomeSpoken = false;

    private int ttsVolumePercent = 100; // 5..100
    private int ttsRatePercent = 100;   // 30..100

    private MediaPlayer crowdPlayer;
    private boolean crowdEnabled = true;

    private final Random random = new Random();
    private final Handler handler = new Handler(Looper.getMainLooper());

    private ScreenMode currentMode = ScreenMode.BECAK;

    // State game
    private String driverName = "Cak Mad";
    private String wifeName = "Bu Sari";
    private String childName = "Dika";
    private long money = 50_000L;
    private String currentLocation = "Wonokromo";

    // Penumpang aktif
    private boolean hasPassenger = false;
    private String passengerName = "";
    private String destination = "";
    private long currentFare = 0L;

    // Status tukang becak & keluarga
    private int energy = 100;
    private int hunger = 80;
    private int cleanliness = 80;
    private long childSnackRequest = 0L;
    private boolean childSnackPending = false;

    // Stok dapur & masakan
    private final Map<String, Integer> pantry = new LinkedHashMap<>();
    private final Map<String, Integer> cookedDishes = new LinkedHashMap<>();
    private int readyCoffee = 0;

    // UI references
    private TextView tvHeader;
    private TextView tvStats;
    private TextView tvNarration;
    private TextView tvPassengerStatus;
    private TextView tvFamilyStatus;
    private TextView tvPantrySummary;
    private TextView tvTtsInfo;
    private Button btnPickup;
    private Button btnDropoff;
    private Button btnGiveSnack;
    private Button btnToggleCrowd;

    private LinearLayout becakScreen;
    private LinearLayout homeScreen;
    private LinearLayout groceryScreen;
    private LinearLayout ttsScreen;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        initInventory();
        loadPrefs();
        tts = new TextToSpeech(this, this);

        setContentView(buildUI());
        switchMode(ScreenMode.BECAK, false);
        refreshUI();
        initCrowdAudio();

        String welcome = "Selamat datang di simulator becak Surabaya.";
        setNarration(welcome);
        speak(welcome);
    }

    private void initInventory() {
        for (String item : GROCERY_PRICES.keySet()) {
            pantry.put(item, 0);
        }
        pantry.put("Beras 1kg", 1);
        pantry.put("Telur Ayam", 2);
        pantry.put("Minyak Goreng 1L", 1);
        pantry.put("Garam", 1);
        pantry.put("Bawang Putih & Merah", 1);

        for (String dish : DISH_NAMES) {
            cookedDishes.put(dish, 0);
        }
    }

    private void loadPrefs() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        driverName = prefs.getString(KEY_DRIVER_NAME, "Cak Mad");
        money = prefs.getLong(KEY_MONEY, 50_000L);
        ttsVolumePercent = clamp(prefs.getInt(KEY_TTS_VOL_PCT, 100), 5, 100);
        ttsRatePercent = clamp(prefs.getInt(KEY_TTS_RATE_PCT, 100), 30, 100);
        crowdEnabled = prefs.getBoolean(KEY_CROWD_ENABLED, true);
    }

    private void savePrefs() {
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .edit()
                .putString(KEY_DRIVER_NAME, driverName)
                .putLong(KEY_MONEY, money)
                .putInt(KEY_TTS_VOL_PCT, ttsVolumePercent)
                .putInt(KEY_TTS_RATE_PCT, ttsRatePercent)
                .putBoolean(KEY_CROWD_ENABLED, crowdEnabled)
                .apply();
    }

    private void initCrowdAudio() {
        int resId = getResources().getIdentifier("kota_crowd", "raw", getPackageName());
        if (resId == 0) return;

        crowdPlayer = MediaPlayer.create(this, resId);
        if (crowdPlayer != null) {
            crowdPlayer.setLooping(true);
            syncCrowdAudio();
        }
    }

    private void applyCrowdVolume() {
        if (crowdPlayer == null) return;
        float v = Math.max(0.05f, (ttsVolumePercent / 100f) * 0.35f);
        crowdPlayer.setVolume(v, v);
    }

    private void syncCrowdAudio() {
        if (crowdPlayer == null) return;
        applyCrowdVolume();
        boolean shouldPlay = crowdEnabled && currentMode == ScreenMode.BECAK;
        if (shouldPlay) {
            if (!crowdPlayer.isPlaying()) crowdPlayer.start();
        } else {
            if (crowdPlayer.isPlaying()) crowdPlayer.pause();
        }
    }

    private View buildUI() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#12151C"));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(32, 44, 32, 64);
        scroll.addView(root);

        tvHeader = new TextView(this);
        tvHeader.setTextSize(22f);
        tvHeader.setTypeface(Typeface.DEFAULT_BOLD);
        tvHeader.setTextColor(Color.parseColor("#FFD166"));
        root.addView(tvHeader);

        tvStats = new TextView(this);
        tvStats.setTextSize(14f);
        tvStats.setTextColor(Color.parseColor("#E0E6ED"));
        tvStats.setPadding(0, 8, 0, 12);
        root.addView(tvStats);

        tvNarration = new TextView(this);
        tvNarration.setTextSize(15f);
        tvNarration.setTextColor(Color.parseColor("#F8F9FA"));
        tvNarration.setBackgroundColor(Color.parseColor("#252C3D"));
        tvNarration.setPadding(20, 18, 20, 18);
        root.addView(tvNarration);

        // Navigasi mode terpisah
        LinearLayout navRow = new LinearLayout(this);
        navRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams nrp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        nrp.topMargin = 18;
        navRow.setLayoutParams(nrp);

        Button btnToHome = makeButton("Pulang ke Rumah", "#EF476F");
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        hlp.rightMargin = 6;
        btnToHome.setLayoutParams(hlp);
        btnToHome.setOnClickListener(v -> enterHome());

        Button btnToGrocery = makeButton("Toko Sembako", "#F77F00");
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        glp.leftMargin = 6;
        glp.rightMargin = 6;
        btnToGrocery.setLayoutParams(glp);
        btnToGrocery.setOnClickListener(v -> switchMode(ScreenMode.GROCERY, true));

        Button btnToTts = makeButton("Atur TTS", "#3A86FF");
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        tlp.leftMargin = 6;
        btnToTts.setLayoutParams(tlp);
        btnToTts.setOnClickListener(v -> switchMode(ScreenMode.TTS_SETTINGS, true));

        navRow.addView(btnToHome);
        navRow.addView(btnToGrocery);
        navRow.addView(btnToTts);
        root.addView(navRow);

        Button btnRename = makeButton("Ganti Nama Tukang Becak", "#8D99AE");
        LinearLayout.LayoutParams rnp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rnp.topMargin = 10;
        rnp.bottomMargin = 18;
        btnRename.setLayoutParams(rnp);
        btnRename.setOnClickListener(v -> showRenameDialog());
        root.addView(btnRename);

        becakScreen = buildBecakScreen();
        homeScreen = buildHomeScreen();
        groceryScreen = buildGroceryScreen();
        ttsScreen = buildTtsScreen();

        root.addView(becakScreen);
        root.addView(homeScreen);
        root.addView(groceryScreen);
        root.addView(ttsScreen);

        return scroll;
    }

    private void enterHome() {
        switchMode(ScreenMode.HOME, false);

        String cookResult = wifeAutoCook();

        int[] snackSteps = {5_000, 10_000, 15_000, 20_000};
        childSnackRequest = snackSteps[random.nextInt(snackSteps.length)];
        childSnackPending = true;

        String msg = driverName + " pulang ke rumah. " + cookResult + " "
                + childName + " minta jajan " + formatRupiah(childSnackRequest) + ".";
        setNarration(msg);
        speak(msg);
        refreshUI();
    }

    private String wifeAutoCook() {
        List<String> shuffled = new ArrayList<>(DISH_NAMES);
        Collections.shuffle(shuffled, random);

        for (String dish : shuffled) {
            Map<String, Integer> req = getRecipe(dish);
            if (hasIngredients(req)) {
                consumeIngredients(req);
                cookedDishes.put(dish, cookedDishes.get(dish) + 1);
                return wifeName + " otomatis memasak " + dish + " di dapur.";
            }
        }
        return wifeName + " ingin memasak, tetapi bahan di dapur habis. Silakan belanja ke Toko Sembako.";
    }

    private void giveChildSnack() {
        if (!childSnackPending) {
            String msg = childName + " sudah diberi jajan.";
            setNarration(msg);
            speak(msg);
            return;
        }
        if (money < childSnackRequest) {
            String msg = "Saldo tidak cukup untuk memberi jajan " + childName + " sebesar " + formatRupiah(childSnackRequest) + ".";
            setNarration(msg);
            speak(msg);
            return;
        }
        money -= childSnackRequest;
        childSnackPending = false;
        long paid = childSnackRequest;
        childSnackRequest = 0L;
        savePrefs();

        String msg = driverName + " memberi jajan " + formatRupiah(paid) + " kepada " + childName
                + ". Sisa uang " + formatRupiah(money) + ".";
        setNarration(msg);
        speak(msg);
        refreshUI();
    }

    private void switchMode(ScreenMode mode, boolean narrate) {
        currentMode = mode;
        becakScreen.setVisibility(mode == ScreenMode.BECAK ? View.VISIBLE : View.GONE);
        homeScreen.setVisibility(mode == ScreenMode.HOME ? View.VISIBLE : View.GONE);
        groceryScreen.setVisibility(mode == ScreenMode.GROCERY ? View.VISIBLE : View.GONE);
        ttsScreen.setVisibility(mode == ScreenMode.TTS_SETTINGS ? View.VISIBLE : View.GONE);

        syncCrowdAudio();

        if (!narrate) return;
        String msg;
        switch (mode) {
            case HOME:
                msg = driverName + " berada di rumah.";
                break;
            case GROCERY:
                msg = driverName + " masuk ke Toko Sembako.";
                break;
            case TTS_SETTINGS:
                msg = "Pengaturan narator TTS dibuka.";
                break;
            case BECAK:
            default:
                msg = driverName + " kembali ke becak di " + currentLocation + ".";
                break;
        }
        setNarration(msg);
        speak(msg);
    }

    private LinearLayout buildBecakScreen() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);

        tvPassengerStatus = new TextView(this);
        tvPassengerStatus.setTextSize(15f);
        tvPassengerStatus.setBackgroundColor(Color.parseColor("#1D2330"));
        tvPassengerStatus.setPadding(20, 18, 20, 18);
        box.addView(tvPassengerStatus);

        LinearLayout actionRow = new LinearLayout(this);
        actionRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams arp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        arp.topMargin = 14;
        actionRow.setLayoutParams(arp);

        btnPickup = makeButton("Angkut Penumpang", "#118AB2");
        LinearLayout.LayoutParams p1 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        p1.rightMargin = 8;
        btnPickup.setLayoutParams(p1);
        btnPickup.setOnClickListener(v -> pickupPassenger());

        btnDropoff = makeButton("Turunkan Penumpang", "#06D6A0");
        LinearLayout.LayoutParams p2 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        p2.leftMargin = 8;
        btnDropoff.setLayoutParams(p2);
        btnDropoff.setOnClickListener(v -> dropoffPassengerAutoPay());

        actionRow.addView(btnPickup);
        actionRow.addView(btnDropoff);
        box.addView(actionRow);

        TextView tvDestTitle = new TextView(this);
        tvDestTitle.setText("Kayuh Becak ke Wilayah Surabaya:");
        tvDestTitle.setTextSize(17f);
        tvDestTitle.setTypeface(Typeface.DEFAULT_BOLD);
        tvDestTitle.setTextColor(Color.parseColor("#FFD166"));
        tvDestTitle.setPadding(0, 24, 0, 12);
        box.addView(tvDestTitle);

        for (String loc : LOCATIONS) {
            Button btnLoc = makeButton("Kayuh ke " + loc, "#2B354B");
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = 10;
            btnLoc.setLayoutParams(lp);
            btnLoc.setOnClickListener(v -> travelTo(loc));
            box.addView(btnLoc);
        }
        return box;
    }

    private LinearLayout buildHomeScreen() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackgroundColor(Color.parseColor("#1B2232"));
        box.setPadding(24, 24, 24, 24);

        TextView title = new TextView(this);
        title.setText("MODE RUMAH (TERPISAH)");
        title.setTextColor(Color.parseColor("#FFD166"));
        title.setTextSize(18f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(title);

        tvFamilyStatus = new TextView(this);
        tvFamilyStatus.setTextSize(14f);
        tvFamilyStatus.setTextColor(Color.parseColor("#FFD166"));
        tvFamilyStatus.setBackgroundColor(Color.parseColor("#273147"));
        tvFamilyStatus.setPadding(16, 14, 16, 14);
        LinearLayout.LayoutParams fLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        fLp.topMargin = 12;
        tvFamilyStatus.setLayoutParams(fLp);
        box.addView(tvFamilyStatus);

        btnGiveSnack = makeButton("Beri Jajan Anak", "#F77F00");
        LinearLayout.LayoutParams snLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        snLp.topMargin = 10;
        btnGiveSnack.setLayoutParams(snLp);
        btnGiveSnack.setOnClickListener(v -> giveChildSnack());
        box.addView(btnGiveSnack);

        tvPantrySummary = new TextView(this);
        tvPantrySummary.setTextSize(13f);
        tvPantrySummary.setTextColor(Color.parseColor("#A8DADC"));
        tvPantrySummary.setPadding(0, 12, 0, 12);
        box.addView(tvPantrySummary);

        Button btnExit = makeButton("Keluar Rumah ke Becak", "#6C757D");
        LinearLayout.LayoutParams exLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        exLp.bottomMargin = 14;
        btnExit.setLayoutParams(exLp);
        btnExit.setOnClickListener(v -> switchMode(ScreenMode.BECAK, true));
        box.addView(btnExit);

        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        row1.setPadding(0, 0, 0, 10);

        Button btnSleep = makeButton("Tidur", "#3A86FF");
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp1.rightMargin = 6;
        btnSleep.setLayoutParams(lp1);
        btnSleep.setOnClickListener(v -> doSleep());

        Button btnBath = makeButton("Mandi", "#4CC9F0");
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp2.leftMargin = 6;
        btnBath.setLayoutParams(lp2);
        btnBath.setOnClickListener(v -> doBath());

        row1.addView(btnSleep);
        row1.addView(btnBath);
        box.addView(row1);

        Button btnEat = makeButton("Makan Masakan / Seduh Kopi", "#06D6A0");
        LinearLayout.LayoutParams lpEat = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lpEat.bottomMargin = 16;
        btnEat.setLayoutParams(lpEat);
        btnEat.setOnClickListener(v -> showEatDialog());
        box.addView(btnEat);

        TextView cookTitle = new TextView(this);
        cookTitle.setText("Dapur Rumah — Masak Manual:");
        cookTitle.setTextColor(Color.parseColor("#FFD166"));
        cookTitle.setTextSize(15f);
        cookTitle.setTypeface(Typeface.DEFAULT_BOLD);
        cookTitle.setPadding(0, 0, 0, 10);
        box.addView(cookTitle);

        for (String dish : DISH_NAMES) {
            Button btnCook = makeButton("Masak: " + dish, "#8338EC");
            LinearLayout.LayoutParams lpDish = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lpDish.bottomMargin = 8;
            btnCook.setLayoutParams(lpDish);
            btnCook.setOnClickListener(v -> cookDish(dish));
            box.addView(btnCook);
        }

        return box;
    }

    private LinearLayout buildGroceryScreen() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackgroundColor(Color.parseColor("#2A2118"));
        box.setPadding(24, 24, 24, 24);

        TextView title = new TextView(this);
        title.setText("MODE TOKO SEMBAKO (TERPISAH)");
        title.setTextColor(Color.parseColor("#FFD166"));
        title.setTextSize(18f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setPadding(0, 0, 0, 12);
        box.addView(title);

        Button btnExit = makeButton("Keluar Toko ke Becak", "#6C757D");
        LinearLayout.LayoutParams exLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        exLp.bottomMargin = 14;
        btnExit.setLayoutParams(exLp);
        btnExit.setOnClickListener(v -> switchMode(ScreenMode.BECAK, true));
        box.addView(btnExit);

        for (Map.Entry<String, Long> entry : GROCERY_PRICES.entrySet()) {
            String item = entry.getKey();
            long price = entry.getValue();
            Button btnItem = makeButton("Ambil " + item + " — " + formatRupiah(price), "#9B5DE5");
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = 8;
            btnItem.setLayoutParams(lp);
            btnItem.setOnClickListener(v -> takeGroceryItem(item, price));
            box.addView(btnItem);
        }
        return box;
    }

    private LinearLayout buildTtsScreen() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackgroundColor(Color.parseColor("#182638"));
        box.setPadding(24, 24, 24, 24);

        TextView title = new TextView(this);
        title.setText("PENGATURAN NARATOR TTS & AUDIO");
        title.setTextColor(Color.parseColor("#FFD166"));
        title.setTextSize(18f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(title);

        tvTtsInfo = new TextView(this);
        tvTtsInfo.setTextColor(Color.parseColor("#E0E6ED"));
        tvTtsInfo.setTextSize(15f);
        tvTtsInfo.setPadding(0, 10, 0, 16);
        box.addView(tvTtsInfo);

        // Volume 5% - 100%
        TextView volLabel = new TextView(this);
        volLabel.setText("Volume TTS (5% - 100%):");
        volLabel.setTextColor(Color.WHITE);
        volLabel.setTypeface(Typeface.DEFAULT_BOLD);
        volLabel.setPadding(0, 0, 0, 8);
        box.addView(volLabel);

        LinearLayout volStepRow = new LinearLayout(this);
        volStepRow.setOrientation(LinearLayout.HORIZONTAL);
        volStepRow.setPadding(0, 0, 0, 8);

        Button btnVolMinus = makeButton("-5%", "#457B9D");
        LinearLayout.LayoutParams vmLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        vmLp.rightMargin = 6;
        btnVolMinus.setLayoutParams(vmLp);
        btnVolMinus.setOnClickListener(v -> updateVolumePercent(ttsVolumePercent - 5));

        Button btnVolPlus = makeButton("+5%", "#06D6A0");
        LinearLayout.LayoutParams vpLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        vpLp.leftMargin = 6;
        btnVolPlus.setLayoutParams(vpLp);
        btnVolPlus.setOnClickListener(v -> updateVolumePercent(ttsVolumePercent + 5));

        volStepRow.addView(btnVolMinus);
        volStepRow.addView(btnVolPlus);
        box.addView(volStepRow);

        LinearLayout volPresets = new LinearLayout(this);
        volPresets.setOrientation(LinearLayout.HORIZONTAL);
        volPresets.setPadding(0, 0, 0, 18);
        for (int p : new int[]{5, 25, 50, 75, 100}) {
            Button b = makeButton(p + "%", "#2B354B");
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            lp.rightMargin = p == 100 ? 0 : 4;
            b.setLayoutParams(lp);
            b.setOnClickListener(v -> updateVolumePercent(p));
            volPresets.addView(b);
        }
        box.addView(volPresets);

        // Kecepatan 30% - 100%
        TextView rateLabel = new TextView(this);
        rateLabel.setText("Kecepatan TTS (30% - 100%):");
        rateLabel.setTextColor(Color.WHITE);
        rateLabel.setTypeface(Typeface.DEFAULT_BOLD);
        rateLabel.setPadding(0, 0, 0, 8);
        box.addView(rateLabel);

        LinearLayout rateStepRow = new LinearLayout(this);
        rateStepRow.setOrientation(LinearLayout.HORIZONTAL);
        rateStepRow.setPadding(0, 0, 0, 8);

        Button btnRateMinus = makeButton("-5%", "#118AB2");
        LinearLayout.LayoutParams rmLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        rmLp.rightMargin = 6;
        btnRateMinus.setLayoutParams(rmLp);
        btnRateMinus.setOnClickListener(v -> updateRatePercent(ttsRatePercent - 5));

        Button btnRatePlus = makeButton("+5%", "#EF476F");
        LinearLayout.LayoutParams rpLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        rpLp.leftMargin = 6;
        btnRatePlus.setLayoutParams(rpLp);
        btnRatePlus.setOnClickListener(v -> updateRatePercent(ttsRatePercent + 5));

        rateStepRow.addView(btnRateMinus);
        rateStepRow.addView(btnRatePlus);
        box.addView(rateStepRow);

        LinearLayout ratePresets = new LinearLayout(this);
        ratePresets.setOrientation(LinearLayout.HORIZONTAL);
        ratePresets.setPadding(0, 0, 0, 18);
        for (int p : new int[]{30, 50, 75, 100}) {
            Button b = makeButton(p + "%", "#2B354B");
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            lp.rightMargin = p == 100 ? 0 : 4;
            b.setLayoutParams(lp);
            b.setOnClickListener(v -> updateRatePercent(p));
            ratePresets.addView(b);
        }
        box.addView(ratePresets);

        btnToggleCrowd = makeButton("Audio Keramaian Kota: ON", "#2B354B");
        LinearLayout.LayoutParams crLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        crLp.bottomMargin = 10;
        btnToggleCrowd.setLayoutParams(crLp);
        btnToggleCrowd.setOnClickListener(v -> {
            crowdEnabled = !crowdEnabled;
            savePrefs();
            syncCrowdAudio();
            refreshUI();
            String msg = crowdEnabled
                    ? "Audio latar belakang keramaian kota dinyalakan."
                    : "Audio latar belakang keramaian kota dimatikan.";
            setNarration(msg);
            speak(msg);
        });
        box.addView(btnToggleCrowd);

        Button btnTest = makeButton("Tes Suara Narator TTS", "#F77F00");
        LinearLayout.LayoutParams testLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        testLp.bottomMargin = 10;
        btnTest.setLayoutParams(testLp);
        btnTest.setOnClickListener(v -> speak("Selamat datang di simulator becak Surabaya."));
        box.addView(btnTest);

        Button btnBack = makeButton("Kembali ke Becak", "#6C757D");
        box.addView(btnBack);
        btnBack.setOnClickListener(v -> switchMode(ScreenMode.BECAK, true));

        return box;
    }

    private void updateVolumePercent(int pct) {
        ttsVolumePercent = clamp(pct, 5, 100);
        applyCrowdVolume();
        savePrefs();
        refreshUI();
        String msg = "Volume TTS " + ttsVolumePercent + " persen.";
        setNarration(msg);
        speak(msg);
    }

    private void updateRatePercent(int pct) {
        ttsRatePercent = clamp(pct, 30, 100);
        applySpeechRate();
        savePrefs();
        refreshUI();
        String msg = "Kecepatan TTS " + ttsRatePercent + " persen.";
        setNarration(msg);
        speak(msg);
    }

    private void applySpeechRate() {
        if (ttsReady && tts != null) {
            tts.setSpeechRate(ttsRatePercent / 100f);
        }
    }

    private int clamp(int val, int min, int max) {
        return Math.max(min, Math.min(max, val));
    }

    private Button makeButton(String text, String hexColor) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(13f);
        btn.setAllCaps(false);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(hexColor));
        bg.setCornerRadius(16f);
        btn.setBackground(bg);
        btn.setPadding(12, 20, 12, 20);
        return btn;
    }

    private void takeGroceryItem(String item, long price) {
        if (money < price) {
            String msg = "Saldo tidak cukup untuk mengambil " + item + ".";
            setNarration(msg);
            speak(msg);
            return;
        }
        money -= price;
        savePrefs();

        if ("Bubuk Kopi Hitam".equals(item)) {
            readyCoffee++;
        } else {
            int cur = pantry.containsKey(item) ? pantry.get(item) : 0;
            pantry.put(item, cur + 1);
        }

        String msg = driverName + " mengambil 1 " + item + ". Saldo terpotong " + formatRupiah(price)
                + ", sisa " + formatRupiah(money) + ".";
        setNarration(msg);
        speak(msg);
        refreshUI();
    }

    private Map<String, Integer> getRecipe(String dish) {
        Map<String, Integer> req = new LinkedHashMap<>();
        switch (dish) {
            case "Nasi Goreng Telur":
                req.put("Beras 1kg", 1);
                req.put("Telur Ayam", 1);
                req.put("Minyak Goreng 1L", 1);
                req.put("Garam", 1);
                req.put("Bawang Putih & Merah", 1);
                break;
            case "Nasi Ayam Pedas":
                req.put("Beras 1kg", 1);
                req.put("Daging Ayam 1 Ekor", 1);
                req.put("Cabai", 1);
                req.put("Bawang Putih & Merah", 1);
                req.put("Minyak Goreng 1L", 1);
                break;
            case "Nasi Sambal Telur":
                req.put("Beras 1kg", 1);
                req.put("Telur Ayam", 1);
                req.put("Cabai", 1);
                req.put("Bawang Putih & Merah", 1);
                req.put("Garam", 1);
                break;
            case "Sayur Asem":
                req.put("Sayur Mayur", 1);
                req.put("Cabai", 1);
                req.put("Garam", 1);
                req.put("Gula Pasir", 1);
                break;
            case "Sayur Sop":
                req.put("Sayur Mayur", 1);
                req.put("Bawang Putih & Merah", 1);
                req.put("Garam", 1);
                req.put("Gula Pasir", 1);
                break;
            case "Soto Ayam":
                req.put("Daging Ayam 1 Ekor", 1);
                req.put("Bawang Putih & Merah", 1);
                req.put("Garam", 1);
                req.put("Minyak Goreng 1L", 1);
                break;
            default:
                break;
        }
        return req;
    }

    private boolean hasIngredients(Map<String, Integer> req) {
        for (Map.Entry<String, Integer> entry : req.entrySet()) {
            int have = pantry.containsKey(entry.getKey()) ? pantry.get(entry.getKey()) : 0;
            if (have < entry.getValue()) return false;
        }
        return true;
    }

    private void consumeIngredients(Map<String, Integer> req) {
        for (Map.Entry<String, Integer> entry : req.entrySet()) {
            pantry.put(entry.getKey(), pantry.get(entry.getKey()) - entry.getValue());
        }
    }

    private void cookDish(String dish) {
        Map<String, Integer> req = getRecipe(dish);
        if (!hasIngredients(req)) {
            String msg = driverName + " tidak bisa memasak " + dish + " karena bahan di dapur habis. Pergi ke Toko Sembako.";
            setNarration(msg);
            speak(msg);
            return;
        }
        consumeIngredients(req);
        cookedDishes.put(dish, cookedDishes.get(dish) + 1);

        String msg = driverName + " selesai memasak " + dish + ".";
        setNarration(msg);
        speak(msg);
        refreshUI();
    }

    private void showEatDialog() {
        List<String> options = new ArrayList<>();
        for (String dish : DISH_NAMES) {
            int count = cookedDishes.get(dish);
            if (count > 0) options.add(dish + " (" + count + ")");
        }
        if (readyCoffee > 0) options.add("Kopi Hitam (" + readyCoffee + ")");

        if (options.isEmpty()) {
            String msg = "Belum ada masakan atau kopi siap santap.";
            setNarration(msg);
            speak(msg);
            return;
        }

        String[] arr = options.toArray(new String[0]);
        new AlertDialog.Builder(this)
                .setTitle("Pilih Makanan / Minuman")
                .setItems(arr, (dialog, which) -> {
                    String chosen = arr[which];
                    if (chosen.startsWith("Kopi Hitam")) {
                        readyCoffee--;
                        energy = Math.min(100, energy + 25);
                        String msg = driverName + " menyeruput kopi hitam.";
                        setNarration(msg);
                        speak(msg);
                    } else {
                        String dishName = chosen.substring(0, chosen.lastIndexOf(" ("));
                        cookedDishes.put(dishName, cookedDishes.get(dishName) - 1);
                        hunger = Math.min(100, hunger + 40);
                        energy = Math.min(100, energy + 10);
                        String msg = driverName + " menyantap " + dishName + ".";
                        setNarration(msg);
                        speak(msg);
                    }
                    refreshUI();
                })
                .show();
    }

    private void pickupPassenger() {
        if (hasPassenger) {
            String msg = driverName + " tidak bisa angkut penumpang lagi karena sedang mengangkut "
                    + passengerName + " ke " + destination + ".";
            setNarration(msg);
            speak(msg);
            return;
        }
        if (energy < 15) {
            String msg = driverName + " terlalu lelah. Pulang ke rumah untuk tidur.";
            setNarration(msg);
            speak(msg);
            return;
        }

        List<String> candidates = new ArrayList<>(LOCATIONS);
        candidates.remove(currentLocation);
        destination = candidates.get(random.nextInt(candidates.size()));

        String[] names = {"Bu Siti", "Pak Joko", "Mbak Rina", "Mas Arif", "Cak Slamet", "Bu Yanti"};
        passengerName = names[random.nextInt(names.length)];

        int steps = random.nextInt(19);
        currentFare = 10_000L + (steps * 5_000L);
        hasPassenger = true;

        String msg = passengerName + " naik di " + currentLocation + " tujuan " + destination
                + ". Tarif " + formatRupiah(currentFare) + ".";
        setNarration(msg);
        speak(msg);
        refreshUI();
    }

    private void dropoffPassengerAutoPay() {
        if (!hasPassenger) {
            String msg = "Belum ada penumpang di becak.";
            setNarration(msg);
            speak(msg);
            return;
        }
        if (!currentLocation.equals(destination)) {
            String msg = "Belum sampai tujuan. Tujuan penumpang ke " + destination + ", sekarang di " + currentLocation + ".";
            setNarration(msg);
            speak(msg);
            return;
        }

        money += currentFare;
        savePrefs();

        String paidName = passengerName;
        long paidFare = currentFare;

        hasPassenger = false;
        passengerName = "";
        destination = "";
        currentFare = 0L;

        String msg = paidName + " turun di " + currentLocation + ". Pembayaran otomatis "
                + formatRupiah(paidFare) + " masuk. Saldo sekarang " + formatRupiah(money) + ".";
        setNarration(msg);
        speak(msg);
        refreshUI();
    }

    private void travelTo(String target) {
        if (target.equals(currentLocation)) {
            String msg = driverName + " sudah di " + target + ".";
            setNarration(msg);
            speak(msg);
            return;
        }

        currentLocation = target;
        energy = Math.max(0, energy - 12);
        hunger = Math.max(0, hunger - 8);
        cleanliness = Math.max(0, cleanliness - 10);

        String msg;
        if (hasPassenger) {
            if (currentLocation.equals(destination)) {
                msg = "Sampai di " + currentLocation + ". Tekan Turunkan Penumpang untuk pembayaran otomatis.";
            } else {
                msg = driverName + " mengayuh ke " + currentLocation + ". Tujuan masih ke " + destination + ".";
            }
        } else {
            msg = driverName + " mengayuh becak ke " + currentLocation + ".";
        }

        setNarration(msg);
        speak(msg);
        refreshUI();
    }

    private void doSleep() {
        energy = 100;
        hunger = Math.max(0, hunger - 15);
        String msg = driverName + " tidur nyenyak di rumah. Energi penuh.";
        setNarration(msg);
        speak(msg);
        refreshUI();
    }

    private void doBath() {
        cleanliness = 100;
        energy = Math.min(100, energy + 8);
        String msg = driverName + " mandi air segar.";
        setNarration(msg);
        speak(msg);
        refreshUI();
    }

    private void showRenameDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Nama Karakter Tukang Becak");

        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        input.setText(driverName);
        builder.setView(input);

        builder.setPositiveButton("Simpan", (dialog, which) -> {
            String val = input.getText().toString().trim();
            if (!val.isEmpty()) {
                driverName = val;
                savePrefs();
                refreshUI();
                String msg = "Nama tukang becak diubah menjadi " + driverName + ".";
                setNarration(msg);
                speak(msg);
            } else {
                Toast.makeText(this, "Nama tidak boleh kosong", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Batal", null);
        builder.show();
    }

    private void refreshUI() {
        tvHeader.setText("Simulator Becak Surabaya — " + driverName);
        tvStats.setText("Lokasi: " + currentLocation + "  |  Uang: " + formatRupiah(money)
                + "\nEnergi: " + energy + "%  |  Kenyang: " + hunger + "%  |  Bersih: " + cleanliness + "%");

        if (childSnackPending) {
            tvFamilyStatus.setText("Keluarga: Istri (" + wifeName + ") sudah memasak otomatis. Anak ("
                    + childName + ") minta jajan " + formatRupiah(childSnackRequest) + "!");
            btnGiveSnack.setEnabled(true);
            btnGiveSnack.setAlpha(1f);
        } else {
            tvFamilyStatus.setText("Keluarga: Istri (" + wifeName + ") di dapur. Anak ("
                    + childName + ") sudah tenang.");
            btnGiveSnack.setEnabled(false);
            btnGiveSnack.setAlpha(0.5f);
        }

        tvPantrySummary.setText("Dapur: Beras=" + pantry.get("Beras 1kg")
                + ", Ayam=" + pantry.get("Daging Ayam 1 Ekor")
                + ", Telur=" + pantry.get("Telur Ayam")
                + ", Minyak=" + pantry.get("Minyak Goreng 1L")
                + ", Cabai=" + pantry.get("Cabai")
                + ", Bawang=" + pantry.get("Bawang Putih & Merah")
                + ", Sayur=" + pantry.get("Sayur Mayur")
                + ", Garam=" + pantry.get("Garam")
                + ", Gula=" + pantry.get("Gula Pasir")
                + ", Kopi=" + readyCoffee);

        tvTtsInfo.setText("Volume TTS: " + ttsVolumePercent + "%\nKecepatan TTS: " + ttsRatePercent + "%");
        if (btnToggleCrowd != null) {
            btnToggleCrowd.setText("Audio Keramaian Kota: " + (crowdEnabled ? "ON" : "OFF"));
        }

        if (hasPassenger) {
            tvPassengerStatus.setText("PENUMPANG AKTIF: " + passengerName + " -> " + destination
                    + " (" + formatRupiah(currentFare) + ")");
            tvPassengerStatus.setTextColor(Color.parseColor("#FFD166"));
            btnPickup.setEnabled(false);
            btnPickup.setAlpha(0.5f);
            btnDropoff.setEnabled(true);
            btnDropoff.setAlpha(1f);
        } else {
            tvPassengerStatus.setText("STATUS BECAK: Kosong (Siap angkut penumpang)");
            tvPassengerStatus.setTextColor(Color.parseColor("#06D6A0"));
            btnPickup.setEnabled(true);
            btnPickup.setAlpha(1f);
            btnDropoff.setEnabled(false);
            btnDropoff.setAlpha(0.5f);
        }
    }

    private void setNarration(String text) {
        tvNarration.setText("Narator: " + text);
    }

    private void speak(String text) {
        if (!ttsReady || tts == null) return;
        handler.post(() -> {
            applySpeechRate();
            Bundle params = new Bundle();
            params.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, ttsVolumePercent / 100f);
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, params, "becak_utt_" + System.currentTimeMillis());
        });
    }

    private String formatRupiah(long amount) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        nf.setMaximumFractionDigits(0);
        return nf.format(amount);
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            int res = tts.setLanguage(new Locale("id", "ID"));
            ttsReady = (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED);
            if (ttsReady) {
                applySpeechRate();
                if (!welcomeSpoken) {
                    welcomeSpoken = true;
                    speak("Selamat datang di simulator becak Surabaya.");
                }
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        syncCrowdAudio();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (crowdPlayer != null && crowdPlayer.isPlaying()) {
            crowdPlayer.pause();
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        if (crowdPlayer != null) {
            crowdPlayer.release();
            crowdPlayer = null;
        }
        super.onDestroy();
    }
}
