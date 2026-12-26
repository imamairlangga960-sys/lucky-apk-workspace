package com.ojeksurabaya011;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends Activity implements TextToSpeech.OnInitListener {

    private static final String PREFS_NAME = "OjekGamePrefs";
    private static final String KEY_DRIVER_NAME = "driver_name";
    private static final String KEY_SPBU_NAME = "spbu_name";
    private static final String KEY_TTS_VOLUME = "tts_volume";
    private static final String KEY_TTS_RATE = "tts_rate";
    private static final String KEY_KITCHEN_EQ = "kitchen_eq_stock";
    private static final String KEY_ELECTRONICS_EQ = "electronics_stock";
    private static final String KEY_FURNITURE_EQ = "furniture_stock";
    private static final String KEY_HAS_FAN = "has_fan";
    private static final String KEY_HAS_FRIDGE = "has_fridge";
    private static final String KEY_HAS_WASHER = "has_washer";
    private static final String KEY_HAS_BEDDING = "has_bedding";
    private static final String KEY_HAS_MATTRESS = "has_mattress";
    private static final String KEY_BACKPACK = "backpack_items";

    private static final int BACKPACK_CAPACITY = 20;

    // Text to Speech
    private TextToSpeech tts;
    private boolean ttsReady = false;
    private float ttsVolume = 1.0f;
    private float ttsRate = 1.0f;

    // Handler untuk waktu otomatis & simulasi perjalanan
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable clockRunnable;
    private Runnable rideRunnable;

    // UI Elements
    private TextView tvClock, tvDriverStatus, tvBikeInfo;
    private TextView tvOrderInfo, tvLog;
    private Button btnFindOrder, btnStartRide, btnSpbu, btnHome, btnHospital, btnSupermarket, btnGeneralStore, btnBackpack, btnRest, btnSettings;

    // Dialog aktif agar tidak keluar otomatis
    private AlertDialog activeSpbuDialog;
    private AlertDialog activeHomeDialog;
    private AlertDialog activeBedroomDialog;
    private AlertDialog activeKitchenDialog;
    private AlertDialog activeHospitalDialog;
    private AlertDialog activeSupermarketDialog;
    private AlertDialog activeGeneralStoreDialog;
    private AlertDialog activeBackpackDialog;

    // Status Tukang Ojek & SPBU
    private String driverName = "Pak Joko";
    private String spbuName = "SPBU Pertamina";
    private int stamina = 100;
    private int lapar = 0;
    private int haus = 0;
    private int saldo = 1000000;

    // Stok Dapur & Swalayan
    private int stapleStock = 1;
    private int spiceStock = 1;
    private int vegetableStock = 1;
    private int saltStock = 1;
    private int sugarStock = 1;
    private int chiliStock = 1;
    private int veggiePackStock = 1;
    private int snackStock = 0;
    private int drinkStock = 0;
    private int fridgeFoodStock = 0;

    // Stok Toko Serbaguna
    private int kitchenEquipStock = 0;
    private int electronicsStock = 0;
    private int furnitureStock = 0;
    private boolean hasFan = false;
    private boolean hasFridge = false;
    private boolean hasWasher = false;
    private boolean hasBedding = false;
    private boolean hasMattress = false;

    // Menu Dapur Indonesia
    private static class KitchenMenuItem {
        final String name;
        final boolean isDrink;
        final int instantCost;
        final int hungerRelief;
        final int thirstRelief;
        final int staminaGain;

        KitchenMenuItem(String name, boolean isDrink, int instantCost, int hungerRelief, int thirstRelief, int staminaGain) {
            this.name = name;
            this.isDrink = isDrink;
            this.instantCost = instantCost;
            this.hungerRelief = hungerRelief;
            this.thirstRelief = thirstRelief;
            this.staminaGain = staminaGain;
        }
    }

    private final KitchenMenuItem[] kitchenMenus = {
            new KitchenMenuItem("Nasi Goreng Kampung", false, 12000, 55, 5, 15),
            new KitchenMenuItem("Soto Ayam Lamongan", false, 14000, 60, 15, 18),
            new KitchenMenuItem("Rawon Surabaya", false, 16000, 65, 10, 20),
            new KitchenMenuItem("Pecel Lele & Lalapan", false, 13000, 55, 5, 15),
            new KitchenMenuItem("Mie Ayam Bakso", false, 12000, 50, 10, 12),
            new KitchenMenuItem("Es Teh Manis", true, 5000, 0, 45, 5),
            new KitchenMenuItem("Es Jeruk Segar", true, 6000, 0, 50, 8),
            new KitchenMenuItem("Wedang Jahe Hangat", true, 8000, 5, 40, 15)
    };

    // Tas Ransel (kapasitas 20 barang)
    private static class BackpackItem {
        final String name;
        final String kind; // "FOOD", "DRINK", "ELECTRONIC", "KITCHEN", "FURNITURE"
        final int tag;

        BackpackItem(String name, String kind, int tag) {
            this.name = name;
            this.kind = kind;
            this.tag = tag;
        }
    }

    private final List<BackpackItem> backpackItems = new ArrayList<>();

    private static class GroceryItem {
        final String name;
        final int price;
        final int category;
        final int tag;

        GroceryItem(String name, int price, int category, int tag) {
            this.name = name;
            this.price = price;
            this.category = category;
            this.tag = tag;
        }
    }

    private static class StoreItem {
        final String name;
        final int price;
        final int category;
        final int tag;
        final boolean fitsInBackpack;

        StoreItem(String name, int price, int category, int tag, boolean fitsInBackpack) {
            this.name = name;
            this.price = price;
            this.category = category;
            this.tag = tag;
            this.fitsInBackpack = fitsInBackpack;
        }
    }

    // Toko Serbaguna - 0. Peralatan Dapur / Memasak
    private final StoreItem[] kitchenEquipItems = {
            new StoreItem("Spatula & Sutil Set", 35000, 0, 0, true),
            new StoreItem("Pisau Dapur & Talenan", 45000, 0, 0, true),
            new StoreItem("Panci Stainless Steel", 75000, 0, 0, true),
            new StoreItem("Wajan Anti Lengket 28cm", 85000, 0, 0, true),
            new StoreItem("Teko Listrik 1.5L", 110000, 0, 0, true),
            new StoreItem("Kompor Gas 1 Tungku", 165000, 0, 0, false),
            new StoreItem("Rice Cooker 1.8L", 230000, 0, 0, true),
            new StoreItem("Blender Serbaguna", 250000, 0, 0, true)
    };

    // Toko Serbaguna - 1. Barang Elektronik
    private final StoreItem[] electronicsItems = {
            new StoreItem("Setrika Listrik", 125000, 1, 0, true),
            new StoreItem("Kipas Angin Meja", 165000, 1, 1, true),
            new StoreItem("Kipas Angin Berdiri (Stand Fan)", 240000, 1, 1, false),
            new StoreItem("Magic Com Digital", 320000, 1, 0, true),
            new StoreItem("Televisi LED 32 Inch", 1450000, 1, 4, false),
            new StoreItem("Kulkas 1 Pintu", 650000, 1, 2, false),
            new StoreItem("Kulkas 2 Pintu", 880000, 1, 2, false),
            new StoreItem("Mesin Cuci 2 Tabung", 790000, 1, 3, false),
            new StoreItem("Mesin Cuci 1 Tabung (Top Load)", 920000, 1, 3, false)
    };

    // Toko Serbaguna - 2. Perabotan Rumah
    private final StoreItem[] furnitureItems = {
            new StoreItem("Bantal Tidur Empuk", 55000, 2, 5, true),
            new StoreItem("Guling Dacron", 60000, 2, 5, true),
            new StoreItem("Kursi Plastik Sandaran", 65000, 2, 0, false),
            new StoreItem("Rak Sepatu 4 Susun", 85000, 2, 0, false),
            new StoreItem("Sprei Katun Minimalis", 95000, 2, 5, true),
            new StoreItem("Meja Lipat Serbaguna", 130000, 2, 0, true),
            new StoreItem("Kasur Busa Lipat", 280000, 2, 5, false),
            new StoreItem("Lemari Plastik 4 Susun", 390000, 2, 0, false)
    };

    private final GroceryItem[] stapleItems = {
            new GroceryItem("Beras Premium 5kg", 75000, 0, 0),
            new GroceryItem("Minyak Goreng 2L", 36000, 0, 0),
            new GroceryItem("Telur Ayam 1kg", 28000, 0, 0),
            new GroceryItem("Gula Pasir 1kg", 18000, 0, 2),
            new GroceryItem("Gula Pasir 500g", 9500, 0, 2),
            new GroceryItem("Gula Merah / Aren 500g", 14000, 0, 2),
            new GroceryItem("Tepung Terigu 1kg", 13000, 0, 0)
    };

    private final GroceryItem[] spiceItems = {
            new GroceryItem("Garam Dapur 500g", 5000, 1, 1),
            new GroceryItem("Cabai Rawit Merah 250g", 18000, 1, 3),
            new GroceryItem("Cabai Merah Keriting 250g", 15000, 1, 3),
            new GroceryItem("Bawang Merah & Bawang Putih", 16000, 1, 0),
            new GroceryItem("Jahe, Kunyit & Lengkuas", 12000, 1, 0),
            new GroceryItem("Garam, Merica & Ketumbar", 10000, 1, 1),
            new GroceryItem("Kecap Manis, Saus & Terasi", 18000, 1, 0)
    };

    private final GroceryItem[] vegetableItems = {
            new GroceryItem("Sayur-Mayur Campur (Bayam, Kangkung, Wortel)", 14000, 2, 4),
            new GroceryItem("Sayur Asem & Lodeh Pack", 13000, 2, 4),
            new GroceryItem("Bayam & Kangkung Segar", 7000, 2, 4),
            new GroceryItem("Wortel & Kentang 500g", 12000, 2, 0),
            new GroceryItem("Kol & Sawi Hijau", 9000, 2, 4),
            new GroceryItem("Tomat, Timun & Daun Bawang", 8000, 2, 0)
    };

    private final GroceryItem[] snackItems = {
            new GroceryItem("Keripik Singkong Pedas", 12000, 3, 0),
            new GroceryItem("Keripik Pisang Cokelat", 14000, 3, 0),
            new GroceryItem("Kacang Garuda / Dua Kelinci", 10000, 3, 0),
            new GroceryItem("Wafer Cokelat / Keju", 9000, 3, 0),
            new GroceryItem("Biskuit Malkist / Roma", 11000, 3, 0),
            new GroceryItem("Lemper & Risoles (Pack)", 15000, 3, 0),
            new GroceryItem("Kue Lapis & Ondeh-Ondeh", 12000, 3, 0),
            new GroceryItem("Gorengan Campur (Tahu, Tempe, Bakwan)", 10000, 3, 0),
            new GroceryItem("Kerupuk Udang / Putih", 8000, 3, 0),
            new GroceryItem("Cokelat Batang", 15000, 3, 0)
    };

    private final GroceryItem[] drinkItems = {
            new GroceryItem("Air Mineral Botol 600ml", 4000, 4, 0),
            new GroceryItem("Teh Botol / Teh Kotak", 5000, 4, 0),
            new GroceryItem("Kopi Susu Botol / Kaleng", 8000, 4, 0),
            new GroceryItem("Es Jeruk Segar", 6000, 4, 0),
            new GroceryItem("Jus Alpukat / Mangga", 12000, 4, 0),
            new GroceryItem("Jamu Kunyit Asam / Beras Kencur", 10000, 4, 0),
            new GroceryItem("Wedang Jahe / Bandrek", 9000, 4, 0),
            new GroceryItem("Es Cendol / Dawet", 10000, 4, 0),
            new GroceryItem("Susu UHT Full Cream", 7000, 4, 0),
            new GroceryItem("Minuman Isotonik / Soda", 8000, 4, 0)
    };

    // Status Sakit & Rumah Sakit
    private boolean isSick = false;
    private String currentIllness = "";
    private int currentIllnessFee = 0;

    private static class IllnessInfo {
        final String name;
        final int fee;

        IllnessInfo(String name, int fee) {
            this.name = name;
            this.fee = fee;
        }
    }

    private final IllnessInfo[] illnesses = {
            new IllnessInfo("Demam", 50000),
            new IllnessInfo("Flu", 25000),
            new IllnessInfo("Batuk", 30000),
            new IllnessInfo("Pusing kepala", 40000),
            new IllnessInfo("Sakit gigi", 65000),
            new IllnessInfo("Pegal linu", 35000)
    };

    // Status Motor & BBM
    private final String bikeType = "Honda Supra X 125";
    private double fuelLiters = 4.0;
    private final double maxFuel = 5.0;
    private final int pertalitePrice = 10000;
    private final int pertamaxPrice = 13000;

    private static class LocationPoint {
        final String name;
        final int zone;
        final int posKm;

        LocationPoint(String name, int zone, int posKm) {
            this.name = name;
            this.zone = zone;
            this.posKm = posKm;
        }
    }

    private final LocationPoint[] locations = {
            new LocationPoint("Stasiun Gubeng, Surabaya", 0, 8),
            new LocationPoint("Stasiun Pasar Turi, Surabaya", 0, 6),
            new LocationPoint("Terminal Bungurasih (Purabaya), Surabaya", 0, 20),
            new LocationPoint("Tunjungan Plaza, Surabaya Pusat", 0, 9),
            new LocationPoint("Royal Plaza, Surabaya Selatan", 0, 15),
            new LocationPoint("Kebun Binatang Surabaya, Wonokromo", 0, 14),
            new LocationPoint("RSUD Dr. Soetomo, Surabaya Timur", 0, 10),
            new LocationPoint("Kampus ITS Sukolilo, Surabaya Timur", 0, 12),
            new LocationPoint("Kampus Unair C, Mulyorejo Surabaya", 0, 7),
            new LocationPoint("Pelabuhan Tanjung Perak, Surabaya Utara", 0, 0),

            new LocationPoint("Alun-Alun Sidoarjo Kota", 1, 28),
            new LocationPoint("Stasiun Sidoarjo Kota", 1, 29),
            new LocationPoint("Terminal Larangan, Sidoarjo", 1, 31),
            new LocationPoint("Lippo Plaza Sidoarjo", 1, 27),
            new LocationPoint("Bundaran Waru / Cito, Sidoarjo", 1, 21),
            new LocationPoint("Pasar Krian, Sidoarjo Barat", 1, 34),
            new LocationPoint("RSUD Sidoarjo, Lingkar Timur", 1, 30),
            new LocationPoint("Kawasan Industri Jabon, Sidoarjo", 1, 40),

            new LocationPoint("Alun-Alun Mojokerto Kota", 2, 52),
            new LocationPoint("Stasiun Mojokerto Kota", 2, 51),
            new LocationPoint("Terminal Kertajaya, Mojokerto", 2, 54),
            new LocationPoint("Sunrise Mall, Prajuritkulon Mojokerto", 2, 50),
            new LocationPoint("Situs Trowulan (Majapahit), Mojokerto", 2, 62),
            new LocationPoint("RSUD Dr. Wahidin Sudiro Husodo, Mojokerto", 2, 53),
            new LocationPoint("Terminal Mojosari, Mojokerto", 2, 46)
    };

    private int currentDriverLocationIdx = 0;

    private final String[] maleNames = {"Budi", "Rizky", "Dimas", "Agus", "Hendra", "Fajar", "Bayu", "Arif"};
    private final String[] femaleNames = {"Siti", "Dewi", "Ayu", "Rina", "Nadia", "Lestari", "Putri", "Mega"};
    private final String[] maleTitles = {"Mas", "Bapak", "Kakek"};
    private final String[] femaleTitles = {"Mbak", "Ibu", "Nenek"};
    private final String[] jobs = {
            "Mahasiswa", "Pegawai Kantoran", "Pedagang Pasar", "Guru",
            "Perawat", "Teknisi", "Barista", "Karyawan Pabrik", "Pensiunan"
    };

    private String passengerTitle = "";
    private String passengerName = "";
    private String passengerGender = "";
    private String passengerJob = "";

    private boolean hasOrder = false;
    private boolean isRiding = false;
    private int originIdx = 0;
    private int destIdx = 0;
    private String origin = "";
    private String destination = "";
    private int distanceKm = 0;
    private int currentFare = 0;
    private int progressKm = 0;

    private final Random random = new Random();
    private final NumberFormat rupiahFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        loadSavedSettings();
        tts = new TextToSpeech(this, this);

        buildUI();
        startClock();
        updateStatusUI();

        tvOrderInfo.setText("Posisi saat ini: " + locations[currentDriverLocationIdx].name +
                "\nStatus: Menunggu orderan penumpang...");

        speakAndLog("Halo " + driverName + ". Tabungan awal Anda satu juta rupiah. Posisi Anda saat ini di " +
                locations[currentDriverLocationIdx].name + ". Selamat bekerja di wilayah Surabaya, Sidoarjo, dan Mojokerto.");
    }

    private void loadSavedSettings() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        driverName = prefs.getString(KEY_DRIVER_NAME, "Pak Joko");
        spbuName = prefs.getString(KEY_SPBU_NAME, "SPBU Pertamina");
        ttsVolume = prefs.getFloat(KEY_TTS_VOLUME, 1.0f);
        ttsRate = prefs.getFloat(KEY_TTS_RATE, 1.0f);

        kitchenEquipStock = prefs.getInt(KEY_KITCHEN_EQ, 0);
        electronicsStock = prefs.getInt(KEY_ELECTRONICS_EQ, 0);
        furnitureStock = prefs.getInt(KEY_FURNITURE_EQ, 0);
        hasFan = prefs.getBoolean(KEY_HAS_FAN, false);
        hasFridge = prefs.getBoolean(KEY_HAS_FRIDGE, false);
        hasWasher = prefs.getBoolean(KEY_HAS_WASHER, false);
        hasBedding = prefs.getBoolean(KEY_HAS_BEDDING, false);
        hasMattress = prefs.getBoolean(KEY_HAS_MATTRESS, false);

        backpackItems.clear();
        String rawBackpack = prefs.getString(KEY_BACKPACK, "");
        if (!rawBackpack.isEmpty()) {
            String[] entries = rawBackpack.split(";;");
            for (String entry : entries) {
                String[] parts = entry.split("\\|");
                if (parts.length == 3 && backpackItems.size() < BACKPACK_CAPACITY) {
                    int tag = 0;
                    try {
                        tag = Integer.parseInt(parts[2]);
                    } catch (NumberFormatException ignored) {
                    }
                    backpackItems.add(new BackpackItem(parts[0], parts[1], tag));
                }
            }
        }
    }

    private void saveSettings() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < backpackItems.size(); i++) {
            BackpackItem item = backpackItems.get(i);
            if (i > 0) sb.append(";;");
            sb.append(item.name.replace("|", "/")).append("|").append(item.kind).append("|").append(item.tag);
        }

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        prefs.edit()
                .putString(KEY_DRIVER_NAME, driverName)
                .putString(KEY_SPBU_NAME, spbuName)
                .putFloat(KEY_TTS_VOLUME, ttsVolume)
                .putFloat(KEY_TTS_RATE, ttsRate)
                .putInt(KEY_KITCHEN_EQ, kitchenEquipStock)
                .putInt(KEY_ELECTRONICS_EQ, electronicsStock)
                .putInt(KEY_FURNITURE_EQ, furnitureStock)
                .putBoolean(KEY_HAS_FAN, hasFan)
                .putBoolean(KEY_HAS_FRIDGE, hasFridge)
                .putBoolean(KEY_HAS_WASHER, hasWasher)
                .putBoolean(KEY_HAS_BEDDING, hasBedding)
                .putBoolean(KEY_HAS_MATTRESS, hasMattress)
                .putString(KEY_BACKPACK, sb.toString())
                .apply();
    }

    private void applyTtsSettings() {
        if (ttsReady && tts != null) {
            tts.setSpeechRate(ttsRate);
        }
    }

    private void buildUI() {
        LinearLayout rootLayout = new LinearLayout(this);
        rootLayout.setOrientation(LinearLayout.VERTICAL);
        rootLayout.setBackgroundColor(Color.parseColor("#121212"));
        rootLayout.setPadding(24, 24, 24, 24);
        rootLayout.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setBackgroundColor(Color.parseColor("#1E1E1E"));
        topBar.setPadding(16, 16, 16, 16);
        LinearLayout.LayoutParams topBarParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        topBarParams.setMargins(0, 0, 0, 24);
        topBar.setLayoutParams(topBarParams);

        tvClock = new TextView(this);
        tvClock.setTextColor(Color.parseColor("#00E676"));
        tvClock.setTextSize(11);
        tvClock.setTypeface(null, Typeface.BOLD);
        tvClock.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        tvClock.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.2f));
        topBar.addView(tvClock);

        tvDriverStatus = new TextView(this);
        tvDriverStatus.setTextColor(Color.WHITE);
        tvDriverStatus.setTextSize(12);
        tvDriverStatus.setGravity(Gravity.CENTER);
        tvDriverStatus.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.7f));
        topBar.addView(tvDriverStatus);

        tvBikeInfo = new TextView(this);
        tvBikeInfo.setTextColor(Color.parseColor("#FFD600"));
        tvBikeInfo.setTextSize(12);
        tvBikeInfo.setTypeface(null, Typeface.BOLD);
        tvBikeInfo.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        tvBikeInfo.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
        topBar.addView(tvBikeInfo);

        rootLayout.addView(topBar);

        tvOrderInfo = new TextView(this);
        tvOrderInfo.setTextColor(Color.WHITE);
        tvOrderInfo.setTextSize(16);
        tvOrderInfo.setBackgroundColor(Color.parseColor("#263238"));
        tvOrderInfo.setPadding(24, 24, 24, 24);
        tvOrderInfo.setText("Status: Menunggu orderan penumpang...");
        LinearLayout.LayoutParams orderParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        orderParams.setMargins(0, 0, 0, 20);
        tvOrderInfo.setLayoutParams(orderParams);
        rootLayout.addView(tvOrderInfo);

        btnFindOrder = createStyledButton("Cari Order", "#0288D1");
        btnFindOrder.setOnClickListener(v -> findPassenger());
        rootLayout.addView(btnFindOrder);

        btnStartRide = createStyledButton("Antarkan Penumpang", "#388E3C");
        btnStartRide.setEnabled(false);
        btnStartRide.setOnClickListener(v -> startRide());
        rootLayout.addView(btnStartRide);

        LinearLayout actionRow1 = new LinearLayout(this);
        actionRow1.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams row1Params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        row1Params.setMargins(0, 8, 0, 8);
        actionRow1.setLayoutParams(row1Params);

        btnSpbu = createSmallButton("SPBU\n(BBM)", "#F57C00");
        btnSpbu.setOnClickListener(v -> openSpbuDialog());
        actionRow1.addView(btnSpbu);

        btnHome = createSmallButton("Rumah", "#00796B");
        btnHome.setOnClickListener(v -> openHomeDialog());
        actionRow1.addView(btnHome);

        btnHospital = createSmallButton("Rumah Sakit", "#C62828");
        btnHospital.setOnClickListener(v -> openHospitalDialog());
        actionRow1.addView(btnHospital);

        btnSupermarket = createSmallButton("Swalayan", "#1976D2");
        btnSupermarket.setOnClickListener(v -> openSupermarketDialog());
        actionRow1.addView(btnSupermarket);

        rootLayout.addView(actionRow1);

        LinearLayout actionRow2 = new LinearLayout(this);
        actionRow2.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams row2Params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        row2Params.setMargins(0, 0, 0, 12);
        actionRow2.setLayoutParams(row2Params);

        btnGeneralStore = createSmallButton("Toko\nSerbaguna", "#5D4037");
        btnGeneralStore.setOnClickListener(v -> openGeneralStoreDialog());
        actionRow2.addView(btnGeneralStore);

        btnBackpack = createSmallButton("Tas Ransel\n(" + backpackItems.size() + "/20)", "#D32F2F");
        btnBackpack.setOnClickListener(v -> openBackpackDialog());
        actionRow2.addView(btnBackpack);

        btnRest = createSmallButton("Istirahat\nStamina", "#7B1FA2");
        btnRest.setOnClickListener(v -> takeRest());
        actionRow2.addView(btnRest);

        rootLayout.addView(actionRow2);

        btnSettings = createStyledButton("Pengaturan (Nama, SPBU, Volume & Kecepatan TTS)", "#455A64");
        btnSettings.setOnClickListener(v -> openSettingsDialog());
        rootLayout.addView(btnSettings);

        TextView logTitle = new TextView(this);
        logTitle.setText("Riwayat & Narasi Audio:");
        logTitle.setTextColor(Color.LTGRAY);
        logTitle.setTextSize(14);
        logTitle.setPadding(0, 0, 0, 8);
        rootLayout.addView(logTitle);

        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(Color.parseColor("#1A1A1A"));
        scrollView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0, 1.0f
        ));

        tvLog = new TextView(this);
        tvLog.setTextColor(Color.parseColor("#E0E0E0"));
        tvLog.setTextSize(14);
        tvLog.setPadding(20, 20, 20, 20);
        scrollView.addView(tvLog);

        rootLayout.addView(scrollView);

        setContentView(rootLayout);
    }

    private Button createStyledButton(String text, String colorHex) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextColor(Color.WHITE);
        btn.setBackgroundColor(Color.parseColor(colorHex));
        btn.setAllCaps(false);
        btn.setTextSize(15);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, 14);
        btn.setLayoutParams(params);
        return btn;
    }

    private Button createSmallButton(String text, String colorHex) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextColor(Color.WHITE);
        btn.setBackgroundColor(Color.parseColor(colorHex));
        btn.setAllCaps(false);
        btn.setTextSize(11);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f
        );
        params.setMargins(3, 0, 3, 0);
        btn.setLayoutParams(params);
        return btn;
    }

    private boolean isActivityAlive() {
        return !isFinishing() && !isDestroyed();
    }

    private void dismissDialogSafely(AlertDialog dialog) {
        if (dialog != null && dialog.isShowing()) {
            dialog.dismiss();
        }
    }

    private void setActionButtonsEnabled(boolean enabled) {
        btnFindOrder.setEnabled(enabled);
        btnStartRide.setEnabled(enabled && hasOrder);
        btnSpbu.setEnabled(enabled);
        btnHome.setEnabled(enabled);
        btnHospital.setEnabled(enabled);
        btnSupermarket.setEnabled(enabled);
        btnGeneralStore.setEnabled(enabled);
        btnBackpack.setEnabled(enabled);
        btnRest.setEnabled(enabled);
        btnSettings.setEnabled(enabled);
    }

    private void updateBackpackButtonText() {
        if (btnBackpack != null) {
            btnBackpack.setText("Tas Ransel\n(" + backpackItems.size() + "/" + BACKPACK_CAPACITY + ")");
        }
    }

    private boolean isForbiddenInBackpack(int tag) {
        return tag == 2 || tag == 3 || tag == 4;
    }

    private boolean addToBackpack(String name, String kind, int tag) {
        if (isForbiddenInBackpack(tag)) {
            speakAndLog(name + " tidak bisa dimasukkan ke Tas Ransel. Kulkas, mesin cuci, dan televisi dilarang masuk tas ransel.");
            return false;
        }
        if (backpackItems.size() >= BACKPACK_CAPACITY) {
            speakAndLog("Tas Ransel sudah penuh, maksimal " + BACKPACK_CAPACITY + " barang.");
            return false;
        }
        backpackItems.add(new BackpackItem(name, kind, tag));
        saveSettings();
        updateBackpackButtonText();
        return true;
    }

    // ==========================================
    // TAS RANSEL (KAPASITAS 20 BARANG)
    // ==========================================
    private void openBackpackDialog() {
        if (!isActivityAlive()) return;
        dismissDialogSafely(activeBackpackDialog);

        if (backpackItems.isEmpty()) {
            speakAndLog("Tas Ransel masih kosong. Isi tas ransel dari Swalayan atau Toko Serbaguna.");
            return;
        }

        String[] labels = new String[backpackItems.size()];
        for (int i = 0; i < backpackItems.size(); i++) {
            BackpackItem item = backpackItems.get(i);
            String labelKind = "FOOD".equals(item.kind) ? "Makanan" :
                    "DRINK".equals(item.kind) ? "Minuman" :
                            "ELECTRONIC".equals(item.kind) ? "Elektronik" :
                                    "KITCHEN".equals(item.kind) ? "Alat Dapur" : "Perabotan";
            labels[i] = (i + 1) + ". " + item.name + " [" + labelKind + "]";
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Tas Ransel (" + backpackItems.size() + "/" + BACKPACK_CAPACITY + " barang)");
        builder.setCancelable(false);
        builder.setItems(labels, null);
        builder.setNegativeButton("Tutup Tas Ransel", (dialog, which) -> dismissDialogSafely(activeBackpackDialog));

        activeBackpackDialog = builder.create();
        activeBackpackDialog.show();
        activeBackpackDialog.getListView().setOnItemClickListener((parent, view, position, id) ->
                openBackpackItemOptions(position));
    }

    private void openBackpackItemOptions(int index) {
        if (!isActivityAlive() || index < 0 || index >= backpackItems.size()) return;
        dismissDialogSafely(activeBackpackDialog);

        BackpackItem item = backpackItems.get(index);
        boolean isFoodOrDrink = "FOOD".equals(item.kind) || "DRINK".equals(item.kind);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Pilih Aksi: " + item.name);
        builder.setCancelable(false);

        if (isFoodOrDrink) {
            String[] options = {
                    "Dimakan / Diminum sekarang",
                    "Taruh di kulkas" + (hasFridge ? "" : " (Belum punya kulkas)")
            };
            builder.setItems(options, (dialog, which) -> {
                if (which == 0) {
                    consumeBackpackFoodOrDrink(index);
                } else {
                    storeFoodInFridge(index);
                }
                openBackpackDialog();
            });
        } else {
            String[] options = {
                    "Taruh di rumah (sesuai kebutuhannya)"
            };
            builder.setItems(options, (dialog, which) -> {
                placeBackpackItemAtHome(index);
                openBackpackDialog();
            });
        }

        builder.setNegativeButton("Kembali", (dialog, which) -> openBackpackDialog());
        activeBackpackDialog = builder.create();
        activeBackpackDialog.show();
    }

    private void consumeBackpackFoodOrDrink(int index) {
        BackpackItem item = backpackItems.remove(index);
        if ("FOOD".equals(item.kind)) {
            lapar = Math.max(0, lapar - 30);
            stamina = Math.min(100, stamina + 10);
        } else {
            haus = Math.max(0, haus - 45);
            stamina = Math.min(100, stamina + 8);
        }
        saveSettings();
        updateBackpackButtonText();
        updateStatusUI();
        speakAndLog("Anda mengonsumsi " + item.name + " dari Tas Ransel. Sisa isi tas " + backpackItems.size() + " dari 20.");
    }

    private void storeFoodInFridge(int index) {
        if (!hasFridge) {
            speakAndLog("Anda belum punya kulkas di rumah. Beli kulkas dulu di Toko Serbaguna.");
            return;
        }
        BackpackItem item = backpackItems.remove(index);
        fridgeFoodStock++;
        saveSettings();
        updateBackpackButtonText();
        speakAndLog(item.name + " ditaruh di kulkas rumah. Total isi kulkas sekarang " + fridgeFoodStock + ".");
    }

    private void placeBackpackItemAtHome(int index) {
        BackpackItem item = backpackItems.remove(index);
        String roomTarget;

        if ("ELECTRONIC".equals(item.kind)) {
            electronicsStock++;
            if (item.tag == 1) {
                hasFan = true;
                roomTarget = "Kamar Mandi / area sejuk rumah";
            } else if (item.name.toLowerCase(Locale.ROOT).contains("magic com") ||
                    item.name.toLowerCase(Locale.ROOT).contains("teko")) {
                kitchenEquipStock++;
                roomTarget = "Dapur rumah";
            } else {
                roomTarget = "Kamar / ruang utama rumah";
            }
        } else if ("KITCHEN".equals(item.kind)) {
            kitchenEquipStock++;
            roomTarget = "Dapur rumah";
        } else {
            furnitureStock++;
            if (item.tag == 5) {
                hasBedding = true;
                if (item.name.toLowerCase(Locale.ROOT).contains("kasur")) {
                    hasMattress = true;
                }
                roomTarget = "Kamar Tidur rumah";
            } else {
                roomTarget = "Ruang tamu / rumah";
            }
        }

        saveSettings();
        updateBackpackButtonText();
        updateStatusUI();
        speakAndLog(item.name + " ditaruh di " + roomTarget + " sesuai kebutuhannya.");
    }

    // ==========================================
    // TOKO SERBAGUNA
    // ==========================================
    private void openGeneralStoreDialog() {
        if (!isActivityAlive()) return;
        if (isRiding) {
            speakAndLog("Tidak bisa ke Toko Serbaguna saat sedang mengantar penumpang.");
            return;
        }

        dismissDialogSafely(activeGeneralStoreDialog);

        String[] categories = {
                "Peralatan Dapur / Memasak (Stok: " + kitchenEquipStock + ")",
                "Barang Elektronik - Kipas, Kulkas, Mesin Cuci, TV (Stok: " + electronicsStock + ")",
                "Perabotan Rumah - Bantal, Guling, Kasur (Stok: " + furnitureStock + ")"
        };

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Toko Serbaguna - Saldo: " + formatRupiah(saldo));
        builder.setCancelable(false);
        builder.setItems(categories, null);
        builder.setNegativeButton("Keluar Toko Serbaguna", (dialog, which) -> {
            dismissDialogSafely(activeGeneralStoreDialog);
            speakAndLog("Anda keluar dari Toko Serbaguna.");
        });

        activeGeneralStoreDialog = builder.create();
        activeGeneralStoreDialog.show();
        activeGeneralStoreDialog.getListView().setOnItemClickListener((parent, view, position, id) ->
                openStoreCategoryDialog(position));
    }

    private void openStoreCategoryDialog(int category) {
        if (!isActivityAlive()) return;
        dismissDialogSafely(activeGeneralStoreDialog);

        StoreItem[] items;
        String title;
        if (category == 0) {
            items = kitchenEquipItems;
            title = "Peralatan Dapur (Stok: " + kitchenEquipStock + ")";
        } else if (category == 1) {
            items = electronicsItems;
            title = "Barang Elektronik (Stok: " + electronicsStock + ")";
        } else {
            items = furnitureItems;
            title = "Perabotan Rumah (Stok: " + furnitureStock + ")";
        }

        String[] labels = new String[items.length];
        for (int i = 0; i < items.length; i++) {
            String bagNote = items[i].fitsInBackpack ? " [Bisa ke Tas]" : " [Barang Besar - Tidak Bisa ke Tas]";
            labels[i] = items[i].name + " - " + formatRupiah(items[i].price) + bagNote;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(title + " | Saldo: " + formatRupiah(saldo));
        builder.setCancelable(false);
        builder.setItems(labels, null);
        builder.setNeutralButton("Kembali", (dialog, which) -> openGeneralStoreDialog());
        builder.setNegativeButton("Keluar Toko Serbaguna", (dialog, which) -> {
            dismissDialogSafely(activeGeneralStoreDialog);
            speakAndLog("Anda keluar dari Toko Serbaguna.");
        });

        activeGeneralStoreDialog = builder.create();
        activeGeneralStoreDialog.show();
        activeGeneralStoreDialog.getListView().setOnItemClickListener((parent, view, position, id) -> {
            buyStoreItem(items[position]);
            openStoreCategoryDialog(category);
        });
    }

    private void buyStoreItem(StoreItem item) {
        if (saldo < item.price) {
            speakAndLog("Saldo tidak cukup untuk membeli " + item.name + " seharga " + formatRupiah(item.price) + ".");
            return;
        }

        saldo -= item.price;
        if (item.category == 0) {
            kitchenEquipStock++;
        } else if (item.category == 1) {
            electronicsStock++;
        } else {
            furnitureStock++;
        }

        if (item.tag == 1) hasFan = true;
        if (item.tag == 2) hasFridge = true;
        if (item.tag == 3) hasWasher = true;
        if (item.tag == 5) {
            hasBedding = true;
            if (item.name.toLowerCase(Locale.ROOT).contains("kasur")) {
                hasMattress = true;
            }
        }

        String kind = item.category == 0 ? "KITCHEN" : (item.category == 1 ? "ELECTRONIC" : "FURNITURE");
        boolean masukTas = false;
        if (item.fitsInBackpack && !isForbiddenInBackpack(item.tag)) {
            masukTas = addToBackpack(item.name, kind, item.tag);
        }

        saveSettings();
        updateStatusUI();
        speakAndLog("Berhasil membeli " + item.name + " seharga " + formatRupiah(item.price) +
                (masukTas ? " dan dimasukkan ke Tas Ransel." : " dan langsung dikirim ke rumah."));
    }

    // ==========================================
    // SWALAYAN
    // ==========================================
    private void openSupermarketDialog() {
        if (!isActivityAlive()) return;
        if (isRiding) {
            speakAndLog("Tidak bisa ke Swalayan saat sedang mengantar penumpang.");
            return;
        }

        dismissDialogSafely(activeSupermarketDialog);

        String[] categories = {
                "Kebutuhan Pokok Dapur (Stok: " + stapleStock + " | Gula: " + sugarStock + ")",
                "Bumbu Masak (Garam: " + saltStock + " | Cabai: " + chiliStock + " | Bumbu: " + spiceStock + ")",
                "Sayur-Mayur & Sayuran (Sayur-Mayur: " + veggiePackStock + " | Sayur: " + vegetableStock + ")",
                "Cemilan Indonesia (Stok: " + snackStock + ")",
                "Minuman Indonesia (Stok: " + drinkStock + ")"
        };

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Swalayan - Saldo: " + formatRupiah(saldo));
        builder.setCancelable(false);
        builder.setItems(categories, null);
        builder.setNegativeButton("Keluar Swalayan", (dialog, which) -> {
            dismissDialogSafely(activeSupermarketDialog);
            speakAndLog("Anda keluar dari Swalayan.");
        });

        activeSupermarketDialog = builder.create();
        activeSupermarketDialog.show();
        activeSupermarketDialog.getListView().setOnItemClickListener((parent, view, position, id) ->
                openGroceryCategoryDialog(position));
    }

    private void openGroceryCategoryDialog(int category) {
        if (!isActivityAlive()) return;
        dismissDialogSafely(activeSupermarketDialog);

        GroceryItem[] items;
        String title;
        if (category == 0) {
            items = stapleItems;
            title = "Kebutuhan Pokok Dapur (Pokok:" + stapleStock + " Gula:" + sugarStock + ")";
        } else if (category == 1) {
            items = spiceItems;
            title = "Bumbu Masak (Garam:" + saltStock + " Cabai:" + chiliStock + " Bumbu:" + spiceStock + ")";
        } else if (category == 2) {
            items = vegetableItems;
            title = "Sayur-Mayur (Paket:" + veggiePackStock + " Sayur:" + vegetableStock + ")";
        } else if (category == 3) {
            items = snackItems;
            title = "Cemilan Indonesia (Stok:" + snackStock + ")";
        } else {
            items = drinkItems;
            title = "Minuman Indonesia (Stok:" + drinkStock + ")";
        }

        String[] labels = new String[items.length];
        for (int i = 0; i < items.length; i++) {
            labels[i] = items[i].name + " - " + formatRupiah(items[i].price);
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(title + " | Saldo: " + formatRupiah(saldo));
        builder.setCancelable(false);
        builder.setItems(labels, null);
        builder.setNeutralButton("Kembali", (dialog, which) -> openSupermarketDialog());
        builder.setNegativeButton("Keluar Swalayan", (dialog, which) -> {
            dismissDialogSafely(activeSupermarketDialog);
            speakAndLog("Anda keluar dari Swalayan.");
        });

        activeSupermarketDialog = builder.create();
        activeSupermarketDialog.show();
        activeSupermarketDialog.getListView().setOnItemClickListener((parent, view, position, id) -> {
            buyGroceryItem(items[position]);
            openGroceryCategoryDialog(category);
        });
    }

    private void buyGroceryItem(GroceryItem item) {
        if (saldo < item.price) {
            speakAndLog("Saldo tidak cukup untuk membeli " + item.name + " seharga " + formatRupiah(item.price) + ".");
            return;
        }

        saldo -= item.price;
        if (item.category == 0) {
            stapleStock++;
        } else if (item.category == 1) {
            spiceStock++;
        } else if (item.category == 2) {
            vegetableStock++;
        } else if (item.category == 3) {
            snackStock++;
            addToBackpack(item.name, "FOOD", 0);
        } else if (item.category == 4) {
            drinkStock++;
            addToBackpack(item.name, "DRINK", 0);
        }

        if (item.tag == 1) saltStock++;
        if (item.tag == 2) sugarStock++;
        if (item.tag == 3) chiliStock++;
        if (item.tag == 4) veggiePackStock++;

        saveSettings();
        updateStatusUI();
        speakAndLog("Berhasil membeli " + item.name + " di Swalayan seharga " + formatRupiah(item.price) +
                ". Saldo tersisa " + formatRupiah(saldo) + ".");
    }

    // ==========================================
    // RUMAH SAKIT
    // ==========================================
    private void triggerRandomIllnessIfNeeded() {
        if (isSick) return;
        int chance = (stamina < 35 || lapar > 75 || haus > 75) ? 45 : 18;
        if (random.nextInt(100) < chance) {
            IllnessInfo chosen = illnesses[random.nextInt(illnesses.length)];
            isSick = true;
            currentIllness = chosen.name;
            currentIllnessFee = chosen.fee;
            hasOrder = false;
            btnStartRide.setEnabled(false);

            String msg = "Perhatian! " + driverName + " jatuh sakit: " + currentIllness +
                    ". Anda tidak bisa mengambil penumpang sebelum berobat ke Rumah Sakit. Biaya berobat " +
                    formatRupiah(currentIllnessFee) + ".";
            tvOrderInfo.setText("SAKIT: " + currentIllness +
                    "\nBiaya Berobat: " + formatRupiah(currentIllnessFee) +
                    "\nSilakan pergi ke Rumah Sakit.");
            updateStatusUI();
            speakAndLog(msg);
        }
    }

    private void openHospitalDialog() {
        if (!isActivityAlive()) return;
        if (isRiding) {
            speakAndLog("Tidak bisa ke Rumah Sakit saat sedang mengantar penumpang.");
            return;
        }

        dismissDialogSafely(activeHospitalDialog);

        String title;
        String[] options;
        if (isSick) {
            title = "Rumah Sakit - Pasien: " + driverName + " (Sakit: " + currentIllness + ")";
            options = new String[]{
                    "Berobat " + currentIllness + " (" + formatRupiah(currentIllnessFee) + ")",
                    "Cek Daftar Tarif Penyakit (Info)"
            };
        } else {
            title = "Rumah Sakit - Kondisi Sehat (Saldo: " + formatRupiah(saldo) + ")";
            options = new String[]{"Cek Daftar Tarif Penyakit (Info)"};
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(title);
        builder.setCancelable(false);
        builder.setItems(options, null);
        builder.setNegativeButton("Keluar Rumah Sakit", (dialog, which) -> {
            dismissDialogSafely(activeHospitalDialog);
            speakAndLog("Anda keluar dari Rumah Sakit.");
        });

        activeHospitalDialog = builder.create();
        activeHospitalDialog.show();
        activeHospitalDialog.getListView().setOnItemClickListener((parent, view, position, id) -> {
            if (isSick && position == 0) {
                treatIllness();
                openHospitalDialog();
            } else {
                showIllnessPriceList();
            }
        });
    }

    private void showIllnessPriceList() {
        if (!isActivityAlive()) return;
        StringBuilder sb = new StringBuilder();
        for (IllnessInfo info : illnesses) {
            sb.append("- ").append(info.name).append(": ").append(formatRupiah(info.fee)).append("\n");
        }
        new AlertDialog.Builder(this)
                .setTitle("Daftar Biaya Berobat Rumah Sakit")
                .setMessage(sb.toString().trim())
                .setPositiveButton("Tutup", null)
                .show();
    }

    private void treatIllness() {
        if (!isSick) {
            speakAndLog("Kondisi Anda sedang sehat, tidak perlu berobat.");
            return;
        }
        if (saldo < currentIllnessFee) {
            speakAndLog("Saldo tidak cukup untuk berobat " + currentIllness +
                    ". Dibutuhkan " + formatRupiah(currentIllnessFee) + ".");
            return;
        }

        saldo -= currentIllnessFee;
        String healedIllness = currentIllness;
        int paid = currentIllnessFee;

        isSick = false;
        currentIllness = "";
        currentIllnessFee = 0;
        stamina = Math.max(stamina, 65);

        updateStatusUI();
        tvOrderInfo.setText("Posisi saat ini: " + locations[currentDriverLocationIdx].name +
                "\nStatus: Sembuh dari " + healedIllness + ". Siap mencari order.");

        speakAndLog("Alhamdulillah, Anda sudah berobat " + healedIllness + " di Rumah Sakit seharga " +
                formatRupiah(paid) + ". Sekarang Anda sudah sehat dan bisa mengambil penumpang lagi.");
    }

    // ==========================================
    // RUMAH, KAMAR TIDUR & DAPUR
    // ==========================================
    private void openHomeDialog() {
        if (!isActivityAlive()) return;
        if (isRiding) {
            speakAndLog("Tidak bisa pulang ke rumah saat sedang mengantar penumpang.");
            return;
        }

        dismissDialogSafely(activeHomeDialog);

        String[] rooms = {
                "Kamar Tidur",
                "Dapur",
                "Ruang Makan/Kulkas (Isi Kulkas:" + fridgeFoodStock + " Cemilan:" + snackStock + " Minuman:" + drinkStock + ")",
                "Kamar Mandi (Haus -15, Stamina +20" + (hasFan ? " + Kipas" : "") +
                        (hasWasher ? " + Mesin Cuci" : "") + " - Gratis)",
                "Garasi (BBM +0.25 L cadangan - Gratis)"
        };

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Rumah " + driverName + " (Saldo " + formatRupiah(saldo) + ", BBM " +
                String.format(Locale.US, "%.2f", fuelLiters) + " L)");
        builder.setCancelable(false);
        builder.setItems(rooms, null);
        builder.setNegativeButton("Keluar Rumah", (dialog, which) -> {
            dismissDialogSafely(activeHomeDialog);
            speakAndLog("Anda keluar dari rumah " + driverName + ".");
        });

        activeHomeDialog = builder.create();
        activeHomeDialog.show();
        activeHomeDialog.getListView().setOnItemClickListener((parent, view, position, id) -> {
            useHomeRoom(position);
            if (position != 0 && position != 1) {
                openHomeDialog();
            }
        });
    }

    private void openBedroomDialog() {
        if (!isActivityAlive()) return;
        dismissDialogSafely(activeBedroomDialog);

        String mattressLabel = hasMattress
                ? "Tidur di kasur (Sudah punya kasur)"
                : "Tidur di kasur (Belum punya - beli di Toko Serbaguna)";
        String matLabel = "Tidur di tikar gulung (Tersedia di kamar)";

        String[] options = {mattressLabel, matLabel};

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Kamar Tidur " + driverName);
        builder.setCancelable(false);
        builder.setItems(options, (dialog, which) -> {
            if (which == 0) {
                if (!hasMattress) {
                    speakAndLog("Anda belum punya kasur. Silakan beli kasur dulu di Toko Serbaguna, atau tidur di tikar gulung.");
                    openBedroomDialog();
                    return;
                }
                int bedBonus = hasBedding ? 10 : 0;
                stamina = Math.min(100, stamina + 55 + bedBonus);
                lapar = Math.min(100, lapar + 5);
                haus = Math.min(100, haus + 5);
                updateStatusUI();
                speakAndLog("Anda tidur nyenyak di kasur" +
                        (hasBedding ? " lengkap dengan bantal, guling, dan sprei." : ".") +
                        " Stamina sekarang " + stamina + " persen.");
            } else {
                stamina = Math.min(100, stamina + 25);
                lapar = Math.min(100, lapar + 8);
                haus = Math.min(100, haus + 8);
                updateStatusUI();
                speakAndLog("Anda tidur di tikar gulung di dalam kamar. Stamina sekarang " + stamina + " persen.");
            }
            openHomeDialog();
        });
        builder.setNegativeButton("Kembali ke Rumah", (dialog, which) -> {
            dismissDialogSafely(activeBedroomDialog);
            openHomeDialog();
        });

        activeBedroomDialog = builder.create();
        activeBedroomDialog.show();
    }

    private void openKitchenDialog() {
        if (!isActivityAlive()) return;
        dismissDialogSafely(activeKitchenDialog);

        String fridgeStatus = hasFridge ? "Ada (Isi: " + fridgeFoodStock + ")" : "Belum ada";
        String summary = "Alat dimiliki: " + kitchenEquipStock +
                " | Kulkas: " + fridgeStatus +
                "\nBumbu: " + spiceStock + " (Garam:" + saltStock + " Cabai:" + chiliStock + ")" +
                " | Sayur-Mayur: " + (vegetableStock + veggiePackStock);

        String[] labels = new String[kitchenMenus.length];
        for (int i = 0; i < kitchenMenus.length; i++) {
            KitchenMenuItem m = kitchenMenus[i];
            labels[i] = m.name + (m.isDrink ? " [Minuman]" : " [Makanan]") +
                    " - Instan " + formatRupiah(m.instantCost);
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Dapur " + driverName);
        builder.setMessage(summary);
        builder.setCancelable(false);
        builder.setItems(labels, null);
        builder.setNegativeButton("Kembali ke Rumah", (dialog, which) -> {
            dismissDialogSafely(activeKitchenDialog);
            openHomeDialog();
        });

        activeKitchenDialog = builder.create();
        activeKitchenDialog.show();
        activeKitchenDialog.getListView().setOnItemClickListener((parent, view, position, id) ->
                openKitchenMenuOptions(kitchenMenus[position]));
    }

    private void openKitchenMenuOptions(KitchenMenuItem item) {
        if (!isActivityAlive()) return;
        dismissDialogSafely(activeKitchenDialog);

        String[] options = {
                "Masak sendiri" + (kitchenEquipStock > 0 ? "" : " (Butuh alat masak di Toko Serbaguna)"),
                "Masakan instan langsung makan (" + formatRupiah(item.instantCost) + ")"
        };

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(item.name);
        builder.setCancelable(false);
        builder.setItems(options, (dialog, which) -> {
            if (which == 0) {
                cookMenuItem(item);
            } else {
                eatInstantMenuItem(item);
            }
            openKitchenDialog();
        });
        builder.setNegativeButton("Kembali ke Menu Dapur", (dialog, which) -> openKitchenDialog());

        activeKitchenDialog = builder.create();
        activeKitchenDialog.show();
    }

    private void cookMenuItem(KitchenMenuItem item) {
        if (kitchenEquipStock <= 0) {
            speakAndLog("Anda belum punya peralatan memasak untuk memasak " + item.name +
                    ". Silakan beli di Toko Serbaguna, atau pilih masakan instan.");
            return;
        }

        if (!item.isDrink) {
            if (stapleStock > 0) stapleStock--;
            if (spiceStock > 0) spiceStock--;
            if (saltStock > 0) saltStock--;
            if (chiliStock > 0) chiliStock--;
            if (veggiePackStock > 0) {
                veggiePackStock--;
            } else if (vegetableStock > 0) {
                vegetableStock--;
            }
        } else {
            if (sugarStock > 0) sugarStock--;
        }

        lapar = Math.max(0, lapar - item.hungerRelief);
        haus = Math.max(0, haus - item.thirstRelief);
        stamina = Math.min(100, stamina + item.staminaGain + 10);

        saveSettings();
        updateStatusUI();
        speakAndLog("Anda memasak sendiri " + item.name + " di dapur. Lapar " + lapar +
                " persen, haus " + haus + " persen, stamina " + stamina + " persen.");
    }

    private void eatInstantMenuItem(KitchenMenuItem item) {
        if (saldo < item.instantCost) {
            speakAndLog("Saldo tidak cukup untuk masakan instan " + item.name +
                    " seharga " + formatRupiah(item.instantCost) + ".");
            return;
        }

        saldo -= item.instantCost;
        lapar = Math.max(0, lapar - item.hungerRelief);
        haus = Math.max(0, haus - item.thirstRelief);
        stamina = Math.min(100, stamina + item.staminaGain);

        updateStatusUI();
        speakAndLog("Anda menyantap masakan instan " + item.name + " seharga " +
                formatRupiah(item.instantCost) + ". Saldo tersisa " + formatRupiah(saldo) + ".");
    }

    private void useHomeRoom(int roomIndex) {
        switch (roomIndex) {
            case 0:
                dismissDialogSafely(activeHomeDialog);
                openBedroomDialog();
                break;

            case 1:
                dismissDialogSafely(activeHomeDialog);
                openKitchenDialog();
                break;

            case 2:
                if (fridgeFoodStock > 0) {
                    fridgeFoodStock--;
                    lapar = Math.max(0, lapar - 45);
                    haus = Math.max(0, haus - 45);
                    stamina = Math.min(100, stamina + 15);
                    updateStatusUI();
                    speakAndLog("Anda menikmati bekal dari kulkas. Sisa isi kulkas " + fridgeFoodStock + ".");
                } else if (snackStock > 0 || drinkStock > 0) {
                    int fridgeBonus = hasFridge ? 10 : 0;
                    if (snackStock > 0) {
                        snackStock--;
                        lapar = Math.max(0, lapar - 35);
                    }
                    if (drinkStock > 0) {
                        drinkStock--;
                        haus = Math.max(0, haus - 60 - fridgeBonus);
                    }
                    stamina = Math.min(100, stamina + 15);
                    updateStatusUI();
                    speakAndLog("Di Ruang Makan, Anda menikmati stok cemilan dan minuman.");
                } else {
                    if (saldo < 8000) {
                        speakAndLog("Saldo tidak cukup untuk minuman dan camilan di Ruang Makan.");
                        return;
                    }
                    saldo -= 8000;
                    if (sugarStock > 0) sugarStock--;
                    haus = Math.max(0, haus - 75);
                    lapar = Math.max(0, lapar - 25);
                    updateStatusUI();
                    speakAndLog("Di Ruang Makan, Anda minum dan ngemil. Saldo tersisa " + formatRupiah(saldo) + ".");
                }
                break;

            case 3:
                int fanBonus = hasFan ? 10 : 0;
                int washerBonus = hasWasher ? 5 : 0;
                haus = Math.max(0, haus - 15 - fanBonus);
                stamina = Math.min(100, stamina + 20 + washerBonus);
                updateStatusUI();
                speakAndLog("Di Kamar Mandi, badan terasa lebih segar. Stamina " + stamina + " persen.");
                break;

            case 4:
                if (fuelLiters >= maxFuel) {
                    speakAndLog("Di Garasi, tangki motor sudah penuh.");
                    return;
                }
                fuelLiters = Math.min(maxFuel, fuelLiters + 0.25);
                updateStatusUI();
                speakAndLog("Di Garasi, BBM cadangan ditambah 0,25 liter. Sekarang " +
                        String.format(Locale.US, "%.2f", fuelLiters) + " liter.");
                break;
        }
    }

    // ==========================================
    // PENGATURAN
    // ==========================================
    private void openSettingsDialog() {
        if (!isActivityAlive()) return;
        if (isRiding) {
            speakAndLog("Tidak bisa membuka pengaturan saat sedang mengantar penumpang.");
            return;
        }

        ScrollView dialogScroll = new ScrollView(this);
        LinearLayout dialogLayout = new LinearLayout(this);
        dialogLayout.setOrientation(LinearLayout.VERTICAL);
        dialogLayout.setPadding(40, 24, 40, 20);
        dialogScroll.addView(dialogLayout);

        TextView lblDriver = new TextView(this);
        lblDriver.setText("Nama Tukang Ojek:");
        lblDriver.setTypeface(null, Typeface.BOLD);
        dialogLayout.addView(lblDriver);

        final EditText inputDriver = new EditText(this);
        inputDriver.setText(driverName);
        inputDriver.setSingleLine(true);
        dialogLayout.addView(inputDriver);

        TextView lblSpbu = new TextView(this);
        lblSpbu.setText("Nama SPBU:");
        lblSpbu.setTypeface(null, Typeface.BOLD);
        lblSpbu.setPadding(0, 20, 0, 0);
        dialogLayout.addView(lblSpbu);

        final EditText inputSpbu = new EditText(this);
        inputSpbu.setText(spbuName);
        inputSpbu.setSingleLine(true);
        dialogLayout.addView(inputSpbu);

        int initialVolumePercent = Math.round(ttsVolume * 100f);
        final TextView lblVolume = new TextView(this);
        lblVolume.setText("Volume Suara TTS: " + initialVolumePercent + "%");
        lblVolume.setTypeface(null, Typeface.BOLD);
        lblVolume.setPadding(0, 24, 0, 8);
        dialogLayout.addView(lblVolume);

        final SeekBar seekVolume = new SeekBar(this);
        seekVolume.setMax(100);
        seekVolume.setProgress(initialVolumePercent);
        seekVolume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                lblVolume.setText("Volume Suara TTS: " + progress + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        dialogLayout.addView(seekVolume);

        int initialRateProgress = Math.round(ttsRate * 100f);
        final TextView lblRate = new TextView(this);
        lblRate.setText("Kecepatan Suara TTS: " + String.format(Locale.US, "%.2fx", ttsRate));
        lblRate.setTypeface(null, Typeface.BOLD);
        lblRate.setPadding(0, 24, 0, 8);
        dialogLayout.addView(lblRate);

        final SeekBar seekRate = new SeekBar(this);
        seekRate.setMax(200);
        seekRate.setProgress(Math.max(50, initialRateProgress));
        seekRate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int clamped = Math.max(50, progress);
                if (progress < 50) seekBar.setProgress(50);
                float rate = clamped / 100f;
                lblRate.setText("Kecepatan Suara TTS: " + String.format(Locale.US, "%.2fx", rate));
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        dialogLayout.addView(seekRate);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Pengaturan");
        builder.setView(dialogScroll);

        builder.setPositiveButton("Simpan", (dialog, which) -> {
            String newDriver = inputDriver.getText().toString().trim();
            String newSpbu = inputSpbu.getText().toString().trim();

            if (!newDriver.isEmpty()) driverName = newDriver;
            if (!newSpbu.isEmpty()) spbuName = newSpbu;

            ttsVolume = seekVolume.getProgress() / 100f;
            ttsRate = Math.max(50, seekRate.getProgress()) / 100f;

            saveSettings();
            applyTtsSettings();
            updateStatusUI();

            int volPercent = Math.round(ttsVolume * 100f);
            speakAndLog("Pengaturan disimpan. Nama tukang ojek " + driverName +
                    ", SPBU " + spbuName +
                    ", volume " + volPercent + " persen, kecepatan suara " +
                    String.format(Locale.US, "%.2f", ttsRate) + " kali.");
        });

        builder.setNegativeButton("Batal", null);
        builder.show();
    }

    // ==========================================
    // JAM & SUASANA
    // ==========================================
    private String getAtmosphereByHour(int hour) {
        if (hour >= 4 && hour < 11) return "Pagi Cerah";
        if (hour >= 11 && hour < 15) return "Siang Terik";
        if (hour >= 15 && hour < 18) return "Sore Teduh";
        return "Malam Tenang";
    }

    private void startClock() {
        clockRunnable = new Runnable() {
            @Override
            public void run() {
                Locale idLocale = new Locale("id", "ID");
                Date now = new Date();
                Calendar cal = Calendar.getInstance(idLocale);
                cal.setTime(now);
                int hour = cal.get(Calendar.HOUR_OF_DAY);

                SimpleDateFormat dayDateFormat = new SimpleDateFormat("EEEE, dd/MM/yyyy", idLocale);
                SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss", idLocale);
                String atmosphere = getAtmosphereByHour(hour);

                tvClock.setText(dayDateFormat.format(now) +
                        "\n" + timeFormat.format(now) +
                        "\nSuasana: " + atmosphere);
                handler.postDelayed(this, 1000);
            }
        };
        handler.post(clockRunnable);
    }

    private void updateStatusUI() {
        String healthLabel = isSick ? "SAKIT (" + currentIllness + ")" : "Sehat";
        tvDriverStatus.setText("Nama: " + driverName + " [" + healthLabel + "]" +
                "\nStamina: " + stamina + "% | Lapar: " + lapar + "% | Haus: " + haus + "%" +
                "\nSaldo: " + formatRupiah(saldo));

        tvBikeInfo.setText(bikeType +
                "\nBBM: " + String.format(Locale.US, "%.2f", fuelLiters) + " L");
    }

    private String formatRupiah(int amount) {
        return rupiahFormat.format(amount).replace(",00", "");
    }

    // ==========================================
    // ORDER & PERJALANAN
    // ==========================================
    private void generateRandomPassenger() {
        boolean isMale = random.nextBoolean();
        if (isMale) {
            passengerGender = "Laki-laki";
            passengerTitle = maleTitles[random.nextInt(maleTitles.length)];
            passengerName = maleNames[random.nextInt(maleNames.length)];
        } else {
            passengerGender = "Perempuan";
            passengerTitle = femaleTitles[random.nextInt(femaleTitles.length)];
            passengerName = femaleNames[random.nextInt(femaleNames.length)];
        }
        passengerJob = jobs[random.nextInt(jobs.length)];
    }

    private String getPassengerFullLabel() {
        return passengerTitle + " " + passengerName;
    }

    private void findPassenger() {
        if (isRiding) {
            speakAndLog("Anda sedang mengantar penumpang, selesaikan dulu perjalanan ini.");
            return;
        }
        if (isSick) {
            speakAndLog("Anda sedang sakit " + currentIllness + " dan tidak bisa mengambil penumpang.");
            return;
        }
        if (fuelLiters <= 0.05) {
            speakAndLog("Bahan bakar motor Anda habis! Silakan isi bensin di " + spbuName + ".");
            return;
        }
        if (stamina <= 10) {
            speakAndLog("Stamina Anda terlalu rendah. Silakan istirahat terlebih dahulu.");
            return;
        }

        generateRandomPassenger();

        originIdx = currentDriverLocationIdx;
        do {
            destIdx = random.nextInt(locations.length);
        } while (destIdx == originIdx);

        LocationPoint originPoint = locations[originIdx];
        LocationPoint destPoint = locations[destIdx];

        origin = originPoint.name;
        destination = destPoint.name;

        int baseDiff = Math.abs(originPoint.posKm - destPoint.posKm);
        int extraJitter = random.nextInt(5);
        distanceKm = Math.max(3, baseDiff + extraJitter);

        currentFare = distanceKm * 2500;
        hasOrder = true;

        String passengerLabel = getPassengerFullLabel();
        tvOrderInfo.setText("Order Masuk! (Posisi Anda: " + origin + ")" +
                "\nPenumpang: " + passengerLabel + " (" + passengerGender + ", " + passengerJob + ")" +
                "\nJemput: " + origin + "\nTujuan: " + destination +
                "\nJarak: " + distanceKm + " km\nTarif: " + formatRupiah(currentFare));
        btnStartRide.setEnabled(true);

        speakAndLog("Orderan baru masuk di " + origin + "! Penumpang " + passengerLabel +
                ", pekerjaan " + passengerJob + ". Tujuan ke " + destination +
                ". Jarak " + distanceKm + " kilometer, ongkos " + currentFare + " rupiah.");
    }

    private void startRide() {
        if (!hasOrder || isRiding) return;

        if (isSick) {
            speakAndLog("Anda sedang sakit " + currentIllness + ". Berobat dulu ke Rumah Sakit.");
            return;
        }

        double estimatedFuelNeeded = distanceKm / 45.0;
        if (fuelLiters < estimatedFuelNeeded) {
            speakAndLog("Bensin tidak cukup untuk jarak " + distanceKm + " kilometer. Isi di " + spbuName + " dulu.");
            return;
        }

        isRiding = true;
        hasOrder = false;
        progressKm = 0;
        setActionButtonsEnabled(false);

        String passengerLabel = getPassengerFullLabel();
        speakAndLog("Mengantar " + passengerLabel + " dari " + origin + " menuju " + destination + ".");

        rideRunnable = new Runnable() {
            @Override
            public void run() {
                int step = Math.max(1, distanceKm / 5);
                progressKm = Math.min(distanceKm, progressKm + step);

                fuelLiters = Math.max(0.0, fuelLiters - (step / 45.0));

                tvOrderInfo.setText("Mengantar " + passengerLabel + " (" + passengerJob + ") ke " + destination +
                        "\nProgres: " + progressKm + " / " + distanceKm + " km");
                updateStatusUI();

                if (progressKm < distanceKm) {
                    handler.postDelayed(this, 1500);
                } else {
                    finishRide();
                }
            }
        };
        handler.postDelayed(rideRunnable, 1500);
    }

    private void finishRide() {
        isRiding = false;
        currentDriverLocationIdx = destIdx;

        saldo += currentFare;
        stamina = Math.max(0, stamina - (5 + distanceKm / 5));
        lapar = Math.min(100, lapar + (4 + distanceKm / 6));
        haus = Math.min(100, haus + (6 + distanceKm / 5));

        updateStatusUI();

        String passengerLabel = getPassengerFullLabel();
        String finishMsg = "Sampai di " + destination + "! " + passengerLabel + " turun dan membayar " +
                formatRupiah(currentFare) + ". Saldo sekarang " + formatRupiah(saldo) + ".";
        tvOrderInfo.setText("Perjalanan Selesai!\n" + finishMsg);

        setActionButtonsEnabled(true);
        speakAndLog(finishMsg);
        triggerRandomIllnessIfNeeded();
    }

    // ==========================================
    // SPBU
    // ==========================================
    private void openSpbuDialog() {
        if (!isActivityAlive()) return;
        if (isRiding) {
            speakAndLog("Tidak bisa ke SPBU saat sedang mengantar penumpang.");
            return;
        }

        dismissDialogSafely(activeSpbuDialog);

        String[] fuelOptions = {
                "Pertalite (" + formatRupiah(pertalitePrice) + " / liter)",
                "Pertamax (" + formatRupiah(pertamaxPrice) + " / liter)"
        };

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(spbuName + " - Pilih Bahan Bakar (BBM: " +
                String.format(Locale.US, "%.2f", fuelLiters) + " L)");
        builder.setCancelable(false);
        builder.setItems(fuelOptions, null);
        builder.setNegativeButton("Keluar SPBU", (dialog, which) -> {
            dismissDialogSafely(activeSpbuDialog);
            speakAndLog("Anda keluar dari " + spbuName + ".");
        });

        activeSpbuDialog = builder.create();
        activeSpbuDialog.show();
        activeSpbuDialog.getListView().setOnItemClickListener((parent, view, position, id) -> {
            boolean isPertamax = (position == 1);
            openLiterSelectionDialog(isPertamax ? "Pertamax" : "Pertalite", isPertamax ? pertamaxPrice : pertalitePrice);
        });
    }

    private void openLiterSelectionDialog(String fuelName, int pricePerLiter) {
        if (!isActivityAlive()) return;
        dismissDialogSafely(activeSpbuDialog);

        final int[] literChoices = {1, 2, 3, 4, 5};
        String[] labels = new String[literChoices.length];
        for (int i = 0; i < literChoices.length; i++) {
            int liters = literChoices[i];
            labels[i] = "Beli " + liters + " liter (" + formatRupiah(liters * pricePerLiter) + ")";
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(spbuName + " - " + fuelName + " (BBM: " +
                String.format(Locale.US, "%.2f", fuelLiters) + "/" + (int) maxFuel + " L)");
        builder.setCancelable(false);
        builder.setItems(labels, null);
        builder.setNeutralButton("Ganti BBM", (dialog, which) -> openSpbuDialog());
        builder.setNegativeButton("Keluar SPBU", (dialog, which) -> {
            dismissDialogSafely(activeSpbuDialog);
            speakAndLog("Anda keluar dari " + spbuName + ".");
        });

        activeSpbuDialog = builder.create();
        activeSpbuDialog.show();
        activeSpbuDialog.getListView().setOnItemClickListener((parent, view, position, id) -> {
            buyFuel(fuelName, literChoices[position], pricePerLiter);
            openLiterSelectionDialog(fuelName, pricePerLiter);
        });
    }

    private void buyFuel(String fuelName, int liters, int pricePerLiter) {
        if (fuelLiters >= maxFuel) {
            speakAndLog("Tangki motor Anda sudah penuh.");
            return;
        }
        if (fuelLiters + liters > maxFuel + 0.001) {
            speakAndLog("Melebihi kapasitas tangki maksimal " + (int) maxFuel + " liter.");
            return;
        }

        int totalCost = liters * pricePerLiter;
        if (saldo < totalCost) {
            speakAndLog("Saldo tidak cukup untuk membeli " + liters + " liter " + fuelName + ".");
            return;
        }

        saldo -= totalCost;
        fuelLiters = Math.min(maxFuel, fuelLiters + liters);
        updateStatusUI();

        speakAndLog("Di " + spbuName + ", berhasil membeli " + liters + " liter " + fuelName +
                " seharga " + formatRupiah(totalCost) + ". Sisa BBM " +
                String.format(Locale.US, "%.2f", fuelLiters) + " liter.");
    }

    private void takeRest() {
        if (isRiding) return;
        stamina = Math.min(100, stamina + 35);
        updateStatusUI();
        speakAndLog("Anda beristirahat. Stamina sekarang " + stamina + " persen.");
    }

    // ==========================================
    // TTS & LOG
    // ==========================================
    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            int result = tts.setLanguage(new Locale("id", "ID"));
            if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
                tts.setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build());
                ttsReady = true;
                applyTtsSettings();
            }
        }
    }

    private void speakAndLog(String message) {
        String timeStamp = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
        String current = tvLog.getText().toString();
        String updated = "[" + timeStamp + "] " + message + "\n\n" + current;
        if (updated.length() > 8000) {
            updated = updated.substring(0, 8000);
        }
        tvLog.setText(updated);

        if (ttsReady) {
            Bundle params = new Bundle();
            params.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, ttsVolume);
            params.putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_MUSIC);
            tts.setSpeechRate(ttsRate);
            tts.speak(message, TextToSpeech.QUEUE_FLUSH, params, "ojek_tts");
        } else {
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        dismissDialogSafely(activeSpbuDialog);
        dismissDialogSafely(activeHomeDialog);
        dismissDialogSafely(activeBedroomDialog);
        dismissDialogSafely(activeKitchenDialog);
        dismissDialogSafely(activeHospitalDialog);
        dismissDialogSafely(activeSupermarketDialog);
        dismissDialogSafely(activeGeneralStoreDialog);
        dismissDialogSafely(activeBackpackDialog);
        handler.removeCallbacks(clockRunnable);
        if (rideRunnable != null) handler.removeCallbacks(rideRunnable);
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
    }
}
