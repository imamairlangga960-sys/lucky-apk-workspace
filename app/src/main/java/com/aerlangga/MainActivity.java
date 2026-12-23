package com.aerlangga;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

public class MainActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {

    private static final String PREFS_NAME = "becak_prefs";
    private static final String KEY_DRIVER_NAME = "driver_name";
    private static final String KEY_MONEY = "money";
    private static final String KEY_TTS_VOLUME = "tts_volume"; // 0.35f rendah, 1.0f tinggi
    private static final String KEY_TTS_RATE = "tts_rate";     // 0.7f pelan, 1.0f normal, 1.35f cepat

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
    private float ttsVolume = 1.0f; // Rendah: 0.35f, Tinggi: 1.0f
    private float ttsRate = 1.0f;   // Pelan: 0.7f, Normal: 1.0f, Cepat: 1.35f

    private final Random random = new Random();
    private final Handler handler = new Handler(Looper.getMainLooper());

    private ScreenMode currentMode = ScreenMode.BECAK;

    // State game
    private String driverName = "Cak Mad";
    private long money = 50_000L;
    private String currentLocation = "Wonokromo";

    // Penumpang aktif
    private boolean hasPassenger = false;
    private String passengerName = "";
    private String destination = "";
    private long currentFare = 0L;

    // Status tukang becak
    private int energy = 100;
    private int hunger = 80;
    private int cleanliness = 80;

    // Stok dapur & masakan
    private final Map<String, Integer> pantry = new LinkedHashMap<>();
    private final Map<String, Integer> cookedDishes = new LinkedHashMap<>();
    private int readyCoffee = 0;

    // UI references
    private TextView tvHeader;
    private TextView tvStats;
    private TextView tvNarration;
    private TextView tvPassengerStatus;
    private TextView tvPantrySummary;
    private TextView tvTtsInfo;
    private Button btnPickup;
    private Button btnDropoff;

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

