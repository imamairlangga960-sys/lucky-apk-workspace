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
    private static final String KEY_TTS_VOL_PCT = "tts_vol_pct";
    private static final String KEY_TTS_RATE_PCT = "tts_rate_pct";
    private static final String KEY_BACKSOUND_VOL_PCT = "backsound_vol_pct";
    private static final String KEY_BACKSOUND_ENABLED = "backsound_enabled";
    private static final String KEY_ENERGY = "energy";
    private static final String KEY_HUNGER = "hunger";
    private static final String KEY_CLEANLINESS = "cleanliness";

    private static final String HOME_ADDRESS = "Wonokromo, Jalan Pulo Wonokromo Gang 1 Nomor 2";
    private static final String WELCOME_TEXT =
            "Selamat datang di simulator becak Surabaya. Kota yang penuh dengan Icon, Kota Surabaya yang penuh kenangan.";

    private enum ScreenMode {
        BECAK,
        HOME,
        SWALAYAN,
        SETTINGS
    }

    private enum LocationFilter {
        ALL("Semua"),
        WONOKROMO("Wonokromo"),
        RUNGKUT("Rungkut"),
        JEMURSARI("Jemursari"),
        KEPUTRAN("Keputran"),
        MASJID_AGUNG("Masjid Agung"),
        LAINNYA("Surabaya Lainnya");

        final String label;
        LocationFilter(String label) {
            this.label = label;
        }
    }

    private static final List<String> LOCATIONS = Arrays.asList(
            // Wonokromo
            "Wonokromo",
            "Pulo Wonokromo",
            "Joyoboyo",
            "Kebun Binatang Surabaya",
            "Darmo",
            // Rungkut
            "Rungkut Industri",
            "Rungkut Kidul",
            "Rungkut Menanggal",
            "Gunung Anyar",
            // Jemursari
            "Jemursari",
            "Jemur Wonosari",
            "Kendangsari",
            // Keputran
            "Keputran",
            "Keputran Kejawan",
            "Tegalsari",
            // Masjid Agung
            "Masjid Agung Surabaya",
            "Pagesangan",
            "Gayungan",
            // Surabaya Lainnya (Pusat, Timur, Barat, Utara, Selatan)
            "Tunjungan Plaza",
            "Delta Plaza",
            "Simpang Dukuh",
            "Diponegoro",
            "Tugu Pahlawan",
            "Stasiun Gubeng",
            "Pasar Turi",
            "Pasar Kapasan",
            "Tanjung Perak",
            "Jembatan Suramadu",
            "Kenjeran Park",
            "Bundaran Dolog",
            "Terminal Bungurasih",
            "Terminal Bratang",
            "City Mall",
            "Royal Plaza",
            "Mulyorejo",
            "Kertajaya",
            "Sukolilo",
            "Dukuh Kupang",
            "Wiyung",
            "Lakarsantri",
            "Benowo",
            "Tambaksari"
    );

    private static final Map<String, Long> GROCERY_PRICES = new LinkedHashMap<>();
    static {
        GROCERY_PRICES.put("Garam", 5_000L);
        GROCERY_PRICES.put("Gula Pasir", 10_000L);
        GROCERY_PRICES.put("Minyak Goreng 1L", 12_000L);
        GROCERY_PRICES.put("Beras 1kg", 15_000L);
        GROCERY_PRICES.put("Cabai", 10_000L);
        GROCERY_PRICES.put("Bawang Merah", 8_000L);
        GROCERY_PRICES.put("Bawang Putih", 8_000L);
        GROCERY_PRICES.put("Ayam", 20_000L);
        GROCERY_PRICES.put("Telur Ayam", 2_000L);
        GROCERY_PRICES.put("Sayur Mayur", 10_000L);
        GROCERY_PRICES.put("Bubuk Kopi Hitam", 5_000L);
        GROCERY_PRICES.put("Teh Celup", 4_000L);
        GROCERY_PRICES.put("Jeruk Segar", 6_000L);
        GROCERY_PRICES.put("Susu Kotak", 8_000L);
        GROCERY_PRICES.put("Jahe Segar", 5_000L);
    }

    private static final Map<String, Long> FURNITURE_PRICES = new LinkedHashMap<>();
    static {
        FURNITURE_PRICES.put("Piring", 8_000L);
        FURNITURE_PRICES.put("Gelas", 6_000L);
        FURNITURE_PRICES.put("Sendok", 4_000L);
        FURNITURE_PRICES.put("Garpu", 4_000L);
        FURNITURE_PRICES.put("Wajan", 45_000L);
        FURNITURE_PRICES.put("Kompor", 180_000L);
        FURNITURE_PRICES.put("Tempat Tidur", 650_000L);
        FURNITURE_PRICES.put("Lemari", 500_000L);
        FURNITURE_PRICES.put("Sofa", 750_000L);
        FURNITURE_PRICES.put("Tikar", 55_000L);
        FURNITURE_PRICES.put("Kulkas", 1_400_000L);
        FURNITURE_PRICES.put("Kipas Angin", 175_000L);
        FURNITURE_PRICES.put("AC", 2_200_000L);
        FURNITURE_PRICES.put("TV", 1_350_000L);
    }

    private static final Map<String, Integer> FURNITURE_LIMITS = new LinkedHashMap<>();
    static {
        FURNITURE_LIMITS.put("Kipas Angin", 2);
        FURNITURE_LIMITS.put("Piring", 12);
        FURNITURE_LIMITS.put("Gelas", 12);
    }

    private static final List<String> FRIDGE_ITEMS = Arrays.asList(
            "Ayam", "Bawang Merah", "Bawang Putih", "Cabai"
    );

    private static final List<String> DISH_NAMES = Arrays.asList(
            "Nasi Goreng Telur", "Nasi Ayam Pedas", "Nasi Sambal Telur",
            "Sayur Asem", "Sayur Sop", "Soto Ayam",
            "Rawon Surabaya", "Rujak Cingur", "Lontong Balap", "Tahu Tek"
    );

    private static final List<String> DRINK_NAMES = Arrays.asList(
            "Kopi Hitam", "Es Teh Manis", "Es Jeruk", "Susu Hangat", "Wedang Jahe"
    );

    private TextToSpeech tts;
    private boolean ttsReady = false;
    private boolean welcomeSpoken = false;

    private int ttsVolumePercent = 100;
    private int ttsRatePercent = 100;
    private int backsoundVolumePercent = 35;

    private MediaPlayer backsoundPlayer;
    private boolean backsoundEnabled = true;

    private final Random random = new Random();
    private final Handler handler = new Handler(Looper.getMainLooper());

    private ScreenMode currentMode = ScreenMode.BECAK;
    private LocationFilter currentFilter = LocationFilter.ALL;

    // State game
    private String driverName = "Cak Mad";
    private String wifeName = "Bu Sari";
    private String childName = "Dika";
    private long money = 250_000L;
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

    // Inventori
    private final Map<String, Integer> pantry = new LinkedHashMap<>();
    private final Map<String, Integer> fridge = new LinkedHashMap<>();
    private final Map<String, Integer> furniture = new LinkedHashMap<>();
    private final Map<String, Integer> cookedDishes = new LinkedHashMap<>();
    private final Map<String, Integer> readyDrinks = new LinkedHashMap<>();

    // UI references
    private TextView tvHeader;
    private TextView tvStats;
    private TextView tvNarration;
    private TextView tvPassengerStatus;
    private TextView tvDestCount;
    private LinearLayout destinationListContainer;
    private TextView tvFamilyStatus;
    private TextView tvHomeInventory;
    private TextView tvSettingsNames;
    private TextView tvAudioInfo;
    private Button btnPickup;
    private Button btnDropoff;
    private Button btnGiveSnack;
    private Button btnToggleBacksound;

    private LinearLayout becakScreen;
    private LinearLayout homeScreen;
    private LinearLayout swalayanScreen;
    private LinearLayout settingsScreen;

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

        setNarration(WELCOME_TEXT);
        speak(WELCOME_TEXT);
    }

    private void initInventory() {
        for (String item : GROCERY_PRICES.keySet()) {
            pantry.put(item, 0);
        }
        pantry.put("Beras 1kg", 1);
        pantry.put("Telur Ayam", 2);
        pantry.put("Minyak Goreng 1L", 1);
        pantry.put("Garam", 1);
        pantry.put("Bawang Merah", 1);
        pantry.put("Bawang Putih", 1);
        pantry.put("Cabai", 1);
        pantry.put("Teh Celup", 1);
        pantry.put("Gula Pasir", 1);

        for (String item : FRIDGE_ITEMS) {
            fridge.put(item, 0);
        }
        for (String item : FURNITURE_PRICES.keySet()) {
            furniture.put(item, 0);
        }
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
        money = prefs.getLong(KEY_MONEY, 250_000L);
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
        root.setPadding(28, 40, 28, 64);
        scroll.addView(root);

        tvHeader = new TextView(this);
        tvHeader.setTextSize(21f);
        tvHeader.setTypeface(Typeface.DEFAULT_BOLD);
        tvHeader.setTextColor(Color.parseColor("#FFD166"));
        root.addView(tvHeader);

        tvStats = new TextView(this);
        tvStats.setTextSize(13.5f);
        tvStats.setTextColor(Color.parseColor("#E0E6ED"));
        tvStats.setPadding(0, 8, 0, 12);
        root.addView(tvStats);

        tvNarration = new TextView(this);
        tvNarration.setTextSize(14.5f);
        tvNarration.setTextColor(Color.parseColor("#F8F9FA"));
        tvNarration.setBackgroundColor(Color.parseColor("#252C3D"));
        tvNarration.setPadding(18, 16, 18, 16);
        root.addView(tvNarration);

        LinearLayout navRow = new LinearLayout(this);
        navRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams nrp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        nrp.topMargin = 14;
        navRow.setLayoutParams(nrp);

        Button btnToBecak = makeButton("Becak", "#06D6A0");
        Button btnToHome = makeButton("Rumah", "#EF476F");
        Button btnToSwalayan = makeButton("Swalayan", "#F77F00");
        Button btnToSettings = makeButton("Pengaturan", "#3A86FF");

        LinearLayout.LayoutParams navLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        navLp.rightMargin = 5;
        btnToBecak.setLayoutParams(navLp);
        btnToHome.setLayoutParams(navLp);
        btnToSwalayan.setLayoutParams(navLp);
        btnToSettings.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        btnToBecak.setOnClickListener(v -> switchMode(ScreenMode.BECAK, true));
        btnToHome.setOnClickListener(v -> enterHome());
        btnToSwalayan.setOnClickListener(v -> switchMode(ScreenMode.SWALAYAN, true));
        btnToSettings.setOnClickListener(v -> switchMode(ScreenMode.SETTINGS, true));

        navRow.addView(btnToBecak);
        navRow.addView(btnToHome);
        navRow.addView(btnToSwalayan);
        navRow.addView(btnToSettings);
        root.addView(navRow);

        View divider = new View(this);
        divider.setBackgroundColor(Color.parseColor("#2B354B"));
        LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 2);
        divLp.topMargin = 14;
        divLp.bottomMargin = 14;
        divider.setLayoutParams(divLp);
        root.addView(divider);

        becakScreen = buildBecakScreen();
        homeScreen = buildHomeScreen();
        swalayanScreen = buildSwalayanScreen();
        settingsScreen = buildSettingsScreen();

        root.addView(becakScreen);
        root.addView(homeScreen);
        root.addView(swalayanScreen);
        root.addView(settingsScreen);

        return scroll;
    }

    private void enterHome() {
        boolean wasHome = (currentMode == ScreenMode.HOME);
        switchMode(ScreenMode.HOME, false);

        if (wasHome) {
            String msg = driverName + " masih di rumah di " + HOME_ADDRESS + ".";
            setNarration(msg);
            speak(msg);
            refreshUI();
            return;
        }

        String cookResult = wifeAutoCook();
        int[] snackSteps = {5_000, 10_000, 15_000, 20_000};
        childSnackRequest = snackSteps[random.nextInt(snackSteps.length)];
        childSnackPending = true;

        String msg = driverName + " pulang ke rumah di " + HOME_ADDRESS + ". " + cookResult + " "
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
        return wifeName + " ingin memasak, tetapi bahan di dapur habis. Silakan belanja di Swalayan.";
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
        swalayanScreen.setVisibility(mode == ScreenMode.SWALAYAN ? View.VISIBLE : View.GONE);
        settingsScreen.setVisibility(mode == ScreenMode.SETTINGS ? View.VISIBLE : View.GONE);

        syncBacksoundAudio();

        if (!narrate) return;
        String msg;
        switch (mode) {
            case HOME:
                msg = driverName + " berada di rumah di " + HOME_ADDRESS
                        + " bersama " + wifeName + " dan " + childName + ".";
                break;
            case SWALAYAN:
                msg = driverName + " masuk ke Swalayan.";
                break;
            case SETTINGS:
                msg = "Menu pengaturan karakter dan audio dibuka.";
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
        tvPassengerStatus.setTextSize(14.5f);
        tvPassengerStatus.setBackgroundColor(Color.parseColor("#1D2330"));
        tvPassengerStatus.setPadding(18, 16, 18, 16);
        box.addView(tvPassengerStatus);

        LinearLayout actionRow = new LinearLayout(this);
        actionRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams arp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        arp.topMargin = 12;
        actionRow.setLayoutParams(arp);

        btnPickup = makeButton("Angkut Penumpang", "#118AB2");
        LinearLayout.LayoutParams p1 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        p1.rightMargin = 6;
        btnPickup.setLayoutParams(p1);
        btnPickup.setOnClickListener(v -> pickupPassenger());

        btnDropoff = makeButton("Turunkan Penumpang", "#06D6A0");
        LinearLayout.LayoutParams p2 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        p2.leftMargin = 6;
        btnDropoff.setLayoutParams(p2);
        btnDropoff.setOnClickListener(v -> dropoffPassengerAutoPay());

        actionRow.addView(btnPickup);
        actionRow.addView(btnDropoff);
        box.addView(actionRow);

        TextView tvDestTitle = new TextView(this);
        tvDestTitle.setText("Destinasi Tujuan Surabaya");
        tvDestTitle.setTextSize(17f);
        tvDestTitle.setTypeface(Typeface.DEFAULT_BOLD);
        tvDestTitle.setTextColor(Color.parseColor("#FFD166"));
        tvDestTitle.setPadding(0, 20, 0, 4);
        box.addView(tvDestTitle);

        tvDestCount = new TextView(this);
        tvDestCount.setTextSize(12.5f);
        tvDestCount.setTextColor(Color.parseColor("#A8DADC"));
        tvDestCount.setPadding(0, 0, 0, 10);
        box.addView(tvDestCount);

        // Filter wilayah 2 baris agar rapi
        LinearLayout filterRow1 = new LinearLayout(this);
        filterRow1.setOrientation(LinearLayout.HORIZONTAL);
        filterRow1.setPadding(0, 0, 0, 6);

        LinearLayout filterRow2 = new LinearLayout(this);
        filterRow2.setOrientation(LinearLayout.HORIZONTAL);
        filterRow2.setPadding(0, 0, 0, 12);

        LocationFilter[] row1Filters = {
                LocationFilter.ALL, LocationFilter.WONOKROMO, LocationFilter.RUNGKUT, LocationFilter.JEMURSARI
        };
        LocationFilter[] row2Filters = {
                LocationFilter.KEPUTRAN, LocationFilter.MASJID_AGUNG, LocationFilter.LAINNYA
        };

        for (LocationFilter f : row1Filters) {
            Button b = makeFilterButton(f);
            filterRow1.addView(b);
        }
        for (LocationFilter f : row2Filters) {
            Button b = makeFilterButton(f);
            filterRow2.addView(b);
        }

        box.addView(filterRow1);
        box.addView(filterRow2);

        destinationListContainer = new LinearLayout(this);
        destinationListContainer.setOrientation(LinearLayout.VERTICAL);
        box.addView(destinationListContainer);

        rebuildDestinationList();
        return box;
    }

    private Button makeFilterButton(LocationFilter filter) {
        boolean active = (currentFilter == filter);
        Button b = makeButton(filter.label, active ? "#FFD166" : "#252C3D");
        b.setTextColor(active ? Color.parseColor("#12151C") : Color.WHITE);
        b.setTextSize(11f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp.rightMargin = 4;
        b.setLayoutParams(lp);
        b.setPadding(6, 12, 6, 12);
        b.setOnClickListener(v -> {
            currentFilter = filter;
            refreshFilterButtons();
            rebuildDestinationList();
        });
        b.setTag(filter);
        return b;
    }

    private void refreshFilterButtons() {
        View parent = (View) destinationListContainer.getParent();
        if (!(parent instanceof LinearLayout)) return;
        LinearLayout box = (LinearLayout) parent;
        for (int i = 0; i < box.getChildCount(); i++) {
            View child = box.getChildAt(i);
            if (child instanceof LinearLayout) {
                LinearLayout row = (LinearLayout) child;
                for (int j = 0; j < row.getChildCount(); j++) {
                    View v = row.getChildAt(j);
                    if (v instanceof Button && v.getTag() instanceof LocationFilter) {
                        LocationFilter f = (LocationFilter) v.getTag();
                        boolean active = (currentFilter == f);
                        GradientDrawable bg = new GradientDrawable();
                        bg.setColor(Color.parseColor(active ? "#FFD166" : "#252C3D"));
                        bg.setCornerRadius(14f);
                        v.setBackground(bg);
                        ((Button) v).setTextColor(active ? Color.parseColor("#12151C") : Color.WHITE);
                    }
                }
            }
        }
    }

    private LocationFilter categorizeLocation(String loc) {
        if (loc.equals("Wonokromo") || loc.contains("Wonokromo") || loc.equals("Joyoboyo")
                || loc.contains("Kebun Binatang") || loc.equals("Darmo")) {
            return LocationFilter.WONOKROMO;
        }
        if (loc.contains("Rungkut") || loc.equals("Gunung Anyar")) {
            return LocationFilter.RUNGKUT;
        }
        if (loc.contains("Jemur") || loc.equals("Kendangsari")) {
            return LocationFilter.JEMURSARI;
        }
        if (loc.contains("Keputran") || loc.equals("Tegalsari")) {
            return LocationFilter.KEPUTRAN;
        }
        if (loc.contains("Masjid Agung") || loc.equals("Pagesangan") || loc.equals("Gayungan")) {
            return LocationFilter.MASJID_AGUNG;
        }
        return LocationFilter.LAINNYA;
    }

    private void rebuildDestinationList() {
        if (destinationListContainer == null) return;
        destinationListContainer.removeAllViews();

        List<String> filtered = new ArrayList<>();
        for (String loc : LOCATIONS) {
            if (currentFilter == LocationFilter.ALL || categorizeLocation(loc) == currentFilter) {
                filtered.add(loc);
            }
        }

        if (tvDestCount != null) {
            tvDestCount.setText("Wilayah: " + currentFilter.label + " (" + filtered.size() + " titik)");
        }

        for (String loc : filtered) {
            boolean isHere = loc.equals(currentLocation);
            boolean isDest = hasPassenger && loc.equals(destination);
            String zoneTag = categorizeLocation(loc).label;
            String label = isHere
                    ? "[Di Sini] " + loc + " (" + zoneTag + ")"
                    : (isDest ? "[Tujuan] " : "Kayuh ke ") + loc + "  •  " + zoneTag;

            Button btnLoc = makeButton(label, isDest ? "#8338EC" : (isHere ? "#1B4332" : "#2B354B"));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = 8;
            btnLoc.setLayoutParams(lp);
            btnLoc.setOnClickListener(v -> travelTo(loc));
            destinationListContainer.addView(btnLoc);
        }
    }

    private LinearLayout buildHomeScreen() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackgroundColor(Color.parseColor("#1B2232"));
        box.setPadding(22, 22, 22, 22);

        TextView title = new TextView(this);
        title.setText("RUMAH KELUARGA");
        title.setTextColor(Color.parseColor("#FFD166"));
        title.setTextSize(18f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(title);

        TextView addressView = new TextView(this);
        addressView.setText("Alamat: " + HOME_ADDRESS);
        addressView.setTextColor(Color.parseColor("#A8DADC"));
        addressView.setTextSize(13f);
        addressView.setPadding(0, 4, 0, 8);
        box.addView(addressView);

        tvFamilyStatus = new TextView(this);
        tvFamilyStatus.setTextSize(14f);
        tvFamilyStatus.setTextColor(Color.parseColor("#FFD166"));
        tvFamilyStatus.setBackgroundColor(Color.parseColor("#273147"));
        tvFamilyStatus.setPadding(16, 14, 16, 14);
        box.addView(tvFamilyStatus);

        btnGiveSnack = makeButton("Beri Jajan Anak", "#F77F00");
        LinearLayout.LayoutParams snLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        snLp.topMargin = 10;
        btnGiveSnack.setLayoutParams(snLp);
        btnGiveSnack.setOnClickListener(v -> giveChildSnack());
        box.addView(btnGiveSnack);

        tvHomeInventory = new TextView(this);
        tvHomeInventory.setTextSize(13f);
        tvHomeInventory.setTextColor(Color.parseColor("#E0E6ED"));
        tvHomeInventory.setBackgroundColor(Color.parseColor("#141925"));
        tvHomeInventory.setPadding(16, 14, 16, 14);
        LinearLayout.LayoutParams invLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        invLp.topMargin = 12;
        invLp.bottomMargin = 14;
        tvHomeInventory.setLayoutParams(invLp);
        box.addView(tvHomeInventory);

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

        LinearLayout rowFridge = new LinearLayout(this);
        rowFridge.setOrientation(LinearLayout.HORIZONTAL);
        rowFridge.setPadding(0, 0, 0, 10);

        Button btnPutFridge = makeButton("Masukkan ke Kulkas", "#118AB2");
        LinearLayout.LayoutParams pfLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        pfLp.rightMargin = 6;
        btnPutFridge.setLayoutParams(pfLp);
        btnPutFridge.setOnClickListener(v -> showFridgeDialog(true));

        Button btnTakeFridge = makeButton("Ambil dari Kulkas", "#457B9D");
        LinearLayout.LayoutParams tfLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        tfLp.leftMargin = 6;
        btnTakeFridge.setLayoutParams(tfLp);
        btnTakeFridge.setOnClickListener(v -> showFridgeDialog(false));

        rowFridge.addView(btnPutFridge);
        rowFridge.addView(btnTakeFridge);
        box.addView(rowFridge);

        Button btnEat = makeButton("Makan Masakan / Minum", "#06D6A0");
        LinearLayout.LayoutParams lpEat = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lpEat.bottomMargin = 16;
        btnEat.setLayoutParams(lpEat);
        btnEat.setOnClickListener(v -> showEatDialog());
        box.addView(btnEat);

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

    private LinearLayout buildSwalayanScreen() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackgroundColor(Color.parseColor("#2A2118"));
        box.setPadding(22, 22, 22, 22);

        TextView title = new TextView(this);
        title.setText("SWALAYAN SURABAYA");
        title.setTextColor(Color.parseColor("#FFD166"));
        title.setTextSize(18f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setPadding(0, 0, 0, 12);
        box.addView(title);

        TextView furnTitle = new TextView(this);
        furnTitle.setText("Perabotan Rumah Tangga & Elektronik:");
        furnTitle.setTextColor(Color.parseColor("#4CC9F0"));
        furnTitle.setTextSize(15f);
        furnTitle.setTypeface(Typeface.DEFAULT_BOLD);
        furnTitle.setPadding(0, 4, 0, 10);
        box.addView(furnTitle);

        for (Map.Entry<String, Long> entry : FURNITURE_PRICES.entrySet()) {
            String item = entry.getKey();
            long price = entry.getValue();
            Integer limit = FURNITURE_LIMITS.get(item);
            String label = limit != null
                    ? "Beli " + item + " (Maks " + limit + ") — " + formatRupiah(price)
                    : "Beli " + item + " — " + formatRupiah(price);
            Button btnItem = makeButton(label, "#3A86FF");
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = 8;
            btnItem.setLayoutParams(lp);
            btnItem.setOnClickListener(v -> buyFurniture(item, price));
            box.addView(btnItem);
        }

        TextView grocTitle = new TextView(this);
        grocTitle.setText("Sembako & Bahan Dapur:");
        grocTitle.setTextColor(Color.parseColor("#FFD166"));
        grocTitle.setTextSize(15f);
        grocTitle.setTypeface(Typeface.DEFAULT_BOLD);
        grocTitle.setPadding(0, 16, 0, 10);
        box.addView(grocTitle);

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

    private LinearLayout buildSettingsScreen() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackgroundColor(Color.parseColor("#182638"));
        box.setPadding(22, 22, 22, 22);

        TextView title = new TextView(this);
        title.setText("PENGATURAN KARAKTER & AUDIO");
        title.setTextColor(Color.parseColor("#FFD166"));
        title.setTextSize(18f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(title);

        tvSettingsNames = new TextView(this);
        tvSettingsNames.setTextColor(Color.parseColor("#E0E6ED"));
        tvSettingsNames.setTextSize(14f);
        tvSettingsNames.setPadding(0, 10, 0, 12);
        box.addView(tvSettingsNames);

        LinearLayout nameRow = new LinearLayout(this);
        nameRow.setOrientation(LinearLayout.HORIZONTAL);
        nameRow.setPadding(0, 0, 0, 20);

        Button btnDriver = makeButton("Nama Becak", "#8D99AE");
        Button btnWife = makeButton("Nama Istri", "#8D99AE");
        Button btnChild = makeButton("Nama Anak", "#8D99AE");

        LinearLayout.LayoutParams nLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        nLp.rightMargin = 5;
        btnDriver.setLayoutParams(nLp);
        btnWife.setLayoutParams(nLp);
        btnChild.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        btnDriver.setOnClickListener(v -> showRenameDialog("driver"));
        btnWife.setOnClickListener(v -> showRenameDialog("wife"));
        btnChild.setOnClickListener(v -> showRenameDialog("child"));

        nameRow.addView(btnDriver);
        nameRow.addView(btnWife);
        nameRow.addView(btnChild);
        box.addView(nameRow);

        tvAudioInfo = new TextView(this);
        tvAudioInfo.setTextColor(Color.parseColor("#E0E6ED"));
        tvAudioInfo.setTextSize(14f);
        tvAudioInfo.setPadding(0, 0, 0, 14);
        box.addView(tvAudioInfo);

        TextView volLabel = new TextView(this);
        volLabel.setText("Volume Suara TTS (5% - 100%):");
        volLabel.setTextColor(Color.WHITE);
        volLabel.setTypeface(Typeface.DEFAULT_BOLD);
        volLabel.setPadding(0, 0, 0, 8);
        box.addView(volLabel);

        LinearLayout volStepRow = new LinearLayout(this);
        volStepRow.setOrientation(LinearLayout.HORIZONTAL);
        volStepRow.setPadding(0, 0, 0, 16);

        Button btnVolMinus = makeButton("-5%", "#457B9D");
        Button btnVolPlus = makeButton("+5%", "#06D6A0");
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        sLp.rightMargin = 6;
        btnVolMinus.setLayoutParams(sLp);
        btnVolPlus.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        btnVolMinus.setOnClickListener(v -> updateTtsVolumePercent(ttsVolumePercent - 5));
        btnVolPlus.setOnClickListener(v -> updateTtsVolumePercent(ttsVolumePercent + 5));
        volStepRow.addView(btnVolMinus);
        volStepRow.addView(btnVolPlus);
        box.addView(volStepRow);

        TextView rateLabel = new TextView(this);
        rateLabel.setText("Kecepatan Suara TTS (30% - 100%):");
        rateLabel.setTextColor(Color.WHITE);
        rateLabel.setTypeface(Typeface.DEFAULT_BOLD);
        rateLabel.setPadding(0, 0, 0, 8);
        box.addView(rateLabel);

        LinearLayout rateStepRow = new LinearLayout(this);
        rateStepRow.setOrientation(LinearLayout.HORIZONTAL);
        rateStepRow.setPadding(0, 0, 0, 16);

        Button btnRateMinus = makeButton("-5%", "#118AB2");
        Button btnRatePlus = makeButton("+5%", "#EF476F");
        btnRateMinus.setLayoutParams(sLp);
        btnRatePlus.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        btnRateMinus.setOnClickListener(v -> updateTtsRatePercent(ttsRatePercent - 5));
        btnRatePlus.setOnClickListener(v -> updateTtsRatePercent(ttsRatePercent + 5));
        rateStepRow.addView(btnRateMinus);
        rateStepRow.addView(btnRatePlus);
        box.addView(rateStepRow);

        TextView bgVolLabel = new TextView(this);
        bgVolLabel.setText("Volume Backsound (0% - 100%):");
        bgVolLabel.setTextColor(Color.WHITE);
        bgVolLabel.setTypeface(Typeface.DEFAULT_BOLD);
        bgVolLabel.setPadding(0, 0, 0, 8);
        box.addView(bgVolLabel);

        LinearLayout bgStepRow = new LinearLayout(this);
        bgStepRow.setOrientation(LinearLayout.HORIZONTAL);
        bgStepRow.setPadding(0, 0, 0, 16);

        Button btnBgMinus = makeButton("Kecilkan (-5%)", "#5C677D");
        Button btnBgPlus = makeButton("Besarkan (+5%)", "#8338EC");
        btnBgMinus.setLayoutParams(sLp);
        btnBgPlus.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        btnBgMinus.setOnClickListener(v -> updateBacksoundVolumePercent(backsoundVolumePercent - 5));
        btnBgPlus.setOnClickListener(v -> updateBacksoundVolumePercent(backsoundVolumePercent + 5));
        bgStepRow.addView(btnBgMinus);
        bgStepRow.addView(btnBgPlus);
        box.addView(bgStepRow);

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
            String msg = backsoundEnabled ? "Backsound dinyalakan." : "Backsound dimatikan.";
            setNarration(msg);
            speak(msg);
        });
        box.addView(btnToggleBacksound);

        Button btnTest = makeButton("Tes Suara Narator TTS", "#F77F00");
        box.addView(btnTest);
        btnTest.setOnClickListener(v -> speak(WELCOME_TEXT));

        return box;
    }

    private void buyFurniture(String item, long price) {
        int current = getFurnitureCount(item);
        Integer limit = FURNITURE_LIMITS.get(item);
        if (limit != null && current >= limit) {
            String msg = "Batas maksimal pembelian " + item + " adalah " + limit + " item.";
            setNarration(msg);
            speak(msg);
            return;
        }
        if (money < price) {
            String msg = "Saldo tidak cukup untuk membeli " + item + ".";
            setNarration(msg);
            speak(msg);
            return;
        }
        money -= price;
        furniture.put(item, current + 1);
        savePrefs();

        String msg = driverName + " membeli " + item + " di Swalayan. Sisa uang " + formatRupiah(money) + ".";
        setNarration(msg);
        speak(msg);
        refreshUI();
    }

    private void takeGroceryItem(String item, long price) {
        if (money < price) {
            String msg = "Saldo tidak cukup untuk mengambil " + item + ".";
            setNarration(msg);
            speak(msg);
            return;
        }
        money -= price;
        pantry.put(item, getPantryCount(item) + 1);
        savePrefs();

        String msg = driverName + " mengambil 1 " + item + ". Sisa uang " + formatRupiah(money) + ".";
        setNarration(msg);
        speak(msg);
        refreshUI();
    }

    private void showFridgeDialog(boolean putIntoFridge) {
        if (getFurnitureCount("Kulkas") <= 0) {
            String msg = "Rumah belum memiliki Kulkas. Beli Kulkas di Swalayan terlebih dahulu.";
            setNarration(msg);
            speak(msg);
            return;
        }

        List<String> options = new ArrayList<>();
        for (String item : FRIDGE_ITEMS) {
            int qty = putIntoFridge ? getPantryCount(item) : getFridgeCount(item);
            if (qty > 0) options.add(item + " (" + qty + ")");
        }

        if (options.isEmpty()) {
            String msg = putIntoFridge
                    ? "Tidak ada Ayam, Bawang Merah, Bawang Putih, atau Cabai di dapur."
                    : "Kulkas masih kosong.";
            setNarration(msg);
            speak(msg);
            return;
        }

        String[] arr = options.toArray(new String[0]);
        new AlertDialog.Builder(this)
                .setTitle(putIntoFridge ? "Masukkan ke Kulkas" : "Ambil dari Kulkas")
                .setItems(arr, (dialog, which) -> {
                    String item = arr[which].substring(0, arr[which].lastIndexOf(" ("));
                    if (putIntoFridge) {
                        pantry.put(item, getPantryCount(item) - 1);
                        fridge.put(item, getFridgeCount(item) + 1);
                        String msg = item + " dimasukkan ke dalam kulkas.";
                        setNarration(msg);
                        speak(msg);
                    } else {
                        fridge.put(item, getFridgeCount(item) - 1);
                        pantry.put(item, getPantryCount(item) + 1);
                        String msg = item + " diambil dari kulkas ke dapur.";
                        setNarration(msg);
                        speak(msg);
                    }
                    refreshUI();
                })
                .show();
    }

    private Map<String, Integer> getRecipe(String dish) {
        Map<String, Integer> req = new LinkedHashMap<>();
        switch (dish) {
            case "Nasi Goreng Telur":
                req.put("Beras 1kg", 1); req.put("Telur Ayam", 1); req.put("Minyak Goreng 1L", 1);
                req.put("Garam", 1); req.put("Bawang Merah", 1); req.put("Bawang Putih", 1);
                break;
            case "Nasi Ayam Pedas":
                req.put("Beras 1kg", 1); req.put("Ayam", 1); req.put("Cabai", 1);
                req.put("Bawang Merah", 1); req.put("Bawang Putih", 1); req.put("Minyak Goreng 1L", 1);
                break;
            case "Nasi Sambal Telur":
                req.put("Beras 1kg", 1); req.put("Telur Ayam", 1); req.put("Cabai", 1);
                req.put("Bawang Merah", 1); req.put("Garam", 1);
                break;
            case "Sayur Asem":
                req.put("Sayur Mayur", 1); req.put("Cabai", 1); req.put("Garam", 1); req.put("Gula Pasir", 1);
                break;
            case "Sayur Sop":
                req.put("Sayur Mayur", 1); req.put("Bawang Putih", 1); req.put("Garam", 1); req.put("Gula Pasir", 1);
                break;
            case "Soto Ayam":
                req.put("Ayam", 1); req.put("Bawang Putih", 1); req.put("Garam", 1); req.put("Minyak Goreng 1L", 1);
                break;
            case "Rawon Surabaya":
                req.put("Ayam", 1); req.put("Bawang Merah", 1); req.put("Cabai", 1); req.put("Garam", 1);
                break;
            case "Rujak Cingur":
                req.put("Sayur Mayur", 1); req.put("Cabai", 1); req.put("Gula Pasir", 1); req.put("Garam", 1);
                break;
            case "Lontong Balap":
                req.put("Beras 1kg", 1); req.put("Garam", 1); req.put("Bawang Putih", 1);
                break;
            case "Tahu Tek":
                req.put("Telur Ayam", 1); req.put("Cabai", 1); req.put("Minyak Goreng 1L", 1); req.put("Garam", 1);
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
                req.put("Bubuk Kopi Hitam", 1); req.put("Gula Pasir", 1);
                break;
            case "Es Teh Manis":
                req.put("Teh Celup", 1); req.put("Gula Pasir", 1);
                break;
            case "Es Jeruk":
                req.put("Jeruk Segar", 1); req.put("Gula Pasir", 1);
                break;
            case "Susu Hangat":
                req.put("Susu Kotak", 1);
                break;
            case "Wedang Jahe":
                req.put("Jahe Segar", 1); req.put("Gula Pasir", 1);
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
            String msg = driverName + " tidak bisa membuat " + drink + " karena bahan kurang.";
            setNarration(msg);
            speak(msg);
            return;
        }
        consumeIngredients(req);
        readyDrinks.put(drink, getDrinkCount(drink) + 1);

        String msg = wifeName + " menyiapkan " + drink + ".";
        setNarration(msg);
        speak(msg);
        refreshUI();
    }

    private void cookDish(String dish) {
        Map<String, Integer> req = getRecipe(dish);
        if (!hasIngredients(req)) {
            String msg = driverName + " tidak bisa memasak " + dish + " karena bahan di dapur kurang.";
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
            String msg = driverName + " sedang mengangkut " + passengerName + " ke " + destination + ".";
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
            String msg = "Belum sampai tujuan. Tujuan ke " + destination + ".";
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
        String title = "wife".equals(role) ? "Nama Istri Tukang Becak"
                : "child".equals(role) ? "Nama Anak Tukang Becak"
                : "Nama Karakter Tukang Becak";
        String currentVal = "wife".equals(role) ? wifeName
                : "child".equals(role) ? childName
                : driverName;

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

    private int getPantryCount(String key) {
        Integer v = pantry.get(key);
        return v == null ? 0 : v;
    }

    private int getFridgeCount(String key) {
        Integer v = fridge.get(key);
        return v == null ? 0 : v;
    }

    private int getFurnitureCount(String key) {
        Integer v = furniture.get(key);
        return v == null ? 0 : v;
    }

    private int getDishCount(String key) {
        Integer v = cookedDishes.get(key);
        return v == null ? 0 : v;
    }

    private int getDrinkCount(String key) {
        Integer v = readyDrinks.get(key);
        return v == null ? 0 : v;
    }

    private Button makeButton(String text, String hexColor) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(12f);
        btn.setAllCaps(false);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(hexColor));
        bg.setCornerRadius(16f);
        btn.setBackground(bg);
        btn.setPadding(10, 18, 10, 18);
        return btn;
    }

    private void refreshUI() {
        tvHeader.setText("Simulator Becak Surabaya — " + driverName);
        tvStats.setText("Lokasi: " + currentLocation + "  |  Uang: " + formatRupiah(money)
                + "\nEnergi: " + energy + "%  |  Kenyang: " + hunger + "%  |  Bersih: " + cleanliness + "%");

        if (childSnackPending) {
            tvFamilyStatus.setText("Keluarga: " + wifeName + " sudah memasak otomatis. "
                    + childName + " minta jajan " + formatRupiah(childSnackRequest) + "!");
            btnGiveSnack.setEnabled(true);
            btnGiveSnack.setAlpha(1f);
        } else {
            tvFamilyStatus.setText("Keluarga: " + wifeName + " di dapur. " + childName + " sudah tenang.");
            btnGiveSnack.setEnabled(false);
            btnGiveSnack.setAlpha(0.5f);
        }

        tvHomeInventory.setText(
                "Kulkas (" + (getFurnitureCount("Kulkas") > 0 ? "ADA" : "BELUM ADA") + "): "
                        + "Ayam=" + getFridgeCount("Ayam")
                        + ", Bawang Merah=" + getFridgeCount("Bawang Merah")
                        + ", Bawang Putih=" + getFridgeCount("Bawang Putih")
                        + ", Cabai=" + getFridgeCount("Cabai")
                        + "\nPerabotan: Kipas=" + getFurnitureCount("Kipas Angin") + "/2"
                        + ", Piring=" + getFurnitureCount("Piring") + "/12"
                        + ", Gelas=" + getFurnitureCount("Gelas") + "/12"
                        + ", Kompor=" + getFurnitureCount("Kompor")
                        + ", Wajan=" + getFurnitureCount("Wajan")
                        + ", Sofa=" + getFurnitureCount("Sofa")
                        + ", Kasur=" + getFurnitureCount("Tempat Tidur")
                        + ", AC=" + getFurnitureCount("AC")
                        + ", TV=" + getFurnitureCount("TV")
                        + "\nDapur: Ayam=" + getPantryCount("Ayam")
                        + ", B.Merah=" + getPantryCount("Bawang Merah")
                        + ", B.Putih=" + getPantryCount("Bawang Putih")
                        + ", Cabai=" + getPantryCount("Cabai")
                        + ", Beras=" + getPantryCount("Beras 1kg")
        );

        tvSettingsNames.setText("Tukang Becak: " + driverName
                + "\nIstri: " + wifeName
                + "\nAnak: " + childName
                + "\nAlamat Rumah: " + HOME_ADDRESS);

        tvAudioInfo.setText("Volume TTS: " + ttsVolumePercent + "%"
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

        rebuildDestinationList();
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
                    speak(WELCOME_TEXT);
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
