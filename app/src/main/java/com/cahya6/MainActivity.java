package com.cahya6;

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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TimeZone;

public class MainActivity extends AppCompatActivity {

    // =========================================================================
    // Konstanta Penyimpanan & Konfigurasi
    // =========================================================================

    private static final String PREFS_NAME = "os_ojek_surabaya_prefs";
    private static final String KEY_NAME = "driver_name";
    private static final String KEY_HOME = "home_address";
    private static final String KEY_SWALAYAN_NAME = "swalayan_name";
    private static final String KEY_SHOWROOM_NAME = "showroom_name";
    private static final String KEY_TOKO_NAME = "general_store_name";
    private static final String KEY_WARUNG_NAME = "warung_name";
    private static final String KEY_BALANCE = "savings_balance";
    private static final String KEY_TTS_VOL = "tts_volume";
    private static final String KEY_TTS_RATE = "tts_rate_percent";
    private static final String KEY_TTS_MODE = "tts_speech_mode";
    private static final String KEY_STAMINA = "stamina";
    private static final String KEY_HUNGER = "hunger";
    private static final String KEY_THIRST = "thirst";

    private static final String KEY_GF_NAME = "girlfriend_name";
    private static final String KEY_GF_LOVE = "girlfriend_love";
    private static final String KEY_GF_TRIPS_SINCE_VISIT = "gf_trips_since_visit";
    private static final String KEY_WIFE_NAME = "wife_name";
    private static final String KEY_WIFE_LOVE = "wife_love";
    private static final String KEY_WIFE_TRIPS_SINCE_VISIT = "wife_trips_since_visit";

    private static final String KEY_BATH_USES = "bath_uses_left";
    private static final String KEY_TRIPS = "completed_trips";
    private static final String KEY_MOTOR_ID = "active_motor_id";
    private static final String KEY_FUEL_LITERS = "fuel_liters";
    private static final String KEY_GROCERIES = "grocery_count";
    private static final String KEY_STORE_COUNT = "general_store_count";
    private static final String KEY_WARUNG_COUNT = "warung_count";
    private static final String KEY_BACKPACK_COUNT = "backpack_count";
    private static final String KEY_BACKPACK_CAP = "backpack_capacity";
    private static final String KEY_BASKET_COUNT = "basket_count";
    private static final String KEY_BASKET_STORE_COUNT = "basket_store_count";
    private static final String KEY_BASKET_CAP = "basket_capacity";
    private static final String KEY_FRIDGE_COUNT = "fridge_count";

    private static final String KEY_ROOM_KITCHEN_COUNT = "room_kitchen_count";
    private static final String KEY_ROOM_BEDROOM_COUNT = "room_bedroom_count";
    private static final String KEY_ROOM_TV_COUNT = "room_tv_count";
    private static final String KEY_ROOM_BATH_COUNT = "room_bath_count";

    private static final String TTS_MODE_DEFAULT = "default";
    private static final String TTS_MODE_SYSTEM = "system";

    private static final String CAT_SWALAYAN_DAPUR = "Kebutuhan Dapur";
    private static final String CAT_SWALAYAN_MANDI = "Kebutuhan Mandi";
    private static final String CAT_SWALAYAN_CAMILAN = "Camilan";
    private static final String CAT_SWALAYAN_MINUM_ES = "Minuman dan Es Krim";
    private static final String CAT_SWALAYAN_OBAT = "Obat-obatan Plus Stamina";

    private static final String CAT_TOKO_TAS = "Tas & Keranjang (10-100)";
    private static final String CAT_TOKO_RUMAH = "Peralatan Rumah Tangga";
    private static final String CAT_TOKO_ELEKTRONIK = "Elektronik Rumah";

    private static final String CAT_WARUNG_MAKANAN = "Makanan Khas Jawa Timur";
    private static final String CAT_WARUNG_MINUMAN = "Minuman Khas Jawa Timur";

    private static final String BRAND_HONDA = "Honda";
    private static final String BRAND_YAMAHA = "Yamaha";
    private static final String BRAND_SUZUKI = "Suzuki";
    private static final String BRAND_KAWASAKI = "Kawasaki";

    private static final String STARTER_MOTOR_ID = "honda_grand";
    private static final int DEFAULT_CAPACITY = 10;
    private static final int MAX_CAPACITY = 100;
    private static final int MIN_LOVE_RELATIONSHIP = 25;
    private static final int MAX_LOVE_RELATIONSHIP = 1000;
    private static final int BATH_MAX_USES_PER_ITEM = 10;

    private static final int MAX_TTS_VOLUME = 200;
    private static final int MIN_TTS_RATE = 50;
    private static final int MAX_TTS_RATE = 250;

    private static final long INITIAL_BALANCE = 500_000L;
    private static final long COST_VISIT_WIFE = 25_000L;
    private static final long PRICE_PERTALITE_PER_LITER = 10_000L;
    private static final long PRICE_PERTAMAX_PER_LITER = 15_000L;
    private static final long EMERGENCY_GIG_PAY = 15_000L;

    // =========================================================================
    // Model Data
    // =========================================================================

    private static class Motorcycle {
        final String id, brand, name, category;
        final int cc, maxSpeedKmh, minLevelToBuy;
        final double tankLiters;
        final long price;
        final boolean starterBike;

        Motorcycle(String id, String brand, String name, String category, int cc, int maxSpeedKmh,
                   double tankLiters, long price, int minLevelToBuy, boolean starterBike) {
            this.id = id;
            this.brand = brand;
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
        final String id, name, category;
        final long price;
        final int staminaDelta, hungerDelta, thirstDelta;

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
        final String id, name, category;
        final long price;
        final int staminaBonus, loveBonus, sleepBonus, cookBonus;
        final int backpackCapUpgrade, basketCapUpgrade;

        StoreItem(String id, String name, String category, long price,
                  int staminaBonus, int loveBonus, int sleepBonus, int cookBonus) {
            this(id, name, category, price, staminaBonus, loveBonus, sleepBonus, cookBonus, 0, 0);
        }

        StoreItem(String id, String name, String category, long price,
                  int staminaBonus, int loveBonus, int sleepBonus, int cookBonus,
                  int backpackCapUpgrade, int basketCapUpgrade) {
            this.id = id;
            this.name = name;
            this.category = category;
            this.price = price;
            this.staminaBonus = staminaBonus;
            this.loveBonus = loveBonus;
            this.sleepBonus = sleepBonus;
            this.cookBonus = cookBonus;
            this.backpackCapUpgrade = backpackCapUpgrade;
            this.basketCapUpgrade = basketCapUpgrade;
        }
    }

    private static class Trip {
        final String passengerName, passengerGender, passengerProfile;
        final String pickupArea, pickupStreet, dropoffArea, dropoffStreet;
        final long fare, jamBonus;
        final int distanceCost, durationSeconds;
        final double fuelCostLiters;
        final boolean trafficJam, femalePassenger;
        int remainingSeconds;

        Trip(String passengerName, String passengerGender, boolean femalePassenger,
             String passengerProfile, String pickupArea, String pickupStreet,
             String dropoffArea, String dropoffStreet, long fare, int distanceCost,
             double fuelCostLiters, boolean trafficJam, long jamBonus, int durationSeconds) {
            this.passengerName = passengerName;
            this.passengerGender = passengerGender;
            this.femalePassenger = femalePassenger;
            this.passengerProfile = passengerProfile;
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
        final String name, region;
        final long baseFare;
        final List<String> streets;

        Area(String name, String region, long baseFare, List<String> streets) {
            this.name = name;
            this.region = region;
            this.baseFare = baseFare;
            this.streets = streets;
        }
    }

    // =========================================================================
    // State Aplikasi & Komponen
    // =========================================================================

    private SharedPreferences prefs;
    private AudioManager audioManager;
    private TextToSpeech tts;
    private ToneGenerator toneGen;
    private boolean ttsReady = false;
    private boolean welcomeSpoken = false;

    private final Handler sfxHandler = new Handler(Looper.getMainLooper());
    private final Handler tripHandler = new Handler(Looper.getMainLooper());
    private final Handler clockHandler = new Handler(Looper.getMainLooper());
    private Runnable tripRunnable;
    private Runnable clockRunnable;

    private String driverName, homeAddress, swalayanName, showroomName, generalStoreName, warungName;

    // Status terpisah: Pacar (di luar, gratis dikunjungi) & Istri (di dalam rumah, Rp25.000)
    private String girlfriendName = "";
    private int girlfriendLove = 0;
    private int gfTripsSinceVisit = 0;

    private String wifeName = "";
    private int wifeLove = 0;
    private int wifeTripsSinceVisit = 0;

    private int bathUsesLeft = 0;

    private long savingsBalance;
    private int ttsVolumePercent, ttsRatePercent;
    private String ttsSpeechMode;

    private int stamina, hunger, thirst, completedTrips, groceryCount, generalStoreCount, warungCount;
    private int backpackCapacity = DEFAULT_CAPACITY;
    private int basketCapacity = DEFAULT_CAPACITY;
    private String activeMotorId;
    private double fuelLiters;

    private Trip activeTrip;
    private AlertDialog swalayanDialog, generalStoreDialog, warungDialog, showroomDialog, spbuDialog;
    private AlertDialog homeDialog, backpackDialog, basketDialog, settingsDialog;

    private final List<Area> serviceAreas = new ArrayList<>();
    private final List<Motorcycle> showroomMotors = new ArrayList<>();
    private final List<GroceryItem> swalayanItems = new ArrayList<>();
    private final List<StoreItem> generalStoreItems = new ArrayList<>();
    private final List<GroceryItem> warungItems = new ArrayList<>();
    private final Map<String, Integer> inventory = new HashMap<>();
    private final Map<String, Integer> storeInventory = new HashMap<>();
    private final List<String> backpackItems = new ArrayList<>();
    private final List<String> basketItems = new ArrayList<>();
    private final List<String> basketStoreItems = new ArrayList<>();
    private final List<String> fridgeItems = new ArrayList<>();

    private final List<String> roomKitchenItems = new ArrayList<>();
    private final List<String> roomBedroomItems = new ArrayList<>();
    private final List<String> roomTvItems = new ArrayList<>();
    private final List<String> roomBathItems = new ArrayList<>();

    private final Random random = new Random();
    private final Locale localeId = Locale.forLanguageTag("id-ID");
    private final NumberFormat rupiahFormat = NumberFormat.getCurrencyInstance(localeId);

    private TextView tvHeader, tvClock, tvBalance, tvStats, tvTripStatus;
    private Button btnPickPassenger, btnEmergencyGig, btnBackpack, btnBasket;
    private Button btnSwalayan, btnTokoSerbaguna, btnWarung, btnShowroom, btnSpbu;
    private Button btnGoHome, btnVisitGf, btnVisitWife, btnSettings;

    // =========================================================================
    // Siklus Hidup Activity
    // =========================================================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        audioManager = (AudioManager) getSystemService(AUDIO_SERVICE);
        setVolumeControlStream(AudioManager.STREAM_MUSIC);
        rupiahFormat.setMaximumFractionDigits(0);

        initAreas();
        initShowroomMotors();
        initSwalayanItems();
        initGeneralStoreItems();
        initWarungItems();

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        loadState();

        applyMediaVolumeBoost(ttsVolumePercent);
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
    protected void onPause() {
        saveState();
        super.onPause();
    }