        speak("Selamat datang di Audio Game Becak Surabaya. " + driverName + " siap mengayuh di " + currentLocation + ".");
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
        ttsVolume = prefs.getFloat(KEY_TTS_VOLUME, 1.0f);
        ttsRate = prefs.getFloat(KEY_TTS_RATE, 1.0f);
    }

    private void savePrefs() {
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .edit()
                .putString(KEY_DRIVER_NAME, driverName)
                .putLong(KEY_MONEY, money)
                .putFloat(KEY_TTS_VOLUME, ttsVolume)
                .putFloat(KEY_TTS_RATE, ttsRate)
                .apply();
    }

    private View buildUI() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#12151C"));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(32, 44, 32, 64);
        scroll.addView(root);

        // Header & status global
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

        // Navigasi utama antar mode terpisah
        LinearLayout navRow1 = new LinearLayout(this);
        navRow1.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams r1p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        r1p.topMargin = 18;
        navRow1.setLayoutParams(r1p);

        Button btnToHome = makeButton("Masuk Rumah", "#EF476F");
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        hlp.rightMargin = 6;
        btnToHome.setLayoutParams(hlp);
        btnToHome.setOnClickListener(v -> switchMode(ScreenMode.HOME, true));

        Button btnToGrocery = makeButton("Masuk Toko", "#F77F00");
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

        navRow1.addView(btnToHome);
        navRow1.addView(btnToGrocery);
        navRow1.addView(btnToTts);
        root.addView(navRow1);

        Button btnRename = makeButton("Ganti Nama Tukang Becak", "#8D99AE");
        LinearLayout.LayoutParams rnp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rnp.topMargin = 10;
        rnp.bottomMargin = 18;
        btnRename.setLayoutParams(rnp);
        btnRename.setOnClickListener(v -> showRenameDialog());
        root.addView(btnRename);

        // 4 Layar terpisah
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

    private void switchMode(ScreenMode mode, boolean narrate) {
        currentMode = mode;
        becakScreen.setVisibility(mode == ScreenMode.BECAK ? View.VISIBLE : View.GONE);
        homeScreen.setVisibility(mode == ScreenMode.HOME ? View.VISIBLE : View.GONE);
        groceryScreen.setVisibility(mode == ScreenMode.GROCERY ? View.VISIBLE : View.GONE);
        ttsScreen.setVisibility(mode == ScreenMode.TTS_SETTINGS ? View.VISIBLE : View.GONE);

        if (!narrate) return;
        String msg;
        switch (mode) {
            case HOME:
                msg = driverName + " masuk ke rumah. Area becak dan toko disembunyikan.";
                break;
            case GROCERY:
                msg = driverName + " masuk ke Toko Sembako. Silakan ambil barang yang dibutuhkan.";
                break;
            case TTS_SETTINGS:
                msg = "Menu pengaturan narator TTS dibuka. Atur volume dan kecepatan suara.";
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

        btnDropoff = makeButton("Turunkan & Tagih", "#06D6A0");
        LinearLayout.LayoutParams p2 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        p2.leftMargin = 8;
        btnDropoff.setLayoutParams(p2);
        btnDropoff.setOnClickListener(v -> dropoffPassenger());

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

        tvPantrySummary = new TextView(this);
        tvPantrySummary.setTextSize(13f);
        tvPantrySummary.setTextColor(Color.parseColor("#A8DADC"));
        tvPantrySummary.setPadding(0, 10, 0, 14);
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
        cookTitle.setText("Dapur Rumah — Pilih Masakan:");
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
        title.setText("PENGATURAN NARATOR TTS");
        title.setTextColor(Color.parseColor("#FFD166"));
        title.setTextSize(18f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(title);

        tvTtsInfo = new TextView(this);
        tvTtsInfo.setTextColor(Color.parseColor("#E0E6ED"));
        tvTtsInfo.setTextSize(14f);
        tvTtsInfo.setPadding(0, 10, 0, 14);
        box.addView(tvTtsInfo);

        TextView volLabel = new TextView(this);
        volLabel.setText("Volume TTS:");
        volLabel.setTextColor(Color.WHITE);
        volLabel.setTypeface(Typeface.DEFAULT_BOLD);
        volLabel.setPadding(0, 0, 0, 8);
        box.addView(volLabel);

        LinearLayout volRow = new LinearLayout(this);
        volRow.setOrientation(LinearLayout.HORIZONTAL);
        volRow.setPadding(0, 0, 0, 16);

        Button btnVolLow = makeButton("Volume Rendah", "#457B9D");
        LinearLayout.LayoutParams vl1 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        vl1.rightMargin = 8;
        btnVolLow.setLayoutParams(vl1);
        btnVolLow.setOnClickListener(v -> setTtsVolume(0.35f, "rendah"));

        Button btnVolHigh = makeButton("Volume Tinggi", "#06D6A0");
        LinearLayout.LayoutParams vl2 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        vl2.leftMargin = 8;
        btnVolHigh.setLayoutParams(vl2);
        btnVolHigh.setOnClickListener(v -> setTtsVolume(1.0f, "tinggi"));

        volRow.addView(btnVolLow);
        volRow.addView(btnVolHigh);
        box.addView(volRow);

        TextView rateLabel = new TextView(this);
        rateLabel.setText("Kecepatan TTS:");
        rateLabel.setTextColor(Color.WHITE);
        rateLabel.setTypeface(Typeface.DEFAULT_BOLD);
        rateLabel.setPadding(0, 0, 0, 8);
        box.addView(rateLabel);

        LinearLayout rateRow = new LinearLayout(this);
        rateRow.setOrientation(LinearLayout.HORIZONTAL);
        rateRow.setPadding(0, 0, 0, 16);

        Button btnSlow = makeButton("Pelan", "#118AB2");
        LinearLayout.LayoutParams rl1 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        rl1.rightMargin = 6;
        btnSlow.setLayoutParams(rl1);
        btnSlow.setOnClickListener(v -> setTtsRate(0.7f, "pelan"));

        Button btnNormal = makeButton("Normal", "#8D99AE");
        LinearLayout.LayoutParams rl2 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        rl2.leftMargin = 6;
        rl2.rightMargin = 6;
        btnNormal.setLayoutParams(rl2);
        btnNormal.setOnClickListener(v -> setTtsRate(1.0f, "normal"));

        Button btnFast = makeButton("Cepat", "#EF476F");
        LinearLayout.LayoutParams rl3 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        rl3.leftMargin = 6;
        btnFast.setLayoutParams(rl3);
        btnFast.setOnClickListener(v -> setTtsRate(1.35f, "cepat"));

        rateRow.addView(btnSlow);
        rateRow.addView(btnNormal);
        rateRow.addView(btnFast);
        box.addView(rateRow);

        Button btnTest = makeButton("Tes Suara Narator TTS", "#F77F00");
        LinearLayout.LayoutParams testLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        testLp.bottomMargin = 10;
        btnTest.setLayoutParams(testLp);
        btnTest.setOnClickListener(v -> speak("Tes narator TTS becak Surabaya. Volume dan kecepatan sesuai pengaturan."));
        box.addView(btnTest);

        Button btnBack = makeButton("Kembali ke Becak", "#6C757D");
        box.addView(btnBack);
        btnBack.setOnClickListener(v -> switchMode(ScreenMode.BECAK, true));

        return box;
    }

    private void setTtsVolume(float vol, String label) {
        ttsVolume = vol;
        savePrefs();
        refreshUI();
        String msg = "Volume narator TTS diatur ke " + label + ".";
        setNarration(msg);
        speak(msg);
    }

    private void setTtsRate(float rate, String label) {
        ttsRate = rate;
        if (ttsReady && tts != null) {
            tts.setSpeechRate(ttsRate);
        }
        savePrefs();
        refreshUI();
        String msg = "Kecepatan narator TTS diatur ke " + label + ".";
        setNarration(msg);
        speak(msg);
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
        btn.setPadding(14, 20, 14, 20);
        return btn;
    }

    private void takeGroceryItem(String item, long price) {
        if (money < price) {
            String msg = "Saldo tidak cukup untuk mengambil " + item + " seharga " + formatRupiah(price) + ".";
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
                + ", sisa uang " + formatRupiah(money) + ".";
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

    private void cookDish(String dish) {
        Map<String, Integer> req = getRecipe(dish);
        List<String> missing = new ArrayList<>();

        for (Map.Entry<String, Integer> entry : req.entrySet()) {
            int have = pantry.containsKey(entry.getKey()) ? pantry.get(entry.getKey()) : 0;
            if (have < entry.getValue()) {
                missing.add(entry.getKey());
            }
        }

        if (!missing.isEmpty()) {
            String msg = driverName + " tidak bisa memasak " + dish + " karena bahan habis: "
                    + String.join(", ", missing) + ". Silakan masuk ke Toko Sembako.";
            setNarration(msg);
            speak(msg);
            return;
        }

        for (Map.Entry<String, Integer> entry : req.entrySet()) {
            pantry.put(entry.getKey(), pantry.get(entry.getKey()) - entry.getValue());
        }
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
                        String msg = driverName + " menyeruput kopi hitam. Energi bertambah.";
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
            String msg = driverName + " terlalu lelah. Masuk rumah untuk tidur.";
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

        String msg = passengerName + " naik becak di " + currentLocation
                + " tujuan " + destination + ". Tarif " + formatRupiah(currentFare) + ".";
        setNarration(msg);
        speak(msg);
        refreshUI();
    }

    private void dropoffPassenger() {
        if (!hasPassenger) {
            String msg = "Belum ada penumpang di becak.";
            setNarration(msg);
            speak(msg);
            return;
        }
        if (!currentLocation.equals(destination)) {
            String msg = "Belum sampai tujuan. Penumpang menuju " + destination + ", sekarang di " + currentLocation + ".";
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

        String msg = paidName + " turun di " + currentLocation + " dan membayar " + formatRupiah(paidFare)
                + ". Saldo " + driverName + " sekarang " + formatRupiah(money) + ".";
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
                msg = "Sampai di " + currentLocation + ". Tekan Turunkan dan Tagih untuk menerima "
                        + formatRupiah(currentFare) + ".";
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
        String msg = driverName + " mandi air segar. Badan bersih kembali.";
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
        tvHeader.setText("Becak Surabaya — " + driverName);
        tvStats.setText("Lokasi: " + currentLocation + "  |  Uang: " + formatRupiah(money)
                + "\nEnergi: " + energy + "%  |  Kenyang: " + hunger + "%  |  Bersih: " + cleanliness + "%");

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

        String volText = ttsVolume <= 0.5f ? "Rendah" : "Tinggi";
        String rateText = ttsRate < 0.9f ? "Pelan" : (ttsRate > 1.1f ? "Cepat" : "Normal");
        tvTtsInfo.setText("Volume saat ini: " + volText + " (" + ttsVolume + ")\nKecepatan saat ini: " + rateText + " (" + ttsRate + "x)");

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
            tts.setSpeechRate(ttsRate);
            Bundle params = new Bundle();
            params.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, ttsVolume);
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
                tts.setSpeechRate(ttsRate);
            }
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
