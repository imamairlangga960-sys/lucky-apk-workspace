package com.lisa01;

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
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "os_ojek_surabaya_prefs";
    private static final String KEY_NAME = "driver_name";
    private static final String KEY_HOME = "home_address";
    private static final String KEY_BALANCE = "savings_balance";
    private static final String KEY_TTS_VOL = "tts_volume"; // 0..100
    private static final String KEY_TTS_RATE = "tts_rate_percent"; // 50..150 (100 = 1.0x)
    private static final String KEY_STAMINA = "stamina";
    private static final String KEY_HUNGER = "hunger";
    private static final String KEY_THIRST = "thirst";
    private static final String KEY_LOVE = "love";
    private static final String KEY_TRIPS = "completed_trips";
    private static final String KEY_MOTOR_ID = "active_motor_id";
    private static final String KEY_FUEL_LITERS = "fuel_liters";

    private static final int MIN_TTS_RATE = 50;
    private static final int MAX_TTS_RATE = 150;

    private static final long COST_EAT = 15_000L;
    private static final long COST_DRINK = 5_000L;
    private static final long COST_LOVE = 25_000L;

    // Harga BBM SPBU per liter
    private static final long PRICE_PERTALITE_PER_LITER = 10_000L;
    private static final long PRICE_PERTAMAX_PER_LITER = 15_000L;

    private SharedPreferences prefs;
    private TextToSpeech tts;
    private boolean ttsReady = false;
    private boolean welcomeSpoken = false;
    private ToneGenerator toneGen;

    private final Handler tripHandler = new Handler(Looper.getMainLooper());
    private Runnable tripRunnable = null;

    // Data pemain & status
    private String driverName;
    private String homeAddress;
    private long savingsBalance;
    private int ttsVolumePercent; // 0 - 100
    private int ttsRatePercent;   // 50 - 150 (100 = normal 1.0x)

    private int stamina; // 0 - 100
    private int hunger;  // 0 - 100
    private int thirst;  // 0 - 100
    private int love;    // 0 - 100
    private int completedTrips;

    private String activeMotorId;
    private double fuelLiters;

    private static class Motorcycle {
        final String id;
        final String name;
        final String category;
        final int cc;
        final int maxSpeedKmh;
        final double tankLiters;
        final long price;
        final int minLevelToBuy;
        final boolean starterBike;

        Motorcycle(String id, String name, String category, int cc, int maxSpeedKmh,
                   double tankLiters, long price, int minLevelToBuy, boolean starterBike) {
            this.id = id;
            this.name = name;
            this.category = category;
            this.cc = cc;
            this.maxSpeedKmh = maxSpeedKmh;
            this.tankLiters = tankLiters;
            this.price = price;
            this.minLevelToBuy = minLevelToBuy;
            this.starterBike = starterBike;
        }
    }

    private static class Trip {
        final String pickupArea;
        final String pickupStreet;
        final String dropoffArea;
        final String dropoffStreet;
        final long fare;
        final int distanceCost;
        final double fuelCostLiters;
        final boolean trafficJam;
        final long jamBonus;
        final int durationSeconds;
        int remainingSeconds;

        Trip(String pickupArea, String pickupStreet, String dropoffArea, String dropoffStreet,
             long fare, int distanceCost, double fuelCostLiters, boolean trafficJam, long jamBonus,
             int durationSeconds) {
            this.pickupArea = pickupArea;
            this.pickupStreet = pickupStreet;
            this.dropoffArea = dropoffArea;
            this.dropoffStreet = dropoffStreet;
            this.fare = fare;
            this.distanceCost = distanceCost;
            this.fuelCostLiters = fuelCostLiters;
            this.trafficJam = trafficJam;
            this.jamBonus = jamBonus;
            this.durationSeconds = durationSeconds;
            this.remainingSeconds = durationSeconds;
        }
    }

    private static class Area {
        final String name;
        final String region; // Surabaya / Sidoarjo
        final long baseFare;
        final List<String> streets;

        Area(String name, String region, long baseFare, List<String> streets) {
            this.name = name;
            this.region = region;
            this.baseFare = baseFare;
            this.streets = streets;
        }
    }

    private Trip activeTrip = null;
    private final List<Area> serviceAreas = new ArrayList<>();
    private final List<Motorcycle> showroomMotors = new ArrayList<>();
    private final Random random = new Random();
    private final Locale localeId = new Locale("id", "ID");

    // Komponen UI
    private TextView tvHeader;
    private TextView tvStats;
    private TextView tvTripStatus;
    private Button btnPickPassenger;
    private Button btnGoHome;
    private Button btnSpbu;
    private Button btnShowroom;
    private Button btnEat;
    private Button btnDrink;
    private Button btnDateLove;
    private Button btnSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        initAreas();
        initShowroomMotors();
        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        loadState();

        initToneGenerator();
        initTTS();

        buildUI();
        refreshUI();
    }

    private List<String> streetsOf(String... names) {
        List<String> list = new ArrayList<>();
        for (String s : names) {
            list.add(s);
        }
        return list;
    }

    private void initShowroomMotors() {
        showroomMotors.clear();

        // Level 1 Starter (tidak dijual di showroom, tapi bisa kembali ke sini jika jual motor)
        showroomMotors.add(new Motorcycle(
                "honda_grand", "Honda Grand", "Bebek Klasik", 100, 100,
                3.0, 0L, 1, true
        ));

        // HONDA
        showroomMotors.add(new Motorcycle(
                "honda_revo_fit", "Honda Revo Fit", "Bebek", 110, 105,
                4.0, 18_085_000L, 2, false
        ));
        showroomMotors.add(new Motorcycle(
                "honda_beat", "Honda BeAT", "Matic", 110, 108,
                4.2, 19_380_000L, 2, false
        ));
        showroomMotors.add(new Motorcycle(
                "honda_genio", "Honda Genio", "Matic", 110, 110,
                4.2, 20_800_000L, 2, false
        ));
        showroomMotors.add(new Motorcycle(
                "honda_supra_x_125", "Honda Supra X 125", "Bebek", 125, 115,
                5.6, 21_500_000L, 3, false
        ));
        showroomMotors.add(new Motorcycle(
                "honda_scoopy", "Honda Scoopy", "Matic Retro", 110, 110,
                4.2, 23_376_000L, 3, false
        ));
        showroomMotors.add(new Motorcycle(
                "honda_vario_125", "Honda Vario 125", "Matic", 125, 118,
                5.5, 24_810_000L, 3, false
        ));
        showroomMotors.add(new Motorcycle(
                "honda_vario_160", "Honda Vario 160", "Matic", 160, 128,
                5.5, 28_525_000L, 4, false
        ));
        showroomMotors.add(new Motorcycle(
                "honda_stylo_160", "Honda Stylo 160", "Matic Retro", 160, 126,
                5.0, 29_695_000L, 4, false
        ));
        showroomMotors.add(new Motorcycle(
                "honda_pcx_160", "Honda PCX 160", "Matic Besar", 160, 132,
                8.1, 35_000_000L, 5, false
        ));
        showroomMotors.add(new Motorcycle(
                "honda_adv_160", "Honda ADV 160", "Matic Adventure", 160, 134,
                8.1, 37_890_000L, 5, false
        ));

        // YAMAHA
        showroomMotors.add(new Motorcycle(
                "yamaha_mio_m3", "Yamaha Mio M3", "Matic", 125, 112,
                4.2, 18_905_000L, 2, false
        ));
        showroomMotors.add(new Motorcycle(
                "yamaha_gear_125", "Yamaha Gear 125", "Matic", 125, 114,
                4.2, 19_495_000L, 2, false
        ));
        showroomMotors.add(new Motorcycle(
                "yamaha_vega_force", "Yamaha Vega Force", "Bebek", 114, 110,
                4.0, 19_900_000L, 2, false
        ));
        showroomMotors.add(new Motorcycle(
                "yamaha_jupiter_z1", "Yamaha Jupiter Z1", "Bebek", 114, 116,
                4.1, 22_580_000L, 3, false
        ));
    }

    private void initAreas() {
        serviceAreas.clear();

        // Wilayah Surabaya
        serviceAreas.add(new Area("Wonokromo", "Surabaya", 12_000, streetsOf(
                "Jl. Ahmad Yani", "Jl. Joyoboyo", "Jl. Wonokromo", "Jl. Darmo Kali"
        )));
        serviceAreas.add(new Area("Tunjungan", "Surabaya", 16_000, streetsOf(
                "Jl. Tunjungan", "Jl. Gubernur Suryo", "Jl. Embong Malang", "Jl. Basuki Rahmat"
        )));
        serviceAreas.add(new Area("Gubeng", "Surabaya", 15_000, streetsOf(
                "Jl. Gubeng Pojok", "Jl. Sumatera", "Jl. Sulawesi", "Jl. Kertajaya"
        )));
        serviceAreas.add(new Area("Tanjung Perak", "Surabaya", 24_000, streetsOf(
                "Jl. Perak Timur", "Jl. Perak Barat", "Jl. Kalimas Baru", "Jl. Tanjung Perak"
        )));
        serviceAreas.add(new Area("Rungkut", "Surabaya", 22_000, streetsOf(
                "Jl. Rungkut Madya", "Jl. Rungkut Industri", "Jl. MERR Kalijudan (Rungkut)", "Jl. Gunung Anyar"
        )));
        serviceAreas.add(new Area("Sukolilo", "Surabaya", 20_000, streetsOf(
                "Jl. Arif Rahman Hakim", "Jl. Keputih Tegal Timur", "Jl. Mulyorejo", "Jl. Gebang Putih"
        )));
        serviceAreas.add(new Area("Wiyung", "Surabaya", 23_000, streetsOf(
                "Jl. Raya Wiyung", "Jl. Menganti", "Jl. Babatan Pantai", "Jl. Karangan"
        )));
        serviceAreas.add(new Area("Kenjeran", "Surabaya", 25_000, streetsOf(
                "Jl. Pantai Kenjeran", "Jl. Kedung Cowek", "Jl. Bulak Banteng", "Jl. Tambak Wedi"
        )));
        serviceAreas.add(new Area("Dukuh Pakis", "Surabaya", 19_000, streetsOf(
                "Jl. HR Muhammad", "Jl. Mayjen Sungkono", "Jl. Dukuh Kupang", "Jl. Kupang Indah"
        )));
        serviceAreas.add(new Area("Gayungan", "Surabaya", 18_000, streetsOf(
                "Jl. Gayungsari Barat", "Jl. Ketintang", "Jl. Pagesangan", "Jl. Kebonsari"
        )));
        serviceAreas.add(new Area("Tegalsari", "Surabaya", 16_000, streetsOf(
                "Jl. Kedungdoro", "Jl. Blauran", "Jl. Panglima Sudirman", "Jl. Urip Sumoharjo"
        )));
        serviceAreas.add(new Area("Genteng", "Surabaya", 15_500, streetsOf(
                "Jl. Genteng Kali", "Jl. Undaan Kulon", "Jl. Praban", "Jl. Kapasari"
        )));
        serviceAreas.add(new Area("Simokerto", "Surabaya", 14_500, streetsOf(
                "Jl. Kapasan", "Jl. Sidoyoso", "Jl. Gembong", "Jl. Tambaksari"
        )));
        serviceAreas.add(new Area("Sawahan", "Surabaya", 15_000, streetsOf(
                "Jl. Arjuno", "Jl. Tidar", "Jl. Banyu Urip", "Jl. Kedung Anyar"
        )));
        serviceAreas.add(new Area("Tambaksari", "Surabaya", 16_500, streetsOf(
                "Jl. Pacar Keling", "Jl. Prof. Dr. Moestopo", "Jl. Karang Menjangan", "Jl. Ploso"
        )));

        // Wilayah Sidoarjo
        serviceAreas.add(new Area("Sidoarjo Kota", "Sidoarjo", 14_000, streetsOf(
                "Jl. Ahmad Yani (Sidoarjo)", "Jl. Pahlawan", "Jl. Gajah Mada", "Jl. Mojopahit"
        )));
        serviceAreas.add(new Area("Waru", "Sidoarjo", 16_000, streetsOf(
                "Jl. Letjen Sutoyo (Medaeng)", "Jl. Brigjen Katamso", "Jl. Berbek Industri", "Jl. Raya Tropodo"
        )));
        serviceAreas.add(new Area("Buduran", "Sidoarjo", 15_500, streetsOf(
                "Jl. Raya Buduran", "Jl. Lingkar Timur", "Jl. Siwalanpanji", "Jl. Entalsewu"
        )));
        serviceAreas.add(new Area("Candi", "Sidoarjo", 16_500, streetsOf(
                "Jl. Raya Candi", "Jl. Sunandar Priyo Sudarmo", "Jl. Bligo", "Jl. Sumokali"
        )));
        serviceAreas.add(new Area("Taman", "Sidoarjo", 17_500, streetsOf(
                "Jl. Raya Trosobo", "Jl. Raya Sepanjang", "Jl. Ngelom", "Jl. Krembangan"
        )));
        serviceAreas.add(new Area("Gedangan", "Sidoarjo", 17_000, streetsOf(
                "Jl. Raya Gedangan", "Jl. Juanda", "Jl. Kragan", "Jl. Ketajen"
        )));
        serviceAreas.add(new Area("Krian", "Sidoarjo", 22_000, streetsOf(
                "Jl. Raya Krian", "Jl. Gubernur Sunandar", "Jl. Basuki Rahmat (Krian)", "Jl. Bypass Krian"
        )));
        serviceAreas.add(new Area("Porong", "Sidoarjo", 23_000, streetsOf(
                "Jl. Raya Porong", "Jl. Bhayangkari", "Jl. Arteri Porong", "Jl. Kebonagung"
        )));
    }

    private void loadState() {
        driverName = prefs.getString(KEY_NAME, "Cak Slamet");
        homeAddress = prefs.getString(KEY_HOME, "Jl. Karah Agung No. 12, Surabaya");
        savingsBalance = Math.max(0L, prefs.getLong(KEY_BALANCE, 50_000L));
        ttsVolumePercent = clamp(prefs.getInt(KEY_TTS_VOL, 80));
        ttsRatePercent = clampRate(prefs.getInt(KEY_TTS_RATE, 100));

        stamina = clamp(prefs.getInt(KEY_STAMINA, 90));
        hunger = clamp(prefs.getInt(KEY_HUNGER, 85));
        thirst = clamp(prefs.getInt(KEY_THIRST, 85));
        love = clamp(prefs.getInt(KEY_LOVE, 75));
        completedTrips = Math.max(0, prefs.getInt(KEY_TRIPS, 0));

        activeMotorId = prefs.getString(KEY_MOTOR_ID, "honda_grand");
        Motorcycle motor = getActiveMotor();
        double defaultFuel = motor.tankLiters;
        fuelLiters = Math.max(0.0, Math.min(motor.tankLiters, prefs.getFloat(KEY_FUEL_LITERS, (float) defaultFuel)));
    }

    private void saveState() {
        prefs.edit()
                .putString(KEY_NAME, driverName)
                .putString(KEY_HOME, homeAddress)
                .putLong(KEY_BALANCE, Math.max(0L, savingsBalance))
                .putInt(KEY_TTS_VOL, clamp(ttsVolumePercent))
                .putInt(KEY_TTS_RATE, clampRate(ttsRatePercent))
                .putInt(KEY_STAMINA, clamp(stamina))
                .putInt(KEY_HUNGER, clamp(hunger))
                .putInt(KEY_THIRST, clamp(thirst))
                .putInt(KEY_LOVE, clamp(love))
                .putInt(KEY_TRIPS, Math.max(0, completedTrips))
                .putString(KEY_MOTOR_ID, activeMotorId)
                .putFloat(KEY_FUEL_LITERS, (float) fuelLiters)
                .apply();
    }

    private int getDriverLevel() {
        if (completedTrips >= 100) return 5;
        if (completedTrips >= 75) return 4;
        if (completedTrips >= 50) return 3;
        if (completedTrips >= 25) return 2;
        return 1;
    }

    private String getNextLevelInfo() {
        int lvl = getDriverLevel();
        switch (lvl) {
            case 1: return "25 trip (Lv.2)";
            case 2: return "50 trip (Lv.3)";
            case 3: return "75 trip (Lv.4)";
            case 4: return "100 trip (Lv.5)";
            default: return "Maksimal (Lv.5)";
        }
    }

    private Motorcycle getActiveMotor() {
        for (Motorcycle m : showroomMotors) {
            if (m.id.equals(activeMotorId)) return m;
        }
        activeMotorId = "honda_grand";
        return showroomMotors.get(0);
    }

    private int clamp(int value) {
        return Math.max(0, Math.min(100, value));
    }

    private int clampRate(int ratePercent) {
        return Math.max(MIN_TTS_RATE, Math.min(MAX_TTS_RATE, ratePercent));
    }

    private void initToneGenerator() {
        try {
            toneGen = new ToneGenerator(AudioManager.STREAM_MUSIC, 80);
        } catch (RuntimeException ignored) {
            toneGen = null;
        }
    }

    private void initTTS() {
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int res = tts.setLanguage(localeId);
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts.setLanguage(Locale.getDefault());
                }
                tts.setSpeechRate(ttsRatePercent / 100f);
                ttsReady = true;
                if (!welcomeSpoken) {
                    welcomeSpoken = true;
                    speak("Selamat datang di OS Ojek Surabaya dan Sidoarjo, " + driverName);
                }
            }
        });
    }

    private void speak(String text) {
        speakWithSettings(text, ttsVolumePercent, ttsRatePercent);
    }

    private void speakWithSettings(String text, int volumePercent, int ratePercent) {
        if (!ttsReady || tts == null || volumePercent <= 0) return;
        float vol = clamp(volumePercent) / 100f;
        float rate = clampRate(ratePercent) / 100f;
        tts.setSpeechRate(rate);
        Bundle params = new Bundle();
        params.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, vol);
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, params, "os_ojek_utt");
    }

    private void playTone(int toneType) {
        if (toneGen != null) {
            toneGen.startTone(toneType, 180);
        }
    }

    private void buildUI() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(Color.parseColor("#101820"));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(16);
        root.setPadding(pad, pad, pad, pad);

        tvHeader = new TextView(this);
        tvHeader.setTextColor(Color.parseColor("#FEE715"));
        tvHeader.setTextSize(22);
        tvHeader.setTypeface(Typeface.DEFAULT_BOLD);
        tvHeader.setGravity(Gravity.CENTER);
        tvHeader.setPadding(0, 0, 0, dp(12));
        root.addView(tvHeader);

        tvStats = createCardTextView("#1B2836", "#E8F1F5");
        root.addView(tvStats);

        tvTripStatus = createCardTextView("#16324F", "#A8E6CF");
        root.addView(tvTripStatus);

        btnPickPassenger = createActionButton("Ambil Penumpang (Surabaya & Sidoarjo)", "#2E7D32");
        btnPickPassenger.setOnClickListener(v -> pickPassenger());
        root.addView(btnPickPassenger);

        btnShowroom = createActionButton("Showroom Motor (Beli & Jual)", "#0277BD");
        btnShowroom.setOnClickListener(v -> openShowroomDialog());
        root.addView(btnShowroom);

        btnSpbu = createActionButton("SPBU (Pertalite Rp10rb / Pertamax Rp15rb)", "#455A64");
        btnSpbu.setOnClickListener(v -> openSpbuDialog());
        root.addView(btnSpbu);

        btnGoHome = createActionButton("Pulang ke Rumah (Istirahat)", "#6A1B9A");
        btnGoHome.setOnClickListener(v -> goHome());
        root.addView(btnGoHome);

        LinearLayout careRow = new LinearLayout(this);
        careRow.setOrientation(LinearLayout.HORIZONTAL);
        careRow.setPadding(0, dp(8), 0, dp(4));

        btnEat = createMiniButton("Makan (-Rp15rb)", "#EF6C00");
        btnEat.setOnClickListener(v -> eatFood());
        careRow.addView(btnEat);

        btnDrink = createMiniButton("Minum (-Rp5rb)", "#00838F");
        btnDrink.setOnClickListener(v -> drinkWater());
        careRow.addView(btnDrink);

        btnDateLove = createMiniButton("Quality Time (-Rp25rb)", "#AD1457");
        btnDateLove.setOnClickListener(v -> boostLove());
        careRow.addView(btnDateLove);

        root.addView(careRow);

        btnSettings = createActionButton("Pengaturan (TTS, Nama, Rumah)", "#37474F");
        btnSettings.setOnClickListener(v -> openSettingsDialog());
        root.addView(btnSettings);

        scrollView.addView(root);
        setContentView(scrollView);
    }

    private TextView createCardTextView(String bgHex, String textHex) {
        TextView tv = new TextView(this);
        tv.setBackgroundColor(Color.parseColor(bgHex));
        tv.setTextColor(Color.parseColor(textHex));
        tv.setTextSize(15);
        int p = dp(14);
        tv.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        lp.setMargins(0, 0, 0, dp(12));
        tv.setLayoutParams(lp);
        return tv;
    }

    private Button createActionButton(String text, String colorHex) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setBackgroundColor(Color.parseColor(colorHex));
        b.setAllCaps(false);
        b.setTextSize(16);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(54)
        );
        lp.setMargins(0, dp(6), 0, dp(6));
        b.setLayoutParams(lp);
        return b;
    }

    private Button createMiniButton(String text, String colorHex) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setBackgroundColor(Color.parseColor(colorHex));
        b.setAllCaps(false);
        b.setTextSize(12);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(52), 1f);
        lp.setMargins(dp(3), 0, dp(3), 0);
        b.setLayoutParams(lp);
        return b;
    }

    private String pickStreet(Area area) {
        if (area.streets == null || area.streets.isEmpty()) {
            return "Jl. Raya " + area.name;
        }
        return area.streets.get(random.nextInt(area.streets.size()));
    }

    private String formatAreaLabel(Area area) {
        return area.name + ", " + area.region;
    }

    private void pickPassenger() {
        if (activeTrip != null) {
            notifyUser(
                    "Penumpang masih dalam perjalanan ke " + activeTrip.dropoffStreet + ", " + activeTrip.dropoffArea + ".",
                    ToneGenerator.TONE_PROP_NACK
            );
            return;
        }

        Motorcycle motor = getActiveMotor();
        if (fuelLiters < 0.35) {
            notifyUser("Bensin hampir habis. Mampir ke SPBU dulu sebelum ambil penumpang.", ToneGenerator.TONE_PROP_NACK);
            return;
        }

        if (stamina < 15 || hunger < 15 || thirst < 15) {
            notifyUser(
                    "Kondisi fisik terlalu lemah untuk menarik penumpang. Makan, minum, atau pulang ke rumah.",
                    ToneGenerator.TONE_PROP_NACK
            );
            return;
        }

        Area pickup = serviceAreas.get(random.nextInt(serviceAreas.size()));
        Area dropoff;
        do {
            dropoff = serviceAreas.get(random.nextInt(serviceAreas.size()));
        } while (dropoff.name.equals(pickup.name));

        String pickupLabel = formatAreaLabel(pickup);
        String dropoffLabel = formatAreaLabel(dropoff);
        String pickupStreet = pickStreet(pickup);
        String dropoffStreet = pickStreet(dropoff);

        boolean crossRegion = !pickup.region.equals(dropoff.region);
        long crossBonus = crossRegion ? 4_000L : 0L;

        long variance = (random.nextInt(7) - 2) * 2_000L;
        long fare = Math.max(10_000L, ((pickup.baseFare + dropoff.baseFare) / 2L) + variance + crossBonus);
        int cost = crossRegion ? 14 + random.nextInt(11) : 10 + random.nextInt(11);

        double baseFuelCost = crossRegion ? 0.85 : 0.50;
        double fuelCostLiters = Math.min(fuelLiters, baseFuelCost + (random.nextInt(4) * 0.1));

        boolean jam = random.nextInt(100) < 35;
        long jamBonus = jam ? 5_000L : 0L;

        // Durasi simulasi dipengaruhi kecepatan motor (100 km/jam = dasar)
        double speedFactor = 100.0 / Math.max(80, motor.maxSpeedKmh);
        int baseSeconds = crossRegion ? (8 + random.nextInt(4)) : (5 + random.nextInt(4));
        int durationSeconds = Math.max(3, (int) Math.round(baseSeconds * speedFactor));

        activeTrip = new Trip(
                pickupLabel, pickupStreet,
                dropoffLabel, dropoffStreet,
                fare, cost, fuelCostLiters, jam, jamBonus,
                durationSeconds
        );
        refreshUI();

        String jamText = jam ? " Waspada macet di " + dropoffStreet + ", bonus tip 5 ribu rupiah." : "";
        String antarKotaText = crossRegion ? " Perjalanan lintas Surabaya Sidoarjo." : "";
        notifyUser(
                "Penumpang diambil di " + pickupStreet + ", " + pickupLabel
                        + ", tujuan " + dropoffStreet + ", " + dropoffLabel
                        + ", tarif " + formatRupiah(fare) + "." + antarKotaText + jamText,
                ToneGenerator.TONE_PROP_ACK
        );

        startAutoTripSimulation();
    }

    private void startAutoTripSimulation() {
        cancelAutoTripSimulation();
        tripRunnable = new Runnable() {
            @Override
            public void run() {
                if (activeTrip == null) return;

                activeTrip.remainingSeconds--;
                if (activeTrip.remainingSeconds <= 0) {
                    completeTripAutomatically();
                } else {
                    refreshUI();
                    tripHandler.postDelayed(this, 1_000L);
                }
            }
        };
        tripHandler.postDelayed(tripRunnable, 1_000L);
    }

    private void cancelAutoTripSimulation() {
        if (tripRunnable != null) {
            tripHandler.removeCallbacks(tripRunnable);
            tripRunnable = null;
        }
    }

    private void completeTripAutomatically() {
        cancelAutoTripSimulation();
        if (activeTrip == null) return;

        int oldLevel = getDriverLevel();
        completedTrips++;
        int newLevel = getDriverLevel();

        long earned = activeTrip.fare + activeTrip.jamBonus;
        savingsBalance += earned;

        int extraStamina = activeTrip.trafficJam ? 6 : 0;
        stamina = clamp(stamina - activeTrip.distanceCost - extraStamina);
        hunger = clamp(hunger - (activeTrip.distanceCost / 2 + 4));
        thirst = clamp(thirst - (activeTrip.distanceCost / 2 + 6));
        fuelLiters = Math.max(0.0, fuelLiters - activeTrip.fuelCostLiters);
        love = clamp(love - 3);

        String destStreet = activeTrip.dropoffStreet;
        String destArea = activeTrip.dropoffArea;
        boolean hadJam = activeTrip.trafficJam;
        activeTrip = null;

        saveState();
        refreshUI();

        String jamInfo = hadJam ? " termasuk bonus macet," : "";
        String levelInfo = newLevel > oldLevel
                ? " Selamat, naik ke level " + newLevel + "! Sekarang bisa beli motor baru di showroom."
                : "";
        notifyUser(
                "Sampai di " + destStreet + ", " + destArea + ". Penumpang turun dan otomatis membayar "
                        + formatRupiah(earned) + jamInfo + " masuk ke tabungan." + levelInfo,
                ToneGenerator.TONE_PROP_BEEP2
        );
    }

    private void openShowroomDialog() {
        if (activeTrip != null) {
            notifyUser("Sedang mengantar penumpang, selesaikan perjalanan dulu.", ToneGenerator.TONE_PROP_NACK);
            return;
        }

        int driverLevel = getDriverLevel();
        Motorcycle currentMotor = getActiveMotor();

        List<String> labels = new ArrayList<>();
        List<Motorcycle> options = new ArrayList<>();

        for (Motorcycle m : showroomMotors) {
            if (m.starterBike) continue;
            options.add(m);
            String status = m.id.equals(currentMotor.id)
                    ? " [DIPAKAI]"
                    : (driverLevel < m.minLevelToBuy ? " [Butuh Lv." + m.minLevelToBuy + "]" : " [Bisa Beli]");
            labels.add(m.name + " (" + m.cc + " cc, " + m.maxSpeedKmh + " km/j, " + m.tankLiters + "L) - "
                    + formatRupiah(m.price) + status);
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Showroom Motor (Lv." + driverLevel + " | Saldo " + formatRupiah(savingsBalance) + ")");

        builder.setItems(labels.toArray(new String[0]), (dialog, which) -> {
            Motorcycle chosen = options.get(which);
            if (chosen.id.equals(currentMotor.id)) {
                toast("Motor ini sedang dipakai.");
                return;
            }
            if (driverLevel < chosen.minLevelToBuy) {
                notifyUser(
                        "Level belum cukup. Butuh level " + chosen.minLevelToBuy + " untuk membeli " + chosen.name + ".",
                        ToneGenerator.TONE_PROP_NACK
                );
                return;
            }
            if (savingsBalance < chosen.price) {
                notifyUser(
                        "Saldo tabungan tidak cukup untuk membeli " + chosen.name + ".",
                        ToneGenerator.TONE_PROP_NACK
                );
                return;
            }

            savingsBalance -= chosen.price;
            activeMotorId = chosen.id;
            fuelLiters = chosen.tankLiters; // tangki penuh saat beli baru
            saveState();
            refreshUI();
            notifyUser(
                    "Selamat, membeli " + chosen.name + " seharga " + formatRupiah(chosen.price) + ".",
                    ToneGenerator.TONE_PROP_ACK
            );
        });

        if (!currentMotor.starterBike && currentMotor.price > 0L) {
            builder.setNeutralButton("Jual " + currentMotor.name + " (" + formatRupiah(currentMotor.price) + ")", (dialog, which) -> {
                savingsBalance += currentMotor.price;
                activeMotorId = "honda_grand";
                Motorcycle starter = getActiveMotor();
                fuelLiters = starter.tankLiters;
                saveState();
                refreshUI();
                notifyUser(
                        currentMotor.name + " terjual ke showroom seharga " + formatRupiah(currentMotor.price)
                                + ". Kembali memakai Honda Grand.",
                        ToneGenerator.TONE_PROP_BEEP2
                );
            });
        }

        builder.setNegativeButton("Tutup", null);
        builder.show();
    }

    private void openSpbuDialog() {
        if (activeTrip != null) {
            notifyUser("Sedang mengantar penumpang, selesaikan perjalanan dulu.", ToneGenerator.TONE_PROP_NACK);
            return;
        }

        Motorcycle motor = getActiveMotor();
        double needed = motor.tankLiters - fuelLiters;
        if (needed <= 0.05) {
            notifyUser("Tangki BBM sudah penuh.", ToneGenerator.TONE_PROP_NACK);
            return;
        }

        final String[] fuelNames = {"Pertalite", "Pertamax"};
        final long[] fuelPrices = {PRICE_PERTALITE_PER_LITER, PRICE_PERTAMAX_PER_LITER};
        final int[] selectedFuelIdx = {0};
        final int[] selectedLiters = {1};

        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        container.setPadding(p, p, p, p);

        TextView tvInfo = new TextView(this);
        tvInfo.setText("Motor: " + motor.name + " (" + formatLiters(fuelLiters) + " / " + formatLiters(motor.tankLiters) + ")"
                + "\nSaldo: " + formatRupiah(savingsBalance)
                + "\nPertalite: Rp10.000/L | Pertamax: Rp15.000/L");
        container.addView(tvInfo);

        Button btnPertalite = new Button(this);
        btnPertalite.setText("Pilih Pertalite (Rp10.000 / L)");
        btnPertalite.setAllCaps(false);
        container.addView(btnPertalite);

        Button btnPertamax = new Button(this);
        btnPertamax.setText("Pilih Pertamax (Rp15.000 / L)");
        btnPertamax.setAllCaps(false);
        container.addView(btnPertamax);

        final TextView tvSummary = new TextView(this);
        tvSummary.setPadding(0, dp(12), 0, dp(4));
        container.addView(tvSummary);

        final SeekBar seekLiters = new SeekBar(this);
        seekLiters.setMax(7); // 1..8 liter
        seekLiters.setProgress(0);
        container.addView(seekLiters);

        Runnable updateSummary = () -> {
            String name = fuelNames[selectedFuelIdx[0]];
            long unitPrice = fuelPrices[selectedFuelIdx[0]];
            long totalCost = unitPrice * selectedLiters[0];
            double projectedFuel = Math.min(motor.tankLiters, fuelLiters + selectedLiters[0]);
            String bonus = selectedFuelIdx[0] == 1
                    ? " | Bonus stamina +" + (selectedLiters[0] * 2) + "%"
                    : "";
            tvSummary.setText("Jenis: " + name
                    + "\nJumlah: " + selectedLiters[0] + " Liter"
                    + "\nTotal Bayar: " + formatRupiah(totalCost)
                    + "\nEstimasi BBM: " + formatLiters(projectedFuel) + " / " + formatLiters(motor.tankLiters) + bonus);
        };

        btnPertalite.setOnClickListener(v -> {
            selectedFuelIdx[0] = 0;
            updateSummary.run();
        });
        btnPertamax.setOnClickListener(v -> {
            selectedFuelIdx[0] = 1;
            updateSummary.run();
        });

        seekLiters.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                selectedLiters[0] = progress + 1;
                updateSummary.run();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        updateSummary.run();

        new AlertDialog.Builder(this)
                .setTitle("SPBU Surabaya & Sidoarjo")
                .setView(container)
                .setPositiveButton("Isi Bensin", (dialog, which) -> {
                    String name = fuelNames[selectedFuelIdx[0]];
                    long totalCost = fuelPrices[selectedFuelIdx[0]] * selectedLiters[0];
                    if (savingsBalance < totalCost) {
                        notifyUser(
                                "Saldo tabungan tidak cukup untuk mengisi " + selectedLiters[0] + " liter " + name + ".",
                                ToneGenerator.TONE_PROP_NACK
                        );
                        return;
                    }

                    savingsBalance -= totalCost;
                    fuelLiters = Math.min(motor.tankLiters, fuelLiters + selectedLiters[0]);
                    if (selectedFuelIdx[0] == 1) {
                        stamina = clamp(stamina + (selectedLiters[0] * 2));
                    }

                    saveState();
                    refreshUI();
                    notifyUser(
                            "Isi " + name + " " + selectedLiters[0] + " liter, total "
                                    + formatRupiah(totalCost) + ". BBM sekarang " + formatLiters(fuelLiters) + ".",
                            ToneGenerator.TONE_PROP_BEEP
                    );
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void goHome() {
        if (activeTrip != null) {
            notifyUser("Tunggu penumpang sampai tujuan dulu sebelum pulang.", ToneGenerator.TONE_PROP_NACK);
            return;
        }

        stamina = clamp(stamina + 45);
        love = clamp(love + 12);
        saveState();
        refreshUI();

        notifyUser(
                "Pulang ke rumah di " + homeAddress + ". Stamina dan cinta bertambah.",
                ToneGenerator.TONE_PROP_ACK
        );
    }

    private void eatFood() {
        spendForCare(COST_EAT, "Saldo tabungan tidak cukup untuk makan.", "Sudah makan, perut kenyang.", () -> {
            hunger = clamp(hunger + 40);
            stamina = clamp(stamina + 10);
        });
    }

    private void drinkWater() {
        spendForCare(COST_DRINK, "Saldo tabungan tidak cukup untuk minum.", "Sudah minum, tenggorokan segar.", () -> {
            thirst = clamp(thirst + 45);
        });
    }

    private void boostLove() {
        spendForCare(
                COST_LOVE,
                "Saldo tabungan tidak cukup.",
                "Waktu luang bersama keluarga membuat hati lebih hangat.",
                () -> love = clamp(love + 35)
        );
    }

    private void spendForCare(long cost, String failMsg, String successMsg, Runnable effect) {
        if (activeTrip != null) {
            notifyUser("Sedang mengantar penumpang, selesaikan perjalanan dulu.", ToneGenerator.TONE_PROP_NACK);
            return;
        }
        if (savingsBalance < cost) {
            notifyUser(failMsg, ToneGenerator.TONE_PROP_NACK);
            return;
        }
        savingsBalance -= cost;
        effect.run();
        saveState();
        refreshUI();
        playTone(ToneGenerator.TONE_PROP_BEEP);
        speak(successMsg);
    }

    private void openSettingsDialog() {
        if (activeTrip != null) {
            toast("Pengaturan bisa dibuka setelah penumpang turun.");
            return;
        }

        final int[] tempVolume = {ttsVolumePercent};
        final int[] tempRate = {ttsRatePercent};

        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        container.setPadding(p, p, p, p);

        TextView lblName = new TextView(this);
        lblName.setText("Nama Karakter Tukang Ojek:");
        container.addView(lblName);

        final EditText etName = new EditText(this);
        etName.setText(driverName);
        etName.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        container.addView(etName);

        TextView lblHome = new TextView(this);
        lblHome.setText("Alamat Rumah:");
        lblHome.setPadding(0, dp(10), 0, 0);
        container.addView(lblHome);

        final EditText etHome = new EditText(this);
        etHome.setText(homeAddress);
        etHome.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        container.addView(etHome);

        final TextView lblVol = new TextView(this);
        lblVol.setText("Volume Suara TTS: " + tempVolume[0] + "%");
        lblVol.setPadding(0, dp(12), 0, dp(4));
        container.addView(lblVol);

        final SeekBar seekVol = new SeekBar(this);
        seekVol.setMax(100);
        seekVol.setProgress(tempVolume[0]);
        seekVol.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tempVolume[0] = progress;
                lblVol.setText("Volume Suara TTS: " + progress + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                speakWithSettings("Tes volume " + tempVolume[0] + " persen", tempVolume[0], tempRate[0]);
            }
        });
        container.addView(seekVol);

        final TextView lblRate = new TextView(this);
        lblRate.setText(formatRateLabel(tempRate[0]));
        lblRate.setPadding(0, dp(12), 0, dp(4));
        container.addView(lblRate);

        final SeekBar seekRate = new SeekBar(this);
        seekRate.setMax(MAX_TTS_RATE - MIN_TTS_RATE);
        seekRate.setProgress(tempRate[0] - MIN_TTS_RATE);
        seekRate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tempRate[0] = MIN_TTS_RATE + progress;
                lblRate.setText(formatRateLabel(tempRate[0]));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                speakWithSettings("Tes kecepatan bicara " + formatSpeedMultiplier(tempRate[0]), tempVolume[0], tempRate[0]);
            }
        });
        container.addView(seekRate);

        new AlertDialog.Builder(this)
                .setTitle("Pengaturan OS_Ojek Surabaya & Sidoarjo")
                .setView(container)
                .setPositiveButton("Simpan", (dialog, which) -> {
                    String newName = etName.getText().toString().trim();
                    String newHome = etHome.getText().toString().trim();
                    if (!newName.isEmpty()) driverName = newName;
                    if (!newHome.isEmpty()) homeAddress = newHome;
                    ttsVolumePercent = tempVolume[0];
                    ttsRatePercent = tempRate[0];
                    if (ttsReady && tts != null) {
                        tts.setSpeechRate(ttsRatePercent / 100f);
                    }
                    saveState();
                    refreshUI();
                    speak("Pengaturan disimpan.");
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private String formatRateLabel(int ratePercent) {
        String mode = ratePercent < 90 ? "Pelan" : (ratePercent > 110 ? "Cepat" : "Normal");
        return "Kecepatan TTS: " + mode + " (" + formatSpeedMultiplier(ratePercent) + ")";
    }

    private String formatSpeedMultiplier(int ratePercent) {
        return String.format(Locale.US, "%.1fx", ratePercent / 100f);
    }

    private String formatLiters(double liters) {
        return String.format(Locale.US, "%.1f L", liters);
    }

    private void refreshUI() {
        int level = getDriverLevel();
        Motorcycle motor = getActiveMotor();

        tvHeader.setText("OS_Ojek Surabaya & Sidoarjo");

        String stats = "Driver: " + driverName + " | Lv." + level + " (" + completedTrips + " trip, next " + getNextLevelInfo() + ")\n"
                + "Motor: " + motor.name + " (" + motor.cc + " cc, " + motor.maxSpeedKmh + " km/j)\n"
                + "BBM: " + formatLiters(fuelLiters) + " / " + formatLiters(motor.tankLiters) + "\n"
                + "Rumah: " + homeAddress + "\n"
                + "Tabungan: " + formatRupiah(savingsBalance) + "\n"
                + "TTS: Vol " + ttsVolumePercent + "% | Kec " + formatSpeedMultiplier(ttsRatePercent) + "\n"
                + "Stamina: " + stamina + "% | Lapar: " + hunger + "% | Haus: " + thirst + "% | Cinta: " + love + "%";
        tvStats.setText(stats);

        if (activeTrip == null) {
            tvTripStatus.setText("Status: Menunggu penumpang (" + serviceAreas.size() + " wilayah Surabaya & Sidoarjo).");
            btnPickPassenger.setEnabled(true);
        } else {
            String jamLabel = activeTrip.trafficJam
                    ? "\nLalin: MACET (Bonus +" + formatRupiah(activeTrip.jamBonus) + ")"
                    : "\nLalin: Lancar";
            tvTripStatus.setText("Status: Meluncur (otomatis turun & bayar)\n"
                    + "Jemput: " + activeTrip.pickupStreet + " (" + activeTrip.pickupArea + ")\n"
                    + "Tujuan: " + activeTrip.dropoffStreet + " (" + activeTrip.dropoffArea + ")\n"
                    + "Tarif: " + formatRupiah(activeTrip.fare) + jamLabel
                    + "\nEstimasi tiba: " + activeTrip.remainingSeconds + " detik");
            btnPickPassenger.setEnabled(false);
        }

        boolean canCare = activeTrip == null;
        btnShowroom.setEnabled(canCare);
        btnSpbu.setEnabled(canCare && fuelLiters < motor.tankLiters - 0.05 && savingsBalance >= PRICE_PERTALITE_PER_LITER);
        btnGoHome.setEnabled(canCare);
        btnEat.setEnabled(canCare && savingsBalance >= COST_EAT);
        btnDrink.setEnabled(canCare && savingsBalance >= COST_DRINK);
        btnDateLove.setEnabled(canCare && savingsBalance >= COST_LOVE);
        btnSettings.setEnabled(canCare);
    }

    private void notifyUser(String message, int toneType) {
        playTone(toneType);
        toast(message);
        speak(message);
    }

    private String formatRupiah(long amount) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(localeId);
        return nf.format(amount);
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        cancelAutoTripSimulation();
        if (tts != null) {
            tts.stop();
            tts.shutdown();
            tts = null;
        }
        if (toneGen != null) {
            toneGen.release();
            toneGen = null;
        }
        super.onDestroy();
    }
}
