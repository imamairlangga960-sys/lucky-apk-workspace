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
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.TimeZone;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "os_ojek_surabaya_prefs";
    private static final String KEY_NAME = "driver_name";
    private static final String KEY_HOME = "home_address";
    private static final String KEY_SWALAYAN_NAME = "swalayan_name";
    private static final String KEY_SHOWROOM_NAME = "showroom_name";
    private static final String KEY_TOKO_NAME = "general_store_name";
    private static final String KEY_BALANCE = "savings_balance";
    private static final String KEY_TTS_VOL = "tts_volume";
    private static final String KEY_TTS_RATE = "tts_rate_percent";
    private static final String KEY_STAMINA = "stamina";
    private static final String KEY_HUNGER = "hunger";
    private static final String KEY_THIRST = "thirst";
    private static final String KEY_LOVE = "love";
    private static final String KEY_TRIPS = "completed_trips";
    private static final String KEY_MOTOR_ID = "active_motor_id";
    private static final String KEY_FUEL_LITERS = "fuel_liters";
    private static final String KEY_GROCERIES = "grocery_count";
    private static final String KEY_STORE_COUNT = "general_store_count";

    private static final int MIN_TTS_RATE = 50;
    private static final int MAX_TTS_RATE = 150;

    private static final long COST_LOVE = 25_000L;
    private static final long PRICE_PERTALITE_PER_LITER = 10_000L;
    private static final long PRICE_PERTAMAX_PER_LITER = 15_000L;
    private static final long EMERGENCY_GIG_PAY = 15_000L;

    private SharedPreferences prefs;
    private TextToSpeech tts;
    private boolean ttsReady = false;
    private boolean welcomeSpoken = false;
    private ToneGenerator toneGen;

    private final Handler tripHandler = new Handler(Looper.getMainLooper());
    private Runnable tripRunnable = null;

    private final Handler clockHandler = new Handler(Looper.getMainLooper());
    private Runnable clockRunnable = null;

    private String driverName;
    private String homeAddress;
    private String swalayanName;
    private String showroomName;
    private String generalStoreName;
    private long savingsBalance;
    private int ttsVolumePercent;
    private int ttsRatePercent;

    private int stamina;
    private int hunger;
    private int thirst;
    private int love;
    private int completedTrips;
    private int groceryCount;
    private int generalStoreCount;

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

    private static class GroceryItem {
        final String id;
        final String name;
        final String category;
        final long price;
        final int staminaDelta;
        final int hungerDelta;
        final int thirstDelta;

        GroceryItem(String id, String name, String category, long price,
                    int staminaDelta, int hungerDelta, int thirstDelta) {
            this.id = id;
            this.name = name;
            this.category = category;
            this.price = price;
            this.staminaDelta = staminaDelta;
            this.hungerDelta = hungerDelta;
            this.thirstDelta = thirstDelta;
        }
    }

    private static class StoreItem {
        final String id;
        final String name;
        final String category;
        final long price;
        final int staminaBonus;
        final int loveBonus;

        StoreItem(String id, String name, String category, long price, int staminaBonus, int loveBonus) {
            this.id = id;
            this.name = name;
            this.category = category;
            this.price = price;
            this.staminaBonus = staminaBonus;
            this.loveBonus = loveBonus;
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
        final String region;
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
    private AlertDialog swalayanDialog = null;
    private AlertDialog generalStoreDialog = null;
    private AlertDialog homeDialog = null;

    private final List<Area> serviceAreas = new ArrayList<>();
    private final List<Motorcycle> showroomMotors = new ArrayList<>();
    private final List<GroceryItem> swalayanItems = new ArrayList<>();
    private final List<StoreItem> generalStoreItems = new ArrayList<>();
    private final Map<String, Integer> inventory = new HashMap<>();
    private final Map<String, Integer> storeInventory = new HashMap<>();
    private final Random random = new Random();
    private final Locale localeId = new Locale("id", "ID");

    private TextView tvHeader;
    private TextView tvClock;
    private TextView tvStats;
    private TextView tvTripStatus;
    private Button btnPickPassenger;
    private Button btnEmergencyGig;
    private Button btnSwalayan;
    private Button btnTokoSerbaguna;
    private Button btnShowroom;
    private Button btnSpbu;
    private Button btnGoHome;
    private Button btnDateLove;
    private Button btnSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        initAreas();
        initShowroomMotors();
        initSwalayanItems();
        initGeneralStoreItems();
        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        loadState();

        initToneGenerator();
        initTTS();

        buildUI();
        updateClockText();
        refreshUI();
    }

    @Override
    protected void onResume() {
        super.onResume();
        startClockUpdates();
        if (activeTrip != null && tripRunnable == null) {
            startAutoTripSimulation();
        }
    }

    @Override
    protected void onStop() {
        cancelClockUpdates();
        cancelAutoTripSimulation();
        super.onStop();
    }

    private void dismissDialogSafely(AlertDialog dialog) {
        if (dialog != null) {
            try {
                if (dialog.isShowing()) {
                    dialog.dismiss();
                }
            } catch (RuntimeException ignored) {
            }
        }
    }

    private boolean canShowDialog() {
        return !isFinishing() && !isDestroyed();
    }

    private void startClockUpdates() {
        cancelClockUpdates();
        updateClockText();
        clockRunnable = new Runnable() {
            @Override
            public void run() {
                updateClockText();
                clockHandler.postDelayed(this, 1_000L);
            }
        };
        clockHandler.postDelayed(clockRunnable, 1_000L);
    }

    private void cancelClockUpdates() {
        if (clockRunnable != null) {
            clockHandler.removeCallbacks(clockRunnable);
            clockRunnable = null;
        }
    }

    private void updateClockText() {
        if (tvClock == null) return;
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, dd MMMM yyyy • HH:mm:ss", localeId);
        sdf.setTimeZone(TimeZone.getDefault());
        String now = sdf.format(new Date());
        tvClock.setText(now + " WIB");
    }

    private List<String> streetsOf(String... names) {
        List<String> list = new ArrayList<>();
        for (String s : names) {
            list.add(s);
        }
        return list;
    }

    private void initSwalayanItems() {
        swalayanItems.clear();

        swalayanItems.add(new GroceryItem("gula", "Gula Pasir (1 kg)", "Pokok", 16_000L, 0, 0, 0));
        swalayanItems.add(new GroceryItem("garam", "Garam Dapur", "Pokok", 5_000L, 0, 0, 0));
        swalayanItems.add(new GroceryItem("minyak", "Minyak Goreng (1 L)", "Pokok", 18_000L, 0, 0, 0));
        swalayanItems.add(new GroceryItem("beras", "Beras (5 kg)", "Pokok", 72_000L, 0, 0, 0));
        swalayanItems.add(new GroceryItem("kecap", "Kecap Manis", "Pokok", 14_000L, 0, 0, 0));
        swalayanItems.add(new GroceryItem("telur", "Telur Ayam (1 kg)", "Pokok", 28_000L, 0, 0, 0));
        swalayanItems.add(new GroceryItem("saus_tomat", "Saus Tomat", "Pokok", 10_000L, 0, 0, 0));
        swalayanItems.add(new GroceryItem("saus_pedas", "Saus Pedas", "Pokok", 11_000L, 0, 0, 0));

        swalayanItems.add(new GroceryItem("sabun_mandi", "Sabun Mandi", "Perawatan", 7_000L, 0, 0, 0));
        swalayanItems.add(new GroceryItem("sampo", "Sampo", "Perawatan", 18_000L, 0, 0, 0));
        swalayanItems.add(new GroceryItem("sikat_gigi", "Sikat Gigi", "Perawatan", 8_000L, 0, 0, 0));
        swalayanItems.add(new GroceryItem("pasta_gigi", "Pasta Gigi", "Perawatan", 12_000L, 0, 0, 0));

        swalayanItems.add(new GroceryItem("mie_goreng", "Mie Goreng Instan", "Instan", 4_000L, 4, 15, 0));
        swalayanItems.add(new GroceryItem("mie_kuah", "Mie Berkuah Instan", "Instan", 4_000L, 4, 15, 5));
        swalayanItems.add(new GroceryItem("nugget", "Nugget", "Instan", 26_000L, 6, 25, 0));
        swalayanItems.add(new GroceryItem("coca_cola", "Coca-Cola", "Minuman", 7_000L, 2, 0, 18));
        swalayanItems.add(new GroceryItem("sprite", "Sprite", "Minuman", 7_000L, 2, 0, 18));
        swalayanItems.add(new GroceryItem("fanta", "Fanta", "Minuman", 7_000L, 2, 0, 18));
        swalayanItems.add(new GroceryItem("susu_kecil", "Susu Kotak Kecil", "Minuman", 6_000L, 4, 5, 14));
        swalayanItems.add(new GroceryItem("susu_besar", "Susu Kotak Besar", "Minuman", 19_000L, 8, 12, 26));

        swalayanItems.add(new GroceryItem("obat_pegal", "Obat Pereda Pegal", "Obat", 12_000L, 18, 0, 0));
        swalayanItems.add(new GroceryItem("suplemen_stamina", "Suplemen Stamina", "Suplemen", 20_000L, 35, 0, 5));
    }

    private void initGeneralStoreItems() {
        generalStoreItems.clear();

        generalStoreItems.add(new StoreItem("spatula", "Spatula", "Dapur", 35_000L, 2, 2));
        generalStoreItems.add(new StoreItem("peralatan_makan_minum", "Peralatan Makan dan Minum", "Dapur", 95_000L, 3, 4));
        generalStoreItems.add(new StoreItem("wajan", "Wajan", "Dapur", 125_000L, 4, 4));
        generalStoreItems.add(new StoreItem("kipas_angin", "Kipas Angin", "Elektronik", 260_000L, 8, 6));
        generalStoreItems.add(new StoreItem("kompor", "Kompor", "Dapur", 380_000L, 6, 6));
        generalStoreItems.add(new StoreItem("lemari", "Lemari", "Perabot", 1_150_000L, 5, 10));
        generalStoreItems.add(new StoreItem("kasur_bantal_guling", "Kasur, Bantal dan Guling", "Kamar", 1_350_000L, 18, 12));
        generalStoreItems.add(new StoreItem("televisi", "Televisi", "Elektronik", 1_850_000L, 10, 14));
        generalStoreItems.add(new StoreItem("kulkas", "Kulkas", "Elektronik", 2_150_000L, 12, 14));
    }

    private void initShowroomMotors() {
        showroomMotors.clear();

        showroomMotors.add(new Motorcycle("honda_grand", "Honda Grand", "Bebek Klasik", 100, 100, 3.0, 0L, 1, true));
        showroomMotors.add(new Motorcycle("honda_revo_fit", "Honda Revo Fit", "Bebek", 110, 105, 4.0, 18_085_000L, 2, false));
        showroomMotors.add(new Motorcycle("honda_beat", "Honda BeAT", "Matic", 110, 108, 4.2, 19_380_000L, 2, false));
        showroomMotors.add(new Motorcycle("honda_genio", "Honda Genio", "Matic", 110, 110, 4.2, 20_800_000L, 2, false));
        showroomMotors.add(new Motorcycle("honda_supra_x_125", "Honda Supra X 125", "Bebek", 125, 115, 5.6, 21_500_000L, 3, false));
        showroomMotors.add(new Motorcycle("honda_scoopy", "Honda Scoopy", "Matic Retro", 110, 110, 4.2, 23_376_000L, 3, false));
        showroomMotors.add(new Motorcycle("honda_vario_125", "Honda Vario 125", "Matic", 125, 118, 5.5, 24_810_000L, 3, false));
        showroomMotors.add(new Motorcycle("honda_vario_160", "Honda Vario 160", "Matic", 160, 128, 5.5, 28_525_000L, 4, false));
        showroomMotors.add(new Motorcycle("honda_stylo_160", "Honda Stylo 160", "Matic Retro", 160, 126, 5.0, 29_695_000L, 4, false));
        showroomMotors.add(new Motorcycle("honda_pcx_160", "Honda PCX 160", "Matic Besar", 160, 132, 8.1, 35_000_000L, 5, false));
        showroomMotors.add(new Motorcycle("honda_adv_160", "Honda ADV 160", "Matic Adventure", 160, 134, 8.1, 37_890_000L, 5, false));

        showroomMotors.add(new Motorcycle("yamaha_mio_m3", "Yamaha Mio M3", "Matic", 125, 112, 4.2, 18_905_000L, 2, false));
        showroomMotors.add(new Motorcycle("yamaha_gear_125", "Yamaha Gear 125", "Matic", 125, 114, 4.2, 19_495_000L, 2, false));
        showroomMotors.add(new Motorcycle("yamaha_vega_force", "Yamaha Vega Force", "Bebek", 114, 110, 4.0, 19_900_000L, 2, false));
        showroomMotors.add(new Motorcycle("yamaha_jupiter_z1", "Yamaha Jupiter Z1", "Bebek", 114, 116, 4.1, 22_580_000L, 3, false));
    }

    private void initAreas() {
        serviceAreas.clear();

        serviceAreas.add(new Area("Wonokromo", "Surabaya", 12_000, streetsOf("Jl. Ahmad Yani", "Jl. Joyoboyo", "Jl. Wonokromo", "Jl. Darmo Kali")));
        serviceAreas.add(new Area("Tunjungan", "Surabaya", 16_000, streetsOf("Jl. Tunjungan", "Jl. Gubernur Suryo", "Jl. Embong Malang", "Jl. Basuki Rahmat")));
        serviceAreas.add(new Area("Gubeng", "Surabaya", 15_000, streetsOf("Jl. Gubeng Pojok", "Jl. Sumatera", "Jl. Sulawesi", "Jl. Kertajaya")));
        serviceAreas.add(new Area("Tanjung Perak", "Surabaya", 24_000, streetsOf("Jl. Perak Timur", "Jl. Perak Barat", "Jl. Kalimas Baru", "Jl. Tanjung Perak")));
        serviceAreas.add(new Area("Rungkut", "Surabaya", 22_000, streetsOf("Jl. Rungkut Madya", "Jl. Rungkut Industri", "Jl. MERR Kalijudan (Rungkut)", "Jl. Gunung Anyar")));
        serviceAreas.add(new Area("Sukolilo", "Surabaya", 20_000, streetsOf("Jl. Arif Rahman Hakim", "Jl. Keputih Tegal Timur", "Jl. Mulyorejo", "Jl. Gebang Putih")));
        serviceAreas.add(new Area("Wiyung", "Surabaya", 23_000, streetsOf("Jl. Raya Wiyung", "Jl. Menganti", "Jl. Babatan Pantai", "Jl. Karangan")));
        serviceAreas.add(new Area("Kenjeran", "Surabaya", 25_000, streetsOf("Jl. Pantai Kenjeran", "Jl. Kedung Cowek", "Jl. Bulak Banteng", "Jl. Tambak Wedi")));
        serviceAreas.add(new Area("Dukuh Pakis", "Surabaya", 19_000, streetsOf("Jl. HR Muhammad", "Jl. Mayjen Sungkono", "Jl. Dukuh Kupang", "Jl. Kupang Indah")));
        serviceAreas.add(new Area("Gayungan", "Surabaya", 18_000, streetsOf("Jl. Gayungsari Barat", "Jl. Ketintang", "Jl. Pagesangan", "Jl. Kebonsari")));
        serviceAreas.add(new Area("Tegalsari", "Surabaya", 16_000, streetsOf("Jl. Kedungdoro", "Jl. Blauran", "Jl. Panglima Sudirman", "Jl. Urip Sumoharjo")));
        serviceAreas.add(new Area("Genteng", "Surabaya", 15_500, streetsOf("Jl. Genteng Kali", "Jl. Undaan Kulon", "Jl. Praban", "Jl. Kapasari")));
        serviceAreas.add(new Area("Simokerto", "Surabaya", 14_500, streetsOf("Jl. Kapasan", "Jl. Sidoyoso", "Jl. Gembong", "Jl. Tambaksari")));
        serviceAreas.add(new Area("Sawahan", "Surabaya", 15_000, streetsOf("Jl. Arjuno", "Jl. Tidar", "Jl. Banyu Urip", "Jl. Kedung Anyar")));
        serviceAreas.add(new Area("Tambaksari", "Surabaya", 16_500, streetsOf("Jl. Pacar Keling", "Jl. Prof. Dr. Moestopo", "Jl. Karang Menjangan", "Jl. Ploso")));

        serviceAreas.add(new Area("Sidoarjo Kota", "Sidoarjo", 14_000, streetsOf("Jl. Ahmad Yani (Sidoarjo)", "Jl. Pahlawan", "Jl. Gajah Mada", "Jl. Mojopahit")));
        serviceAreas.add(new Area("Waru", "Sidoarjo", 16_000, streetsOf("Jl. Letjen Sutoyo (Medaeng)", "Jl. Brigjen Katamso", "Jl. Berbek Industri", "Jl. Raya Tropodo")));
        serviceAreas.add(new Area("Buduran", "Sidoarjo", 15_500, streetsOf("Jl. Raya Buduran", "Jl. Lingkar Timur", "Jl. Siwalanpanji", "Jl. Entalsewu")));
        serviceAreas.add(new Area("Candi", "Sidoarjo", 16_500, streetsOf("Jl. Raya Candi", "Jl. Sunandar Priyo Sudarmo", "Jl. Bligo", "Jl. Sumokali")));
        serviceAreas.add(new Area("Taman", "Sidoarjo", 17_500, streetsOf("Jl. Raya Trosobo", "Jl. Raya Sepanjang", "Jl. Ngelom", "Jl. Krembangan")));
        serviceAreas.add(new Area("Gedangan", "Sidoarjo", 17_000, streetsOf("Jl. Raya Gedangan", "Jl. Juanda", "Jl. Kragan", "Jl. Ketajen")));
        serviceAreas.add(new Area("Krian", "Sidoarjo", 22_000, streetsOf("Jl. Raya Krian", "Jl. Gubernur Sunandar", "Jl. Basuki Rahmat (Krian)", "Jl. Bypass Krian")));
        serviceAreas.add(new Area("Porong", "Sidoarjo", 23_000, streetsOf("Jl. Raya Porong", "Jl. Bhayangkari", "Jl. Arteri Porong", "Jl. Kebonagung")));
    }

    private void loadState() {
        driverName = prefs.getString(KEY_NAME, "Cak Slamet");
        homeAddress = prefs.getString(KEY_HOME, "Jl. Karah Agung No. 12, Surabaya");
        swalayanName = prefs.getString(KEY_SWALAYAN_NAME, "Swalayan Maju Bersama");
        showroomName = prefs.getString(KEY_SHOWROOM_NAME, "Showroom Motor");
        generalStoreName = prefs.getString(KEY_TOKO_NAME, "Toko Serbaguna Berkah Jaya");
        savingsBalance = Math.max(0L, prefs.getLong(KEY_BALANCE, 50_000L));
        ttsVolumePercent = clamp(prefs.getInt(KEY_TTS_VOL, 80));
        ttsRatePercent = clampRate(prefs.getInt(KEY_TTS_RATE, 100));

        stamina = clamp(prefs.getInt(KEY_STAMINA, 90));
        hunger = clamp(prefs.getInt(KEY_HUNGER, 85));
        thirst = clamp(prefs.getInt(KEY_THIRST, 85));
        love = clamp(prefs.getInt(KEY_LOVE, 75));
        completedTrips = Math.max(0, prefs.getInt(KEY_TRIPS, 0));
        groceryCount = Math.max(0, prefs.getInt(KEY_GROCERIES, 0));
        generalStoreCount = Math.max(0, prefs.getInt(KEY_STORE_COUNT, 0));

        activeMotorId = prefs.getString(KEY_MOTOR_ID, "honda_grand");
        Motorcycle motor = getActiveMotor();
        fuelLiters = Math.max(0.0, Math.min(motor.tankLiters, prefs.getFloat(KEY_FUEL_LITERS, (float) motor.tankLiters)));

        inventory.clear();
        for (GroceryItem item : swalayanItems) {
            int qty = Math.max(0, prefs.getInt("inv_" + item.id, 0));
            inventory.put(item.id, qty);
        }

        storeInventory.clear();
        for (StoreItem item : generalStoreItems) {
            int qty = Math.max(0, prefs.getInt("store_" + item.id, 0));
            storeInventory.put(item.id, qty);
        }
    }

    private void saveState() {
        SharedPreferences.Editor editor = prefs.edit()
                .putString(KEY_NAME, driverName)
                .putString(KEY_HOME, homeAddress)
                .putString(KEY_SWALAYAN_NAME, swalayanName)
                .putString(KEY_SHOWROOM_NAME, showroomName)
                .putString(KEY_TOKO_NAME, generalStoreName)
                .putLong(KEY_BALANCE, Math.max(0L, savingsBalance))
                .putInt(KEY_TTS_VOL, clamp(ttsVolumePercent))
                .putInt(KEY_TTS_RATE, clampRate(ttsRatePercent))
                .putInt(KEY_STAMINA, clamp(stamina))
                .putInt(KEY_HUNGER, clamp(hunger))
                .putInt(KEY_THIRST, clamp(thirst))
                .putInt(KEY_LOVE, clamp(love))
                .putInt(KEY_TRIPS, Math.max(0, completedTrips))
                .putInt(KEY_GROCERIES, Math.max(0, groceryCount))
                .putInt(KEY_STORE_COUNT, Math.max(0, generalStoreCount))
                .putString(KEY_MOTOR_ID, activeMotorId)
                .putFloat(KEY_FUEL_LITERS, (float) fuelLiters);

        for (GroceryItem item : swalayanItems) {
            int qty = inventory.containsKey(item.id) ? inventory.get(item.id) : 0;
            editor.putInt("inv_" + item.id, Math.max(0, qty));
        }

        for (StoreItem item : generalStoreItems) {
            int qty = storeInventory.containsKey(item.id) ? storeInventory.get(item.id) : 0;
            editor.putInt("store_" + item.id, Math.max(0, qty));
        }
        editor.apply();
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
        if (prefs != null) {
            prefs.edit().putString(KEY_MOTOR_ID, activeMotorId).apply();
        }
        return showroomMotors.get(0);
    }

    private long getSellPrice(Motorcycle motor) {
        return Math.round(motor.price * 0.75);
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
            try {
                toneGen.startTone(toneType, 180);
            } catch (RuntimeException ignored) {
            }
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
        tvHeader.setPadding(0, 0, 0, dp(4));
        root.addView(tvHeader);

        tvClock = new TextView(this);
        tvClock.setTextColor(Color.parseColor("#A8E6CF"));
        tvClock.setTextSize(14);
        tvClock.setTypeface(Typeface.MONOSPACE);
        tvClock.setGravity(Gravity.CENTER);
        tvClock.setPadding(0, 0, 0, dp(12));
        root.addView(tvClock);

        tvStats = createCardTextView("#1B2836", "#E8F1F5");
        root.addView(tvStats);

        tvTripStatus = createCardTextView("#16324F", "#A8E6CF");
        root.addView(tvTripStatus);

        btnPickPassenger = createActionButton("Ambil Penumpang (Surabaya & Sidoarjo)", "#2E7D32");
        btnPickPassenger.setOnClickListener(v -> pickPassenger());
        root.addView(btnPickPassenger);

        btnEmergencyGig = createActionButton("Kerja Serabutan Darurat (+Rp15rb)", "#8D6E63");
        btnEmergencyGig.setOnClickListener(v -> doEmergencyGig());
        root.addView(btnEmergencyGig);

        btnSwalayan = createActionButton(swalayanName + " (Belanja)", "#00695C");
        btnSwalayan.setOnClickListener(v -> openSwalayanDialog());
        root.addView(btnSwalayan);

        btnTokoSerbaguna = createActionButton(generalStoreName + " (Belanja)", "#5D4037");
        btnTokoSerbaguna.setOnClickListener(v -> openGeneralStoreDialog());
        root.addView(btnTokoSerbaguna);

        btnShowroom = createActionButton(showroomName + " (Beli & Jual)", "#0277BD");
        btnShowroom.setOnClickListener(v -> openShowroomDialog());
        root.addView(btnShowroom);

        btnSpbu = createActionButton("SPBU (Pertalite Rp10rb / Pertamax Rp15rb)", "#455A64");
        btnSpbu.setOnClickListener(v -> openSpbuDialog());
        root.addView(btnSpbu);

        btnGoHome = createActionButton("Pulang ke Rumah (Tikar & Isi Rumah)", "#6A1B9A");
        btnGoHome.setOnClickListener(v -> goHome());
        root.addView(btnGoHome);

        btnDateLove = createActionButton("Quality Time (-Rp25rb)", "#AD1457");
        btnDateLove.setOnClickListener(v -> boostLove());
        root.addView(btnDateLove);

        btnSettings = createActionButton("Pengaturan (TTS & Nama-Nama)", "#37474F");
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

    private int getInvQty(String id) {
        Integer v = inventory.get(id);
        return v == null ? 0 : Math.max(0, v);
    }

    private int getStoreQty(String id) {
        Integer v = storeInventory.get(id);
        return v == null ? 0 : Math.max(0, v);
    }

    private boolean hasKitchenGear() {
        return getStoreQty("spatula") > 0
                || getStoreQty("peralatan_makan_minum") > 0
                || getStoreQty("wajan") > 0
                || getStoreQty("kompor") > 0;
    }

    private boolean hasBathGear() {
        return getInvQty("sabun_mandi") > 0
                || getInvQty("sampo") > 0
                || getInvQty("sikat_gigi") > 0
                || getInvQty("pasta_gigi") > 0;
    }

    private void doEmergencyGig() {
        if (activeTrip != null) {
            notifyUser("Sedang mengantar penumpang.", ToneGenerator.TONE_PROP_NACK);
            return;
        }
        if (stamina < 10) {
            notifyUser("Stamina terlalu habis. Pulang ke rumah dulu.", ToneGenerator.TONE_PROP_NACK);
            return;
        }
        savingsBalance += EMERGENCY_GIG_PAY;
        stamina = clamp(stamina - 8);
        hunger = clamp(hunger - 5);
        thirst = clamp(thirst - 5);
        saveState();
        refreshUI();
        notifyUser("Selesai kerja serabutan. Dapat " + formatRupiah(EMERGENCY_GIG_PAY) + ".", ToneGenerator.TONE_PROP_BEEP);
    }

    private void openSwalayanDialog() {
        if (!canShowDialog()) return;
        if (activeTrip != null) {
            notifyUser("Sedang mengantar penumpang, selesaikan perjalanan dulu.", ToneGenerator.TONE_PROP_NACK);
            return;
        }

        dismissDialogSafely(swalayanDialog);

        List<String> labels = new ArrayList<>();
        for (GroceryItem item : swalayanItems) {
            int qty = getInvQty(item.id);
            String effect = item.staminaDelta > 0 ? " | Stamina +" + item.staminaDelta + "%" : "";
            labels.add("[" + item.category + "] " + item.name + " - " + formatRupiah(item.price)
                    + " (Stok rumah: " + qty + effect + ")");
        }

        swalayanDialog = new AlertDialog.Builder(this)
                .setTitle(swalayanName + " | Saldo " + formatRupiah(savingsBalance))
                .setItems(labels.toArray(new String[0]), (dialog, which) -> {
                    GroceryItem chosen = swalayanItems.get(which);
                    if (savingsBalance < chosen.price) {
                        notifyUser(
                                "Saldo tabungan tidak cukup untuk membeli " + chosen.name + ".",
                                ToneGenerator.TONE_PROP_NACK
                        );
                        openSwalayanDialog();
                        return;
                    }

                    savingsBalance -= chosen.price;
                    inventory.put(chosen.id, getInvQty(chosen.id) + 1);
                    groceryCount++;

                    if (chosen.staminaDelta > 0) stamina = clamp(stamina + chosen.staminaDelta);
                    if (chosen.hungerDelta > 0) hunger = clamp(hunger + chosen.hungerDelta);
                    if (chosen.thirstDelta > 0) thirst = clamp(thirst + chosen.thirstDelta);

                    saveState();
                    refreshUI();

                    String bonusMsg = chosen.staminaDelta > 0
                            ? " Stamina bertambah " + chosen.staminaDelta + " persen."
                            : "";
                    notifyUser(
                            "Membeli " + chosen.name + " di " + swalayanName + " seharga "
                                    + formatRupiah(chosen.price) + "." + bonusMsg,
                            ToneGenerator.TONE_PROP_BEEP
                    );
                    openSwalayanDialog();
                })
                .setNegativeButton("Selesai / Tutup", (dialog, which) -> swalayanDialog = null)
                .create();

        swalayanDialog.show();
    }

    private void openGeneralStoreDialog() {
        if (!canShowDialog()) return;
        if (activeTrip != null) {
            notifyUser("Sedang mengantar penumpang, selesaikan perjalanan dulu.", ToneGenerator.TONE_PROP_NACK);
            return;
        }

        dismissDialogSafely(generalStoreDialog);

        List<String> labels = new ArrayList<>();
        for (StoreItem item : generalStoreItems) {
            int qty = getStoreQty(item.id);
            labels.add("[" + item.category + "] " + item.name + " - " + formatRupiah(item.price)
                    + " (Dimiliki: " + qty + ")");
        }

        generalStoreDialog = new AlertDialog.Builder(this)
                .setTitle(generalStoreName + " | Saldo " + formatRupiah(savingsBalance))
                .setItems(labels.toArray(new String[0]), (dialog, which) -> {
                    StoreItem chosen = generalStoreItems.get(which);
                    if (savingsBalance < chosen.price) {
                        notifyUser(
                                "Saldo tabungan tidak cukup untuk membeli " + chosen.name + " di " + generalStoreName + ".",
                                ToneGenerator.TONE_PROP_NACK
                        );
                        openGeneralStoreDialog();
                        return;
                    }

                    savingsBalance -= chosen.price;
                    storeInventory.put(chosen.id, getStoreQty(chosen.id) + 1);
                    generalStoreCount++;

                    stamina = clamp(stamina + chosen.staminaBonus);
                    love = clamp(love + chosen.loveBonus);

                    saveState();
                    refreshUI();

                    notifyUser(
                            "Membeli " + chosen.name + " di " + generalStoreName + " seharga "
                                    + formatRupiah(chosen.price) + ".",
                            ToneGenerator.TONE_PROP_BEEP
                    );
                    openGeneralStoreDialog();
                })
                .setNegativeButton("Selesai / Tutup", (dialog, which) -> generalStoreDialog = null)
                .create();

        generalStoreDialog.show();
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
            notifyUser("Penumpang masih dalam perjalanan ke " + activeTrip.dropoffStreet + ", " + activeTrip.dropoffArea + ".", ToneGenerator.TONE_PROP_NACK);
            return;
        }

        Motorcycle motor = getActiveMotor();
        if (fuelLiters < 0.35) {
            notifyUser("Bensin hampir habis. Mampir ke SPBU dulu sebelum ambil penumpang.", ToneGenerator.TONE_PROP_NACK);
            return;
        }

        if (stamina < 15) {
            notifyUser("Stamina terlalu rendah untuk menarik penumpang. Pulang ke rumah atau beli suplemen di " + swalayanName + ".", ToneGenerator.TONE_PROP_NACK);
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
        Trip finishedTrip = activeTrip;
        if (finishedTrip == null) return;
        activeTrip = null;

        int oldLevel = getDriverLevel();
        completedTrips++;
        int newLevel = getDriverLevel();

        long earned = finishedTrip.fare + finishedTrip.jamBonus;
        savingsBalance += earned;

        int extraStamina = finishedTrip.trafficJam ? 6 : 0;
        stamina = clamp(stamina - finishedTrip.distanceCost - extraStamina);
        hunger = clamp(hunger - (finishedTrip.distanceCost / 2 + 4));
        thirst = clamp(thirst - (finishedTrip.distanceCost / 2 + 6));
        fuelLiters = Math.max(0.0, fuelLiters - finishedTrip.fuelCostLiters);
        love = clamp(love - 3);

        saveState();
        refreshUI();

        String jamInfo = finishedTrip.trafficJam ? " termasuk bonus macet," : "";
        String levelInfo = newLevel > oldLevel
                ? " Selamat, naik ke level " + newLevel + "! Sekarang bisa beli motor baru di " + showroomName + "."
                : "";
        notifyUser(
                "Sampai di " + finishedTrip.dropoffStreet + ", " + finishedTrip.dropoffArea
                        + ". Penumpang turun dan otomatis membayar "
                        + formatRupiah(earned) + jamInfo + " masuk ke tabungan." + levelInfo,
                ToneGenerator.TONE_PROP_BEEP2
        );
    }

    private void openShowroomDialog() {
        if (!canShowDialog()) return;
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
        builder.setTitle(showroomName + " (Lv." + driverLevel + " | Saldo " + formatRupiah(savingsBalance) + ")");

        builder.setItems(labels.toArray(new String[0]), (dialog, which) -> {
            Motorcycle chosen = options.get(which);
            if (chosen.id.equals(currentMotor.id)) {
                toast("Motor ini sedang dipakai.");
                return;
            }
            if (driverLevel < chosen.minLevelToBuy) {
                notifyUser("Level belum cukup. Butuh level " + chosen.minLevelToBuy + " untuk membeli " + chosen.name + ".", ToneGenerator.TONE_PROP_NACK);
                return;
            }
            if (savingsBalance < chosen.price) {
                notifyUser("Saldo tabungan tidak cukup untuk membeli " + chosen.name + ".", ToneGenerator.TONE_PROP_NACK);
                return;
            }

            savingsBalance -= chosen.price;
            activeMotorId = chosen.id;
            fuelLiters = chosen.tankLiters;
            saveState();
            refreshUI();
            notifyUser("Selamat, membeli " + chosen.name + " seharga " + formatRupiah(chosen.price) + ".", ToneGenerator.TONE_PROP_ACK);
        });

        if (!currentMotor.starterBike && currentMotor.price > 0L) {
            long sellPrice = getSellPrice(currentMotor);
            builder.setNeutralButton("Jual " + currentMotor.name + " (" + formatRupiah(sellPrice) + ")", (dialog, which) -> {
                if (!canShowDialog()) return;
                new AlertDialog.Builder(this)
                        .setTitle("Konfirmasi Jual Motor")
                        .setMessage("Jual " + currentMotor.name + " seharga " + formatRupiah(sellPrice) + " dan kembali memakai Honda Grand?")
                        .setPositiveButton("Ya, Jual", (d, w) -> {
                            savingsBalance += sellPrice;
                            activeMotorId = "honda_grand";
                            Motorcycle starter = getActiveMotor();
                            fuelLiters = starter.tankLiters;
                            saveState();
                            refreshUI();
                            notifyUser(currentMotor.name + " terjual ke " + showroomName + " seharga " + formatRupiah(sellPrice) + ". Kembali memakai Honda Grand.", ToneGenerator.TONE_PROP_BEEP2);
                        })
                        .setNegativeButton("Batal", null)
                        .show();
            });
        }

        builder.setNegativeButton("Tutup", null);
        builder.show();
    }

    private void openSpbuDialog() {
        if (!canShowDialog()) return;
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

        int maxSelectableLiters = Math.max(1, Math.min(8, (int) Math.ceil(needed)));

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
        seekLiters.setMax(maxSelectableLiters - 1);
        seekLiters.setProgress(0);
        container.addView(seekLiters);

        Runnable updateSummary = () -> {
            String name = fuelNames[selectedFuelIdx[0]];
            long unitPrice = fuelPrices[selectedFuelIdx[0]];
            long totalCost = unitPrice * selectedLiters[0];
            double projectedFuel = Math.min(motor.tankLiters, fuelLiters + selectedLiters[0]);
            String bonus = selectedFuelIdx[0] == 1 ? " | Bonus stamina +" + (selectedLiters[0] * 2) + "%" : "";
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
                        notifyUser("Saldo tabungan tidak cukup untuk mengisi " + selectedLiters[0] + " liter " + name + ".", ToneGenerator.TONE_PROP_NACK);
                        return;
                    }

                    savingsBalance -= totalCost;
                    fuelLiters = Math.min(motor.tankLiters, fuelLiters + selectedLiters[0]);
                    if (selectedFuelIdx[0] == 1) {
                        stamina = clamp(stamina + (selectedLiters[0] * 2));
                    }

                    saveState();
                    refreshUI();
                    notifyUser("Isi " + name + " " + selectedLiters[0] + " liter, total " + formatRupiah(totalCost) + ". BBM sekarang " + formatLiters(fuelLiters) + ".", ToneGenerator.TONE_PROP_BEEP);
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private String buildHomeStatusText() {
        boolean hasKitchen = hasKitchenGear();
        boolean hasBath = hasBathGear();
        int ownedAppliances = 0;
        for (StoreItem item : generalStoreItems) {
            ownedAppliances += getStoreQty(item.id);
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Alamat: ").append(homeAddress).append("\n");
        sb.append("Stamina: ").append(stamina).append("% | Lapar: ").append(hunger)
                .append("% | Haus: ").append(thirst).append("% | Cinta: ").append(love).append("%\n\n");
        sb.append("Isi Rumah Saat Ini:\n");
        sb.append("• Tidur: Tikar saja (bawaan)\n");
        sb.append("• Dapur: ").append(hasKitchen ? "Ada peralatan masak" : "KOSONG (beli di " + generalStoreName + ")").append("\n");
        sb.append("• Mandi: ").append(hasBath ? "Ada perlengkapan mandi" : "KOSONG (beli di " + swalayanName + ")").append("\n");
        sb.append("• Perabot/Elektronik: ").append(ownedAppliances).append(" item\n");

        if (!hasKitchen || !hasBath) {
            sb.append("\nCatatan: Rumah masih polos. Belanja dulu agar istirahat, masak, dan mandi lebih maksimal.");
        }
        return sb.toString();
    }

    private void rebuildFoodList(List<GroceryItem> usableFood, List<String> foodLabels) {
        usableFood.clear();
        foodLabels.clear();
        for (GroceryItem item : swalayanItems) {
            int qty = getInvQty(item.id);
            if (qty > 0 && (item.staminaDelta > 0 || item.hungerDelta > 0 || item.thirstDelta > 0)) {
                usableFood.add(item);
                foodLabels.add(item.name + " (Stok: " + qty + " | +" + item.hungerDelta + "% lpr, +"
                        + item.thirstDelta + "% aus, +" + item.staminaDelta + "% sta)");
            }
        }
    }

    private void goHome() {
        if (!canShowDialog()) return;
        if (activeTrip != null) {
            notifyUser("Tunggu penumpang sampai tujuan dulu sebelum pulang.", ToneGenerator.TONE_PROP_NACK);
            return;
        }

        dismissDialogSafely(homeDialog);

        boolean hasKitchen = hasKitchenGear();
        int ownedAppliances = 0;
        for (StoreItem item : generalStoreItems) {
            ownedAppliances += getStoreQty(item.id);
        }
        final int applianceBonus = Math.min(20, ownedAppliances * 2);

        ScrollView scroll = new ScrollView(this);
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        container.setPadding(p, p, p, p);

        final TextView tvRoom = new TextView(this);
        tvRoom.setText(buildHomeStatusText());
        container.addView(tvRoom);

        final TextView tvActivityLog = new TextView(this);
        tvActivityLog.setTextColor(Color.parseColor("#2E7D32"));
        tvActivityLog.setPadding(0, dp(8), 0, dp(8));
        tvActivityLog.setText("Belum ada aktivitas di rumah.");
        container.addView(tvActivityLog);

        Button btnSleepMat = new Button(this);
        btnSleepMat.setText("Tidur di Tikar (Tetap di Rumah)");
        btnSleepMat.setAllCaps(false);
        container.addView(btnSleepMat);

        final Button btnBath = new Button(this);
        boolean hasBath = hasBathGear();
        btnBath.setText(hasBath ? "Mandi di Rumah (Tetap di Rumah)" : "Mandi (Belum Punya Perlengkapan Mandi)");
        btnBath.setAllCaps(false);
        btnBath.setEnabled(hasBath);
        container.addView(btnBath);

        final List<GroceryItem> usableFood = new ArrayList<>();
        final List<String> foodLabels = new ArrayList<>();
        rebuildFoodList(usableFood, foodLabels);

        final Button btnEat = new Button(this);
        btnEat.setText(usableFood.isEmpty()
                ? "Makan / Masak (Stok Makanan Kosong)"
                : (hasKitchen ? "Masak & Makan di Rumah (" + usableFood.size() + " stok)" : "Makan Darurat Tanpa Dapur (" + usableFood.size() + " stok)"));
        btnEat.setAllCaps(false);
        btnEat.setEnabled(!usableFood.isEmpty());
        container.addView(btnEat);

        scroll.addView(container);

        homeDialog = new AlertDialog.Builder(this)
                .setTitle("Di Dalam Rumah (" + driverName + ")")
                .setView(scroll)
                .setNegativeButton("Keluar Rumah", (dialog, which) -> {
                    homeDialog = null;
                    notifyUser("Keluar dari rumah di " + homeAddress + ".", ToneGenerator.TONE_PROP_BEEP);
                })
                .create();

        btnSleepMat.setOnClickListener(v -> {
            int staGain = 25 + (applianceBonus / 2);
            int loveGain = 5 + (applianceBonus / 4);
            stamina = clamp(stamina + staGain);
            hunger = clamp(hunger - 5);
            thirst = clamp(thirst - 5);
            love = clamp(love + loveGain);
            saveState();
            refreshUI();

            String msg = "Tidur di tikar di " + homeAddress + ". Stamina +" + staGain + "%.";
            tvRoom.setText(buildHomeStatusText());
            tvActivityLog.setText("Terakhir: " + msg);
            notifyUser(msg, ToneGenerator.TONE_PROP_ACK);
        });

        btnBath.setOnClickListener(v -> {
            String[] bathIds = {"sabun_mandi", "sampo", "sikat_gigi", "pasta_gigi"};
            String usedName = null;
            for (String id : bathIds) {
                int q = getInvQty(id);
                if (q > 0) {
                    inventory.put(id, q - 1);
                    for (GroceryItem gi : swalayanItems) {
                        if (gi.id.equals(id)) {
                            usedName = gi.name;
                            break;
                        }
                    }
                    break;
                }
            }
            stamina = clamp(stamina + 18 + (applianceBonus / 2));
            love = clamp(love + 8);
            saveState();
            refreshUI();

            String msg = "Mandi menggunakan " + (usedName != null ? usedName : "perlengkapan mandi") + ". Badan terasa segar.";
            boolean stillHasBath = hasBathGear();
            btnBath.setEnabled(stillHasBath);
            btnBath.setText(stillHasBath ? "Mandi di Rumah (Tetap di Rumah)" : "Mandi (Stok Mandi Habis)");
            tvRoom.setText(buildHomeStatusText());
            tvActivityLog.setText("Terakhir: " + msg);
            notifyUser(msg, ToneGenerator.TONE_PROP_ACK);
        });

        btnEat.setOnClickListener(v -> {
            if (!canShowDialog()) return;
            rebuildFoodList(usableFood, foodLabels);
            if (usableFood.isEmpty()) return;

            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, foodLabels);
            AlertDialog foodDialog = new AlertDialog.Builder(this)
                    .setTitle(hasKitchen ? "Pilih Makanan untuk Dimasak" : "Pilih Bekal (Tanpa Dapur)")
                    .setAdapter(adapter, (d, which) -> {
                        if (which < 0 || which >= usableFood.size()) return;
                        GroceryItem item = usableFood.get(which);
                        int curQty = getInvQty(item.id);
                        if (curQty <= 0) return;
                        inventory.put(item.id, curQty - 1);

                        int kitchenBonus = hasKitchen ? 10 : 0;
                        stamina = clamp(stamina + item.staminaDelta + kitchenBonus + (applianceBonus / 2));
                        hunger = clamp(hunger + item.hungerDelta + (hasKitchen ? 8 : 0));
                        thirst = clamp(thirst + item.thirstDelta);
                        love = clamp(love + (hasKitchen ? 6 : 2));
                        saveState();
                        refreshUI();

                        String msg = (hasKitchen ? "Memasak dan menikmati " : "Menikmati bekal ") + item.name + " di rumah.";
                        tvRoom.setText(buildHomeStatusText());
                        tvActivityLog.setText("Terakhir: " + msg);
                        notifyUser(msg, ToneGenerator.TONE_PROP_ACK);

                        rebuildFoodList(usableFood, foodLabels);
                        adapter.notifyDataSetChanged();
                        btnEat.setEnabled(!usableFood.isEmpty());
                        btnEat.setText(usableFood.isEmpty()
                                ? "Makan / Masak (Stok Makanan Kosong)"
                                : (hasKitchen ? "Masak & Makan di Rumah (" + usableFood.size() + " stok)" : "Makan Darurat Tanpa Dapur (" + usableFood.size() + " stok)"));
                    })
                    .setNegativeButton("Kembali ke Ruang Rumah", null)
                    .create();
            foodDialog.show();
        });

        String ttsIntro = "Masuk ke rumah di " + homeAddress + ". Hanya ada tikar untuk tidur.";
        if (!hasKitchen) ttsIntro += " Peralatan dapur belum ada.";
        if (!hasBathGear()) ttsIntro += " Peralatan mandi belum ada.";
        speak(ttsIntro);

        homeDialog.show();
    }

    private void boostLove() {
        if (activeTrip != null) {
            notifyUser("Sedang mengantar penumpang, selesaikan perjalanan dulu.", ToneGenerator.TONE_PROP_NACK);
            return;
        }
        if (savingsBalance < COST_LOVE) {
            notifyUser("Saldo tabungan tidak cukup.", ToneGenerator.TONE_PROP_NACK);
            return;
        }
        savingsBalance -= COST_LOVE;
        love = clamp(love + 35);
        saveState();
        refreshUI();
        playTone(ToneGenerator.TONE_PROP_BEEP);
        speak("Waktu luang bersama keluarga membuat hati lebih hangat.");
    }

    private void openSettingsDialog() {
        if (!canShowDialog()) return;
        if (activeTrip != null) {
            toast("Pengaturan bisa dibuka setelah penumpang turun.");
            return;
        }

        final int[] tempVolume = {ttsVolumePercent};
        final int[] tempRate = {ttsRatePercent};

        ScrollView scroll = new ScrollView(this);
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

        TextView lblSwalayan = new TextView(this);
        lblSwalayan.setText("Nama Swalayan:");
        lblSwalayan.setPadding(0, dp(10), 0, 0);
        container.addView(lblSwalayan);

        final EditText etSwalayan = new EditText(this);
        etSwalayan.setText(swalayanName);
        etSwalayan.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        container.addView(etSwalayan);

        TextView lblShowroom = new TextView(this);
        lblShowroom.setText("Nama Showroom Motor:");
        lblShowroom.setPadding(0, dp(10), 0, 0);
        container.addView(lblShowroom);

        final EditText etShowroom = new EditText(this);
        etShowroom.setText(showroomName);
        etShowroom.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        container.addView(etShowroom);

        TextView lblStore = new TextView(this);
        lblStore.setText("Nama Toko Serbaguna:");
        lblStore.setPadding(0, dp(10), 0, 0);
        container.addView(lblStore);

        final EditText etStore = new EditText(this);
        etStore.setText(generalStoreName);
        etStore.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        container.addView(etStore);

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

        scroll.addView(container);

        new AlertDialog.Builder(this)
                .setTitle("Pengaturan OS_Ojek Surabaya & Sidoarjo")
                .setView(scroll)
                .setPositiveButton("Simpan", (dialog, which) -> {
                    String newName = etName.getText().toString().trim();
                    String newHome = etHome.getText().toString().trim();
                    String newSwalayan = etSwalayan.getText().toString().trim();
                    String newShowroom = etShowroom.getText().toString().trim();
                    String newStore = etStore.getText().toString().trim();

                    if (!newName.isEmpty()) driverName = newName;
                    if (!newHome.isEmpty()) homeAddress = newHome;
                    if (!newSwalayan.isEmpty()) swalayanName = newSwalayan;
                    if (!newShowroom.isEmpty()) showroomName = newShowroom;
                    if (!newStore.isEmpty()) generalStoreName = newStore;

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
        btnSwalayan.setText(swalayanName + " (Belanja)");
        btnTokoSerbaguna.setText(generalStoreName + " (Belanja)");
        btnShowroom.setText(showroomName + " (Beli & Jual)");

        String stats = "Driver: " + driverName + " | Lv." + level + " (" + completedTrips + " trip, next " + getNextLevelInfo() + ")\n"
                + "Motor: " + motor.name + " (" + motor.cc + " cc, " + motor.maxSpeedKmh + " km/j)\n"
                + "BBM: " + formatLiters(fuelLiters) + " / " + formatLiters(motor.tankLiters) + "\n"
                + "Rumah: " + homeAddress + " (Tikar" + (hasKitchenGear() ? " + Dapur" : "") + (hasBathGear() ? " + Mandi" : "") + ")\n"
                + "Tabungan: " + formatRupiah(savingsBalance) + " | " + swalayanName + ": " + groceryCount + " | " + generalStoreName + ": " + generalStoreCount + "\n"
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
        btnEmergencyGig.setEnabled(canCare && stamina >= 10);
        btnSwalayan.setEnabled(canCare && savingsBalance >= 4_000L);
        btnTokoSerbaguna.setEnabled(canCare && savingsBalance >= 35_000L);
        btnShowroom.setEnabled(canCare);
        btnSpbu.setEnabled(canCare && fuelLiters < motor.tankLiters - 0.05 && savingsBalance >= PRICE_PERTALITE_PER_LITER);
        btnGoHome.setEnabled(canCare);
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
        nf.setMaximumFractionDigits(0);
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
        cancelClockUpdates();
        cancelAutoTripSimulation();
        dismissDialogSafely(swalayanDialog);
        swalayanDialog = null;
        dismissDialogSafely(generalStoreDialog);
        generalStoreDialog = null;
        dismissDialogSafely(homeDialog);
        homeDialog = null;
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
