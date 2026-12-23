package com.aerlangga;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.content.res.AssetFileDescriptor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioAttributes;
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
    private static final String KEY_WIFE_NAME = "wife_name";
    private static final String KEY_CHILD_NAME = "child_name";
    private static final String KEY_MONEY = "money";
    private static final String KEY_TTS_VOL_PCT = "tts_vol_pct";           // 5..100
    private static final String KEY_TTS_RATE_PCT = "tts_rate_pct";         // 30..100
    private static final String KEY_BACKSOUND_VOL_PCT = "backsound_vol_pct"; // 0..100
    private static final String KEY_BACKSOUND_ENABLED = "backsound_enabled";
    private static final String KEY_ENERGY = "energy";
    private static final String KEY_HUNGER = "hunger";
    private static final String KEY_CLEANLINESS = "cleanliness";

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
            "Stasiun Gubeng",
            "Tugu Pahlawan",
            "Jembatan Suramadu",
            "Kenjeran Park",
            "Bundaran Dolog",
            "Simpang Dukuh",
            "Diponegoro",
            "Rungkut Industri"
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
        GROCERY_PRICES.put("Teh Celup", 4_000L);
        GROCERY_PRICES.put("Jeruk Segar", 6_000L);
        GROCERY_PRICES.put("Susu Kotak", 8_000L);
        GROCERY_PRICES.put("Jahe Segar", 5_000L);
    }

    private static final List<String> DISH_NAMES = Arrays.asList(
            "Nasi Goreng Telur",
            "Nasi Ayam Pedas",
            "Nasi Sambal Telur",
            "Sayur Asem",
            "Sayur Sop",
            "Soto Ayam",
            "Rawon Surabaya",
            "Rujak Cingur",
            "Lontong Balap",
            "Tahu Tek"
    );

    private static final List<String> DRINK_NAMES = Arrays.asList(
            "Kopi Hitam",
            "Es Teh Manis",
            "Es Jeruk",
            "Susu Hangat",
            "Wedang Jahe"
    );

    private TextToSpeech tts;
    private boolean ttsReady = false;
    private boolean welcomeSpoken = false;

    private int ttsVolumePercent = 100;       // 5..100
    private int ttsRatePercent = 100;         // 30..100
    private int backsoundVolumePercent = 35;  // 0..100

    private MediaPlayer backsoundPlayer;
    private boolean backsoundEnabled = true;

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

    // Stok dapur, masakan & minuman
    private final Map<String, Integer> pantry = new LinkedHashMap<>();
    private final Map<String, Integer> cookedDishes = new LinkedHashMap<>();
    private final Map<String, Integer> readyDrinks = new LinkedHashMap<>();

    // UI references
    private TextView tvHeader;
    private TextView tvStats;
    private TextView tvNarration;
    private TextView tvPassengerStatus;
    private TextView tvFamilyStatus;
    private TextView tvPantrySummary;
    private TextView tvCookedSummary;
    private TextView tvDrinksSummary;
    private TextView tvTtsInfo;
    private Button btnPickup;
    private Button btnDropoff;
    private Button btnGiveSnack;
    private Button btnToggleBacksound;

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
        initBacksoundAudio();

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
        pantry.put("Teh Celup", 1);
        pantry.put("Gula Pasir", 1);

        for (String dish : DISH_NAMES) {
            cookedDishes.put(dish, 0);
        }
        for (String drink : DRINK_NAMES) {
            readyDrinks.put(drink, 0);
        }
        readyDrinks.put("Es Teh Manis", 1);
    }

    private void loadPrefs() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        driverName = prefs.getString(KEY_DRIVER_NAME, "Cak Mad");
        wifeName = prefs.getString(KEY_WIFE_NAME, "Bu Sari");
        childName = prefs.getString(KEY_CHILD_NAME, "Dika");
        money = prefs.getLong(KEY_MONEY, 50_000L);
        ttsVolumePercent = clamp(prefs.getInt(KEY_TTS_VOL_PCT, 100), 5, 100);
        ttsRatePercent = clamp(prefs.getInt(KEY_TTS_RATE_PCT, 100), 30, 100);
        backsoundVolumePercent = clamp(prefs.getInt(KEY_BACKSOUND_VOL_PCT, 35), 0, 100);
        backsoundEnabled = prefs.getBoolean(KEY_BACKSOUND_ENABLED, true);
        energy = clamp(prefs.getInt(KEY_ENERGY, 100), 0, 100);
        hunger = clamp(prefs.getInt(KEY_HUNGER, 80), 0, 100);
        cleanliness = clamp(prefs.getInt(KEY_CLEANLINESS, 80), 0, 100);
    }

    private void savePrefs() {
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .edit()
                .putString(KEY_DRIVER_NAME, driverName)
                .putString(KEY_WIFE_NAME, wifeName)
                .putString(KEY_CHILD_NAME, childName)
                .putLong(KEY_MONEY, money)
                .putInt(KEY_TTS_VOL_PCT, ttsVolumePercent)
                .putInt(KEY_TTS_RATE_PCT, ttsRatePercent)
                .putInt(KEY_BACKSOUND_VOL_PCT, backsoundVolumePercent)
                .putBoolean(KEY_BACKSOUND_ENABLED, backsoundEnabled)
                .putInt(KEY_ENERGY, energy)
                .putInt(KEY_HUNGER, hunger)
                .putInt(KEY_CLEANLINESS, cleanliness)
                .apply();
    }

    private void initBacksoundAudio() {
        int resId = getResources().getIdentifier("backsound", "raw", getPackageName());
        if (resId == 0) {
            Toast.makeText(this, "File res/raw/backsound.mp3 belum ditemukan", Toast.LENGTH_SHORT).show();
            return;
        }

        MediaPlayer mp = new MediaPlayer();
        mp.setAudioAttributes(new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build());

        try {
            AssetFileDescriptor afd = getResources().openRawResourceFd(resId);
            if (afd != null) {
                mp.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
                afd.close();
                mp.setLooping(true);
                mp.prepare();
                backsoundPlayer = mp;
                syncBacksoundAudio();
            } else {
                mp.release();
            }
        } catch (Exception e) {
            mp.release();
            Toast.makeText(this, "Gagal memuat backsound.mp3", Toast.LENGTH_SHORT).show();
        }
    }

    private void applyBacksoundVolume() {
        if (backsoundPlayer == null) return;
        float v = backsoundVolumePercent / 100f;
        backsoundPlayer.setVolume(v, v);
    }

    private void syncBacksoundAudio() {
        if (backsoundPlayer == null) return;
        applyBacksoundVolume();
        if (backsoundEnabled) {
            if (!backsoundPlayer.isPlaying()) backsoundPlayer.start();
        } else {
            if (backsoundPlayer.isPlaying()) backsoundPlayer.pause();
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

        Button btnToTts = makeButton("Atur Audio", "#3A86FF");
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        tlp.leftMargin = 6;
        btnToTts.setLayoutParams(tlp);
        btnToTts.setOnClickListener(v -> switchMode(ScreenMode.TTS_SETTINGS, true));

        navRow.addView(btnToHome);
        navRow.addView(btnToGrocery);
        navRow.addView(btnToTts);
        root.addView(navRow);

        // Ganti nama keluarga (tukang becak, istri, anak)
        LinearLayout nameRow = new LinearLayout(this);
        nameRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams nmp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        nmp.topMargin = 10;
        nmp.bottomMargin = 18;
        nameRow.setLayoutParams(nmp);

        Button btnRenameDriver = makeButton("Nama Becak", "#8D99AE");
        LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        dLp.rightMargin = 4;
        btnRenameDriver.setLayoutParams(dLp);
        btnRenameDriver.setOnClickListener(v -> showRenameDialog("driver"));

        Button btnRenameWife = makeButton("Nama Istri", "#8D99AE");
        LinearLayout.LayoutParams wLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        wLp.leftMargin = 4;
        wLp.rightMargin = 4;
        btnRenameWife.setLayoutParams(wLp);
        btnRenameWife.setOnClickListener(v -> showRenameDialog("wife"));

        Button btnRenameChild = makeButton("Nama Anak", "#8D99AE");
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        cLp.leftMargin = 4;
        btnRenameChild.setLayoutParams(cLp);
        btnRenameChild.setOnClickListener(v -> showRenameDialog("child"));

        nameRow.addView(btnRenameDriver);
        nameRow.addView(btnRenameWife);
        nameRow.addView(btnRenameChild);
        root.addView(nameRow);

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
        boolean wasHome = (currentMode == ScreenMode.HOME);
        switchMode(ScreenMode.HOME, false);

        if (wasHome) {
            String msg = driverName + " masih di rumah.";
            setNarration(msg);
            speak(msg);
            refreshUI();
            return;
        }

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
                cookedDishes.put(dish, getDishCount(dish) + 1);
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

        syncBacksoundAudio();

        if (!narrate) return;
        String msg;
        switch (mode) {
            case HOME:
                msg = driverName + " berada di rumah bersama " + wifeName + " dan " + childName + ".";
                break;
            case GROCERY:
                msg = driverName + " masuk ke Toko Sembako.";
                break;
            case TTS_SETTINGS:
                msg = "Pengaturan suara TTS dan backsound dibuka.";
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
        tvPantrySummary.setPadding(0, 12, 0, 6);
        box.addView(tvPantrySummary);

        tvCookedSummary = new TextView(this);
        tvCookedSummary.setTextSize(13f);
        tvCookedSummary.setTextColor(Color.parseColor("#FFD166"));
        tvCookedSummary.setPadding(0, 0, 0, 4);
        box.addView(tvCookedSummary);

        tvDrinksSummary = new TextView(this);
        tvDrinksSummary.setTextSize(13f);
        tvDrinksSummary.setTextColor(Color.parseColor("#4CC9F0"));
        tvDrinksSummary.setPadding(0, 0, 0, 12);
        box.addView(tvDrinksSummary);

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

        Button btnEat = makeButton("Makan Masakan / Minum", "#06D6A0");
        LinearLayout.LayoutParams lpEat = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lpEat.bottomMargin = 16;
        btnEat.setLayoutParams(lpEat);
        btnEat.setOnClickListener(v -> showEatDialog());
        box.addView(btnEat);

        // Seduh / buat minuman di rumah
        TextView drinkTitle = new TextView(this);
        drinkTitle.setText("Minuman Rumah — Buat / Seduh:");
        drinkTitle.setTextColor(Color.parseColor("#4CC9F0"));
        drinkTitle.setTextSize(15f);
        drinkTitle.setTypeface(Typeface.DEFAULT_BOLD);
        drinkTitle.setPadding(0, 0, 0, 10);
        box.addView(drinkTitle);

        for (String drink : DRINK_NAMES) {
            Button btnDrink = makeButton("Buat: " + drink, "#118AB2");
            LinearLayout.LayoutParams lpDrink = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lpDrink.bottomMargin = 8;
            btnDrink.setLayoutParams(lpDrink);
            btnDrink.setOnClickListener(v -> makeDrink(drink));
            box.addView(btnDrink);
        }

        // Masak makanan di rumah
        TextView cookTitle = new TextView(this);
        cookTitle.setText("Dapur Rumah — Masak Manual:");
        cookTitle.setTextColor(Color.parseColor("#FFD166"));
        cookTitle.setTextSize(15f);
        cookTitle.setTypeface(Typeface.DEFAULT_BOLD);
        cookTitle.setPadding(0, 12, 0, 10);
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
        title.setText("PENGATURAN SUARA TTS & BACKSOUND");
        title.setTextColor(Color.parseColor("#FFD166"));
        title.setTextSize(18f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(title);

        tvTtsInfo = new TextView(this);
        tvTtsInfo.setTextColor(Color.parseColor("#E0E6ED"));
        tvTtsInfo.setTextSize(15f);
        tvTtsInfo.setPadding(0, 10, 0, 16);
        box.addView(tvTtsInfo);

        // 1. Volume Suara TTS (5% - 100%)
        TextView volLabel = new TextView(this);
        volLabel.setText("Volume Suara TTS (5% - 100%):");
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
        btnVolMinus.setOnClickListener(v -> updateTtsVolumePercent(ttsVolumePercent - 5));

        Button btnVolPlus = makeButton("+5%", "#06D6A0");
        LinearLayout.LayoutParams vpLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        vpLp.leftMargin = 6;
        btnVolPlus.setLayoutParams(vpLp);
        btnVolPlus.setOnClickListener(v -> updateTtsVolumePercent(ttsVolumePercent + 5));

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
            b.setOnClickListener(v -> updateTtsVolumePercent(p));
            volPresets.addView(b);
        }
        box.addView(volPresets);

        // 2. Kecepatan Suara TTS (30% - 100%)
        TextView rateLabel = new TextView(this);
        rateLabel.setText("Kecepatan Suara TTS (30% - 100%):");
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
        btnRateMinus.setOnClickListener(v -> updateTtsRatePercent(ttsRatePercent - 5));

        Button btnRatePlus = makeButton("+5%", "#EF476F");
        LinearLayout.LayoutParams rpLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        rpLp.leftMargin = 6;
        btnRatePlus.setLayoutParams(rpLp);
        btnRatePlus.setOnClickListener(v -> updateTtsRatePercent(ttsRatePercent + 5));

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
            b.setOnClickListener(v -> updateTtsRatePercent(p));
            ratePresets.addView(b);
        }
        box.addView(ratePresets);

        // 3. Volume Suara Backsound (0% - 100%)
        TextView bgVolLabel = new TextView(this);
        bgVolLabel.setText("Volume Backsound (0% - 100%):");
        bgVolLabel.setTextColor(Color.WHITE);
        bgVolLabel.setTypeface(Typeface.DEFAULT_BOLD);
        bgVolLabel.setPadding(0, 0, 0, 8);
        box.addView(bgVolLabel);

        LinearLayout bgStepRow = new LinearLayout(this);
        bgStepRow.setOrientation(LinearLayout.HORIZONTAL);
        bgStepRow.setPadding(0, 0, 0, 8);

        Button btnBgMinus = makeButton("Kecilkan (-5%)", "#5C677D");
        LinearLayout.LayoutParams bgmLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        bgmLp.rightMargin = 6;
        btnBgMinus.setLayoutParams(bgmLp);
        btnBgMinus.setOnClickListener(v -> updateBacksoundVolumePercent(backsoundVolumePercent - 5));

        Button btnBgPlus = makeButton("Besarkan (+5%)", "#8338EC");
        LinearLayout.LayoutParams bgpLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        bgpLp.leftMargin = 6;
        btnBgPlus.setLayoutParams(bgpLp);
        btnBgPlus.setOnClickListener(v -> updateBacksoundVolumePercent(backsoundVolumePercent + 5));

        bgStepRow.addView(btnBgMinus);
        bgStepRow.addView(btnBgPlus);
        box.addView(bgStepRow);

        LinearLayout bgPresets = new LinearLayout(this);
        bgPresets.setOrientation(LinearLayout.HORIZONTAL);
        bgPresets.setPadding(0, 0, 0, 18);
        for (int p : new int[]{0, 20, 40, 70, 100}) {
            Button b = makeButton(p + "%", "#2B354B");
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            lp.rightMargin = p == 100 ? 0 : 4;
            b.setLayoutParams(lp);
            b.setOnClickListener(v -> updateBacksoundVolumePercent(p));
            bgPresets.addView(b);
        }
        box.addView(bgPresets);

        btnToggleBacksound = makeButton("Backsound: ON", "#2B354B");
        LinearLayout.LayoutParams crLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        crLp.bottomMargin = 10;
        btnToggleBacksound.setLayoutParams(crLp);
        btnToggleBacksound.setOnClickListener(v -> {
            backsoundEnabled = !backsoundEnabled;
            savePrefs();
            syncBacksoundAudio();
            refreshUI();
            String msg = backsoundEnabled
                    ? "Backsound dinyalakan."
                    : "Backsound dimatikan.";
            setNarration(msg);
            speak(msg);
        });
        box.addView(btnToggleBacksound);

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

    private void updateTtsVolumePercent(int pct) {
        ttsVolumePercent = clamp(pct, 5, 100);
        savePrefs();
        refreshUI();
        String msg = "Volume suara TTS " + ttsVolumePercent + " persen.";
        setNarration(msg);
        speak(msg);
    }

    private void updateTtsRatePercent(int pct) {
        ttsRatePercent = clamp(pct, 30, 100);
        applySpeechRate();
        savePrefs();
        refreshUI();
        String msg = "Kecepatan suara TTS " + ttsRatePercent + " persen.";
        setNarration(msg);
        speak(msg);
    }

    private void updateBacksoundVolumePercent(int pct) {
        backsoundVolumePercent = clamp(pct, 0, 100);
        applyBacksoundVolume();
        savePrefs();
        refreshUI();
        String msg = "Volume backsound " + backsoundVolumePercent + " persen.";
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

    private int getDishCount(String dish) {
        Integer v = cookedDishes.get(dish);
        return v == null ? 0 : v;
    }

    private int getDrinkCount(String drink) {
        Integer v = readyDrinks.get(drink);
        return v == null ? 0 : v;
    }

    private int getPantryCount(String item) {
        Integer v = pantry.get(item);
        return v == null ? 0 : v;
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

        pantry.put(item, getPantryCount(item) + 1);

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
            case "Rawon Surabaya":
                req.put("Daging Ayam 1 Ekor", 1);
                req.put("Bawang Putih & Merah", 1);
                req.put("Cabai", 1);
                req.put("Garam", 1);
                break;
            case "Rujak Cingur":
                req.put("Sayur Mayur", 1);
                req.put("Cabai", 1);
                req.put("Gula Pasir", 1);
                req.put("Garam", 1);
                break;
            case "Lontong Balap":
                req.put("Beras 1kg", 1);
                req.put("Garam", 1);
                req.put("Bawang Putih & Merah", 1);
                break;
            case "Tahu Tek":
                req.put("Telur Ayam", 1);
                req.put("Cabai", 1);
                req.put("Minyak Goreng 1L", 1);
                req.put("Garam", 1);
                break;
            default:
                break;
        }
        return req;
    }

    private Map<String, Integer> getDrinkRecipe(String drink) {
        Map<String, Integer> req = new LinkedHashMap<>();
        switch (drink) {
            case "Kopi Hitam":
                req.put("Bubuk Kopi Hitam", 1);
                req.put("Gula Pasir", 1);
                break;
            case "Es Teh Manis":
                req.put("Teh Celup", 1);
                req.put("Gula Pasir", 1);
                break;
            case "Es Jeruk":
                req.put("Jeruk Segar", 1);
                req.put("Gula Pasir", 1);
                break;
            case "Susu Hangat":
                req.put("Susu Kotak", 1);
                break;
            case "Wedang Jahe":
                req.put("Jahe Segar", 1);
                req.put("Gula Pasir", 1);
                break;
            default:
                break;
        }
        return req;
    }

    private boolean hasIngredients(Map<String, Integer> req) {
        for (Map.Entry<String, Integer> entry : req.entrySet()) {
            if (getPantryCount(entry.getKey()) < entry.getValue()) return false;
        }
        return true;
    }

    private void consumeIngredients(Map<String, Integer> req) {
        for (Map.Entry<String, Integer> entry : req.entrySet()) {
            pantry.put(entry.getKey(), getPantryCount(entry.getKey()) - entry.getValue());
        }
    }

    private void makeDrink(String drink) {
        Map<String, Integer> req = getDrinkRecipe(drink);
        if (!hasIngredients(req)) {
            String msg = driverName + " tidak bisa membuat " + drink + " karena bahan kurang. Belanja di Toko Sembako.";
            setNarration(msg);
            speak(msg);
            return;
        }
        consumeIngredients(req);
        readyDrinks.put(drink, getDrinkCount(drink) + 1);

        String msg = wifeName + " menyiapkan " + drink + " untuk keluarga.";
        setNarration(msg);
        speak(msg);
        refreshUI();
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
        cookedDishes.put(dish, getDishCount(dish) + 1);

        String msg = driverName + " selesai memasak " + dish + ".";
        setNarration(msg);
        speak(msg);
        refreshUI();
    }

    private void showEatDialog() {
        List<String> options = new ArrayList<>();
        for (String dish : DISH_NAMES) {
            int count = getDishCount(dish);
            if (count > 0) options.add("Makan: " + dish + " (" + count + ")");
        }
        for (String drink : DRINK_NAMES) {
            int count = getDrinkCount(drink);
            if (count > 0) options.add("Minum: " + drink + " (" + count + ")");
        }

        if (options.isEmpty()) {
            String msg = "Belum ada masakan atau minuman siap santap.";
            setNarration(msg);
            speak(msg);
            return;
        }

        String[] arr = options.toArray(new String[0]);
        new AlertDialog.Builder(this)
                .setTitle("Pilih Makanan / Minuman")
                .setItems(arr, (dialog, which) -> {
                    String chosen = arr[which];
                    if (chosen.startsWith("Minum: ")) {
                        String rest = chosen.substring("Minum: ".length());
                        String drinkName = rest.substring(0, rest.lastIndexOf(" ("));
                        readyDrinks.put(drinkName, Math.max(0, getDrinkCount(drinkName) - 1));
                        energy = Math.min(100, energy + 25);
                        if ("Wedang Jahe".equals(drinkName) || "Susu Hangat".equals(drinkName)) {
                            energy = Math.min(100, energy + 10);
                        }
                        String msg = driverName + " menikmati " + drinkName + ".";
                        setNarration(msg);
                        speak(msg);
                    } else {
                        String rest = chosen.substring("Makan: ".length());
                        String dishName = rest.substring(0, rest.lastIndexOf(" ("));
                        cookedDishes.put(dishName, Math.max(0, getDishCount(dishName) - 1));
                        hunger = Math.min(100, hunger + 40);
                        energy = Math.min(100, energy + 10);
                        String msg = driverName + " menyantap " + dishName + ".";
                        setNarration(msg);
                        speak(msg);
                    }
                    savePrefs();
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

        settlePassengerPayment();
    }

    private void settlePassengerPayment() {
        money += currentFare;
        savePrefs();

        String paidName = passengerName;
        long paidFare = currentFare;

        hasPassenger = false;
        passengerName = "";
        destination = "";
        currentFare = 0L;

        String msg = driverName + " sampai di " + currentLocation + ". "
                + paidName + " langsung turun dan membayar ongkos " + formatRupiah(paidFare)
                + ". Saldo sekarang " + formatRupiah(money) + ".";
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
        savePrefs();

        if (hasPassenger && currentLocation.equals(destination)) {
            settlePassengerPayment();
            return;
        }

        String msg = hasPassenger
                ? driverName + " mengayuh ke " + currentLocation + ". Tujuan masih ke " + destination + "."
                : driverName + " mengayuh becak ke " + currentLocation + ".";

        setNarration(msg);
        speak(msg);
        refreshUI();
    }

    private void doSleep() {
        energy = 100;
        hunger = Math.max(0, hunger - 15);
        savePrefs();
        String msg = driverName + " tidur nyenyak di rumah. Energi penuh.";
        setNarration(msg);
        speak(msg);
        refreshUI();
    }

    private void doBath() {
        cleanliness = 100;
        energy = Math.min(100, energy + 8);
        savePrefs();
        String msg = driverName + " mandi air segar.";
        setNarration(msg);
        speak(msg);
        refreshUI();
    }

    private void showRenameDialog(String role) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        String title;
        String currentVal;
        if ("wife".equals(role)) {
            title = "Nama Istri Tukang Becak";
            currentVal = wifeName;
        } else if ("child".equals(role)) {
            title = "Nama Anak Tukang Becak";
            currentVal = childName;
        } else {
            title = "Nama Karakter Tukang Becak";
            currentVal = driverName;
        }

        builder.setTitle(title);

        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        input.setText(currentVal);
        builder.setView(input);

        builder.setPositiveButton("Simpan", (dialog, which) -> {
            String val = input.getText().toString().trim();
            if (val.isEmpty()) {
                Toast.makeText(this, "Nama tidak boleh kosong", Toast.LENGTH_SHORT).show();
                return;
            }
            String msg;
            if ("wife".equals(role)) {
                wifeName = val;
                msg = "Nama istri diubah menjadi " + wifeName + ".";
            } else if ("child".equals(role)) {
                childName = val;
                msg = "Nama anak diubah menjadi " + childName + ".";
            } else {
                driverName = val;
                msg = "Nama tukang becak diubah menjadi " + driverName + ".";
            }
            savePrefs();
            refreshUI();
            setNarration(msg);
            speak(msg);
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

        tvPantrySummary.setText("Dapur: Beras=" + getPantryCount("Beras 1kg")
                + ", Ayam=" + getPantryCount("Daging Ayam 1 Ekor")
                + ", Telur=" + getPantryCount("Telur Ayam")
                + ", Minyak=" + getPantryCount("Minyak Goreng 1L")
                + ", Cabai=" + getPantryCount("Cabai")
                + ", Bawang=" + getPantryCount("Bawang Putih & Merah")
                + ", Sayur=" + getPantryCount("Sayur Mayur")
                + ", Garam=" + getPantryCount("Garam")
                + ", Gula=" + getPantryCount("Gula Pasir")
                + ", Kopi=" + getPantryCount("Bubuk Kopi Hitam")
                + ", Teh=" + getPantryCount("Teh Celup")
                + ", Jeruk=" + getPantryCount("Jeruk Segar")
                + ", Susu=" + getPantryCount("Susu Kotak")
                + ", Jahe=" + getPantryCount("Jahe Segar"));

        StringBuilder cookedSb = new StringBuilder("Masakan siap: ");
        boolean anyDish = false;
        for (String dish : DISH_NAMES) {
            int cnt = getDishCount(dish);
            if (cnt > 0) {
                if (anyDish) cookedSb.append(", ");
                cookedSb.append(dish).append(" (").append(cnt).append(")");
                anyDish = true;
            }
        }
        if (!anyDish) cookedSb.append("Belum ada");
        tvCookedSummary.setText(cookedSb.toString());

        StringBuilder drinkSb = new StringBuilder("Minuman siap: ");
        boolean anyDrink = false;
        for (String drink : DRINK_NAMES) {
            int cnt = getDrinkCount(drink);
            if (cnt > 0) {
                if (anyDrink) drinkSb.append(", ");
                drinkSb.append(drink).append(" (").append(cnt).append(")");
                anyDrink = true;
            }
        }
        if (!anyDrink) drinkSb.append("Belum ada");
        tvDrinksSummary.setText(drinkSb.toString());

        tvTtsInfo.setText("Volume TTS: " + ttsVolumePercent + "%"
                + "\nKecepatan TTS: " + ttsRatePercent + "%"
                + "\nVolume Backsound: " + backsoundVolumePercent + "%");
        if (btnToggleBacksound != null) {
            btnToggleBacksound.setText("Backsound: " + (backsoundEnabled ? "ON" : "OFF"));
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
        syncBacksoundAudio();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (backsoundPlayer != null && backsoundPlayer.isPlaying()) {
            backsoundPlayer.pause();
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        if (backsoundPlayer != null) {
            backsoundPlayer.release();
            backsoundPlayer = null;
        }
        super.onDestroy();
    }
}