    @Override
    protected void onStop() {
        saveState();
        cancelClockUpdates();
        cancelAutoTripSimulation();
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        saveState();
        sfxHandler.removeCallbacksAndMessages(null);
        cancelClockUpdates();
        cancelAutoTripSimulation();
        dismissAllDialogs();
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

    // =========================================================================
    // Inisialisasi Katalog Data
    // =========================================================================

    private List<String> streetsOf(String... names) {
        List<String> list = new ArrayList<>();
        for (String s : names) list.add(s);
        return list;
    }

    private void initWarungItems() {
        warungItems.clear();
        warungItems.add(new GroceryItem("w_rawon", "Rawon Surabaya", CAT_WARUNG_MAKANAN, 22_000L, 18, 36, 8));
        warungItems.add(new GroceryItem("w_rujak_cingur", "Rujak Cingur", CAT_WARUNG_MAKANAN, 20_000L, 14, 30, 6));
        warungItems.add(new GroceryItem("w_lontong_balap", "Lontong Balap", CAT_WARUNG_MAKANAN, 16_000L, 12, 28, 6));
        warungItems.add(new GroceryItem("w_tahu_tek", "Tahu Tek Surabaya", CAT_WARUNG_MAKANAN, 15_000L, 12, 26, 4));
        warungItems.add(new GroceryItem("w_sate_klopo", "Sate Klopo Ondomohen", CAT_WARUNG_MAKANAN, 24_000L, 16, 32, 4));
        warungItems.add(new GroceryItem("w_pecel_madiun", "Nasi Pecel Madiun", CAT_WARUNG_MAKANAN, 15_000L, 14, 30, 4));
        warungItems.add(new GroceryItem("w_pecel_telur_dadar", "Nasi Pecel Lauk Telur Dadar", CAT_WARUNG_MAKANAN, 18_000L, 16, 34, 4));
        warungItems.add(new GroceryItem("w_nasi_goreng_jawa", "Nasi Goreng Jawa", CAT_WARUNG_MAKANAN, 17_000L, 15, 32, 4));
        warungItems.add(new GroceryItem("w_bakso_malang", "Bakso Malang", CAT_WARUNG_MAKANAN, 19_000L, 16, 32, 10));
        warungItems.add(new GroceryItem("w_nasi_kari_ayam", "Nasi Kari Ayam", CAT_WARUNG_MAKANAN, 21_000L, 17, 35, 6));
        warungItems.add(new GroceryItem("w_nasi_bali_telur", "Nasi Bali Telur", CAT_WARUNG_MAKANAN, 17_500L, 15, 31, 4));
        warungItems.add(new GroceryItem("w_nasi_campur", "Nasi Campur", CAT_WARUNG_MAKANAN, 20_000L, 17, 35, 6));
        warungItems.add(new GroceryItem("w_soto_lamongan", "Soto Lamongan", CAT_WARUNG_MAKANAN, 18_000L, 15, 30, 10));
        warungItems.add(new GroceryItem("w_sego_kucing", "Sego Sambel Khas Jatim", CAT_WARUNG_MAKANAN, 17_000L, 14, 28, 4));
        warungItems.add(new GroceryItem("w_penyetan", "Ayam Penyet Sambel Terasi", CAT_WARUNG_MAKANAN, 21_000L, 17, 34, 4));
        warungItems.add(new GroceryItem("w_tahu_campur", "Tahu Campur Lamongan", CAT_WARUNG_MAKANAN, 19_000L, 15, 32, 8));

        warungItems.add(new GroceryItem("w_es_sinom", "Es Sinom Surabaya", CAT_WARUNG_MINUMAN, 6_000L, 10, 4, 28));
        warungItems.add(new GroceryItem("w_es_dawet_jabung", "Es Dawet Jabung Ponorogo", CAT_WARUNG_MINUMAN, 8_000L, 8, 10, 26));
        warungItems.add(new GroceryItem("w_es_dawet", "Es Dawet", CAT_WARUNG_MINUMAN, 7_500L, 8, 9, 25));
        warungItems.add(new GroceryItem("w_es_cincau", "Es Cincau", CAT_WARUNG_MINUMAN, 7_000L, 7, 6, 26));
        warungItems.add(new GroceryItem("w_es_tape_ketan", "Es Tape Ketan Jatim", CAT_WARUNG_MINUMAN, 7_500L, 9, 9, 24));
        warungItems.add(new GroceryItem("w_beras_kencur", "Es Beras Kencur", CAT_WARUNG_MINUMAN, 7_000L, 16, 6, 22));
        warungItems.add(new GroceryItem("w_wedang_angsle", "Wedang Angsle Malang", CAT_WARUNG_MINUMAN, 10_000L, 18, 12, 24));
        warungItems.add(new GroceryItem("w_wedang_pokak", "Wedang Pokak Probolinggo", CAT_WARUNG_MINUMAN, 9_500L, 17, 6, 22));
        warungItems.add(new GroceryItem("w_teh_poci", "Teh Poci Gula Batu", CAT_WARUNG_MINUMAN, 6_500L, 8, 2, 20));
        warungItems.add(new GroceryItem("w_es_degan_jahe", "Es Degan Jahe", CAT_WARUNG_MINUMAN, 9_000L, 12, 4, 30));
        warungItems.add(new GroceryItem("w_kopi_susu", "Kopi Susu", CAT_WARUNG_MINUMAN, 8_000L, 12, 4, 18));
        warungItems.add(new GroceryItem("w_kopi_hitam", "Kopi Hitam", CAT_WARUNG_MINUMAN, 6_000L, 14, 0, 16));
        warungItems.add(new GroceryItem("w_es_susu", "Es Susu", CAT_WARUNG_MINUMAN, 7_500L, 9, 6, 22));
        warungItems.add(new GroceryItem("w_es_jus_mangga", "Es Jus Mangga", CAT_WARUNG_MINUMAN, 10_000L, 9, 8, 26));
        warungItems.add(new GroceryItem("w_es_jus_apel", "Es Jus Apel", CAT_WARUNG_MINUMAN, 10_000L, 9, 7, 26));
        warungItems.add(new GroceryItem("w_es_jus_semangka", "Es Jus Semangka", CAT_WARUNG_MINUMAN, 9_000L, 8, 5, 30));
        warungItems.add(new GroceryItem("w_es_jus_melon", "Es Jus Melon", CAT_WARUNG_MINUMAN, 9_000L, 8, 5, 28));
    }

    private void initSwalayanItems() {
        swalayanItems.clear();
        swalayanItems.add(new GroceryItem("gula", "Gula Pasir (1 kg)", CAT_SWALAYAN_DAPUR, 17_500L, 0, 0, 0));
        swalayanItems.add(new GroceryItem("garam", "Garam Dapur", CAT_SWALAYAN_DAPUR, 5_000L, 0, 0, 0));
        swalayanItems.add(new GroceryItem("minyak", "Minyak Goreng (1 L)", CAT_SWALAYAN_DAPUR, 18_500L, 0, 0, 0));
        swalayanItems.add(new GroceryItem("beras", "Beras (5 kg)", CAT_SWALAYAN_DAPUR, 74_500L, 0, 0, 0));
        swalayanItems.add(new GroceryItem("kecap", "Kecap Manis", CAT_SWALAYAN_DAPUR, 15_000L, 0, 0, 0));
        swalayanItems.add(new GroceryItem("telur", "Telur Ayam (1 kg)", CAT_SWALAYAN_DAPUR, 28_000L, 0, 0, 0));
        swalayanItems.add(new GroceryItem("bawang_merah", "Bawang Merah / Brambang (500g)", CAT_SWALAYAN_DAPUR, 16_000L, 2, 4, 0));
        swalayanItems.add(new GroceryItem("bawang_putih", "Bawang Putih (500g)", CAT_SWALAYAN_DAPUR, 15_000L, 2, 4, 0));
        swalayanItems.add(new GroceryItem("sayur_bayam", "Sayur Mayur: Bayam Segar", CAT_SWALAYAN_DAPUR, 5_000L, 4, 10, 4));
        swalayanItems.add(new GroceryItem("sayur_kangkung", "Sayur Mayur: Kangkung Segar", CAT_SWALAYAN_DAPUR, 5_000L, 4, 10, 4));
        swalayanItems.add(new GroceryItem("sayur_wortel", "Sayur Mayur: Wortel (500g)", CAT_SWALAYAN_DAPUR, 8_000L, 4, 12, 2));
        swalayanItems.add(new GroceryItem("sayur_sawi", "Sayur Mayur: Sawi Hijau", CAT_SWALAYAN_DAPUR, 6_000L, 4, 10, 4));
        swalayanItems.add(new GroceryItem("ikan_lele_mentah", "Ikan Mentah: Lele (1 kg)", CAT_SWALAYAN_DAPUR, 26_000L, 10, 26, 0));
        swalayanItems.add(new GroceryItem("ikan_bandeng_mentah", "Ikan Mentah: Bandeng (1 kg)", CAT_SWALAYAN_DAPUR, 32_000L, 12, 28, 0));
        swalayanItems.add(new GroceryItem("ikan_nila_mentah", "Ikan Mentah: Nila (1 kg)", CAT_SWALAYAN_DAPUR, 34_000L, 12, 28, 0));
        swalayanItems.add(new GroceryItem("ikan_tuna_mentah", "Ikan Mentah: Tuna (500g)", CAT_SWALAYAN_DAPUR, 38_000L, 14, 30, 0));
        swalayanItems.add(new GroceryItem("daging_sapi_mentah", "Daging Sapi Mentah (500g)", CAT_SWALAYAN_DAPUR, 65_000L, 18, 38, 0));
        swalayanItems.add(new GroceryItem("daging_kambing_mentah", "Daging Kambing Mentah (500g)", CAT_SWALAYAN_DAPUR, 62_000L, 18, 38, 0));
        swalayanItems.add(new GroceryItem("saus_tomat", "Saus Tomat", CAT_SWALAYAN_DAPUR, 10_500L, 0, 0, 0));
        swalayanItems.add(new GroceryItem("saus_pedas", "Saus Pedas", CAT_SWALAYAN_DAPUR, 11_500L, 0, 0, 0));
        swalayanItems.add(new GroceryItem("mie_goreng", "Mie Goreng Instan", CAT_SWALAYAN_DAPUR, 3_500L, 4, 15, 0));
        swalayanItems.add(new GroceryItem("mie_kuah", "Mie Berkuah Instan", CAT_SWALAYAN_DAPUR, 3_500L, 4, 15, 5));
        swalayanItems.add(new GroceryItem("nugget", "Nugget Ayam (250g)", CAT_SWALAYAN_DAPUR, 27_000L, 6, 25, 0));
        swalayanItems.add(new GroceryItem("roti_tawar", "Roti Tawar Kupas", CAT_SWALAYAN_DAPUR, 16_000L, 5, 22, 0));
        swalayanItems.add(new GroceryItem("roti_cokelat", "Roti Sobek Cokelat", CAT_SWALAYAN_DAPUR, 13_500L, 5, 18, 0));
        swalayanItems.add(new GroceryItem("roti_keju", "Roti Isi Keju", CAT_SWALAYAN_DAPUR, 6_500L, 3, 12, 0));
        swalayanItems.add(new GroceryItem("roti_sosis", "Roti Sosis", CAT_SWALAYAN_DAPUR, 7_500L, 4, 14, 0));
        swalayanItems.add(new GroceryItem("roti_sisir", "Roti Sisir Mentega", CAT_SWALAYAN_DAPUR, 12_000L, 4, 16, 0));
        swalayanItems.add(new GroceryItem("donut", "Donat Gula / Cokelat", CAT_SWALAYAN_DAPUR, 6_000L, 3, 10, 0));

        swalayanItems.add(new GroceryItem("sabun_mandi", "Sabun Mandi Cair", CAT_SWALAYAN_MANDI, 18_000L, 0, 0, 0));
        swalayanItems.add(new GroceryItem("sampo", "Sampo Botol Kecil", CAT_SWALAYAN_MANDI, 19_500L, 0, 0, 0));
        swalayanItems.add(new GroceryItem("sikat_gigi", "Sikat Gigi", CAT_SWALAYAN_MANDI, 8_500L, 0, 0, 0));
        swalayanItems.add(new GroceryItem("pasta_gigi", "Pasta Gigi", CAT_SWALAYAN_MANDI, 12_500L, 0, 0, 0));

        swalayanItems.add(new GroceryItem("keripik_kentang", "Keripik Kentang", CAT_SWALAYAN_CAMILAN, 12_500L, 3, 10, 0));
        swalayanItems.add(new GroceryItem("keripik_singkong", "Keripik Singkong Pedas", CAT_SWALAYAN_CAMILAN, 10_000L, 3, 10, 0));
        swalayanItems.add(new GroceryItem("kacang_kulit", "Kacang Kulit Panggang", CAT_SWALAYAN_CAMILAN, 11_000L, 3, 10, 0));
        swalayanItems.add(new GroceryItem("wafer_cokelat", "Wafer Cokelat", CAT_SWALAYAN_CAMILAN, 9_500L, 3, 9, 0));
        swalayanItems.add(new GroceryItem("biskuit_krim", "Biskuit Krim", CAT_SWALAYAN_CAMILAN, 10_500L, 3, 10, 0));
        swalayanItems.add(new GroceryItem("cokelat_batang", "Cokelat Batang", CAT_SWALAYAN_CAMILAN, 14_000L, 6, 8, 0));
        swalayanItems.add(new GroceryItem("popcorn", "Popcorn Karamel", CAT_SWALAYAN_CAMILAN, 13_000L, 3, 10, 0));

        swalayanItems.add(new GroceryItem("air_mineral", "Air Mineral (600 ml)", CAT_SWALAYAN_MINUM_ES, 3_500L, 2, 0, 22));
        swalayanItems.add(new GroceryItem("teh_botol", "Teh Botol / Melati", CAT_SWALAYAN_MINUM_ES, 5_500L, 3, 0, 20));
        swalayanItems.add(new GroceryItem("kopi_kaleng", "Kopi Siap Minum", CAT_SWALAYAN_MINUM_ES, 8_500L, 8, 0, 15));
        swalayanItems.add(new GroceryItem("isotonik", "Minuman Isotonik", CAT_SWALAYAN_MINUM_ES, 7_500L, 10, 0, 24));
        swalayanItems.add(new GroceryItem("coca_cola", "Coca-Cola", CAT_SWALAYAN_MINUM_ES, 7_000L, 2, 0, 18));
        swalayanItems.add(new GroceryItem("sprite", "Sprite", CAT_SWALAYAN_MINUM_ES, 7_000L, 2, 0, 18));
        swalayanItems.add(new GroceryItem("fanta", "Fanta", CAT_SWALAYAN_MINUM_ES, 7_000L, 2, 0, 18));
        swalayanItems.add(new GroceryItem("susu_kecil", "Susu UHT Kecil (250 ml)", CAT_SWALAYAN_MINUM_ES, 6_500L, 4, 5, 14));
        swalayanItems.add(new GroceryItem("susu_besar", "Susu UHT Besar (1 L)", CAT_SWALAYAN_MINUM_ES, 19_500L, 8, 12, 26));
        swalayanItems.add(new GroceryItem("jus_jeruk", "Jus Jeruk Kemasan", CAT_SWALAYAN_MINUM_ES, 8_000L, 4, 2, 18));
        swalayanItems.add(new GroceryItem("yogurt", "Minuman Yogurt", CAT_SWALAYAN_MINUM_ES, 9_500L, 5, 6, 14));
        swalayanItems.add(new GroceryItem("eskrim_stik_cokelat", "Es Krim Stik Cokelat", CAT_SWALAYAN_MINUM_ES, 6_500L, 5, 4, 10));
        swalayanItems.add(new GroceryItem("eskrim_cone", "Es Krim Cone Vanila", CAT_SWALAYAN_MINUM_ES, 8_500L, 6, 6, 10));
        swalayanItems.add(new GroceryItem("eskrim_cup", "Es Krim Cup Stroberi", CAT_SWALAYAN_MINUM_ES, 7_000L, 5, 5, 10));
        swalayanItems.add(new GroceryItem("eskrim_sandwich", "Es Krim Sandwich", CAT_SWALAYAN_MINUM_ES, 10_000L, 7, 8, 8));
        swalayanItems.add(new GroceryItem("eskrim_almond", "Es Krim Cokelat Almond", CAT_SWALAYAN_MINUM_ES, 15_000L, 10, 8, 10));
        swalayanItems.add(new GroceryItem("eskrim_pint", "Es Krim Keluarga (350 ml)", CAT_SWALAYAN_MINUM_ES, 28_000L, 14, 14, 14));

        swalayanItems.add(new GroceryItem("obat_pegal", "Obat Pereda Pegal", CAT_SWALAYAN_OBAT, 12_000L, 18, 0, 0));
        swalayanItems.add(new GroceryItem("obat_pusing", "Obat Sakit Kepala", CAT_SWALAYAN_OBAT, 6_000L, 12, 0, 0));
        swalayanItems.add(new GroceryItem("obat_flu", "Obat Flu & Batuk", CAT_SWALAYAN_OBAT, 10_500L, 15, 0, 0));
        swalayanItems.add(new GroceryItem("obat_maag", "Obat Maag", CAT_SWALAYAN_OBAT, 9_500L, 14, 5, 0));
        swalayanItems.add(new GroceryItem("minyak_kayu_putih", "Minyak Kayu Putih", CAT_SWALAYAN_OBAT, 16_000L, 16, 0, 0));
        swalayanItems.add(new GroceryItem("plester_luka", "Plester Luka (Isi 10)", CAT_SWALAYAN_OBAT, 8_000L, 8, 0, 0));
        swalayanItems.add(new GroceryItem("suplemen_stamina", "Suplemen Stamina", CAT_SWALAYAN_OBAT, 20_000L, 35, 0, 5));
        swalayanItems.add(new GroceryItem("vitamin_c", "Vitamin C", CAT_SWALAYAN_OBAT, 14_000L, 22, 0, 5));
    }

    private void initGeneralStoreItems() {
        generalStoreItems.clear();
        generalStoreItems.add(new StoreItem("ransel_20", "Tas Ransel Kapasitas 20", CAT_TOKO_TAS, 45_000L, 1, 1, 0, 0, 20, 0));
        generalStoreItems.add(new StoreItem("ransel_30", "Tas Ransel Kapasitas 30", CAT_TOKO_TAS, 85_000L, 1, 1, 0, 0, 30, 0));
        generalStoreItems.add(new StoreItem("ransel_40", "Tas Ransel Kapasitas 40", CAT_TOKO_TAS, 130_000L, 1, 1, 0, 0, 40, 0));
        generalStoreItems.add(new StoreItem("ransel_50", "Tas Ransel Kapasitas 50", CAT_TOKO_TAS, 185_000L, 1, 2, 0, 0, 50, 0));
        generalStoreItems.add(new StoreItem("ransel_60", "Tas Ransel Kapasitas 60", CAT_TOKO_TAS, 245_000L, 2, 2, 0, 0, 60, 0));
        generalStoreItems.add(new StoreItem("ransel_70", "Tas Ransel Kapasitas 70", CAT_TOKO_TAS, 315_000L, 2, 2, 0, 0, 70, 0));
        generalStoreItems.add(new StoreItem("ransel_80", "Tas Ransel Kapasitas 80", CAT_TOKO_TAS, 395_000L, 2, 2, 0, 0, 80, 0));
        generalStoreItems.add(new StoreItem("ransel_90", "Tas Ransel Kapasitas 90", CAT_TOKO_TAS, 485_000L, 2, 3, 0, 0, 90, 0));
        generalStoreItems.add(new StoreItem("ransel_100", "Tas Ransel Kapasitas 100", CAT_TOKO_TAS, 590_000L, 3, 3, 0, 0, 100, 0));

        generalStoreItems.add(new StoreItem("keranjang_20", "Keranjang Rumah Kapasitas 20", CAT_TOKO_TAS, 35_000L, 0, 1, 0, 0, 0, 20));
        generalStoreItems.add(new StoreItem("keranjang_30", "Keranjang Rumah Kapasitas 30", CAT_TOKO_TAS, 70_000L, 0, 1, 0, 0, 0, 30));
        generalStoreItems.add(new StoreItem("keranjang_40", "Keranjang Rumah Kapasitas 40", CAT_TOKO_TAS, 110_000L, 0, 1, 0, 0, 0, 40));
        generalStoreItems.add(new StoreItem("keranjang_50", "Keranjang Rumah Kapasitas 50", CAT_TOKO_TAS, 155_000L, 0, 2, 0, 0, 0, 50));
        generalStoreItems.add(new StoreItem("keranjang_60", "Keranjang Rumah Kapasitas 60", CAT_TOKO_TAS, 210_000L, 0, 2, 0, 0, 0, 60));
        generalStoreItems.add(new StoreItem("keranjang_70", "Keranjang Rumah Kapasitas 70", CAT_TOKO_TAS, 275_000L, 0, 2, 0, 0, 0, 70));
        generalStoreItems.add(new StoreItem("keranjang_80", "Keranjang Rumah Kapasitas 80", CAT_TOKO_TAS, 345_000L, 0, 2, 0, 0, 0, 80));
        generalStoreItems.add(new StoreItem("keranjang_90", "Keranjang Rumah Kapasitas 90", CAT_TOKO_TAS, 425_000L, 0, 3, 0, 0, 0, 90));
        generalStoreItems.add(new StoreItem("keranjang_100", "Keranjang Rumah Kapasitas 100", CAT_TOKO_TAS, 520_000L, 0, 3, 0, 0, 0, 100));

        generalStoreItems.add(new StoreItem("spatula", "Spatula Silikon / Kayu", CAT_TOKO_RUMAH, 25_000L, 1, 2, 0, 2));
        generalStoreItems.add(new StoreItem("sapu_pel", "Sapu & Pel Lantai Set", CAT_TOKO_RUMAH, 65_000L, 2, 3, 2, 0));
        generalStoreItems.add(new StoreItem("peralatan_makan_minum", "Peralatan Makan & Minum (12 pcs)", CAT_TOKO_RUMAH, 85_000L, 2, 4, 0, 3));
        generalStoreItems.add(new StoreItem("wajan", "Wajan Anti Lengket 28cm", CAT_TOKO_RUMAH, 115_000L, 3, 4, 0, 5));
        generalStoreItems.add(new StoreItem("panci_set", "Panci Kukus & Rebus Set", CAT_TOKO_RUMAH, 175_000L, 3, 5, 0, 6));
        generalStoreItems.add(new StoreItem("kompor", "Kompor Gas 2 Tungku", CAT_TOKO_RUMAH, 345_000L, 4, 6, 0, 10));
        generalStoreItems.add(new StoreItem("lemari", "Lemari Pakaian 2 Pintu", CAT_TOKO_RUMAH, 980_000L, 4, 9, 4, 0));
        generalStoreItems.add(new StoreItem("kasur_bantal_guling", "Kasur Busa, Bantal & Guling", CAT_TOKO_RUMAH, 1_250_000L, 10, 12, 12, 0));

        generalStoreItems.add(new StoreItem("lampu_led", "Lampu LED Hemat Energi", CAT_TOKO_ELEKTRONIK, 38_000L, 1, 2, 2, 1));
        generalStoreItems.add(new StoreItem("setrika_listrik", "Setrika Listrik", CAT_TOKO_ELEKTRONIK, 125_000L, 1, 3, 1, 0));
        generalStoreItems.add(new StoreItem("teko_listrik", "Teko Listrik (Kettle)", CAT_TOKO_ELEKTRONIK, 145_000L, 2, 3, 0, 4));
        generalStoreItems.add(new StoreItem("blender", "Blender Serbaguna", CAT_TOKO_ELEKTRONIK, 215_000L, 2, 4, 0, 5));
        generalStoreItems.add(new StoreItem("kipas_angin", "Kipas Angin Berdiri", CAT_TOKO_ELEKTRONIK, 245_000L, 5, 6, 6, 0));
        generalStoreItems.add(new StoreItem("rice_cooker", "Rice Cooker / Magic Com", CAT_TOKO_ELEKTRONIK, 310_000L, 4, 7, 0, 9));
        generalStoreItems.add(new StoreItem("dispenser", "Dispenser Air Galon", CAT_TOKO_ELEKTRONIK, 420_000L, 4, 6, 4, 3));
        generalStoreItems.add(new StoreItem("air_purifier", "Air Purifier Ruangan", CAT_TOKO_ELEKTRONIK, 780_000L, 4, 7, 6, 0));
        generalStoreItems.add(new StoreItem("vacuum_cleaner", "Vacuum Cleaner Rumah", CAT_TOKO_ELEKTRONIK, 850_000L, 4, 7, 3, 0));
        generalStoreItems.add(new StoreItem("microwave", "Microwave Oven", CAT_TOKO_ELEKTRONIK, 950_000L, 5, 8, 0, 12));
        generalStoreItems.add(new StoreItem("mesin_cuci", "Mesin Cuci 1 Tabung", CAT_TOKO_ELEKTRONIK, 1_550_000L, 6, 10, 4, 0));
        generalStoreItems.add(new StoreItem("televisi", "Smart TV 32 Inch", CAT_TOKO_ELEKTRONIK, 1_750_000L, 6, 13, 6, 0));
        generalStoreItems.add(new StoreItem("kulkas", "Kulkas 2 Pintu", CAT_TOKO_ELEKTRONIK, 2_350_000L, 7, 14, 3, 10));
        generalStoreItems.add(new StoreItem("ac_rumah", "AC Split 0.5 PK", CAT_TOKO_ELEKTRONIK, 2_650_000L, 9, 14, 14, 0));
    }

    private void initShowroomMotors() {
        showroomMotors.clear();
        showroomMotors.add(new Motorcycle(STARTER_MOTOR_ID, BRAND_HONDA, "Honda Grand", "Bebek Klasik", 100, 100, 3.0, 0L, 1, true));
        showroomMotors.add(new Motorcycle("honda_revo_fit", BRAND_HONDA, "Honda Revo Fit", "Bebek", 110, 105, 4.0, 18_085_000L, 2, false));
        showroomMotors.add(new Motorcycle("honda_beat", BRAND_HONDA, "Honda BeAT", "Matic", 110, 108, 4.2, 19_380_000L, 2, false));
        showroomMotors.add(new Motorcycle("honda_genio", BRAND_HONDA, "Honda Genio", "Matic", 110, 110, 4.2, 20_800_000L, 2, false));
        showroomMotors.add(new Motorcycle("honda_supra_x_125", BRAND_HONDA, "Honda Supra X 125", "Bebek", 125, 115, 5.6, 21_500_000L, 3, false));
        showroomMotors.add(new Motorcycle("honda_scoopy", BRAND_HONDA, "Honda Scoopy", "Matic Retro", 110, 110, 4.2, 23_376_000L, 3, false));
        showroomMotors.add(new Motorcycle("honda_vario_125", BRAND_HONDA, "Honda Vario 125", "Matic", 125, 118, 5.5, 24_810_000L, 3, false));
        showroomMotors.add(new Motorcycle("honda_vario_160", BRAND_HONDA, "Honda Vario 160", "Matic", 160, 128, 5.5, 28_525_000L, 4, false));
        showroomMotors.add(new Motorcycle("honda_stylo_160", BRAND_HONDA, "Honda Stylo 160", "Matic Retro", 160, 126, 5.0, 29_695_000L, 4, false));
        showroomMotors.add(new Motorcycle("honda_pcx_160", BRAND_HONDA, "Honda PCX 160", "Matic Besar", 160, 132, 8.1, 35_000_000L, 5, false));
        showroomMotors.add(new Motorcycle("honda_adv_160", BRAND_HONDA, "Honda ADV 160", "Matic Adventure", 160, 134, 8.1, 37_890_000L, 5, false));

        showroomMotors.add(new Motorcycle("yamaha_mio_m3", BRAND_YAMAHA, "Yamaha Mio M3", "Matic", 125, 112, 4.2, 18_905_000L, 2, false));
        showroomMotors.add(new Motorcycle("yamaha_gear_125", BRAND_YAMAHA, "Yamaha Gear 125", "Matic", 125, 114, 4.2, 19_495_000L, 2, false));
        showroomMotors.add(new Motorcycle("yamaha_vega_force", BRAND_YAMAHA, "Yamaha Vega Force", "Bebek", 114, 110, 4.0, 19_900_000L, 2, false));
        showroomMotors.add(new Motorcycle("yamaha_jupiter_z1", BRAND_YAMAHA, "Yamaha Jupiter Z1", "Bebek", 114, 116, 4.1, 22_580_000L, 3, false));
        showroomMotors.add(new Motorcycle("yamaha_nmax_155", BRAND_YAMAHA, "Yamaha NMAX 155", "Matic Besar", 155, 130, 7.1, 33_500_000L, 4, false));

        showroomMotors.add(new Motorcycle("suzuki_nex_ii", BRAND_SUZUKI, "Suzuki Nex II", "Matic", 115, 108, 3.6, 19_200_000L, 2, false));
        showroomMotors.add(new Motorcycle("suzuki_address_fi", BRAND_SUZUKI, "Suzuki Address FI", "Matic", 113, 110, 5.2, 20_400_000L, 2, false));
        showroomMotors.add(new Motorcycle("suzuki_smash_fi", BRAND_SUZUKI, "Suzuki Smash FI", "Bebek", 115, 112, 4.2, 18_700_000L, 2, false));
        showroomMotors.add(new Motorcycle("suzuki_satria_f150", BRAND_SUZUKI, "Suzuki Satria F150", "Ayago", 150, 136, 4.0, 29_100_000L, 4, false));

        showroomMotors.add(new Motorcycle("kawasaki_klx_150", BRAND_KAWASAKI, "Kawasaki KLX 150", "Trail", 144, 120, 6.9, 37_500_000L, 4, false));
        showroomMotors.add(new Motorcycle("kawasaki_w175", BRAND_KAWASAKI, "Kawasaki W175", "Klasik", 177, 124, 13.5, 35_900_000L, 4, false));
        showroomMotors.add(new Motorcycle("kawasaki_ninja_250", BRAND_KAWASAKI, "Kawasaki Ninja 250", "Sport", 249, 165, 14.0, 68_000_000L, 5, false));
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

    // =========================================================================
    // Penyimpanan & Persistensi
    // =========================================================================

    private void loadState() {
        driverName = prefs.getString(KEY_NAME, "Cak Slamet");
        homeAddress = prefs.getString(KEY_HOME, "Jl. Karah Agung No. 12, Surabaya");
        swalayanName = prefs.getString(KEY_SWALAYAN_NAME, "Swalayan Maju Bersama");
        showroomName = prefs.getString(KEY_SHOWROOM_NAME, "Showroom Motor");
        generalStoreName = prefs.getString(KEY_TOKO_NAME, "Toko Serbaguna Berkah Jaya");
        warungName = prefs.getString(KEY_WARUNG_NAME, "Warung Sederhana Jawa Timur");

        girlfriendName = prefs.getString(KEY_GF_NAME, "");
        girlfriendLove = Math.max(0, Math.min(MAX_LOVE_RELATIONSHIP, prefs.getInt(KEY_GF_LOVE, 0)));
        gfTripsSinceVisit = Math.max(0, prefs.getInt(KEY_GF_TRIPS_SINCE_VISIT, 0));

        wifeName = prefs.getString(KEY_WIFE_NAME, "");
        wifeLove = Math.max(0, Math.min(MAX_LOVE_RELATIONSHIP, prefs.getInt(KEY_WIFE_LOVE, 0)));
        wifeTripsSinceVisit = Math.max(0, prefs.getInt(KEY_WIFE_TRIPS_SINCE_VISIT, 0));

        bathUsesLeft = Math.max(0, prefs.getInt(KEY_BATH_USES, 0));

        savingsBalance = Math.max(0L, prefs.getLong(KEY_BALANCE, INITIAL_BALANCE));
        ttsVolumePercent = clampVolume(prefs.getInt(KEY_TTS_VOL, 100));
        ttsRatePercent = clampRate(prefs.getInt(KEY_TTS_RATE, 100));
        String savedMode = prefs.getString(KEY_TTS_MODE, TTS_MODE_DEFAULT);
        ttsSpeechMode = TTS_MODE_SYSTEM.equals(savedMode) ? TTS_MODE_SYSTEM : TTS_MODE_DEFAULT;

        stamina = clamp(prefs.getInt(KEY_STAMINA, 90));
        hunger = clamp(prefs.getInt(KEY_HUNGER, 85));
        thirst = clamp(prefs.getInt(KEY_THIRST, 85));
        completedTrips = Math.max(0, prefs.getInt(KEY_TRIPS, 0));
        groceryCount = Math.max(0, prefs.getInt(KEY_GROCERIES, 0));
        generalStoreCount = Math.max(0, prefs.getInt(KEY_STORE_COUNT, 0));
        warungCount = Math.max(0, prefs.getInt(KEY_WARUNG_COUNT, 0));

        backpackCapacity = Math.max(DEFAULT_CAPACITY, Math.min(MAX_CAPACITY, prefs.getInt(KEY_BACKPACK_CAP, DEFAULT_CAPACITY)));
        basketCapacity = Math.max(DEFAULT_CAPACITY, Math.min(MAX_CAPACITY, prefs.getInt(KEY_BASKET_CAP, DEFAULT_CAPACITY)));

        activeMotorId = prefs.getString(KEY_MOTOR_ID, STARTER_MOTOR_ID);
        Motorcycle motor = getActiveMotor();
        fuelLiters = Math.max(0.0, Math.min(motor.tankLiters, prefs.getFloat(KEY_FUEL_LITERS, (float) motor.tankLiters)));

        inventory.clear();
        for (GroceryItem item : swalayanItems) {
            inventory.put(item.id, Math.max(0, prefs.getInt("inv_" + item.id, 0)));
        }
        for (GroceryItem item : warungItems) {
            inventory.put(item.id, Math.max(0, prefs.getInt("inv_" + item.id, 0)));
        }

        storeInventory.clear();
        for (StoreItem item : generalStoreItems) {
            storeInventory.put(item.id, Math.max(0, prefs.getInt("store_" + item.id, 0)));
        }

        loadGrocerySlotList(KEY_BACKPACK_COUNT, "backpack_", backpackCapacity, backpackItems);
        loadGrocerySlotList(KEY_BASKET_COUNT, "basket_", basketCapacity, basketItems);
        loadStoreSlotList(KEY_BASKET_STORE_COUNT, "basket_store_", basketCapacity, basketStoreItems);
        loadGrocerySlotList(KEY_FRIDGE_COUNT, "fridge_", Integer.MAX_VALUE, fridgeItems);

        loadStringList(KEY_ROOM_KITCHEN_COUNT, "rk_", roomKitchenItems);
        loadStringList(KEY_ROOM_BEDROOM_COUNT, "rb_", roomBedroomItems);
        loadStringList(KEY_ROOM_TV_COUNT, "rtv_", roomTvItems);
        loadStringList(KEY_ROOM_BATH_COUNT, "rbath_", roomBathItems);
    }

    private void saveState() {
        if (prefs == null) return;
        int prevFridge = prefs.getInt(KEY_FRIDGE_COUNT, 0);
        int prevRk = prefs.getInt(KEY_ROOM_KITCHEN_COUNT, 0);
        int prevRb = prefs.getInt(KEY_ROOM_BEDROOM_COUNT, 0);
        int prevRtv = prefs.getInt(KEY_ROOM_TV_COUNT, 0);
        int prevRbath = prefs.getInt(KEY_ROOM_BATH_COUNT, 0);

        SharedPreferences.Editor editor = prefs.edit()
                .putString(KEY_NAME, driverName)
                .putString(KEY_HOME, homeAddress)
                .putString(KEY_SWALAYAN_NAME, swalayanName)
                .putString(KEY_SHOWROOM_NAME, showroomName)
                .putString(KEY_TOKO_NAME, generalStoreName)
                .putString(KEY_WARUNG_NAME, warungName)
                .putString(KEY_GF_NAME, girlfriendName)
                .putInt(KEY_GF_LOVE, girlfriendLove)
                .putInt(KEY_GF_TRIPS_SINCE_VISIT, gfTripsSinceVisit)
                .putString(KEY_WIFE_NAME, wifeName)
                .putInt(KEY_WIFE_LOVE, wifeLove)
                .putInt(KEY_WIFE_TRIPS_SINCE_VISIT, wifeTripsSinceVisit)
                .putInt(KEY_BATH_USES, bathUsesLeft)
                .putLong(KEY_BALANCE, Math.max(0L, savingsBalance))
                .putInt(KEY_TTS_VOL, clampVolume(ttsVolumePercent))
                .putInt(KEY_TTS_RATE, clampRate(ttsRatePercent))
                .putString(KEY_TTS_MODE, ttsSpeechMode)
                .putInt(KEY_STAMINA, clamp(stamina))
                .putInt(KEY_HUNGER, clamp(hunger))
                .putInt(KEY_THIRST, clamp(thirst))
                .putInt(KEY_TRIPS, Math.max(0, completedTrips))
                .putInt(KEY_GROCERIES, Math.max(0, groceryCount))
                .putInt(KEY_STORE_COUNT, Math.max(0, generalStoreCount))
                .putInt(KEY_WARUNG_COUNT, Math.max(0, warungCount))
                .putInt(KEY_BACKPACK_CAP, backpackCapacity)
                .putInt(KEY_BASKET_CAP, basketCapacity)
                .putString(KEY_MOTOR_ID, activeMotorId)
                .putFloat(KEY_FUEL_LITERS, (float) fuelLiters);

        for (GroceryItem item : swalayanItems) {
            editor.putInt("inv_" + item.id, getInvQty(item.id));
        }
        for (GroceryItem item : warungItems) {
            editor.putInt("inv_" + item.id, getInvQty(item.id));
        }
        for (StoreItem item : generalStoreItems) {
            editor.putInt("store_" + item.id, getStoreQty(item.id));
        }

        saveSlotList(editor, KEY_BACKPACK_COUNT, "backpack_", backpackItems, backpackCapacity, MAX_CAPACITY);
        saveSlotList(editor, KEY_BASKET_COUNT, "basket_", basketItems, basketCapacity, MAX_CAPACITY);
        saveSlotList(editor, KEY_BASKET_STORE_COUNT, "basket_store_", basketStoreItems, basketCapacity, MAX_CAPACITY);
        saveSlotList(editor, KEY_FRIDGE_COUNT, "fridge_", fridgeItems, fridgeItems.size(), prevFridge);

        saveSlotList(editor, KEY_ROOM_KITCHEN_COUNT, "rk_", roomKitchenItems, roomKitchenItems.size(), prevRk);
        saveSlotList(editor, KEY_ROOM_BEDROOM_COUNT, "rb_", roomBedroomItems, roomBedroomItems.size(), prevRb);
        saveSlotList(editor, KEY_ROOM_TV_COUNT, "rtv_", roomTvItems, roomTvItems.size(), prevRtv);
        saveSlotList(editor, KEY_ROOM_BATH_COUNT, "rbath_", roomBathItems, roomBathItems.size(), prevRbath);
        editor.apply();
    }

    private void loadStringList(String countKey, String prefix, List<String> target) {
        target.clear();
        int count = Math.max(0, prefs.getInt(countKey, 0));
        for (int i = 0; i < count; i++) {
            String id = prefs.getString(prefix + i, null);
            if (id != null) target.add(id);
        }
    }

    private void loadGrocerySlotList(String countKey, String prefix, int maxAllowed, List<String> target) {
        target.clear();
        int count = Math.max(0, Math.min(maxAllowed, prefs.getInt(countKey, 0)));
        for (int i = 0; i < count; i++) {
            String itemId = prefs.getString(prefix + i, null);
            if (itemId != null && getGroceryById(itemId) != null) target.add(itemId);
        }
    }

    private void loadStoreSlotList(String countKey, String prefix, int maxAllowed, List<String> target) {
        target.clear();
        int count = Math.max(0, Math.min(maxAllowed, prefs.getInt(countKey, 0)));
        for (int i = 0; i < count; i++) {
            String itemId = prefs.getString(prefix + i, null);
            if (itemId != null && getStoreItemById(itemId) != null) target.add(itemId);
        }
    }

    private void saveSlotList(SharedPreferences.Editor editor, String countKey, String prefix,
                              List<String> list, int maxCap, int previousMax) {
        int size = Math.min(maxCap, list.size());
        editor.putInt(countKey, size);
        int limit = Math.max(maxCap, previousMax);
        for (int i = 0; i < limit; i++) {
            if (i < size) editor.putString(prefix + i, list.get(i));
            else editor.remove(prefix + i);
        }
    }

    // =========================================================================
    // Audio & TTS
    // =========================================================================

    private void applyMediaVolumeBoost(int volumePercent) {
        if (audioManager == null || volumePercent <= 0) return;
        try {
            int maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            int curVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
            int targetVol = volumePercent > 100
                    ? maxVol
                    : Math.max(curVol, Math.round((volumePercent / 100f) * maxVol));
            if (targetVol > curVol) {
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, targetVol, 0);
            }
        } catch (RuntimeException ignored) {
        }
    }

    private void initToneGenerator() {
        if (toneGen != null) {
            try {
                toneGen.release();
            } catch (RuntimeException ignored) {
            }
            toneGen = null;
        }
        if (ttsVolumePercent <= 0) return;
        try {
            toneGen = new ToneGenerator(AudioManager.STREAM_MUSIC, Math.min(100, ttsVolumePercent));
        } catch (RuntimeException ignored) {
            toneGen = null;
        }
    }

    private void applyTtsModeSettings(String mode, int ratePercent) {
        if (!ttsReady || tts == null) return;
        if (TTS_MODE_SYSTEM.equals(mode)) {
            tts.setLanguage(Locale.getDefault());
        } else {
            int res = tts.setLanguage(localeId);
            if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts.setLanguage(Locale.getDefault());
            }
            tts.setSpeechRate(clampRate(ratePercent) / 100f);
        }
    }

    private void initTTS() {
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                ttsReady = true;
                applyTtsModeSettings(ttsSpeechMode, ttsRatePercent);
                if (!welcomeSpoken) {
                    welcomeSpoken = true;
                    speak("Selamat datang di OS Ojek Surabaya dan Sidoarjo, " + driverName);
                }
            }
        });
    }

    private void speak(String text) {
        speakWithSettings(text, ttsVolumePercent, ttsRatePercent, ttsSpeechMode, TextToSpeech.QUEUE_FLUSH);
    }

    private void speakQueued(String text) {
        speakWithSettings(text, ttsVolumePercent, ttsRatePercent, ttsSpeechMode, TextToSpeech.QUEUE_ADD);
    }

    private void speakWithSettings(String text, int volumePercent, int ratePercent, String mode, int queueMode) {
        int clampedVol = clampVolume(volumePercent);
        if (!ttsReady || tts == null || clampedVol <= 0) return;
        applyMediaVolumeBoost(clampedVol);
        float vol = clampedVol > 100 ? 1.0f : (clampedVol / 100f);
        Bundle params = new Bundle();
        params.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, vol);

        if (TTS_MODE_SYSTEM.equals(mode)) {
            tts.setLanguage(Locale.getDefault());
        } else {
            tts.setSpeechRate(clampRate(ratePercent) / 100f);
        }
        tts.speak(text, queueMode, params, "os_ojek_utt");
    }

    private void playTone(int toneType) {
        if (ttsVolumePercent <= 0 || toneGen == null) return;
        try {
            toneGen.startTone(toneType, 180);
        } catch (RuntimeException ignored) {
        }
    }

    private void playPurchaseSfx() {
        if (ttsVolumePercent <= 0 || toneGen == null) return;
        try {
            toneGen.startTone(ToneGenerator.TONE_PROP_BEEP, 110);
            sfxHandler.postDelayed(() -> {
                if (toneGen != null && ttsVolumePercent > 0) {
                    try {
                        toneGen.startTone(ToneGenerator.TONE_PROP_ACK, 150);
                    } catch (RuntimeException ignored) {
                    }
                }
            }, 130L);
        } catch (RuntimeException ignored) {
        }
    }

    private void playMotorBuySfx() {
        if (ttsVolumePercent <= 0 || toneGen == null) return;
        try {
            toneGen.startTone(ToneGenerator.TONE_PROP_ACK, 120);
            sfxHandler.postDelayed(() -> {
                if (toneGen != null && ttsVolumePercent > 0) {
                    try {
                        toneGen.startTone(ToneGenerator.TONE_PROP_BEEP2, 140);
                    } catch (RuntimeException ignored) {
                    }
                }
            }, 140L);
            sfxHandler.postDelayed(() -> {
                if (toneGen != null && ttsVolumePercent > 0) {
                    try {
                        toneGen.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 220);
                    } catch (RuntimeException ignored) {
                    }
                }
            }, 300L);
        } catch (RuntimeException ignored) {
        }
    }

    private void announcePayment(String message, boolean queued, boolean motorBuy) {
        if (motorBuy) playMotorBuySfx();
        else playPurchaseSfx();
        String fullMessage = message + " Saldo terakhir " + formatRupiah(savingsBalance) + ".";
        toast(fullMessage);
        if (queued) speakQueued(fullMessage);
        else speak(fullMessage);
    }

    private void notifyUser(String message, int toneType) {
        playTone(toneType);
        toast(message);
        speak(message);
    }

    // =========================================================================
    // UI Utama & Jam
    // =========================================================================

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

        tvBalance = createCardTextView("#263238", "#FEE715");
        tvBalance.setTextSize(15);
        tvBalance.setTypeface(Typeface.DEFAULT_BOLD);
        tvBalance.setGravity(Gravity.CENTER);
        tvBalance.setOnLongClickListener(v -> {
            String gfText = hasGirlfriend() ? ", pacar di luar " + girlfriendName + " cinta " + girlfriendLove + " persen" : "";
            String wifeText = hasWife() ? ", istri di rumah " + wifeName + " cinta " + wifeLove + " persen" : "";
            speak("Saldo " + driverName + " " + formatRupiah(savingsBalance)
                    + gfText + wifeText
                    + ", alamat rumah " + homeAddress
                    + ", stamina " + stamina + " persen"
                    + ", lapar " + hunger + " persen"
                    + ", haus " + thirst + " persen.");
            return true;
        });
        root.addView(tvBalance);

        tvStats = createCardTextView("#1B2836", "#E8F1F5");
        tvStats.setOnLongClickListener(v -> {
            speakSummary();
            return true;
        });
        root.addView(tvStats);

        tvTripStatus = createCardTextView("#16324F", "#A8E6CF");
        tvTripStatus.setOnLongClickListener(v -> {
            speakTripStatus();
            return true;
        });
        root.addView(tvTripStatus);

        btnPickPassenger = createActionButton("Ambil Penumpang (Surabaya & Sidoarjo)", "#2E7D32");
        btnPickPassenger.setOnClickListener(v -> pickPassenger());
        root.addView(btnPickPassenger);

        btnEmergencyGig = createActionButton("Kerja Serabutan Darurat (+Rp15rb)", "#8D6E63");
        btnEmergencyGig.setOnClickListener(v -> doEmergencyGig());
        root.addView(btnEmergencyGig);

        btnBackpack = createActionButton("Tas Ransel Bekal (0/10)", "#1565C0");
        btnBackpack.setOnClickListener(v -> openBackpackDialog());
        root.addView(btnBackpack);

        btnBasket = createActionButton("Keranjang Rumah (0/10)", "#00838F");
        btnBasket.setOnClickListener(v -> openBasketDialog());
        root.addView(btnBasket);

        btnWarung = createActionButton(warungName + " (Makan & Minum Jatim)", "#BF360C");
        btnWarung.setOnClickListener(v -> openWarungCategoryDialog());
        root.addView(btnWarung);

        btnSwalayan = createActionButton(swalayanName + " (Pilih Kategori)", "#00695C");
        btnSwalayan.setOnClickListener(v -> openSwalayanCategoryDialog());
        root.addView(btnSwalayan);

        btnTokoSerbaguna = createActionButton(generalStoreName + " (Pilih Kategori)", "#5D4037");
        btnTokoSerbaguna.setOnClickListener(v -> openGeneralStoreCategoryDialog());
        root.addView(btnTokoSerbaguna);

        btnShowroom = createActionButton(showroomName + " (Merek Motor)", "#0277BD");
        btnShowroom.setOnClickListener(v -> openShowroomBrandDialog());
        root.addView(btnShowroom);

        btnSpbu = createActionButton("SPBU (Pertalite Rp10rb / Pertamax Rp15rb)", "#455A64");
        btnSpbu.setOnClickListener(v -> openSpbuDialog());
        root.addView(btnSpbu);

        btnGoHome = createActionButton("Pulang ke Rumah (5 Ruangan)", "#6A1B9A");
        btnGoHome.setOnClickListener(v -> goHome());
        root.addView(btnGoHome);

        btnVisitGf = createActionButton("Kunjungi Pacar di Luar (Gratis)", "#C2185B");
        btnVisitGf.setOnClickListener(v -> visitGirlfriend());
        root.addView(btnVisitGf);

        btnVisitWife = createActionButton("Kunjungi Istri di Rumah (-Rp25rb)", "#880E4F");
        btnVisitWife.setOnClickListener(v -> visitWife());
        root.addView(btnVisitWife);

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
        tvClock.setText(sdf.format(new Date()) + " WIB");
    }

    private void speakSummary() {
        Motorcycle motor = getActiveMotor();
        String msg = "Driver " + driverName + ", level " + getDriverLevel()
                + ", jenis motor " + motor.name
                + ", bahan bakar " + formatLiters(fuelLiters) + " dari " + formatLiters(motor.tankLiters)
                + ", tas ransel " + backpackItems.size() + " dari " + backpackCapacity
                + ", tabungan " + formatRupiah(savingsBalance)
                + ", stamina " + stamina + " persen.";
        toast("Membacakan ringkasan...");
        speak(msg);
    }

    private void speakTripStatus() {
        if (activeTrip == null) {
            speak("Belum ada penumpang aktif. Siap mengambil order di Surabaya dan Sidoarjo.");
        } else {
            speak("Sedang mengantar " + activeTrip.passengerName + ", " + activeTrip.passengerGender
                    + ", ke " + activeTrip.dropoffStreet + ", " + activeTrip.dropoffArea
                    + ". Sisa " + activeTrip.remainingSeconds + " detik.");
        }
    }

    private boolean hasGirlfriend() {
        return girlfriendName != null && !girlfriendName.isEmpty();
    }

    private boolean hasWife() {
        return wifeName != null && !wifeName.isEmpty();
    }

    private void refreshUI() {
        int level = getDriverLevel();
        Motorcycle motor = getActiveMotor();

        tvHeader.setText("OS_Ojek Surabaya & Sidoarjo");

        String gfLine = hasGirlfriend()
                ? "\nPacar (Di Luar): " + girlfriendName + " (Cinta: " + girlfriendLove + "%)"
                : "\nPacar (Di Luar): Belum ada";

        String wifeLine = hasWife()
                ? "\nIstri (Di Rumah): " + wifeName + " (Cinta: " + wifeLove + "%)"
                : "\nIstri (Di Rumah): Belum ada";

        tvBalance.setText(
                "Saldo Tukang Ojek: " + formatRupiah(savingsBalance)
                        + gfLine
                        + wifeLine
                        + "\nAlamat Rumah: " + homeAddress
                        + "\nStamina: " + stamina + "% | Lapar: " + hunger + "% | Haus: " + thirst + "%"
        );

        btnBackpack.setText("Tas Ransel Bekal (" + backpackItems.size() + "/" + backpackCapacity + ")");
        btnBasket.setText("Keranjang Rumah (" + getTotalBasketCount() + "/" + basketCapacity + ")");
        btnWarung.setText(warungName + " (Makan & Minum Jatim)");
        btnSwalayan.setText(swalayanName + " (Pilih Kategori)");
        btnTokoSerbaguna.setText(generalStoreName + " (Pilih Kategori)");
        btnShowroom.setText(showroomName + " (Merek Motor)");

        btnVisitGf.setText(hasGirlfriend()
                ? "Kunjungi Pacar " + girlfriendName + " (Gratis)"
                : "Kunjungi Pacar di Luar (Belum Ada)");
        btnVisitWife.setText(hasWife()
                ? "Kunjungi Istri " + wifeName + " (-Rp25rb)"
                : "Kunjungi Istri di Rumah (Belum Ada)");

        String modeLabel = TTS_MODE_SYSTEM.equals(ttsSpeechMode) ? "Sistem HP" : "Default";
        tvStats.setText(
                "Driver: " + driverName + " | Lv." + level + " (" + completedTrips + " trip, next " + getNextLevelInfo() + ")\n"
                        + "Jenis Motor Driver: " + motor.name + " (" + motor.brand + ", " + motor.cc + " cc, " + motor.maxSpeedKmh + " km/j)\n"
                        + "Bahan Bakar Motor Driver: " + formatLiters(fuelLiters) + " / " + formatLiters(motor.tankLiters) + "\n"
                        + "Tas Ransel: " + backpackItems.size() + "/" + backpackCapacity
                        + " | Keranjang: " + getTotalBasketCount() + "/" + basketCapacity
                        + " | Kulkas: " + (hasFridge() ? fridgeItems.size() + " brg" : "Belum punya") + "\n"
                        + "Belanja: " + warungName + " (" + warungCount + ") | " + swalayanName + " (" + groceryCount + ") | " + generalStoreName + " (" + generalStoreCount + ")\n"
                        + "TTS: " + modeLabel + " | Vol " + ttsVolumePercent + "% | Kec " + formatSpeedMultiplier(ttsRatePercent)
        );

        if (activeTrip == null) {
            tvTripStatus.setText("Status: Menunggu penumpang (" + serviceAreas.size() + " wilayah Surabaya & Sidoarjo).");
            btnPickPassenger.setEnabled(true);
        } else {
            String jamLabel = activeTrip.trafficJam
                    ? "\nLalin: MACET (Bonus +" + formatRupiah(activeTrip.jamBonus) + ")"
                    : "\nLalin: Lancar";
            tvTripStatus.setText("Status: Mengantar " + activeTrip.passengerName + " (" + activeTrip.passengerGender + " - " + activeTrip.passengerProfile + ")\n"
                    + "Jemput: " + activeTrip.pickupStreet + " (" + activeTrip.pickupArea + ")\n"
                    + "Tujuan: " + activeTrip.dropoffStreet + " (" + activeTrip.dropoffArea + ")\n"
                    + "Tarif: " + formatRupiah(activeTrip.fare) + jamLabel
                    + "\nEstimasi tiba: " + activeTrip.remainingSeconds + " detik");
            btnPickPassenger.setEnabled(false);
        }

        boolean canCare = activeTrip == null;
        btnEmergencyGig.setEnabled(canCare);
        btnBackpack.setEnabled(true);
        btnBasket.setEnabled(canCare);
        btnWarung.setEnabled(canCare && savingsBalance >= 6_000L);
        btnSwalayan.setEnabled(canCare && savingsBalance >= 3_500L);
        btnTokoSerbaguna.setEnabled(canCare && savingsBalance >= 25_000L);
        btnShowroom.setEnabled(canCare);
        btnSpbu.setEnabled(canCare && fuelLiters < motor.tankLiters - 0.05 && savingsBalance >= PRICE_PERTALITE_PER_LITER);
        btnGoHome.setEnabled(canCare);
        btnVisitGf.setEnabled(canCare && hasGirlfriend());
        btnVisitWife.setEnabled(canCare && hasWife() && savingsBalance >= COST_VISIT_WIFE);
        btnSettings.setEnabled(canCare);
    }

    // =========================================================================
    // Logika Perjalanan & Penumpang (Nama Dunia + Jenis Kelamin + Romansa)
    // =========================================================================

    private String pickFemaleName() {
        String[] names = {
                "Siti Aminah", "Dewi Lestari", "Ayu Tingting", "Nadia Putri", "Rina Kusuma",
                "Maria Clara", "Sofia Alvarez", "Yuki Tanaka", "Sakura Sato", "Mei Ling",
                "Aisha Khan", "Fatima Zahra", "Emma Watson", "Olivia Brown", "Chloe Martin",
                "Elena Rossi", "Anastasia Petrov", "Priya Sharma", "Kim Jisoo", "Noor Hidayah"
        };
        return names[random.nextInt(names.length)];
    }

    private String pickMaleName() {
        String[] names = {
                "Budi Santoso", "Agus Pratama", "Joko Widodo", "Rizky Ramadhan", "Hendra Wijaya",
                "John Smith", "Michael Johnson", "Carlos Rivera", "Kenji Takahashi", "Wei Zhang",
                "Muhammad Ali", "Omar Hassan", "Lucas Silva", "Matteo Conti", "Dmitri Ivanov",
                "Arjun Patel", "Park Minho", "Daniel Kim", "David Miller", "Ahmad Fauzi"
        };
        return names[random.nextInt(names.length)];
    }

    private String pickPassengerProfile(boolean isFemale) {
        if (isFemale) {
            String[] fProfiles = {"Mahasiswi", "Pegawai Kantor", "Ibu Rumah Tangga", "Dokter", "Guru", "Turis"};
            return fProfiles[random.nextInt(fProfiles.length)];
        }
        String[] mProfiles = {"Mahasiswa", "Pegawai Kantor", "Bapak-bapak", "Tentara", "Polisi", "Dokter", "Pejabat"};
        return mProfiles[random.nextInt(mProfiles.length)];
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
        if (stamina <= 0) {
            notifyUser("Stamina sudah 0 persen! Pulang ke rumah untuk tidur agar stamina kembali 100 persen.", ToneGenerator.TONE_PROP_NACK);
            return;
        }

        boolean isFemale = random.nextBoolean();
        String pName = isFemale ? pickFemaleName() : pickMaleName();
        String pGender = isFemale ? "Perempuan" : "Laki-laki";
        String profile = pickPassengerProfile(isFemale);

        Area pickup = serviceAreas.get(random.nextInt(serviceAreas.size()));
        Area dropoff;
        do {
            dropoff = serviceAreas.get(random.nextInt(serviceAreas.size()));
        } while (dropoff.name.equals(pickup.name));

        String pickupLabel = pickup.name + ", " + pickup.region;
        String dropoffLabel = dropoff.name + ", " + dropoff.region;
        String pickupStreet = pickup.streets.get(random.nextInt(pickup.streets.size()));
        String dropoffStreet = dropoff.streets.get(random.nextInt(dropoff.streets.size()));

        boolean crossRegion = !pickup.region.equals(dropoff.region);
        long crossBonus = crossRegion ? 4_000L : 0L;
        long variance = (random.nextInt(7) - 2) * 2_000L;
        long fare = Math.max(10_000L, ((pickup.baseFare + dropoff.baseFare) / 2L) + variance + crossBonus);
        int cost = crossRegion ? 14 + random.nextInt(11) : 10 + random.nextInt(11);
        double fuelCostLiters = Math.min(fuelLiters, (crossRegion ? 0.85 : 0.50) + (random.nextInt(4) * 0.1));
        boolean jam = random.nextInt(100) < 35;
        long jamBonus = jam ? 5_000L : 0L;

        double speedFactor = 100.0 / Math.max(80, motor.maxSpeedKmh);
        int baseSeconds = crossRegion ? (8 + random.nextInt(4)) : (5 + random.nextInt(4));
        int durationSeconds = Math.max(3, (int) Math.round(baseSeconds * speedFactor));

        activeTrip = new Trip(
                pName, pGender, isFemale, profile, pickupLabel, pickupStreet, dropoffLabel, dropoffStreet,
                fare, cost, fuelCostLiters, jam, jamBonus, durationSeconds
        );
        refreshUI();

        String jamText = jam ? " Waspada macet di " + dropoffStreet + ", bonus tip 5 ribu rupiah." : "";
        String antarKotaText = crossRegion ? " Perjalanan lintas Surabaya Sidoarjo." : "";
        notifyUser("Penumpang bernama " + pName + ", jenis kelamin " + pGender + ", " + profile
                + ", dijemput di " + pickupStreet + ", " + pickupLabel
                + ", tujuan " + dropoffStreet + ", " + dropoffLabel
                + ", tarif " + formatRupiah(fare) + "." + antarKotaText + jamText, ToneGenerator.TONE_PROP_ACK);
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

        // Stamina turun otomatis sampai 0% bila mengangkut penumpang terus-menerus
        int extraStamina = finishedTrip.trafficJam ? 6 : 0;
        stamina = clamp(stamina - finishedTrip.distanceCost - extraStamina);
        hunger = clamp(hunger - (finishedTrip.distanceCost / 2 + 4));
        thirst = clamp(thirst - (finishedTrip.distanceCost / 2 + 6));
        fuelLiters = Math.max(0.0, fuelLiters - finishedTrip.fuelCostLiters);

        StringBuilder loveDecayMsg = new StringBuilder();
        if (hasGirlfriend()) {
            gfTripsSinceVisit++;
            if (gfTripsSinceVisit >= 3) {
                girlfriendLove = Math.max(0, girlfriendLove - 25);
                if (girlfriendLove == 0) {
                    String goneName = girlfriendName;
                    girlfriendName = "";
                    gfTripsSinceVisit = 0;
                    loveDecayMsg.append(" Pacar ").append(goneName).append(" pergi karena tidak pernah dikunjungi.");
                } else {
                    loveDecayMsg.append(" Cinta pacar ").append(girlfriendName).append(" turun menjadi ").append(girlfriendLove).append(" persen.");
                }
            }
        }
        if (hasWife()) {
            wifeTripsSinceVisit++;
            if (wifeTripsSinceVisit >= 3) {
                wifeLove = Math.max(0, wifeLove - 25);
                if (wifeLove == 0) {
                    String goneName = wifeName;
                    wifeName = "";
                    wifeTripsSinceVisit = 0;
                    loveDecayMsg.append(" Istri ").append(goneName).append(" pergi dari rumah karena tidak pernah dikunjungi.");
                } else {
                    loveDecayMsg.append(" Cinta istri ").append(wifeName).append(" turun menjadi ").append(wifeLove).append(" persen.");
                }
            }
        }

        saveState();
        refreshUI();

        String jamInfo = finishedTrip.trafficJam ? " termasuk bonus macet," : "";
        String levelInfo = newLevel > oldLevel
                ? " Selamat, naik ke level " + newLevel + "! Sekarang bisa beli motor baru di " + showroomName + "."
                : "";
        notifyUser(finishedTrip.passengerName + ", " + finishedTrip.passengerGender
                + ", sampai di " + finishedTrip.dropoffStreet + ", " + finishedTrip.dropoffArea
                + ". Otomatis membayar " + formatRupiah(earned) + jamInfo
                + " masuk ke tabungan. Saldo terakhir " + formatRupiah(savingsBalance)
                + ". Stamina sekarang " + stamina + " persen."
                + loveDecayMsg + levelInfo,
                ToneGenerator.TONE_PROP_BEEP2);

        if (finishedTrip.femalePassenger && canShowDialog()) {
            showMeetFemalePassengerDialog(finishedTrip.passengerName);
        }
    }

    private void showMeetFemalePassengerDialog(String womanName) {
        new AlertDialog.Builder(this)
                .setTitle("Kenalan dengan " + womanName)
                .setMessage(womanName + " (Perempuan) ramah dan nyaman mengobrol dengan " + driverName
                        + ".\nIngin berkenalan lebih dekat?")
                .setPositiveButton("Berpacaran (Di Luar)", (d, w) -> {
                    girlfriendName = womanName;
                    girlfriendLove = Math.max(MIN_LOVE_RELATIONSHIP, Math.min(MAX_LOVE_RELATIONSHIP, Math.max(girlfriendLove, 50)));
                    gfTripsSinceVisit = 0;
                    saveState();
                    refreshUI();
                    notifyUser("Selamat! " + driverName + " berpacaran dengan " + womanName
                            + " di luar. Cinta " + girlfriendLove + " persen.", ToneGenerator.TONE_PROP_ACK);
                })
                .setNeutralButton("Menikah (Di Rumah)", (d, w) -> {
                    wifeName = womanName;
                    wifeLove = Math.max(100, Math.min(MAX_LOVE_RELATIONSHIP, Math.max(wifeLove, 150)));
                    wifeTripsSinceVisit = 0;
                    saveState();
                    refreshUI();
                    notifyUser("Selamat! " + driverName + " menikah dengan " + womanName
                            + " di dalam rumah. Cinta " + wifeLove + " persen.", ToneGenerator.TONE_PROP_BEEP2);
                })
                .setNegativeButton("Cukup Teman", null)
                .show();
    }

    private void visitGirlfriend() {
        if (activeTrip != null) {
            notifyUser("Sedang mengantar penumpang.", ToneGenerator.TONE_PROP_NACK);
            return;
        }
        if (!hasGirlfriend()) {
            notifyUser("Belum memiliki pacar di luar.", ToneGenerator.TONE_PROP_NACK);
            return;
        }
        gfTripsSinceVisit = 0;
        girlfriendLove = Math.min(MAX_LOVE_RELATIONSHIP, girlfriendLove + 50);
        stamina = clamp(stamina + 10);
        saveState();
        refreshUI();
        notifyUser("Mengunjungi pacar " + girlfriendName + " di luar. Gratis, saldo tidak terpotong. Cinta sekarang "
                + girlfriendLove + " persen.", ToneGenerator.TONE_PROP_ACK);
    }

    private void visitWife() {
        if (activeTrip != null) {
            notifyUser("Sedang mengantar penumpang.", ToneGenerator.TONE_PROP_NACK);
            return;
        }
        if (!hasWife()) {
            notifyUser("Belum memiliki istri di rumah.", ToneGenerator.TONE_PROP_NACK);
            return;
        }
        if (savingsBalance < COST_VISIT_WIFE) {
            notifyUser("Saldo tidak cukup untuk mengunjungi istri di rumah (butuh Rp25.000).", ToneGenerator.TONE_PROP_NACK);
            return;
        }
        savingsBalance -= COST_VISIT_WIFE;
        wifeTripsSinceVisit = 0;
        wifeLove = Math.min(MAX_LOVE_RELATIONSHIP, wifeLove + 60);
        stamina = clamp(stamina + 15);
        saveState();
        refreshUI();
        announcePayment("Mengunjungi istri " + wifeName + " di rumah seharga " + formatRupiah(COST_VISIT_WIFE)
                + ". Cinta sekarang " + wifeLove + " persen.", false, false);
    }

    private void doEmergencyGig() {
        if (activeTrip != null) {
            notifyUser("Sedang mengantar penumpang.", ToneGenerator.TONE_PROP_NACK);
            return;
        }
        if (stamina < 10) {
            stamina = clamp(stamina + 15);
            saveState();
            refreshUI();
            notifyUser("Istirahat darurat di pinggir jalan. Stamina naik menjadi " + stamina + " persen.", ToneGenerator.TONE_PROP_BEEP);
            return;
        }
        savingsBalance += EMERGENCY_GIG_PAY;
        stamina = clamp(stamina - 8);
        hunger = clamp(hunger - 5);
        thirst = clamp(thirst - 5);
        saveState();
        refreshUI();
        notifyUser("Selesai kerja serabutan. Dapat " + formatRupiah(EMERGENCY_GIG_PAY)
                + ". Saldo terakhir " + formatRupiah(savingsBalance) + ".", ToneGenerator.TONE_PROP_BEEP);
    }

    // =========================================================================
    // Warung Sederhana, Tas Ransel, Keranjang, Swalayan & Toko Serbaguna
    // =========================================================================

    private interface CategoryPickListener {
        void onCategoryPicked(String category);
    }

    private AlertDialog showCategoryMenuDialog(AlertDialog existing, String title, List<String> categories,
                                               boolean isSwalayan, CategoryPickListener listener) {
        dismissDialogSafely(existing);
        String[] labels = new String[categories.size()];
        for (int i = 0; i < categories.size(); i++) {
            String cat = categories.get(i);
            int count = 0;
            if (isSwalayan) {
                for (GroceryItem g : swalayanItems) if (cat.equals(g.category)) count++;
            } else {
                for (StoreItem s : generalStoreItems) if (cat.equals(s.category)) count++;
            }
            labels[i] = cat + " (" + count + " barang)";
        }
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(title)
                .setItems(labels, (d, which) -> listener.onCategoryPicked(categories.get(which)))
                .setNegativeButton("Tutup", null)
                .create();
        dialog.show();
        return dialog;
    }

    private void openWarungCategoryDialog() {
        if (!canShowDialog()) return;
        if (activeTrip != null) {
            notifyUser("Sedang mengantar penumpang, selesaikan perjalanan dulu.", ToneGenerator.TONE_PROP_NACK);
            return;
        }
        dismissDialogSafely(warungDialog);

        int foodCount = 0;
        int drinkCount = 0;
        for (GroceryItem item : warungItems) {
            if (CAT_WARUNG_MAKANAN.equals(item.category)) foodCount++;
            else if (CAT_WARUNG_MINUMAN.equals(item.category)) drinkCount++;
        }

        String[] categories = {CAT_WARUNG_MAKANAN, CAT_WARUNG_MINUMAN};
        String[] labels = {
                CAT_WARUNG_MAKANAN + " (" + foodCount + " menu)",
                CAT_WARUNG_MINUMAN + " (" + drinkCount + " menu)"
        };

        warungDialog = new AlertDialog.Builder(this)
                .setTitle(warungName + " — Pilih Menu")
                .setItems(labels, (d, which) -> openWarungItemsDialog(categories[which]))
                .setNegativeButton("Tutup", (d, w) -> warungDialog = null)
                .create();
        warungDialog.show();
    }

    private void openWarungItemsDialog(String category) {
        if (!canShowDialog()) return;
        dismissDialogSafely(warungDialog);

        List<GroceryItem> filtered = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        for (GroceryItem item : warungItems) {
            if (!category.equals(item.category)) continue;
            filtered.add(item);
            labels.add(item.name + " - " + formatRupiah(item.price)
                    + " (+" + item.hungerDelta + "% lpr, +" + item.thirstDelta + "% aus, +" + item.staminaDelta + "% sta)");
        }

        boolean isDrink = CAT_WARUNG_MINUMAN.equals(category);
        String actionEatHere = isDrink ? "Minum di Tempat" : "Makan di Tempat";

        warungDialog = new AlertDialog.Builder(this)
                .setTitle(category + " | Tas " + backpackItems.size() + "/" + backpackCapacity)
                .setItems(labels.toArray(new String[0]), (dialog, which) -> {
                    GroceryItem chosen = filtered.get(which);
                    if (savingsBalance < chosen.price) {
                        playTone(ToneGenerator.TONE_PROP_NACK);
                        String failMsg = "Pembayaran gagal. Saldo tidak cukup untuk " + chosen.name + ".";
                        toast(failMsg);
                        speakQueued(failMsg);
                        openWarungItemsDialog(category);
                        return;
                    }

                    new AlertDialog.Builder(this)
                            .setTitle(chosen.name)
                            .setMessage("Harga " + formatRupiah(chosen.price) + ". Pilih cara menikmati:")
                            .setPositiveButton(actionEatHere, (d, w) -> {
                                savingsBalance -= chosen.price;
                                warungCount++;
                                hunger = clamp(hunger + chosen.hungerDelta);
                                thirst = clamp(thirst + chosen.thirstDelta);
                                stamina = clamp(stamina + chosen.staminaDelta);
                                saveState();
                                refreshUI();
                                announcePayment((isDrink ? "Minum " : "Makan ") + chosen.name
                                        + " di tempat. Lapar " + hunger + "%, haus " + thirst
                                        + "%, stamina " + stamina + "%.", true, false);
                                openWarungItemsDialog(category);
                            })
                            .setNeutralButton("Dibungkus (Masuk Ransel)", (d, w) -> {
                                if (backpackItems.size() >= backpackCapacity) {
                                    notifyUser("Tas ransel penuh (" + backpackItems.size() + "/" + backpackCapacity + ").",
                                            ToneGenerator.TONE_PROP_NACK);
                                    openWarungItemsDialog(category);
                                    return;
                                }
                                savingsBalance -= chosen.price;
                                warungCount++;
                                backpackItems.add(chosen.id);
                                saveState();
                                refreshUI();
                                announcePayment(chosen.name + " dibungkus dan otomatis masuk ke tas ransel ("
                                        + backpackItems.size() + "/" + backpackCapacity + ").", true, false);
                                openWarungItemsDialog(category);
                            })
                            .setNegativeButton("Batal", (d, w) -> openWarungItemsDialog(category))
                            .show();
                })
                .setNeutralButton("Kembali ke Kategori", (d, w) -> openWarungCategoryDialog())
                .setNegativeButton("Tutup", (d, w) -> warungDialog = null)
                .create();
        warungDialog.show();
    }

    private void moveToFridge(List<String> sourceList, int index, GroceryItem item, Runnable reopenDialog) {
        if (!hasFridge()) {
            notifyUser("Belum memiliki kulkas. Keluarkan Kulkas 2 Pintu di ruangan dapur terlebih dahulu.",
                    ToneGenerator.TONE_PROP_NACK);
            reopenDialog.run();
            return;
        }
        fridgeItems.add(sourceList.remove(index));
        saveState();
        refreshUI();
        notifyUser(item.name + " disimpan ke dalam kulkas (" + fridgeItems.size() + " barang).",
                ToneGenerator.TONE_PROP_ACK);
        reopenDialog.run();
    }

    private void moveGroceryToKitchen(List<String> sourceList, int index, GroceryItem item, Runnable reopenDialog) {
        sourceList.remove(index);
        inventory.put(item.id, getInvQty(item.id) + 1);
        roomKitchenItems.add(item.name);
        saveState();
        refreshUI();
        notifyUser(item.name + " dimasukkan ke ruangan dapur. Siap dimasak di dapur.",
                ToneGenerator.TONE_PROP_ACK);
        reopenDialog.run();
    }

    private void moveStoreItemToRoom(int index, StoreItem sItem, String roomLabel, Runnable reopenDialog) {
        basketStoreItems.remove(index);
        storeInventory.put(sItem.id, getStoreQty(sItem.id) + 1);
        String extra = applyCapacityUpgrade(sItem);
        stamina = clamp(stamina + sItem.staminaBonus);

        if ("Ruangan Dapur".equals(roomLabel)) roomKitchenItems.add(sItem.name);
        else if ("Ruangan Tempat Tidur".equals(roomLabel)) roomBedroomItems.add(sItem.name);
        else if ("Ruangan Santai Nonton TV".equals(roomLabel)) roomTvItems.add(sItem.name);

        saveState();
        refreshUI();
        notifyUser("Menaruh " + sItem.name + " di " + roomLabel + "." + extra,
                ToneGenerator.TONE_PROP_ACK);
        reopenDialog.run();
    }

    private void openBackpackDialog() {
        if (!canShowDialog()) return;
        dismissDialogSafely(backpackDialog);

        if (backpackItems.isEmpty()) {
            backpackDialog = new AlertDialog.Builder(this)
                    .setTitle("Tas Ransel Bekal (0/" + backpackCapacity + ")")
                    .setMessage("Tas ransel masih kosong.\n\nBelanja di " + swalayanName + ", bungkus di " + warungName + ", atau pindahkan dari Keranjang Rumah.")
                    .setPositiveButton("Tutup", (d, w) -> backpackDialog = null)
                    .create();
            backpackDialog.show();
            return;
        }

        List<String> labels = new ArrayList<>();
        for (int i = 0; i < backpackItems.size(); i++) {
            GroceryItem item = getGroceryById(backpackItems.get(i));
            if (item != null) {
                labels.add((i + 1) + ". " + item.name + " (+" + item.hungerDelta + "% lpr, +"
                        + item.thirstDelta + "% aus, +" + item.staminaDelta + "% sta)");
            }
        }

        backpackDialog = new AlertDialog.Builder(this)
                .setTitle("Tas Ransel Bekal (" + backpackItems.size() + "/" + backpackCapacity + ")")
                .setItems(labels.toArray(new String[0]), (dialog, which) -> {
                    if (which < 0 || which >= backpackItems.size()) return;
                    GroceryItem item = getGroceryById(backpackItems.get(which));
                    if (item == null) return;
                    new AlertDialog.Builder(this)
                            .setTitle(item.name)
                            .setMessage("Pilih tindakan untuk " + item.name + ":")
                            .setPositiveButton("Dimakan / Diminum", (d, w) -> {
                                backpackItems.remove(which);
                                hunger = clamp(hunger + item.hungerDelta);
                                thirst = clamp(thirst + item.thirstDelta);
                                stamina = clamp(stamina + item.staminaDelta);
                                saveState();
                                refreshUI();
                                notifyUser("Menyantap bekal " + item.name + ". Lapar " + hunger
                                        + "%, haus " + thirst + "%, stamina " + stamina + "%.",
                                        ToneGenerator.TONE_PROP_ACK);
                                openBackpackDialog();
                            })
                            .setNeutralButton("Masukkan Dapur", (d, w) ->
                                    moveGroceryToKitchen(backpackItems, which, item, this::openBackpackDialog))
                            .setNegativeButton("Masukkan Kulkas", (d, w) ->
                                    moveToFridge(backpackItems, which, item, this::openBackpackDialog))
                            .show();
                })
                .setNegativeButton("Tutup", (dialog, which) -> backpackDialog = null)
                .create();
        backpackDialog.show();
    }

    private void openBasketDialog() {
        if (!canShowDialog()) return;
        dismissDialogSafely(basketDialog);

        int total = getTotalBasketCount();
        if (total == 0) {
            basketDialog = new AlertDialog.Builder(this)
                    .setTitle("Keranjang Kebutuhan Rumah (0/" + basketCapacity + ")")
                    .setMessage("Keranjang masih kosong.\n\nBelanja di " + swalayanName + " atau " + generalStoreName + " untuk mengisi keranjang.")
                    .setPositiveButton("Tutup", (d, w) -> basketDialog = null)
                    .create();
            basketDialog.show();
            return;
        }

        List<String> labels = new ArrayList<>();
        final List<Boolean> isStoreEntry = new ArrayList<>();
        final List<Integer> entryIndex = new ArrayList<>();

        for (int i = 0; i < basketStoreItems.size(); i++) {
            StoreItem sItem = getStoreItemById(basketStoreItems.get(i));
            if (sItem != null) {
                labels.add((labels.size() + 1) + ". [Toko] " + sItem.name + " (" + sItem.category + ")");
                isStoreEntry.add(true);
                entryIndex.add(i);
            }
        }
        for (int i = 0; i < basketItems.size(); i++) {
            GroceryItem gItem = getGroceryById(basketItems.get(i));
            if (gItem != null) {
                labels.add((labels.size() + 1) + ". [Swalayan] " + gItem.name + " (" + gItem.category + ")");
                isStoreEntry.add(false);
                entryIndex.add(i);
            }
        }

        basketDialog = new AlertDialog.Builder(this)
                .setTitle("Keranjang Kebutuhan Rumah (" + total + "/" + basketCapacity + ")")
                .setItems(labels.toArray(new String[0]), (dialog, which) -> {
                    boolean store = isStoreEntry.get(which);
                    int idx = entryIndex.get(which);

                    if (store) {
                        StoreItem sItem = getStoreItemById(basketStoreItems.get(idx));
                        if (sItem == null) return;
                        boolean isBedRoom = "kasur_bantal_guling".equals(sItem.id) || "lemari".equals(sItem.id);
                        boolean isKitchen = "spatula".equals(sItem.id) || "wajan".equals(sItem.id)
                                || "panci_set".equals(sItem.id) || "kompor".equals(sItem.id)
                                || "peralatan_makan_minum".equals(sItem.id) || "rice_cooker".equals(sItem.id)
                                || "microwave".equals(sItem.id) || "blender".equals(sItem.id);
                        boolean isElec = CAT_TOKO_ELEKTRONIK.equals(sItem.category);

                        AlertDialog.Builder b = new AlertDialog.Builder(this)
                                .setTitle(sItem.name)
                                .setMessage("Pilih ruangan tujuan untuk " + sItem.name + ":");
                        if (isKitchen) {
                            b.setPositiveButton("Masukkan ke Ruangan Dapur", (d, w) ->
                                    moveStoreItemToRoom(idx, sItem, "Ruangan Dapur", this::openBasketDialog));
                        } else if (isBedRoom) {
                            b.setPositiveButton("Masukkan ke Kamar Tidur", (d, w) ->
                                    moveStoreItemToRoom(idx, sItem, "Ruangan Tempat Tidur", this::openBasketDialog));
                        } else if (isElec) {
                            b.setPositiveButton("Ruangan Santai Nonton TV", (d, w) ->
                                    moveStoreItemToRoom(idx, sItem, "Ruangan Santai Nonton TV", this::openBasketDialog));
                        } else {
                            b.setPositiveButton("Pasang di Rumah", (d, w) ->
                                    moveStoreItemToRoom(idx, sItem, "Ruangan Santai Nonton TV", this::openBasketDialog));
                        }
                        if (isElec) {
                            b.setNeutralButton("Masukkan ke Dapur", (d, w) ->
                                    moveStoreItemToRoom(idx, sItem, "Ruangan Dapur", this::openBasketDialog));
                        }
                        b.setNegativeButton("Batal", (d, w) -> openBasketDialog());
                        b.show();
                    } else {
                        String itemId = basketItems.get(idx);
                        GroceryItem gItem = getGroceryById(itemId);
                        if (gItem == null) return;
                        boolean isBath = CAT_SWALAYAN_MANDI.equals(gItem.category);

                        if (isBath) {
                            new AlertDialog.Builder(this)
                                    .setTitle(gItem.name)
                                    .setMessage("Peralatan mandi bisa dipakai hingga 10 kali mandi.")
                                    .setPositiveButton("Masukkan ke Kamar Mandi", (d, w) -> {
                                        basketItems.remove(idx);
                                        inventory.put(itemId, getInvQty(itemId) + 1);
                                        roomBathItems.add(gItem.name);
                                        bathUsesLeft += BATH_MAX_USES_PER_ITEM;
                                        saveState();
                                        refreshUI();
                                        notifyUser(gItem.name + " dimasukkan ke kamar mandi. Sisa pakai mandi: "
                                                + bathUsesLeft + " kali.", ToneGenerator.TONE_PROP_ACK);
                                        openBasketDialog();
                                    })
                                    .setNegativeButton("Batal", (d, w) -> openBasketDialog())
                                    .show();
                        } else {
                            new AlertDialog.Builder(this)
                                    .setTitle(gItem.name)
                                    .setMessage("Pilih tempat menyimpan " + gItem.name + ":")
                                    .setPositiveButton("Masukkan ke Dapur", (d, w) ->
                                            moveGroceryToKitchen(basketItems, idx, gItem, this::openBasketDialog))
                                    .setNeutralButton("Masukkan ke Kulkas", (d, w) ->
                                            moveToFridge(basketItems, idx, gItem, this::openBasketDialog))
                                    .setNegativeButton("Batal", (d, w) -> openBasketDialog())
                                    .show();
                        }
                    }
                })
                .setNegativeButton("Tutup", (dialog, which) -> basketDialog = null)
                .create();
        basketDialog.show();
    }

    private void openSwalayanCategoryDialog() {
        if (!canShowDialog()) return;
        if (activeTrip != null) {
            notifyUser("Sedang mengantar penumpang, selesaikan perjalanan dulu.", ToneGenerator.TONE_PROP_NACK);
            return;
        }
        Set<String> cats = new LinkedHashSet<>();
        cats.add(CAT_SWALAYAN_DAPUR);
        cats.add(CAT_SWALAYAN_MANDI);
        cats.add(CAT_SWALAYAN_CAMILAN);
        cats.add(CAT_SWALAYAN_MINUM_ES);
        cats.add(CAT_SWALAYAN_OBAT);
        swalayanDialog = showCategoryMenuDialog(swalayanDialog, swalayanName + " — Pilih Kebutuhan",
                new ArrayList<>(cats), true, this::openSwalayanItemsDialog);
    }

    private void openSwalayanItemsDialog(String category) {
        if (!canShowDialog()) return;
        dismissDialogSafely(swalayanDialog);

        List<GroceryItem> filtered = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        for (GroceryItem item : swalayanItems) {
            if (!category.equals(item.category)) continue;
            filtered.add(item);
            String effect = item.staminaDelta > 0 ? " | Sta +" + item.staminaDelta + "%" : "";
            labels.add(item.name + " - " + formatRupiah(item.price) + " (Stok: " + getInvQty(item.id) + effect + ")");
        }

        swalayanDialog = new AlertDialog.Builder(this)
                .setTitle(category + " | Tas " + backpackItems.size() + "/" + backpackCapacity
                        + " | Krj " + getTotalBasketCount() + "/" + basketCapacity)
                .setItems(labels.toArray(new String[0]), (dialog, which) -> {
                    GroceryItem chosen = filtered.get(which);
                    if (savingsBalance < chosen.price) {
                        playTone(ToneGenerator.TONE_PROP_NACK);
                        String failMsg = "Pembayaran gagal. Saldo tidak cukup untuk " + chosen.name + ".";
                        toast(failMsg);
                        speakQueued(failMsg);
                        openSwalayanItemsDialog(category);
                        return;
                    }

                    boolean canBackpack = isEdibleGrocery(chosen) && backpackItems.size() < backpackCapacity;
                    boolean canBasket = getTotalBasketCount() < basketCapacity;

                    if (canBackpack || canBasket) {
                        AlertDialog.Builder choice = new AlertDialog.Builder(this)
                                .setTitle("Simpan " + chosen.name)
                                .setMessage("Harga " + formatRupiah(chosen.price) + ". Masukkan ke mana?");
                        if (canBackpack) {
                            choice.setPositiveButton("Tas Ransel (" + backpackItems.size() + "/" + backpackCapacity + ")", (d, w) -> {
                                savingsBalance -= chosen.price;
                                backpackItems.add(chosen.id);
                                groceryCount++;
                                saveState();
                                refreshUI();
                                announcePayment("Membeli 1 " + chosen.name + " masuk ke tas ransel.", true, false);
                                openSwalayanItemsDialog(category);
                            });
                        }
                        if (canBasket) {
                            choice.setNeutralButton("Keranjang (" + getTotalBasketCount() + "/" + basketCapacity + ")", (d, w) -> {
                                savingsBalance -= chosen.price;
                                basketItems.add(chosen.id);
                                groceryCount++;
                                saveState();
                                refreshUI();
                                announcePayment("Membeli 1 " + chosen.name + " masuk ke keranjang rumah.", true, false);
                                openSwalayanItemsDialog(category);
                            });
                        }
                        choice.setNegativeButton("Batal", (d, w) -> openSwalayanItemsDialog(category));
                        choice.show();
                    } else {
                        savingsBalance -= chosen.price;
                        inventory.put(chosen.id, getInvQty(chosen.id) + 1);
                        groceryCount++;
                        if (chosen.staminaDelta > 0) stamina = clamp(stamina + chosen.staminaDelta);
                        if (chosen.hungerDelta > 0) hunger = clamp(hunger + chosen.hungerDelta);
                        if (chosen.thirstDelta > 0) thirst = clamp(thirst + chosen.thirstDelta);
                        saveState();
                        refreshUI();
                        announcePayment("Membeli 1 " + chosen.name + " seharga " + formatRupiah(chosen.price) + ".", true, false);
                        openSwalayanItemsDialog(category);
                    }
                })
                .setNeutralButton("Kembali ke Kategori", (dialog, which) -> openSwalayanCategoryDialog())
                .setNegativeButton("Tutup", (dialog, which) -> swalayanDialog = null)
                .create();
        swalayanDialog.show();
    }

    private void openGeneralStoreCategoryDialog() {
        if (!canShowDialog()) return;
        if (activeTrip != null) {
            notifyUser("Sedang mengantar penumpang, selesaikan perjalanan dulu.", ToneGenerator.TONE_PROP_NACK);
            return;
        }
        Set<String> cats = new LinkedHashSet<>();
        cats.add(CAT_TOKO_TAS);
        cats.add(CAT_TOKO_RUMAH);
        cats.add(CAT_TOKO_ELEKTRONIK);
        generalStoreDialog = showCategoryMenuDialog(generalStoreDialog, generalStoreName + " — Pilih Kebutuhan",
                new ArrayList<>(cats), false, this::openGeneralStoreItemsDialog);
    }

    private void openGeneralStoreItemsDialog(String category) {
        if (!canShowDialog()) return;
        dismissDialogSafely(generalStoreDialog);

        List<StoreItem> filtered = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        for (StoreItem item : generalStoreItems) {
            if (!category.equals(item.category)) continue;
            filtered.add(item);
            StringBuilder bonus = new StringBuilder();
            if (item.backpackCapUpgrade > 0) {
                bonus.append(backpackCapacity >= item.backpackCapUpgrade ? " [AKTIF/LEWAT]" : " Kapasitas->" + item.backpackCapUpgrade);
            } else if (item.basketCapUpgrade > 0) {
                bonus.append(basketCapacity >= item.basketCapUpgrade ? " [AKTIF/LEWAT]" : " Kapasitas->" + item.basketCapUpgrade);
            } else {
                if (item.sleepBonus > 0) bonus.append(" Tidur+").append(item.sleepBonus);
                if (item.cookBonus > 0) bonus.append(" Masak+").append(item.cookBonus);
            }
            labels.add(item.name + " - " + formatRupiah(item.price) + " (Di Rumah: " + getStoreQty(item.id) + bonus + ")");
        }

        generalStoreDialog = new AlertDialog.Builder(this)
                .setTitle(category + " | Krj " + getTotalBasketCount() + "/" + basketCapacity)
                .setItems(labels.toArray(new String[0]), (dialog, which) -> {
                    StoreItem chosen = filtered.get(which);
                    if (chosen.backpackCapUpgrade > 0 && backpackCapacity >= chosen.backpackCapUpgrade) {
                        toast("Kapasitas tas ransel saat ini sudah " + backpackCapacity + " atau lebih besar.");
                        openGeneralStoreItemsDialog(category);
                        return;
                    }
                    if (chosen.basketCapUpgrade > 0 && basketCapacity >= chosen.basketCapUpgrade) {
                        toast("Kapasitas keranjang rumah saat ini sudah " + basketCapacity + " atau lebih besar.");
                        openGeneralStoreItemsDialog(category);
                        return;
                    }
                    if (savingsBalance < chosen.price) {
                        playTone(ToneGenerator.TONE_PROP_NACK);
                        String failMsg = "Pembayaran gagal. Saldo tidak cukup untuk " + chosen.name + ".";
                        toast(failMsg);
                        speakQueued(failMsg);
                        openGeneralStoreItemsDialog(category);
                        return;
                    }
                    if (getTotalBasketCount() >= basketCapacity) {
                        notifyUser("Keranjang kebutuhan rumah penuh (" + getTotalBasketCount() + "/" + basketCapacity
                                + "). Pulang ke rumah untuk mengeluarkannya.", ToneGenerator.TONE_PROP_NACK);
                        openGeneralStoreItemsDialog(category);
                        return;
                    }

                    savingsBalance -= chosen.price;
                    basketStoreItems.add(chosen.id);
                    generalStoreCount++;
                    saveState();
                    refreshUI();
                    announcePayment("Membeli " + chosen.name + " seharga " + formatRupiah(chosen.price)
                            + ". Langsung masuk ke keranjang kebutuhan rumah ("
                            + getTotalBasketCount() + "/" + basketCapacity + ").", true, false);
                    openGeneralStoreItemsDialog(category);
                })
                .setNeutralButton("Kembali ke Kategori", (dialog, which) -> openGeneralStoreCategoryDialog())
                .setNegativeButton("Tutup", (dialog, which) -> generalStoreDialog = null)
                .create();
        generalStoreDialog.show();
    }

    private String applyCapacityUpgrade(StoreItem chosen) {
        if (chosen.backpackCapUpgrade > 0 && chosen.backpackCapUpgrade > backpackCapacity) {
            backpackCapacity = chosen.backpackCapUpgrade;
            return " Kapasitas tas ransel sekarang " + backpackCapacity + ".";
        }
        if (chosen.basketCapUpgrade > 0 && chosen.basketCapUpgrade > basketCapacity) {
            basketCapacity = chosen.basketCapUpgrade;
            return " Kapasitas keranjang rumah sekarang " + basketCapacity + ".";
        }
        return "";
    }

    // =========================================================================
    // Showroom Motor & SPBU
    // =========================================================================

    private void openShowroomBrandDialog() {
        if (!canShowDialog()) return;
        if (activeTrip != null) {
            notifyUser("Sedang mengantar penumpang, selesaikan perjalanan dulu.", ToneGenerator.TONE_PROP_NACK);
            return;
        }
        dismissDialogSafely(showroomDialog);

        String[] brands = {BRAND_HONDA, BRAND_YAMAHA, BRAND_SUZUKI, BRAND_KAWASAKI};
        String[] labels = new String[brands.length];
        for (int i = 0; i < brands.length; i++) {
            int count = 0;
            for (Motorcycle m : showroomMotors) if (brands[i].equals(m.brand) && !m.starterBike) count++;
            labels[i] = brands[i] + " (" + count + " motor)";
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle(showroomName + " — Pilih Merek (Lv." + getDriverLevel() + ")")
                .setItems(labels, (d, which) -> {
                    showroomDialog = null;
                    openShowroomByBrandDialog(brands[which]);
                });

        Motorcycle currentMotor = getActiveMotor();
        if (!currentMotor.starterBike && currentMotor.price > 0L) {
            long sellPrice = Math.round(currentMotor.price * 0.75);
            builder.setNeutralButton("Jual " + currentMotor.name + " (" + formatRupiah(sellPrice) + ")", (d, w) -> {
                if (!canShowDialog()) return;
                new AlertDialog.Builder(this)
                        .setTitle("Konfirmasi Jual Motor")
                        .setMessage("Jual " + currentMotor.name + " seharga " + formatRupiah(sellPrice) + " dan kembali memakai Honda Grand?")
                        .setPositiveButton("Ya, Jual", (dlg, wh) -> {
                            savingsBalance += sellPrice;
                            activeMotorId = STARTER_MOTOR_ID;
                            fuelLiters = getMotorById(STARTER_MOTOR_ID).tankLiters;
                            saveState();
                            refreshUI();
                            notifyUser(currentMotor.name + " terjual seharga " + formatRupiah(sellPrice) + ". Kembali memakai Honda Grand.",
                                    ToneGenerator.TONE_PROP_BEEP2);
                        })
                        .setNegativeButton("Batal", null)
                        .show();
            });
        }

        builder.setNegativeButton("Tutup", (d, w) -> showroomDialog = null);
        showroomDialog = builder.create();
        showroomDialog.show();
    }

    private void openShowroomByBrandDialog(String brand) {
        if (!canShowDialog()) return;
        dismissDialogSafely(showroomDialog);

        int driverLevel = getDriverLevel();
        Motorcycle currentMotor = getActiveMotor();
        List<String> labels = new ArrayList<>();
        List<Motorcycle> options = new ArrayList<>();

        for (Motorcycle m : showroomMotors) {
            if (!brand.equals(m.brand) || m.starterBike) continue;
            options.add(m);
            String status = m.id.equals(currentMotor.id)
                    ? " [DIPAKAI]"
                    : (driverLevel < m.minLevelToBuy ? " [Butuh Lv." + m.minLevelToBuy + "]" : " [Bisa Beli]");
            labels.add(m.name + " (" + m.category + ", " + m.cc + " cc, " + m.maxSpeedKmh + " km/j, " + m.tankLiters + "L) - "
                    + formatRupiah(m.price) + status);
        }

        showroomDialog = new AlertDialog.Builder(this)
                .setTitle(showroomName + " — " + brand + " (Saldo " + formatRupiah(savingsBalance) + ")")
                .setItems(labels.toArray(new String[0]), (dialog, which) -> {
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
                        notifyUser("Pembayaran gagal. Saldo tabungan tidak cukup untuk membeli " + chosen.name + ".", ToneGenerator.TONE_PROP_NACK);
                        return;
                    }
                    savingsBalance -= chosen.price;
                    activeMotorId = chosen.id;
                    fuelLiters = chosen.tankLiters;
                    saveState();
                    refreshUI();
                    announcePayment("Pembayaran tersimpan. Membeli " + chosen.name + " seharga " + formatRupiah(chosen.price)
                            + ". Tangki penuh " + formatLiters(chosen.tankLiters) + ".", false, true);
                })
                .setNeutralButton("Kembali ke Merek", (d, w) -> openShowroomBrandDialog())
                .setNegativeButton("Tutup", (d, w) -> showroomDialog = null)
                .create();
        showroomDialog.show();
    }

    private void openSpbuDialog() {
        if (!canShowDialog()) return;
        if (activeTrip != null) {
            notifyUser("Sedang mengantar penumpang, selesaikan perjalanan dulu.", ToneGenerator.TONE_PROP_NACK);
            return;
        }
        dismissDialogSafely(spbuDialog);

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
            long totalCost = fuelPrices[selectedFuelIdx[0]] * selectedLiters[0];
            double projectedFuel = Math.min(motor.tankLiters, fuelLiters + selectedLiters[0]);
            String bonus = selectedFuelIdx[0] == 1 ? " | Bonus stamina +" + (selectedLiters[0] * 2) + "%" : "";
            tvSummary.setText("Jenis: " + fuelNames[selectedFuelIdx[0]]
                    + "\nJumlah: " + selectedLiters[0] + " Liter"
                    + "\nTotal Bayar: " + formatRupiah(totalCost)
                    + "\nEstimasi BBM: " + formatLiters(projectedFuel) + " / " + formatLiters(motor.tankLiters) + bonus);
        };

        btnPertalite.setOnClickListener(v -> { selectedFuelIdx[0] = 0; updateSummary.run(); });
        btnPertamax.setOnClickListener(v -> { selectedFuelIdx[0] = 1; updateSummary.run(); });
        seekLiters.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int progress, boolean fromUser) { selectedLiters[0] = progress + 1; updateSummary.run(); }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        updateSummary.run();

        spbuDialog = new AlertDialog.Builder(this)
                .setTitle("SPBU Surabaya & Sidoarjo")
                .setView(container)
                .setPositiveButton("Isi Bensin", (dialog, which) -> {
                    spbuDialog = null;
                    String name = fuelNames[selectedFuelIdx[0]];
                    long totalCost = fuelPrices[selectedFuelIdx[0]] * selectedLiters[0];
                    if (savingsBalance < totalCost) {
                        notifyUser("Pembayaran gagal. Saldo tidak cukup untuk mengisi " + selectedLiters[0] + " liter " + name + ".", ToneGenerator.TONE_PROP_NACK);
                        return;
                    }
                    savingsBalance -= totalCost;
                    fuelLiters = Math.min(motor.tankLiters, fuelLiters + selectedLiters[0]);
                    if (selectedFuelIdx[0] == 1) stamina = clamp(stamina + (selectedLiters[0] * 2));
                    saveState();
                    refreshUI();
                    announcePayment("Pembayaran tersimpan. Isi " + name + " " + selectedLiters[0] + " liter, total "
                            + formatRupiah(totalCost) + ". BBM sekarang " + formatLiters(fuelLiters) + ".", false, false);
                })
                .setNegativeButton("Batal", (dialog, which) -> spbuDialog = null)
                .create();
        spbuDialog.show();
    }

    // =========================================================================
    // Rumah (5 Ruangan: Dapur, Kamar Mandi, Tempat Tidur, Keluarga, Santai TV)
    // =========================================================================

    private String buildHomeStatusText() {
        int sleepBonus = getSleepElectronicsBonus();
        int cookBonus = getCookElectronicsBonus();
        String wifeInfo = hasWife() ? "Istri: " + wifeName + " (" + wifeLove + "%)" : "Belum ada istri di rumah";
        return "Alamat: " + homeAddress + "\n"
                + wifeInfo + "\n"
                + "Stamina: " + stamina + "% | Lapar: " + hunger + "% | Haus: " + thirst + "%\n"
                + "Keranjang Kebutuhan: " + getTotalBasketCount() + "/" + basketCapacity
                + " | Kulkas: " + (hasFridge() ? fridgeItems.size() + " barang" : "Belum punya") + "\n\n"
                + "5 Ruangan Rumah:\n"
                + "1. Ruangan Dapur: " + (hasKitchenGear() ? "Siap masak" : "Kosong (masukkan alat masak dari keranjang)") + "\n"
                + "2. Ruangan Kamar Mandi: Sisa pakai mandi " + bathUsesLeft + " kali\n"
                + "3. Ruangan Tempat Tidur: " + (roomBedroomItems.isEmpty() ? "Tikar" : roomBedroomItems.size() + " perabot") + " (Tidur -> 100%)\n"
                + "4. Ruangan Keluarga: Santai bersama\n"
                + "5. Ruangan Santai Nonton TV: " + roomTvItems.size() + " elektronik terpasang\n"
                + "Bonus Tidur +" + sleepBonus + "% | Bonus Masak +" + cookBonus + "%\n";
    }

    private void goHome() {
        if (!canShowDialog()) return;
        if (activeTrip != null) {
            notifyUser("Tunggu penumpang sampai tujuan dulu sebelum pulang.", ToneGenerator.TONE_PROP_NACK);
            return;
        }
        dismissDialogSafely(homeDialog);

        ScrollView scroll = new ScrollView(this);
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        container.setPadding(p, p, p, p);

        final TextView tvRoom = new TextView(this);
        tvRoom.setText(buildHomeStatusText());
        container.addView(tvRoom);

        final TextView tvLog = new TextView(this);
        tvLog.setTextColor(Color.parseColor("#2E7D32"));
        tvLog.setPadding(0, dp(8), 0, dp(8));
        tvLog.setText("Pilih ruangan rumah Anda.");
        container.addView(tvLog);

        Button btnKitchen = new Button(this);
        btnKitchen.setText("1. Ruangan Dapur (Masak & Bekal)");
        btnKitchen.setAllCaps(false);
        container.addView(btnKitchen);

        Button btnBathRoom = new Button(this);
        btnBathRoom.setText("2. Ruangan Kamar Mandi (Sisa " + bathUsesLeft + "x)");
        btnBathRoom.setAllCaps(false);
        container.addView(btnBathRoom);

        Button btnBedroom = new Button(this);
        btnBedroom.setText("3. Ruangan Tempat Tidur (Tidur -> 100%)");
        btnBedroom.setAllCaps(false);
        container.addView(btnBedroom);

        Button btnFamilyRoom = new Button(this);
        btnFamilyRoom.setText("4. Ruangan Keluarga (Santai)");
        btnFamilyRoom.setAllCaps(false);
        container.addView(btnFamilyRoom);

        Button btnTvRoom = new Button(this);
        btnTvRoom.setText("5. Ruangan Santai Nonton TV (" + roomTvItems.size() + " brg)");
        btnTvRoom.setAllCaps(false);
        container.addView(btnTvRoom);

        scroll.addView(container);

        btnKitchen.setOnClickListener(v -> {
            List<GroceryItem> usableFood = new ArrayList<>();
            List<String> foodLabels = new ArrayList<>();
            List<GroceryItem> allFoodSources = new ArrayList<>();
            allFoodSources.addAll(warungItems);
            allFoodSources.addAll(swalayanItems);
            for (GroceryItem item : allFoodSources) {
                int qty = getInvQty(item.id);
                if (qty > 0 && isEdibleGrocery(item)) {
                    usableFood.add(item);
                    foodLabels.add(item.name + " (Stok: " + qty + " | +" + item.hungerDelta + "% lpr, +"
                            + item.thirstDelta + "% aus, +" + item.staminaDelta + "% sta)");
                }
            }
            if (usableFood.isEmpty()) {
                toast("Stok bahan/makanan di dapur kosong. Masukkan dari tas ransel atau keranjang.");
                return;
            }
            boolean kitchenNow = hasKitchenGear();
            new AlertDialog.Builder(this)
                    .setTitle(kitchenNow ? "Dapur — Pilih Masakan" : "Dapur Darurat (Tanpa Alat Masak)")
                    .setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, foodLabels), (d, which) -> {
                        GroceryItem item = usableFood.get(which);
                        int curQty = getInvQty(item.id);
                        if (curQty <= 0) return;
                        inventory.put(item.id, curQty - 1);
                        int elecCookBonus = getCookElectronicsBonus();
                        int kitchenBonus = kitchenNow ? 10 : 0;
                        stamina = clamp(stamina + item.staminaDelta + kitchenBonus + (elecCookBonus / 2));
                        hunger = clamp(hunger + item.hungerDelta + (kitchenNow ? 8 : 0) + (elecCookBonus / 2));
                        thirst = clamp(thirst + item.thirstDelta);
                        if (hasWife()) {
                            wifeLove = Math.min(MAX_LOVE_RELATIONSHIP, wifeLove + (kitchenNow ? 10 : 4));
                        }
                        saveState();
                        refreshUI();
                        tvRoom.setText(buildHomeStatusText());
                        String msg = (kitchenNow ? "Memasak " : "Menyantap ") + item.name + " di dapur.";
                        tvLog.setText("Terakhir: " + msg);
                        notifyUser(msg, ToneGenerator.TONE_PROP_ACK);
                    })
                    .setNegativeButton("Tutup", null)
                    .show();
        });

        btnBathRoom.setOnClickListener(v -> {
            if (bathUsesLeft <= 0) {
                toast("Peralatan mandi habis! Beli di Swalayan dan masukkan ke kamar mandi.");
                notifyUser("Peralatan mandi di kamar mandi sudah habis.", ToneGenerator.TONE_PROP_NACK);
                return;
            }
            bathUsesLeft--;
            int bonus = getSleepElectronicsBonus() / 2;
            stamina = clamp(stamina + 18 + bonus);
            if (hasWife()) {
                wifeLove = Math.min(MAX_LOVE_RELATIONSHIP, wifeLove + 8);
            }
            saveState();
            refreshUI();
            tvRoom.setText(buildHomeStatusText());
            btnBathRoom.setText("2. Ruangan Kamar Mandi (Sisa " + bathUsesLeft + "x)");
            String msg = "Selesai mandi di kamar mandi. Sisa pakai peralatan mandi: " + bathUsesLeft + " kali.";
            tvLog.setText("Terakhir: " + msg);
            notifyUser(msg, ToneGenerator.TONE_PROP_ACK);
        });

        btnBedroom.setOnClickListener(v -> {
            stamina = 100;
            hunger = clamp(hunger - 5);
            thirst = clamp(thirst - 5);
            if (hasWife()) {
                wifeLove = Math.min(MAX_LOVE_RELATIONSHIP, wifeLove + 10);
            }
            saveState();
            refreshUI();
            tvRoom.setText(buildHomeStatusText());
            String msg = "Tidur nyenyak di rumah. Stamina langsung kembali ke 100 persen.";
            tvLog.setText("Terakhir: " + msg);
            notifyUser(msg, ToneGenerator.TONE_PROP_ACK);
        });

        btnFamilyRoom.setOnClickListener(v -> {
            int staGain = 10;
            stamina = clamp(stamina + staGain);
            if (hasWife()) {
                wifeLove = Math.min(MAX_LOVE_RELATIONSHIP, wifeLove + 15);
            }
            saveState();
            refreshUI();
            tvRoom.setText(buildHomeStatusText());
            String msg = "Bersantai di ruangan keluarga. Stamina +" + staGain + "%.";
            tvLog.setText("Terakhir: " + msg);
            notifyUser(msg, ToneGenerator.TONE_PROP_ACK);
        });

        btnTvRoom.setOnClickListener(v -> {
            boolean hasTv = getStoreQty("televisi") > 0;
            int elecCount = roomTvItems.size();
            int staGain = (hasTv ? 15 : 8) + Math.min(15, elecCount * 2);
            stamina = clamp(stamina + staGain);
            if (hasWife()) {
                wifeLove = Math.min(MAX_LOVE_RELATIONSHIP, wifeLove + 12);
            }
            saveState();
            refreshUI();
            tvRoom.setText(buildHomeStatusText());
            String msg = hasTv
                    ? "Santai menonton TV di ruangan santai nonton TV. Stamina +" + staGain + "%."
                    : "Bersantai di ruangan santai nonton TV. Stamina +" + staGain + "%.";
            tvLog.setText("Terakhir: " + msg);
            notifyUser(msg, ToneGenerator.TONE_PROP_ACK);
        });

        homeDialog = new AlertDialog.Builder(this)
                .setTitle("Di Dalam Rumah (" + driverName + ")")
                .setView(scroll)
                .setNegativeButton("Keluar Rumah", (dialog, which) -> {
                    homeDialog = null;
                    saveState();
                    notifyUser("Keluar dari rumah di " + homeAddress + ".", ToneGenerator.TONE_PROP_BEEP);
                })
                .create();
        homeDialog.show();
    }

    private EditText addLabeledEditText(LinearLayout container, String label, String initialValue, int inputType, boolean topPad) {
        TextView tv = new TextView(this);
        tv.setText(label);
        if (topPad) tv.setPadding(0, dp(10), 0, 0);
        container.addView(tv);
        EditText et = new EditText(this);
        et.setText(initialValue);
        et.setInputType(inputType);
        container.addView(et);
        return et;
    }

    private void openSettingsDialog() {
        if (!canShowDialog()) return;
        if (activeTrip != null) {
            toast("Pengaturan bisa dibuka setelah penumpang turun.");
            return;
        }
        dismissDialogSafely(settingsDialog);

        final int[] tempVolume = {ttsVolumePercent};
        final int[] tempRate = {ttsRatePercent};
        final String[] tempMode = {ttsSpeechMode};

        ScrollView scroll = new ScrollView(this);
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        container.setPadding(p, p, p, p);

        final EditText etName = addLabeledEditText(container, "Nama Karakter Tukang Ojek:", driverName,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS, false);
        final EditText etHome = addLabeledEditText(container, "Alamat Rumah:", homeAddress,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, true);
        final EditText etWarung = addLabeledEditText(container, "Nama Warung Sederhana:", warungName,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS, true);
        final EditText etSwalayan = addLabeledEditText(container, "Nama Swalayan:", swalayanName,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS, true);
        final EditText etShowroom = addLabeledEditText(container, "Nama Showroom Motor:", showroomName,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS, true);
        final EditText etStore = addLabeledEditText(container, "Nama Toko Serbaguna:", generalStoreName,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS, true);

        final TextView lblMode = new TextView(this);
        lblMode.setPadding(0, dp(12), 0, dp(4));
        container.addView(lblMode);

        Button btnModeDefault = new Button(this);
        btnModeDefault.setText("Default Aplikasi (id-ID + Atur Kecepatan)");
        btnModeDefault.setAllCaps(false);
        container.addView(btnModeDefault);

        Button btnModeSystem = new Button(this);
        btnModeSystem.setText("Pengaturan Sistem HP Pengguna");
        btnModeSystem.setAllCaps(false);
        container.addView(btnModeSystem);

        final TextView lblVol = new TextView(this);
        lblVol.setPadding(0, dp(12), 0, dp(4));
        container.addView(lblVol);

        final SeekBar seekVol = new SeekBar(this);
        seekVol.setMax(MAX_TTS_VOLUME);
        seekVol.setProgress(tempVolume[0]);
        container.addView(seekVol);

        final TextView lblRate = new TextView(this);
        lblRate.setPadding(0, dp(12), 0, dp(4));
        container.addView(lblRate);

        final SeekBar seekRate = new SeekBar(this);
        seekRate.setMax(MAX_TTS_RATE - MIN_TTS_RATE);
        seekRate.setProgress(tempRate[0] - MIN_TTS_RATE);
        container.addView(seekRate);

        Runnable refreshModeUi = () -> {
            boolean isSystem = TTS_MODE_SYSTEM.equals(tempMode[0]);
            lblMode.setText("Mode Ucapan TTS: " + (isSystem ? "Pengaturan Sistem HP" : "Default"));
            lblVol.setText("Volume Suara TTS: " + tempVolume[0] + "%" + (tempVolume[0] > 100 ? " (Boost Maks)" : ""));
            lblRate.setText(isSystem ? "Kecepatan TTS: Mengikuti Pengaturan Sistem HP" : formatRateLabel(tempRate[0]));
            seekRate.setEnabled(!isSystem);
        };

        btnModeDefault.setOnClickListener(v -> {
            tempMode[0] = TTS_MODE_DEFAULT;
            refreshModeUi.run();
            speakWithSettings("Mode ucapan default aktif", tempVolume[0], tempRate[0], tempMode[0], TextToSpeech.QUEUE_FLUSH);
        });
        btnModeSystem.setOnClickListener(v -> {
            tempMode[0] = TTS_MODE_SYSTEM;
            refreshModeUi.run();
            speakWithSettings("Mode ucapan mengikuti pengaturan sistem HP", tempVolume[0], tempRate[0], tempMode[0], TextToSpeech.QUEUE_FLUSH);
        });
        seekVol.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int progress, boolean fromUser) { tempVolume[0] = progress; refreshModeUi.run(); }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) { speakWithSettings("Tes volume " + tempVolume[0] + " persen", tempVolume[0], tempRate[0], tempMode[0], TextToSpeech.QUEUE_FLUSH); }
        });
        seekRate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int progress, boolean fromUser) { tempRate[0] = MIN_TTS_RATE + progress; refreshModeUi.run(); }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) { speakWithSettings("Tes kecepatan " + formatSpeedMultiplier(tempRate[0]), tempVolume[0], tempRate[0], tempMode[0], TextToSpeech.QUEUE_FLUSH); }
        });
        refreshModeUi.run();

        scroll.addView(container);

        settingsDialog = new AlertDialog.Builder(this)
                .setTitle("Pengaturan OS_Ojek Surabaya & Sidoarjo")
                .setView(scroll)
                .setPositiveButton("Simpan", (dialog, which) -> {
                    settingsDialog = null;
                    String newName = etName.getText().toString().trim();
                    String newHome = etHome.getText().toString().trim();
                    String newWarung = etWarung.getText().toString().trim();
                    String newSwalayan = etSwalayan.getText().toString().trim();
                    String newShowroom = etShowroom.getText().toString().trim();
                    String newStore = etStore.getText().toString().trim();

                    if (!newName.isEmpty()) driverName = newName;
                    if (!newHome.isEmpty()) homeAddress = newHome;
                    if (!newWarung.isEmpty()) warungName = newWarung;
                    if (!newSwalayan.isEmpty()) swalayanName = newSwalayan;
                    if (!newShowroom.isEmpty()) showroomName = newShowroom;
                    if (!newStore.isEmpty()) generalStoreName = newStore;

                    ttsVolumePercent = clampVolume(tempVolume[0]);
                    ttsRatePercent = clampRate(tempRate[0]);
                    ttsSpeechMode = tempMode[0];

                    applyMediaVolumeBoost(ttsVolumePercent);
                    applyTtsModeSettings(ttsSpeechMode, ttsRatePercent);
                    initToneGenerator();
                    saveState();
                    refreshUI();
                    speak("Pengaturan disimpan.");
                })
                .setNegativeButton("Batal", (dialog, which) -> settingsDialog = null)
                .create();
        settingsDialog.show();
    }

    // =========================================================================
    // Helper Umum & Dialog
    // =========================================================================

    private GroceryItem getGroceryById(String id) {
        for (GroceryItem item : swalayanItems) if (item.id.equals(id)) return item;
        for (GroceryItem item : warungItems) if (item.id.equals(id)) return item;
        return null;
    }

    private StoreItem getStoreItemById(String id) {
        for (StoreItem item : generalStoreItems) if (item.id.equals(id)) return item;
        return null;
    }

    private Motorcycle getMotorById(String id) {
        for (Motorcycle m : showroomMotors) if (m.id.equals(id)) return m;
        return showroomMotors.get(0);
    }

    private Motorcycle getActiveMotor() {
        for (Motorcycle m : showroomMotors) if (m.id.equals(activeMotorId)) return m;
        activeMotorId = STARTER_MOTOR_ID;
        if (prefs != null) prefs.edit().putString(KEY_MOTOR_ID, activeMotorId).apply();
        return getMotorById(STARTER_MOTOR_ID);
    }

    private int getInvQty(String id) {
        Integer v = inventory.get(id);
        return v == null ? 0 : Math.max(0, v);
    }

    private int getStoreQty(String id) {
        Integer v = storeInventory.get(id);
        return v == null ? 0 : Math.max(0, v);
    }

    private int getTotalBasketCount() {
        return basketItems.size() + basketStoreItems.size();
    }

    private boolean isEdibleGrocery(GroceryItem item) {
        return item.staminaDelta > 0 || item.hungerDelta > 0 || item.thirstDelta > 0;
    }

    private boolean hasFridge() {
        return getStoreQty("kulkas") > 0;
    }

    private boolean hasKitchenGear() {
        return getStoreQty("spatula") > 0 || getStoreQty("peralatan_makan_minum") > 0
                || getStoreQty("wajan") > 0 || getStoreQty("panci_set") > 0
                || getStoreQty("kompor") > 0 || getStoreQty("rice_cooker") > 0
                || getStoreQty("microwave") > 0 || getStoreQty("blender") > 0;
    }

    private int getSleepElectronicsBonus() {
        int raw = 0;
        for (StoreItem item : generalStoreItems) {
            if (getStoreQty(item.id) > 0 && item.sleepBonus > 0) raw += item.sleepBonus;
        }
        return Math.min(25, raw);
    }

    private int getCookElectronicsBonus() {
        int raw = 0;
        for (StoreItem item : generalStoreItems) {
            if (getStoreQty(item.id) > 0 && item.cookBonus > 0) raw += item.cookBonus;
        }
        return Math.min(25, raw);
    }

    private int getDriverLevel() {
        if (completedTrips >= 100) return 5;
        if (completedTrips >= 75) return 4;
        if (completedTrips >= 50) return 3;
        if (completedTrips >= 25) return 2;
        return 1;
    }

    private String getNextLevelInfo() {
        switch (getDriverLevel()) {
            case 1: return "25 trip (Lv.2)";
            case 2: return "50 trip (Lv.3)";
            case 3: return "75 trip (Lv.4)";
            case 4: return "100 trip (Lv.5)";
            default: return "Maksimal (Lv.5)";
        }
    }

    private int clamp(int value) {
        return Math.max(0, Math.min(100, value));
    }

    private int clampVolume(int volPercent) {
        return Math.max(0, Math.min(MAX_TTS_VOLUME, volPercent));
    }

    private int clampRate(int ratePercent) {
        return Math.max(MIN_TTS_RATE, Math.min(MAX_TTS_RATE, ratePercent));
    }

    private String formatRateLabel(int ratePercent) {
        String mode = ratePercent < 90 ? "Pelan" : (ratePercent > 130 ? "Sangat Cepat" : (ratePercent > 110 ? "Cepat" : "Normal"));
        return "Kecepatan TTS: " + mode + " (" + formatSpeedMultiplier(ratePercent) + ")";
    }

    private String formatSpeedMultiplier(int ratePercent) {
        return String.format(Locale.US, "%.1fx", ratePercent / 100f);
    }

    private String formatLiters(double liters) {
        return String.format(Locale.US, "%.1f L", liters);
    }

    private String formatRupiah(long amount) {
        return rupiahFormat.format(amount);
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private boolean canShowDialog() {
        return !isFinishing() && !isDestroyed();
    }

    private void dismissDialogSafely(AlertDialog dialog) {
        if (dialog != null) {
            try {
                if (dialog.isShowing()) dialog.dismiss();
            } catch (RuntimeException ignored) {
            }
        }
    }

    private void dismissAllDialogs() {
        dismissDialogSafely(backpackDialog); backpackDialog = null;
        dismissDialogSafely(basketDialog); basketDialog = null;
        dismissDialogSafely(warungDialog); warungDialog = null;
        dismissDialogSafely(swalayanDialog); swalayanDialog = null;
        dismissDialogSafely(generalStoreDialog); generalStoreDialog = null;
        dismissDialogSafely(showroomDialog); showroomDialog = null;
        dismissDialogSafely(spbuDialog); spbuDialog = null;
        dismissDialogSafely(homeDialog); homeDialog = null;
        dismissDialogSafely(settingsDialog); settingsDialog = null;
    }
}
