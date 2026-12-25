package com.ojeksurabaya01;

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
import android.widget.Spinner;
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
    // konstanta penyimpanan & konfigurasi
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

    private static final String CAT_SWALAYAN_DAPUR = "kebutuhan dapur";
    private static final String CAT_SWALAYAN_MANDI = "kebutuhan mandi";
    private static final String CAT_SWALAYAN_CAMILAN = "camilan";
    private static final String CAT_SWALAYAN_MINUM_ES = "minuman dan es krim";
    private static final String CAT_SWALAYAN_OBAT = "obat-obatan plus stamina";

    private static final String CAT_TOKO_TAS = "tas & keranjang (10-100)";
    private static final String CAT_TOKO_RUMAH = "peralatan rumah tangga";
    private static final String CAT_TOKO_ELEKTRONIK = "elektronik rumah";

    private static final String CAT_WARUNG_MAKANAN = "makanan khas jawa timur";
    private static final String CAT_WARUNG_MINUMAN = "minuman khas jawa timur";

    private static final String BRAND_HONDA = "honda";
    private static final String BRAND_YAMAHA = "yamaha";
    private static final String BRAND_SUZUKI = "suzuki";
    private static final String BRAND_KAWASAKI = "kawasaki";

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
    // model data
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
    // state aplikasi & komponen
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
    // siklus hidup activity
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
    // inisialisasi katalog data
    // =========================================================================

    private List<String> streetsOf(String... names) {
        List<String> list = new ArrayList<>();
        for (String s : names) list.add(s);
        return list;
    }

    private void initWarungItems() {
        warungItems.clear();
        warungItems.add(new GroceryItem("w_rawon", "rawon surabaya", CAT_WARUNG_MAKANAN, 22_000L, 18, 36, 8));
        warungItems.add(new GroceryItem("w_rujak_cingur", "rujak cingur", CAT_WARUNG_MAKANAN, 20_000L, 14, 30, 6));
        warungItems.add(new GroceryItem("w_lontong_balap", "lontong balap", CAT_WARUNG_MAKANAN, 16_000L, 12, 28, 6));
        warungItems.add(new GroceryItem("w_tahu_tek", "tahu tek surabaya", CAT_WARUNG_MAKANAN, 15_000L, 12, 26, 4));
        warungItems.add(new GroceryItem("w_sate_klopo", "sate klopo ondomohen", CAT_WARUNG_MAKANAN, 24_000L, 16, 32, 4));
        warungItems.add(new GroceryItem("w_pecel_madiun", "nasi pecel madiun", CAT_WARUNG_MAKANAN, 15_000L, 14, 30, 4));
        warungItems.add(new GroceryItem("w_pecel_telur_dadar", "nasi pecel lauk telur dadar", CAT_WARUNG_MAKANAN, 18_000L, 16, 34, 4));
        warungItems.add(new GroceryItem("w_nasi_goreng_jawa", "nasi goreng jawa", CAT_WARUNG_MAKANAN, 17_000L, 15, 32, 4));
        warungItems.add(new GroceryItem("w_bakso_malang", "bakso malang", CAT_WARUNG_MAKANAN, 19_000L, 16, 32, 10));
        warungItems.add(new GroceryItem("w_nasi_kari_ayam", "nasi kari ayam", CAT_WARUNG_MAKANAN, 21_000L, 17, 35, 6));
        warungItems.add(new GroceryItem("w_nasi_bali_telur", "nasi bali telur", CAT_WARUNG_MAKANAN, 17_500L, 15, 31, 4));
        warungItems.add(new GroceryItem("w_nasi_campur", "nasi campur", CAT_WARUNG_MAKANAN, 20_000L, 17, 35, 6));
        warungItems.add(new GroceryItem("w_soto_lamongan", "soto lamongan", CAT_WARUNG_MAKANAN, 18_000L, 15, 30, 10));
        warungItems.add(new GroceryItem("w_sego_kucing", "sego sambel khas jatim", CAT_WARUNG_MAKANAN, 17_000L, 14, 28, 4));
        warungItems.add(new GroceryItem("w_penyetan", "ayam penyet sambel terasi", CAT_WARUNG_MAKANAN, 21_000L, 17, 34, 4));
        warungItems.add(new GroceryItem("w_tahu_campur", "tahu campur lamongan", CAT_WARUNG_MAKANAN, 19_000L, 15, 32, 8));

        warungItems.add(new GroceryItem("w_es_sinom", "es sinom surabaya", CAT_WARUNG_MINUMAN, 6_000L, 10, 4, 28));
        warungItems.add(new GroceryItem("w_es_dawet_jabung", "es dawet jabung ponorogo", CAT_WARUNG_MINUMAN, 8_000L, 8, 10, 26));
        warungItems.add(new GroceryItem("w_es_dawet", "es dawet", CAT_WARUNG_MINUMAN, 7_500L, 8, 9, 25));
        warungItems.add(new GroceryItem("w_es_cincau", "es cincau", CAT_WARUNG_MINUMAN, 7_000L, 7, 6, 26));
        warungItems.add(new GroceryItem("w_es_tape_ketan", "es tape ketan jatim", CAT_WARUNG_MINUMAN, 7_500L, 9, 9, 24));
        warungItems.add(new GroceryItem("w_beras_kencur", "es beras kencur", CAT_WARUNG_MINUMAN, 7_000L, 16, 6, 22));
        warungItems.add(new GroceryItem("w_wedang_angsle", "wedang angsle malang", CAT_WARUNG_MINUMAN, 10_000L, 18, 12, 24));
        warungItems.add(new GroceryItem("w_wedang_pokak", "wedang pokak probolinggo", CAT_WARUNG_MINUMAN, 9_500L, 17, 6, 22));
        warungItems.add(new GroceryItem("w_teh_poci", "teh poci gula batu", CAT_WARUNG_MINUMAN, 6_500L, 8, 2, 20));
        warungItems.add(new GroceryItem("w_es_degan_jahe", "es degan jahe", CAT_WARUNG_MINUMAN, 9_000L, 12, 4, 30));
        warungItems.add(new GroceryItem("w_kopi_susu", "kopi susu", CAT_WARUNG_MINUMAN, 8_000L, 12, 4, 18));
        warungItems.add(new GroceryItem("w_kopi_hitam", "kopi hitam", CAT_WARUNG_MINUMAN, 6_000L, 14, 0, 16));
        warungItems.add(new GroceryItem("w_es_susu", "es susu", CAT_WARUNG_MINUMAN, 7_500L, 9, 6, 22));
        warungItems.add(new GroceryItem("w_es_jus_mangga", "es jus mangga", CAT_WARUNG_MINUMAN, 10_000L, 9, 8, 26));
        warungItems.add(new GroceryItem("w_es_jus_apel", "es jus apel", CAT_WARUNG_MINUMAN, 10_000L, 9, 7, 26));
        warungItems.add(new GroceryItem("w_es_jus_semangka", "es jus semangka", CAT_WARUNG_MINUMAN, 9_000L, 8, 5, 30));
        warungItems.add(new GroceryItem("w_es_jus_melon", "es jus melon", CAT_WARUNG_MINUMAN, 9_000L, 8, 5, 28));
    }

    private void initSwalayanItems() {
        swalayanItems.clear();
        swalayanItems.add(new GroceryItem("gula", "gula pasir (1 kg)", CAT_SWALAYAN_DAPUR, 17_500L, 0, 0, 0));
        swalayanItems.add(new GroceryItem("garam", "garam dapur", CAT_SWALAYAN_DAPUR, 5_000L, 0, 0, 0));
        swalayanItems.add(new GroceryItem("minyak", "minyak goreng (1 l)", CAT_SWALAYAN_DAPUR, 18_500L, 0, 0, 0));
        swalayanItems.add(new GroceryItem("beras", "beras (5 kg)", CAT_SWALAYAN_DAPUR, 74_500L, 0, 0, 0));
        swalayanItems.add(new GroceryItem("kecap", "kecap manis", CAT_SWALAYAN_DAPUR, 15_000L, 0, 0, 0));
        swalayanItems.add(new GroceryItem("telur", "telur ayam (1 kg)", CAT_SWALAYAN_DAPUR, 28_000L, 0, 0, 0));
        swalayanItems.add(new GroceryItem("bawang_merah", "bawang merah / brambang (500g)", CAT_SWALAYAN_DAPUR, 16_000L, 2, 4, 0));
        swalayanItems.add(new GroceryItem("bawang_putih", "bawang putih (500g)", CAT_SWALAYAN_DAPUR, 15_000L, 2, 4, 0));
        swalayanItems.add(new GroceryItem("sayur_bayam", "sayur mayur: bayam segar", CAT_SWALAYAN_DAPUR, 5_000L, 4, 10, 4));
        swalayanItems.add(new GroceryItem("sayur_kangkung", "sayur mayur: kangkung segar", CAT_SWALAYAN_DAPUR, 5_000L, 4, 10, 4));
        swalayanItems.add(new GroceryItem("sayur_wortel", "sayur mayur: wortel (500g)", CAT_SWALAYAN_DAPUR, 8_000L, 4, 12, 2));
        swalayanItems.add(new GroceryItem("sayur_sawi", "sayur mayur: sawi hijau", CAT_SWALAYAN_DAPUR, 6_000L, 4, 10, 4));
        swalayanItems.add(new GroceryItem("ikan_lele_mentah", "ikan mentah: lele (1 kg)", CAT_SWALAYAN_DAPUR, 26_000L, 10, 26, 0));
        swalayanItems.add(new GroceryItem("ikan_bandeng_mentah", "ikan mentah: bandeng (1 kg)", CAT_SWALAYAN_DAPUR, 32_000L, 12, 28, 0));
        swalayanItems.add(new GroceryItem("ikan_nila_mentah", "ikan mentah: nila (1 kg)", CAT_SWALAYAN_DAPUR, 34_000L, 12, 28, 0));
        swalayanItems.add(new GroceryItem("ikan_tuna_mentah", "ikan mentah: tuna (500g)", CAT_SWALAYAN_DAPUR, 38_000L, 14, 30, 0));
        swalayanItems.add(new GroceryItem("daging_sapi_mentah", "daging sapi mentah (500g)", CAT_SWALAYAN_DAPUR, 65_000L, 18, 38, 0));
        swalayanItems.add(new GroceryItem("daging_kambing_mentah", "daging kambing mentah (500g)", CAT_SWALAYAN_DAPUR, 62_000L, 18, 38, 0));
        swalayanItems.add(new GroceryItem("saus_tomat", "saus tomat", CAT_SWALAYAN_DAPUR, 10_500L, 0, 0, 0));
        swalayanItems.add(new GroceryItem("saus_pedas", "saus pedas", CAT_SWALAYAN_DAPUR, 11_500L, 0, 0, 0));
        swalayanItems.add(new GroceryItem("mie_goreng", "mie goreng instan", CAT_SWALAYAN_DAPUR, 3_500L, 4, 15, 0));
        swalayanItems.add(new GroceryItem("mie_kuah", "mie berkuah instan", CAT_SWALAYAN_DAPUR, 3_500L, 4, 15, 5));
        swalayanItems.add(new GroceryItem("nugget", "nugget ayam (250g)", CAT_SWALAYAN_DAPUR, 27_000L, 6, 25, 0));
        swalayanItems.add(new GroceryItem("roti_tawar", "roti tawar kupas", CAT_SWALAYAN_DAPUR, 16_000L, 5, 22, 0));
        swalayanItems.add(new GroceryItem("roti_cokelat", "roti sobek cokelat", CAT_SWALAYAN_DAPUR, 13_500L, 5, 18, 0));
        swalayanItems.add(new GroceryItem("roti_keju", "roti isi keju", CAT_SWALAYAN_DAPUR, 6_500L, 3, 12, 0));
        swalayanItems.add(new GroceryItem("roti_sosis", "roti sosis", CAT_SWALAYAN_DAPUR, 7_500L, 4, 14, 0));
        swalayanItems.add(new GroceryItem("roti_sisir", "roti sisir mentega", CAT_SWALAYAN_DAPUR, 12_000L, 4, 16, 0));
        swalayanItems.add(new GroceryItem("donut", "donat gula / cokelat", CAT_SWALAYAN_DAPUR, 6_000L, 3, 10, 0));

        swalayanItems.add(new GroceryItem("sabun_mandi", "sabun mandi cair", CAT_SWALAYAN_MANDI, 18_000L, 0, 0, 0));
        swalayanItems.add(new GroceryItem("sampo", "sampo botol kecil", CAT_SWALAYAN_MANDI, 19_500L, 0, 0, 0));
        swalayanItems.add(new GroceryItem("sikat_gigi", "sikat gigi", CAT_SWALAYAN_MANDI, 8_500L, 0, 0, 0));
        swalayanItems.add(new GroceryItem("pasta_gigi", "pasta gigi", CAT_SWALAYAN_MANDI, 12_500L, 0, 0, 0));

        swalayanItems.add(new GroceryItem("keripik_kentang", "keripik kentang", CAT_SWALAYAN_CAMILAN, 12_500L, 3, 10, 0));
        swalayanItems.add(new GroceryItem("keripik_singkong", "keripik singkong pedas", CAT_SWALAYAN_CAMILAN, 10_000L, 3, 10, 0));
        swalayanItems.add(new GroceryItem("kacang_kulit", "kacang kulit panggang", CAT_SWALAYAN_CAMILAN, 11_000L, 3, 10, 0));
        swalayanItems.add(new GroceryItem("wafer_cokelat", "wafer cokelat", CAT_SWALAYAN_CAMILAN, 9_500L, 3, 9, 0));
        swalayanItems.add(new GroceryItem("biskuit_krim", "biskuit krim", CAT_SWALAYAN_CAMILAN, 10_500L, 3, 10, 0));
        swalayanItems.add(new GroceryItem("cokelat_batang", "cokelat batang", CAT_SWALAYAN_CAMILAN, 14_000L, 6, 8, 0));
        swalayanItems.add(new GroceryItem("popcorn", "popcorn karamel", CAT_SWALAYAN_CAMILAN, 13_000L, 3, 10, 0));

        swalayanItems.add(new GroceryItem("air_mineral", "air mineral (600 ml)", CAT_SWALAYAN_MINUM_ES, 3_500L, 2, 0, 22));
        swalayanItems.add(new GroceryItem("teh_botol", "teh botol / melati", CAT_SWALAYAN_MINUM_ES, 5_500L, 3, 0, 20));
        swalayanItems.add(new GroceryItem("kopi_kaleng", "kopi siap minum", CAT_SWALAYAN_MINUM_ES, 8_500L, 8, 0, 15));
        swalayanItems.add(new GroceryItem("isotonik", "minuman isotonik", CAT_SWALAYAN_MINUM_ES, 7_500L, 10, 0, 24));
        swalayanItems.add(new GroceryItem("coca_cola", "coca-cola", CAT_SWALAYAN_MINUM_ES, 7_000L, 2, 0, 18));
        swalayanItems.add(new GroceryItem("sprite", "sprite", CAT_SWALAYAN_MINUM_ES, 7_000L, 2, 0, 18));
        swalayanItems.add(new GroceryItem("fanta", "fanta", CAT_SWALAYAN_MINUM_ES, 7_000L, 2, 0, 18));
        swalayanItems.add(new GroceryItem("susu_kecil", "susu uht kecil (250 ml)", CAT_SWALAYAN_MINUM_ES, 6_500L, 4, 5, 14));
        swalayanItems.add(new GroceryItem("susu_besar", "susu uht besar (1 l)", CAT_SWALAYAN_MINUM_ES, 19_500L, 8, 12, 26));
        swalayanItems.add(new GroceryItem("jus_jeruk", "jus jeruk kemasan", CAT_SWALAYAN_MINUM_ES, 8_000L, 4, 2, 18));
        swalayanItems.add(new GroceryItem("yogurt", "minuman yogurt", CAT_SWALAYAN_MINUM_ES, 9_500L, 5, 6, 14));
        swalayanItems.add(new GroceryItem("eskrim_stik_cokelat", "es krim stik cokelat", CAT_SWALAYAN_MINUM_ES, 6_500L, 5, 4, 10));
        swalayanItems.add(new GroceryItem("eskrim_cone", "es krim cone vanila", CAT_SWALAYAN_MINUM_ES, 8_500L, 6, 6, 10));
        swalayanItems.add(new GroceryItem("eskrim_cup", "es krim cup stroberi", CAT_SWALAYAN_MINUM_ES, 7_000L, 5, 5, 10));
        swalayanItems.add(new GroceryItem("eskrim_sandwich", "es krim sandwich", CAT_SWALAYAN_MINUM_ES, 10_000L, 7, 8, 8));
        swalayanItems.add(new GroceryItem("eskrim_almond", "es krim cokelat almond", CAT_SWALAYAN_MINUM_ES, 15_000L, 10, 8, 10));
        swalayanItems.add(new GroceryItem("eskrim_pint", "es krim keluarga (350 ml)", CAT_SWALAYAN_MINUM_ES, 28_000L, 14, 14, 14));

        swalayanItems.add(new GroceryItem("obat_pegal", "obat pereda pegal", CAT_SWALAYAN_OBAT, 12_000L, 18, 0, 0));
        swalayanItems.add(new GroceryItem("obat_pusing", "obat sakit kepala", CAT_SWALAYAN_OBAT, 6_000L, 12, 0, 0));
        swalayanItems.add(new GroceryItem("obat_flu", "obat flu & batuk", CAT_SWALAYAN_OBAT, 10_500L, 15, 0, 0));
        swalayanItems.add(new GroceryItem("obat_maag", "obat maag", CAT_SWALAYAN_OBAT, 9_500L, 14, 5, 0));
        swalayanItems.add(new GroceryItem("minyak_kayu_putih", "minyak kayu putih", CAT_SWALAYAN_OBAT, 16_000L, 16, 0, 0));
        swalayanItems.add(new GroceryItem("plester_luka", "plester luka (isi 10)", CAT_SWALAYAN_OBAT, 8_000L, 8, 0, 0));
        swalayanItems.add(new GroceryItem("suplemen_stamina", "suplemen stamina", CAT_SWALAYAN_OBAT, 20_000L, 35, 0, 5));
        swalayanItems.add(new GroceryItem("vitamin_c", "vitamin c", CAT_SWALAYAN_OBAT, 14_000L, 22, 0, 5));
    }

    private void initGeneralStoreItems() {
        generalStoreItems.clear();
        generalStoreItems.add(new StoreItem("ransel_20", "tas ransel kapasitas 20", CAT_TOKO_TAS, 45_000L, 1, 1, 0, 0, 20, 0));
        generalStoreItems.add(new StoreItem("ransel_30", "tas ransel kapasitas 30", CAT_TOKO_TAS, 85_000L, 1, 1, 0, 0, 30, 0));
        generalStoreItems.add(new StoreItem("ransel_40", "tas ransel kapasitas 40", CAT_TOKO_TAS, 130_000L, 1, 1, 0, 0, 40, 0));
        generalStoreItems.add(new StoreItem("ransel_50", "tas ransel kapasitas 50", CAT_TOKO_TAS, 185_000L, 1, 2, 0, 0, 50, 0));
        generalStoreItems.add(new StoreItem("ransel_60", "tas ransel kapasitas 60", CAT_TOKO_TAS, 245_000L, 2, 2, 0, 0, 60, 0));
        generalStoreItems.add(new StoreItem("ransel_70", "tas ransel kapasitas 70", CAT_TOKO_TAS, 315_000L, 2, 2, 0, 0, 70, 0));
        generalStoreItems.add(new StoreItem("ransel_80", "tas ransel kapasitas 80", CAT_TOKO_TAS, 395_000L, 2, 2, 0, 0, 80, 0));
        generalStoreItems.add(new StoreItem("ransel_90", "tas ransel kapasitas 90", CAT_TOKO_TAS, 485_000L, 2, 3, 0, 0, 90, 0));
        generalStoreItems.add(new StoreItem("ransel_100", "tas ransel kapasitas 100", CAT_TOKO_TAS, 590_000L, 3, 3, 0, 0, 100, 0));

        generalStoreItems.add(new StoreItem("keranjang_20", "keranjang rumah kapasitas 20", CAT_TOKO_TAS, 35_000L, 0, 1, 0, 0, 0, 20));
        generalStoreItems.add(new StoreItem("keranjang_30", "keranjang rumah kapasitas 30", CAT_TOKO_TAS, 70_000L, 0, 1, 0, 0, 0, 30));
        generalStoreItems.add(new StoreItem("keranjang_40", "keranjang rumah kapasitas 40", CAT_TOKO_TAS, 110_000L, 0, 1, 0, 0, 0, 40));
        generalStoreItems.add(new StoreItem("keranjang_50", "keranjang rumah kapasitas 50", CAT_TOKO_TAS, 155_000L, 0, 2, 0, 0, 0, 50));
        generalStoreItems.add(new StoreItem("keranjang_60", "keranjang rumah kapasitas 60", CAT_TOKO_TAS, 210_000L, 0, 2, 0, 0, 0, 60));
        generalStoreItems.add(new StoreItem("keranjang_70", "keranjang rumah kapasitas 70", CAT_TOKO_TAS, 275_000L, 0, 2, 0, 0, 0, 70));
        generalStoreItems.add(new StoreItem("keranjang_80", "keranjang rumah kapasitas 80", CAT_TOKO_TAS, 345_000L, 0, 2, 0, 0, 0, 80));
        generalStoreItems.add(new StoreItem("keranjang_90", "keranjang rumah kapasitas 90", CAT_TOKO_TAS, 425_000L, 0, 3, 0, 0, 0, 90));
        generalStoreItems.add(new StoreItem("keranjang_100", "keranjang rumah kapasitas 100", CAT_TOKO_TAS, 520_000L, 0, 3, 0, 0, 0, 100));

        generalStoreItems.add(new StoreItem("spatula", "spatula silikon / kayu", CAT_TOKO_RUMAH, 25_000L, 1, 2, 0, 2));
        generalStoreItems.add(new StoreItem("sapu_pel", "sapu & pel lantai set", CAT_TOKO_RUMAH, 65_000L, 2, 3, 2, 0));
        generalStoreItems.add(new StoreItem("peralatan_makan_minum", "peralatan makan & minum (12 pcs)", CAT_TOKO_RUMAH, 85_000L, 2, 4, 0, 3));
        generalStoreItems.add(new StoreItem("wajan", "wajan anti lengket 28cm", CAT_TOKO_RUMAH, 115_000L, 3, 4, 0, 5));
        generalStoreItems.add(new StoreItem("panci_set", "panci kukus & rebus set", CAT_TOKO_RUMAH, 175_000L, 3, 5, 0, 6));
        generalStoreItems.add(new StoreItem("kompor", "kompor gas 2 tungku", CAT_TOKO_RUMAH, 345_000L, 4, 6, 0, 10));
        generalStoreItems.add(new StoreItem("lemari", "lemari pakaian 2 pintu", CAT_TOKO_RUMAH, 980_000L, 4, 9, 4, 0));
        generalStoreItems.add(new StoreItem("kasur_bantal_guling", "kasur busa, bantal & guling", CAT_TOKO_RUMAH, 1_250_000L, 10, 12, 12, 0));

        generalStoreItems.add(new StoreItem("lampu_led", "lampu led hemat energi", CAT_TOKO_ELEKTRONIK, 38_000L, 1, 2, 2, 1));
        generalStoreItems.add(new StoreItem("setrika_listrik", "setrika listrik", CAT_TOKO_ELEKTRONIK, 125_000L, 1, 3, 1, 0));
        generalStoreItems.add(new StoreItem("teko_listrik", "teko listrik (kettle)", CAT_TOKO_ELEKTRONIK, 145_000L, 2, 3, 0, 4));
        generalStoreItems.add(new StoreItem("blender", "blender serbaguna", CAT_TOKO_ELEKTRONIK, 215_000L, 2, 4, 0, 5));
        generalStoreItems.add(new StoreItem("kipas_angin", "kipas angin berdiri", CAT_TOKO_ELEKTRONIK, 245_000L, 5, 6, 6, 0));
        generalStoreItems.add(new StoreItem("rice_cooker", "rice cooker / magic com", CAT_TOKO_ELEKTRONIK, 310_000L, 4, 7, 0, 9));
        generalStoreItems.add(new StoreItem("dispenser", "dispenser air galon", CAT_TOKO_ELEKTRONIK, 420_000L, 4, 6, 4, 3));
        generalStoreItems.add(new StoreItem("air_purifier", "air purifier ruangan", CAT_TOKO_ELEKTRONIK, 780_000L, 4, 7, 6, 0));
        generalStoreItems.add(new StoreItem("vacuum_cleaner", "vacuum cleaner rumah", CAT_TOKO_ELEKTRONIK, 850_000L, 4, 7, 3, 0));
        generalStoreItems.add(new StoreItem("microwave", "microwave oven", CAT_TOKO_ELEKTRONIK, 950_000L, 5, 8, 0, 12));
        generalStoreItems.add(new StoreItem("mesin_cuci", "mesin cuci 1 tabung", CAT_TOKO_ELEKTRONIK, 1_550_000L, 6, 10, 4, 0));
        generalStoreItems.add(new StoreItem("televisi", "smart tv 32 inch", CAT_TOKO_ELEKTRONIK, 1_750_000L, 6, 13, 6, 0));
        generalStoreItems.add(new StoreItem("kulkas", "kulkas 2 pintu", CAT_TOKO_ELEKTRONIK, 2_350_000L, 7, 14, 3, 10));
        generalStoreItems.add(new StoreItem("ac_rumah", "ac split 0.5 pk", CAT_TOKO_ELEKTRONIK, 2_650_000L, 9, 14, 14, 0));
    }

    private void initShowroomMotors() {
        showroomMotors.clear();
        showroomMotors.add(new Motorcycle(STARTER_MOTOR_ID, BRAND_HONDA, "honda grand", "bebek klasik", 100, 100, 3.0, 0L, 1, true));
        showroomMotors.add(new Motorcycle("honda_revo_fit", BRAND_HONDA, "honda revo fit", "bebek", 110, 105, 4.0, 18_085_000L, 2, false));
        showroomMotors.add(new Motorcycle("honda_beat", BRAND_HONDA, "honda beat", "matic", 110, 108, 4.2, 19_380_000L, 2, false));
        showroomMotors.add(new Motorcycle("honda_genio", BRAND_HONDA, "honda genio", "matic", 110, 110, 4.2, 20_800_000L, 2, false));
        showroomMotors.add(new Motorcycle("honda_supra_x_125", BRAND_HONDA, "honda supra x 125", "bebek", 125, 115, 5.6, 21_500_000L, 3, false));
        showroomMotors.add(new Motorcycle("honda_scoopy", BRAND_HONDA, "honda scoopy", "matic retro", 110, 110, 4.2, 23_376_000L, 3, false));
        showroomMotors.add(new Motorcycle("honda_vario_125", BRAND_HONDA, "honda vario 125", "matic", 125, 118, 5.5, 24_810_000L, 3, false));
        showroomMotors.add(new Motorcycle("honda_vario_160", BRAND_HONDA, "honda vario 160", "matic", 160, 128, 5.5, 28_525_000L, 4, false));
        showroomMotors.add(new Motorcycle("honda_stylo_160", BRAND_HONDA, "honda stylo 160", "matic retro", 160, 126, 5.0, 29_695_000L, 4, false));
        showroomMotors.add(new Motorcycle("honda_pcx_160", BRAND_HONDA, "honda pcx 160", "matic besar", 160, 132, 8.1, 35_000_000L, 5, false));
        showroomMotors.add(new Motorcycle("honda_adv_160", BRAND_HONDA, "honda adv 160", "matic adventure", 160, 134, 8.1, 37_890_000L, 5, false));

        showroomMotors.add(new Motorcycle("yamaha_mio_m3", BRAND_YAMAHA, "yamaha mio m3", "matic", 125, 112, 4.2, 18_905_000L, 2, false));
        showroomMotors.add(new Motorcycle("yamaha_gear_125", BRAND_YAMAHA, "yamaha gear 125", "matic", 125, 114, 4.2, 19_495_000L, 2, false));
        showroomMotors.add(new Motorcycle("yamaha_vega_force", BRAND_YAMAHA, "yamaha vega force", "bebek", 114, 110, 4.0, 19_900_000L, 2, false));
        showroomMotors.add(new Motorcycle("yamaha_jupiter_z1", BRAND_YAMAHA, "yamaha jupiter z1", "bebek", 114, 116, 4.1, 22_580_000L, 3, false));
        showroomMotors.add(new Motorcycle("yamaha_nmax_155", BRAND_YAMAHA, "yamaha nmax 155", "matic besar", 155, 130, 7.1, 33_500_000L, 4, false));

        showroomMotors.add(new Motorcycle("suzuki_nex_ii", BRAND_SUZUKI, "suzuki nex ii", "matic", 115, 108, 3.6, 19_200_000L, 2, false));
        showroomMotors.add(new Motorcycle("suzuki_address_fi", BRAND_SUZUKI, "suzuki address fi", "matic", 113, 110, 5.2, 20_400_000L, 2, false));
        showroomMotors.add(new Motorcycle("suzuki_smash_fi", BRAND_SUZUKI, "suzuki smash fi", "bebek", 115, 112, 4.2, 18_700_000L, 2, false));
        showroomMotors.add(new Motorcycle("suzuki_satria_f150", BRAND_SUZUKI, "suzuki satria f150", "ayago", 150, 136, 4.0, 29_100_000L, 4, false));

        showroomMotors.add(new Motorcycle("kawasaki_klx_150", BRAND_KAWASAKI, "kawasaki klx 150", "trail", 144, 120, 6.9, 37_500_000L, 4, false));
        showroomMotors.add(new Motorcycle("kawasaki_w175", BRAND_KAWASAKI, "kawasaki w175", "klasik", 177, 124, 13.5, 35_900_000L, 4, false));
        showroomMotors.add(new Motorcycle("kawasaki_ninja_250", BRAND_KAWASAKI, "kawasaki ninja 250", "sport", 249, 165, 14.0, 68_000_000L, 5, false));
    }

    private void initAreas() {
        serviceAreas.clear();
        serviceAreas.add(new Area("wonokromo", "surabaya", 12_000, streetsOf("jl. ahmad yani", "jl. joyoboyo", "jl. wonokromo", "jl. darmo kali")));
        serviceAreas.add(new Area("tunjungan", "surabaya", 16_000, streetsOf("jl. tunjungan", "jl. gubernur suryo", "jl. embong malang", "jl. basuki rahmat")));
        serviceAreas.add(new Area("gubeng", "surabaya", 15_000, streetsOf("jl. gubeng pojok", "jl. sumatera", "jl. sulawesi", "jl. kertajaya")));
        serviceAreas.add(new Area("tanjung perak", "surabaya", 24_000, streetsOf("jl. perak timur", "jl. perak barat", "jl. kalimas baru", "jl. tanjung perak")));
        serviceAreas.add(new Area("rungkut", "surabaya", 22_000, streetsOf("jl. rungkut madya", "jl. rungkut industri", "jl. merr kalijudan (rungkut)", "jl. gunung anyar")));
        serviceAreas.add(new Area("sukolilo", "surabaya", 20_000, streetsOf("jl. arif rahman hakim", "jl. keputih tegal timur", "jl. mulyorejo", "jl. gebang putih")));
        serviceAreas.add(new Area("wiyung", "surabaya", 23_000, streetsOf("jl. raya wiyung", "jl. menganti", "jl. babatan pantai", "jl. karangan")));
        serviceAreas.add(new Area("kenjeran", "surabaya", 25_000, streetsOf("jl. pantai kenjeran", "jl. kedung cowek", "jl. bulak banteng", "jl. tambak wedi")));
        serviceAreas.add(new Area("dukuh pakis", "surabaya", 19_000, streetsOf("jl. hr muhammad", "jl. mayjen sungkono", "jl. dukuh kupang", "jl. kupang indah")));
        serviceAreas.add(new Area("gayungan", "surabaya", 18_000, streetsOf("jl. gayungsari barat", "jl. ketintang", "jl. pagesangan", "jl. kebonsari")));
        serviceAreas.add(new Area("tegalsari", "surabaya", 16_000, streetsOf("jl. kedungdoro", "jl. blauran", "jl. panglima sudirman", "jl. urip sumoharjo")));
        serviceAreas.add(new Area("genteng", "surabaya", 15_500, streetsOf("jl. genteng kali", "jl. undaan kulon", "jl. praban", "jl. kapasari")));
        serviceAreas.add(new Area("simokerto", "surabaya", 14_500, streetsOf("jl. kapasan", "jl. sidoyoso", "jl. gembong", "jl. tambaksari")));
        serviceAreas.add(new Area("sawahan", "surabaya", 15_000, streetsOf("jl. arjuno", "jl. tidar", "jl. banyu urip", "jl. kedung anyar")));
        serviceAreas.add(new Area("tambaksari", "surabaya", 16_500, streetsOf("jl. pacar keling", "jl. prof. dr. moestopo", "jl. karang menjangan", "jl. ploso")));

        serviceAreas.add(new Area("sidoarjo kota", "sidoarjo", 14_000, streetsOf("jl. ahmad yani (sidoarjo)", "jl. pahlawan", "jl. gajah mada", "jl. mojopahit")));
        serviceAreas.add(new Area("waru", "sidoarjo", 16_000, streetsOf("jl. letjen sutoyo (medaeng)", "jl. brigjen katamso", "jl. berbek industri", "jl. raya tropodo")));
        serviceAreas.add(new Area("buduran", "sidoarjo", 15_500, streetsOf("jl. raya buduran", "jl. lingkar timur", "jl. siwalanpanji", "jl. entalsewu")));
        serviceAreas.add(new Area("candi", "sidoarjo", 16_500, streetsOf("jl. raya candi", "jl. sunandar priyo sudarmo", "jl. bligo", "jl. sumokali")));
        serviceAreas.add(new Area("taman", "sidoarjo", 17_500, streetsOf("jl. raya trosobo", "jl. raya sepanjang", "jl. ngelom", "jl. krembangan")));
        serviceAreas.add(new Area("gedangan", "sidoarjo", 17_000, streetsOf("jl. raya gedangan", "jl. juanda", "jl. kragan", "jl. ketajen")));
        serviceAreas.add(new Area("krian", "sidoarjo", 22_000, streetsOf("jl. raya krian", "jl. gubernur sunandar", "jl. basuki rahmat (krian)", "jl. bypass krian")));
        serviceAreas.add(new Area("porong", "sidoarjo", 23_000, streetsOf("jl. raya porong", "jl. bhayangkari", "jl. arteri porong", "jl. kebonagung")));
    }

    // =========================================================================
    // penyimpanan & persistensi
    // =========================================================================

    private void loadState() {
        driverName = prefs.getString(KEY_NAME, "cak slamet").toLowerCase(localeId);
        homeAddress = prefs.getString(KEY_HOME, "jl. karah agung no. 12, surabaya").toLowerCase(localeId);
        swalayanName = prefs.getString(KEY_SWALAYAN_NAME, "swalayan maju bersama").toLowerCase(localeId);
        showroomName = prefs.getString(KEY_SHOWROOM_NAME, "showroom motor").toLowerCase(localeId);
        generalStoreName = prefs.getString(KEY_TOKO_NAME, "toko serbaguna berkah jaya").toLowerCase(localeId);
        warungName = prefs.getString(KEY_WARUNG_NAME, "warung sederhana jawa timur").toLowerCase(localeId);

        girlfriendName = prefs.getString(KEY_GF_NAME, "").toLowerCase(localeId);
        girlfriendLove = Math.max(0, Math.min(MAX_LOVE_RELATIONSHIP, prefs.getInt(KEY_GF_LOVE, 0)));
        gfTripsSinceVisit = Math.max(0, prefs.getInt(KEY_GF_TRIPS_SINCE_VISIT, 0));

        wifeName = prefs.getString(KEY_WIFE_NAME, "").toLowerCase(localeId);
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
    // audio & tts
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
                    speak("selamat datang di os ojek surabaya dan sidoarjo, " + driverName);
                }
            }
        });
    }

    private void speak(String text) {
        speakWithSettings(text.toLowerCase(localeId), ttsVolumePercent, ttsRatePercent, ttsSpeechMode, TextToSpeech.QUEUE_FLUSH);
    }

    private void speakQueued(String text) {
        speakWithSettings(text.toLowerCase(localeId), ttsVolumePercent, ttsRatePercent, ttsSpeechMode, TextToSpeech.QUEUE_ADD);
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
        tts.speak(text.toLowerCase(localeId), queueMode, params, "os_ojek_utt");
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
        String fullMessage = (message + " saldo terakhir " + formatRupiah(savingsBalance) + ".").toLowerCase(localeId);
        toast(fullMessage);
        if (queued) speakQueued(fullMessage);
        else speak(fullMessage);
    }

    private void notifyUser(String message, int toneType) {
        String lower = message.toLowerCase(localeId);
        playTone(toneType);
        toast(lower);
        speak(lower);
    }

    // =========================================================================
    // ui utama & jam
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
            speak("saldo " + driverName + " " + formatRupiah(savingsBalance)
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

        btnPickPassenger = createActionButton("ambil penumpang (surabaya & sidoarjo)", "#2E7D32");
        btnPickPassenger.setOnClickListener(v -> pickPassenger());
        root.addView(btnPickPassenger);

        btnEmergencyGig = createActionButton("kerja serabutan darurat (+rp15rb)", "#8D6E63");
        btnEmergencyGig.setOnClickListener(v -> doEmergencyGig());
        root.addView(btnEmergencyGig);

        btnBackpack = createActionButton("tas ransel bekal (0/10)", "#1565C0");
        btnBackpack.setOnClickListener(v -> openBackpackDialog());
        root.addView(btnBackpack);

        btnBasket = createActionButton("keranjang rumah (0/10)", "#00838F");
        btnBasket.setOnClickListener(v -> openBasketDialog());
        root.addView(btnBasket);

        btnWarung = createActionButton(warungName + " (makan & minum jatim)", "#BF360C");
        btnWarung.setOnClickListener(v -> openWarungCategoryDialog());
        root.addView(btnWarung);

        btnSwalayan = createActionButton(swalayanName + " (pilih kategori)", "#00695C");
        btnSwalayan.setOnClickListener(v -> openSwalayanCategoryDialog());
        root.addView(btnSwalayan);

        btnTokoSerbaguna = createActionButton(generalStoreName + " (pilih kategori)", "#5D4037");
        btnTokoSerbaguna.setOnClickListener(v -> openGeneralStoreCategoryDialog());
        root.addView(btnTokoSerbaguna);

        btnShowroom = createActionButton(showroomName + " (merek motor)", "#0277BD");
        btnShowroom.setOnClickListener(v -> openShowroomBrandDialog());
        root.addView(btnShowroom);

        btnSpbu = createActionButton("spbu (pertalite rp10rb / pertamax rp15rb)", "#455A64");
        btnSpbu.setOnClickListener(v -> openSpbuDialog());
        root.addView(btnSpbu);

        btnGoHome = createActionButton("pulang ke rumah (5 ruangan)", "#6A1B9A");
        btnGoHome.setOnClickListener(v -> goHome());
        root.addView(btnGoHome);

        btnVisitGf = createActionButton("kunjungi pacar di luar (gratis)", "#C2185B");
        btnVisitGf.setOnClickListener(v -> visitGirlfriend());
        root.addView(btnVisitGf);

        btnVisitWife = createActionButton("kunjungi istri di rumah (-rp25rb)", "#880E4F");
        btnVisitWife.setOnClickListener(v -> visitWife());
        root.addView(btnVisitWife);

        btnSettings = createActionButton("pengaturan (tts & nama-nama)", "#37474F");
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
        b.setText(text.toLowerCase(localeId));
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
        SimpleDateFormat sdf = new SimpleDateFormat("eeee, dd mmmm yyyy • hh:mm:ss", localeId);
        sdf.setTimeZone(TimeZone.getDefault());
        tvClock.setText((sdf.format(new Date()) + " wib").toLowerCase(localeId));
    }

    private void speakSummary() {
        Motorcycle motor = getActiveMotor();
        String msg = "driver " + driverName + ", level " + getDriverLevel()
                + ", jenis motor " + motor.name
                + ", bahan bakar " + formatLiters(fuelLiters) + " dari " + formatLiters(motor.tankLiters)
                + ", tas ransel " + backpackItems.size() + " dari " + backpackCapacity
                + ", tabungan " + formatRupiah(savingsBalance)
                + ", stamina " + stamina + " persen.";
        toast("membacakan ringkasan...");
        speak(msg);
    }

    private void speakTripStatus() {
        if (activeTrip == null) {
            speak("belum ada penumpang aktif. siap mengambil order di surabaya dan sidoarjo.");
        } else {
            speak("sedang mengantar " + activeTrip.passengerName + ", " + activeTrip.passengerGender
                    + ", ke " + activeTrip.dropoffStreet + ", " + activeTrip.dropoffArea
                    + ". sisa " + activeTrip.remainingSeconds + " detik.");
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

        tvHeader.setText("os_ojek surabaya & sidoarjo");

        String gfLine = hasGirlfriend()
                ? "\npacar (di luar): " + girlfriendName + " (cinta: " + girlfriendLove + "%)"
                : "\npacar (di luar): belum ada";

        String wifeLine = hasWife()
                ? "\nistri (di rumah): " + wifeName + " (cinta: " + wifeLove + "%)"
                : "\nistri (di rumah): belum ada";

        tvBalance.setText(
                "saldo tukang ojek: " + formatRupiah(savingsBalance)
                        + gfLine
                        + wifeLine
                        + "\nalamat rumah: " + homeAddress
                        + "\nstamina: " + stamina + "% | lapar: " + hunger + "% | haus: " + thirst + "%"
        );

        btnBackpack.setText("tas ransel bekal (" + backpackItems.size() + "/" + backpackCapacity + ")");
        btnBasket.setText("keranjang rumah (" + getTotalBasketCount() + "/" + basketCapacity + ")");
        btnWarung.setText(warungName + " (makan & minum jatim)");
        btnSwalayan.setText(swalayanName + " (pilih kategori)");
        btnTokoSerbaguna.setText(generalStoreName + " (pilih kategori)");
        btnShowroom.setText(showroomName + " (merek motor)");

        btnVisitGf.setText(hasGirlfriend()
                ? "kunjungi pacar " + girlfriendName + " (gratis)"
                : "kunjungi pacar di luar (belum ada)");
        btnVisitWife.setText(hasWife()
                ? "kunjungi istri " + wifeName + " (-rp25rb)"
                : "kunjungi istri di rumah (belum ada)");

        String modeLabel = TTS_MODE_SYSTEM.equals(ttsSpeechMode) ? "sistem hp" : "default";
        tvStats.setText(
                "driver: " + driverName + " | lv." + level + " (" + completedTrips + " trip, next " + getNextLevelInfo() + ")\n"
                        + "jenis motor driver: " + motor.name + " (" + motor.brand + ", " + motor.cc + " cc, " + motor.maxSpeedKmh + " km/j)\n"
                        + "bahan bakar motor driver: " + formatLiters(fuelLiters) + " / " + formatLiters(motor.tankLiters) + "\n"
                        + "tas ransel: " + backpackItems.size() + "/" + backpackCapacity
                        + " | keranjang: " + getTotalBasketCount() + "/" + basketCapacity
                        + " | kulkas: " + (hasFridge() ? fridgeItems.size() + " brg" : "belum punya") + "\n"
                        + "belanja: " + warungName + " (" + warungCount + ") | " + swalayanName + " (" + groceryCount + ") | " + generalStoreName + " (" + generalStoreCount + ")\n"
                        + "tts: " + modeLabel + " | vol " + ttsVolumePercent + "% | kec " + formatSpeedMultiplier(ttsRatePercent)
        );

        if (activeTrip == null) {
            tvTripStatus.setText("status: menunggu penumpang (" + serviceAreas.size() + " wilayah surabaya & sidoarjo).");
            btnPickPassenger.setEnabled(true);
        } else {
            String jamLabel = activeTrip.trafficJam
                    ? "\nlalin: macet (bonus +" + formatRupiah(activeTrip.jamBonus) + ")"
                    : "\nlalin: lancar";
            tvTripStatus.setText("status: mengantar " + activeTrip.passengerName + " (" + activeTrip.passengerGender + " - " + activeTrip.passengerProfile + ")\n"
                    + "jemput: " + activeTrip.pickupStreet + " (" + activeTrip.pickupArea + ")\n"
                    + "tujuan: " + activeTrip.dropoffStreet + " (" + activeTrip.dropoffArea + ")\n"
                    + "tarif: " + formatRupiah(activeTrip.fare) + jamLabel
                    + "\nestimasi tiba: " + activeTrip.remainingSeconds + " detik");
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
    // logika perjalanan & penumpang (nama dunia + jenis kelamin + romansa)
    // =========================================================================

    private String pickFemaleName() {
        String[] names = {
                "siti aminah", "dewi lestari", "ayu tingting", "nadia putri", "rina kusuma",
                "maria clara", "sofia alvarez", "yuki tanaka", "sakura sato", "mei ling",
                "aisha khan", "fatima zahra", "emma watson", "olivia brown", "chloe martin",
                "elena rossi", "anastasia petrov", "priya sharma", "kim jisoo", "noor hidayah"
        };
        return names[random.nextInt(names.length)];
    }

    private String pickMaleName() {
        String[] names = {
                "budi santoso", "agus pratama", "joko widodo", "rizky ramadhan", "hendra wijaya",
                "john smith", "michael johnson", "carlos rivera", "kenji takahashi", "wei zhang",
                "muhammad ali", "omar hassan", "lucas silva", "matteo conti", "dmitri ivanov",
                "arjun patel", "park minho", "daniel kim", "david miller", "ahmad fauzi"
        };
        return names[random.nextInt(names.length)];
    }

    private String pickPassengerProfile(boolean isFemale) {
        if (isFemale) {
            String[] fProfiles = {"mahasiswi", "pegawai kantor", "ibu rumah tangga", "dokter", "guru", "turis"};
            return fProfiles[random.nextInt(fProfiles.length)];
        }
        String[] mProfiles = {"mahasiswa", "pegawai kantor", "bapak-bapak", "tentara", "polisi", "dokter", "pejabat"};
        return mProfiles[random.nextInt(mProfiles.length)];
    }

    private double calcFuelEfficiencyFactor(Motorcycle motor) {
        double factor = 1.0 - ((motor.cc - 100) * 0.0022);
        return Math.max(0.75, Math.min(1.05, factor));
    }

    private void pickPassenger() {
        if (activeTrip != null) {
            notifyUser("penumpang masih dalam perjalanan ke " + activeTrip.dropoffStreet + ", " + activeTrip.dropoffArea + ".", ToneGenerator.TONE_PROP_NACK);
            return;
        }
        Motorcycle motor = getActiveMotor();
        if (fuelLiters < 0.15) {
            notifyUser("bensin hampir habis. mampir ke spbu dulu sebelum ambil penumpang.", ToneGenerator.TONE_PROP_NACK);
            return;
        }
        if (stamina <= 0) {
            notifyUser("stamina sudah 0 persen! pulang ke rumah untuk tidur agar stamina kembali 100 persen.", ToneGenerator.TONE_PROP_NACK);
            return;
        }

        boolean isFemale = random.nextBoolean();
        String pName = isFemale ? pickFemaleName() : pickMaleName();
        String pGender = isFemale ? "perempuan" : "laki-laki";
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

        int cost = crossRegion ? (6 + random.nextInt(4)) : (4 + random.nextInt(4));
        double rawFuel = (crossRegion ? 0.24 : 0.14) + (random.nextInt(3) * 0.03);
        double fuelCostLiters = Math.min(fuelLiters, rawFuel * calcFuelEfficiencyFactor(motor));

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

        String jamText = jam ? " waspada macet di " + dropoffStreet + ", bonus tip 5 ribu rupiah." : "";
        String antarKotaText = crossRegion ? " perjalanan lintas surabaya sidoarjo." : "";
        notifyUser("penumpang bernama " + pName + ", jenis kelamin " + pGender + ", " + profile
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

        int extraStamina = finishedTrip.trafficJam ? 2 : 0;
        stamina = clamp(stamina - finishedTrip.distanceCost - extraStamina);
        hunger = clamp(hunger - Math.max(2, finishedTrip.distanceCost / 2));
        thirst = clamp(thirst - Math.max(3, finishedTrip.distanceCost / 2 + 1));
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
                    loveDecayMsg.append(" pacar ").append(goneName).append(" pergi karena tidak pernah dikunjungi.");
                } else {
                    loveDecayMsg.append(" cinta pacar ").append(girlfriendName).append(" turun menjadi ").append(girlfriendLove).append(" persen.");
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
                    loveDecayMsg.append(" istri ").append(goneName).append(" pergi dari rumah karena tidak pernah dikunjungi.");
                } else {
                    loveDecayMsg.append(" cinta istri ").append(wifeName).append(" turun menjadi ").append(wifeLove).append(" persen.");
                }
            }
        }

        saveState();
        refreshUI();

        String jamInfo = finishedTrip.trafficJam ? " termasuk bonus macet," : "";
        String levelInfo = newLevel > oldLevel
                ? " selamat, naik ke level " + newLevel + "! sekarang bisa beli motor baru di " + showroomName + "."
                : "";
        notifyUser(finishedTrip.passengerName + ", " + finishedTrip.passengerGender
                + ", sampai di " + finishedTrip.dropoffStreet + ", " + finishedTrip.dropoffArea
                + ". otomatis membayar " + formatRupiah(earned) + jamInfo
                + " masuk ke tabungan. saldo terakhir " + formatRupiah(savingsBalance)
                + ". stamina sekarang " + stamina + " persen."
                + loveDecayMsg + levelInfo,
                ToneGenerator.TONE_PROP_BEEP2);

        if (finishedTrip.femalePassenger && canShowDialog()) {
            showMeetFemalePassengerDialog(finishedTrip.passengerName);
        }
    }

    private void showMeetFemalePassengerDialog(String womanName) {
        new AlertDialog.Builder(this)
                .setTitle("kenalan dengan " + womanName)
                .setMessage(womanName + " (perempuan) ramah dan nyaman mengobrol dengan " + driverName
                        + ".\ningin berkenalan lebih dekat?")
                .setPositiveButton("berpacaran (di luar)", (d, w) -> {
                    girlfriendName = womanName;
                    girlfriendLove = Math.max(MIN_LOVE_RELATIONSHIP, Math.min(MAX_LOVE_RELATIONSHIP, Math.max(girlfriendLove, 50)));
                    gfTripsSinceVisit = 0;
                    saveState();
                    refreshUI();
                    notifyUser("selamat! " + driverName + " berpacaran dengan " + womanName
                            + " di luar. cinta " + girlfriendLove + " persen.", ToneGenerator.TONE_PROP_ACK);
                })
                .setNeutralButton("menikah (di rumah)", (d, w) -> {
                    wifeName = womanName;
                    wifeLove = Math.max(100, Math.min(MAX_LOVE_RELATIONSHIP, Math.max(wifeLove, 150)));
                    wifeTripsSinceVisit = 0;
                    saveState();
                    refreshUI();
                    notifyUser("selamat! " + driverName + " menikah dengan " + womanName
                            + " di dalam rumah. cinta " + wifeLove + " persen.", ToneGenerator.TONE_PROP_BEEP2);
                })
                .setNegativeButton("cukup teman", null)
                .show();
    }

    private void visitGirlfriend() {
        if (activeTrip != null) {
            notifyUser("sedang mengantar penumpang.", ToneGenerator.TONE_PROP_NACK);
            return;
        }
        if (!hasGirlfriend()) {
            notifyUser("belum memiliki pacar di luar.", ToneGenerator.TONE_PROP_NACK);
            return;
        }
        gfTripsSinceVisit = 0;
        girlfriendLove = Math.min(MAX_LOVE_RELATIONSHIP, girlfriendLove + 50);
        stamina = clamp(stamina + 10);
        saveState();
        refreshUI();
        notifyUser("mengunjungi pacar " + girlfriendName + " di luar. gratis, saldo tidak terpotong. cinta sekarang "
                + girlfriendLove + " persen.", ToneGenerator.TONE_PROP_ACK);
    }

    private void visitWife() {
        if (activeTrip != null) {
            notifyUser("sedang mengantar penumpang.", ToneGenerator.TONE_PROP_NACK);
            return;
        }
        if (!hasWife()) {
            notifyUser("belum memiliki istri di rumah.", ToneGenerator.TONE_PROP_NACK);
            return;
        }
        if (savingsBalance < COST_VISIT_WIFE) {
            notifyUser("saldo tidak cukup untuk mengunjungi istri di rumah (butuh rp25.000).", ToneGenerator.TONE_PROP_NACK);
            return;
        }
        savingsBalance -= COST_VISIT_WIFE;
        wifeTripsSinceVisit = 0;
        wifeLove = Math.min(MAX_LOVE_RELATIONSHIP, wifeLove + 60);
        stamina = clamp(stamina + 15);
        saveState();
        refreshUI();
        announcePayment("mengunjungi istri " + wifeName + " di rumah seharga " + formatRupiah(COST_VISIT_WIFE)
                + ". cinta sekarang " + wifeLove + " persen.", false, false);
    }

    private void doEmergencyGig() {
        if (activeTrip != null) {
            notifyUser("sedang mengantar penumpang.", ToneGenerator.TONE_PROP_NACK);
            return;
        }
        if (stamina < 10) {
            stamina = clamp(stamina + 15);
            saveState();
            refreshUI();
            notifyUser("istirahat darurat di pinggir jalan. stamina naik menjadi " + stamina + " persen.", ToneGenerator.TONE_PROP_BEEP);
            return;
        }
        savingsBalance += EMERGENCY_GIG_PAY;
        stamina = clamp(stamina - 3);
        hunger = clamp(hunger - 2);
        thirst = clamp(thirst - 2);
        saveState();
        refreshUI();
        notifyUser("selesai kerja serabutan. dapat " + formatRupiah(EMERGENCY_GIG_PAY)
                + ". saldo terakhir " + formatRupiah(savingsBalance) + ".", ToneGenerator.TONE_PROP_BEEP);
    }

    // =========================================================================
    // warung sederhana, tas ransel, keranjang, swalayan & toko serbaguna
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
                .setNegativeButton("tutup", null)
                .create();
        dialog.show();
        return dialog;
    }

    private void openWarungCategoryDialog() {
        if (!canShowDialog()) return;
        if (activeTrip != null) {
            notifyUser("sedang mengantar penumpang, selesaikan perjalanan dulu.", ToneGenerator.TONE_PROP_NACK);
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
                .setTitle(warungName + " — pilih menu")
                .setItems(labels, (d, which) -> openWarungItemsDialog(categories[which]))
                .setNegativeButton("tutup", (d, w) -> warungDialog = null)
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
        String actionEatHere = isDrink ? "minum di tempat" : "makan di tempat";

        warungDialog = new AlertDialog.Builder(this)
                .setTitle(category + " | tas " + backpackItems.size() + "/" + backpackCapacity)
                .setItems(labels.toArray(new String[0]), (dialog, which) -> {
                    GroceryItem chosen = filtered.get(which);
                    if (savingsBalance < chosen.price) {
                        playTone(ToneGenerator.TONE_PROP_NACK);
                        String failMsg = "pembayaran gagal. saldo tidak cukup untuk " + chosen.name + ".";
                        toast(failMsg);
                        speakQueued(failMsg);
                        openWarungItemsDialog(category);
                        return;
                    }

                    new AlertDialog.Builder(this)
                            .setTitle(chosen.name)
                            .setMessage("harga " + formatRupiah(chosen.price) + ". pilih cara menikmati:")
                            .setPositiveButton(actionEatHere, (d, w) -> {
                                savingsBalance -= chosen.price;
                                warungCount++;
                                hunger = clamp(hunger + chosen.hungerDelta);
                                thirst = clamp(thirst + chosen.thirstDelta);
                                stamina = clamp(stamina + chosen.staminaDelta);
                                saveState();
                                refreshUI();
                                announcePayment((isDrink ? "minum " : "makan ") + chosen.name
                                        + " di tempat. lapar " + hunger + "%, haus " + thirst
                                        + "%, stamina " + stamina + "%.", true, false);
                                openWarungItemsDialog(category);
                            })
                            .setNeutralButton("dibungkus (masuk ransel)", (d, w) -> {
                                if (backpackItems.size() >= backpackCapacity) {
                                    notifyUser("tas ransel penuh (" + backpackItems.size() + "/" + backpackCapacity + ").",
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
                            .setNegativeButton("batal", (d, w) -> openWarungItemsDialog(category))
                            .show();
                })
                .setNeutralButton("kembali ke kategori", (d, w) -> openWarungCategoryDialog())
                .setNegativeButton("tutup", (d, w) -> warungDialog = null)
                .create();
        warungDialog.show();
    }

    private void moveToFridge(List<String> sourceList, int index, GroceryItem item, Runnable reopenDialog) {
        if (!hasFridge()) {
            notifyUser("belum memiliki kulkas. keluarkan kulkas 2 pintu di ruangan dapur terlebih dahulu.",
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
        notifyUser(item.name + " dimasukkan ke ruangan dapur. siap dimasak di dapur.",
                ToneGenerator.TONE_PROP_ACK);
        reopenDialog.run();
    }

    private void moveStoreItemToRoom(int index, StoreItem sItem, String roomLabel, Runnable reopenDialog) {
        basketStoreItems.remove(index);
        storeInventory.put(sItem.id, getStoreQty(sItem.id) + 1);
        String extra = applyCapacityUpgrade(sItem);
        stamina = clamp(stamina + sItem.staminaBonus);

        if ("ruangan dapur".equals(roomLabel)) roomKitchenItems.add(sItem.name);
        else if ("ruangan tempat tidur".equals(roomLabel)) roomBedroomItems.add(sItem.name);
        else if ("ruangan santai nonton tv".equals(roomLabel)) roomTvItems.add(sItem.name);

        saveState();
        refreshUI();
        notifyUser("menaruh " + sItem.name + " di " + roomLabel + "." + extra,
                ToneGenerator.TONE_PROP_ACK);
        reopenDialog.run();
    }

    private void openBackpackDialog() {
        if (!canShowDialog()) return;
        dismissDialogSafely(backpackDialog);

        if (backpackItems.isEmpty()) {
            backpackDialog = new AlertDialog.Builder(this)
                    .setTitle("tas ransel bekal (0/" + backpackCapacity + ")")
                    .setMessage("tas ransel masih kosong.\n\nbelanja di " + swalayanName + ", bungkus di " + warungName + ", atau pindahkan dari keranjang rumah.")
                    .setPositiveButton("tutup", (d, w) -> backpackDialog = null)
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
                .setTitle("tas ransel bekal (" + backpackItems.size() + "/" + backpackCapacity + ")")
                .setItems(labels.toArray(new String[0]), (dialog, which) -> {
                    if (which < 0 || which >= backpackItems.size()) return;
                    GroceryItem item = getGroceryById(backpackItems.get(which));
                    if (item == null) return;
                    new AlertDialog.Builder(this)
                            .setTitle(item.name)
                            .setMessage("pilih tindakan untuk " + item.name + ":")
                            .setPositiveButton("dimakan / diminum", (d, w) -> {
                                backpackItems.remove(which);
                                hunger = clamp(hunger + item.hungerDelta);
                                thirst = clamp(thirst + item.thirstDelta);
                                stamina = clamp(stamina + item.staminaDelta);
                                saveState();
                                refreshUI();
                                notifyUser("menyantap bekal " + item.name + ". lapar " + hunger
                                        + "%, haus " + thirst + "%, stamina " + stamina + "%.",
                                        ToneGenerator.TONE_PROP_ACK);
                                openBackpackDialog();
                            })
                            .setNeutralButton("masukkan dapur", (d, w) ->
                                    moveGroceryToKitchen(backpackItems, which, item, this::openBackpackDialog))
                            .setNegativeButton("masukkan kulkas", (d, w) ->
                                    moveToFridge(backpackItems, which, item, this::openBackpackDialog))
                            .show();
                })
                .setNegativeButton("tutup", (dialog, which) -> backpackDialog = null)
                .create();
        backpackDialog.show();
    }

    private void openBasketDialog() {
        if (!canShowDialog()) return;
        dismissDialogSafely(basketDialog);

        int total = getTotalBasketCount();
        if (total == 0) {
            basketDialog = new AlertDialog.Builder(this)
                    .setTitle("keranjang kebutuhan rumah (0/" + basketCapacity + ")")
                    .setMessage("keranjang masih kosong.\n\nbelanja di " + swalayanName + " atau " + generalStoreName + " untuk mengisi keranjang.")
                    .setPositiveButton("tutup", (d, w) -> basketDialog = null)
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
                labels.add((labels.size() + 1) + ". [toko] " + sItem.name + " (" + sItem.category + ")");
                isStoreEntry.add(true);
                entryIndex.add(i);
            }
        }
        for (int i = 0; i < basketItems.size(); i++) {
            GroceryItem gItem = getGroceryById(basketItems.get(i));
            if (gItem != null) {
                labels.add((labels.size() + 1) + ". [swalayan] " + gItem.name + " (" + gItem.category + ")");
                isStoreEntry.add(false);
                entryIndex.add(i);
            }
        }

        basketDialog = new AlertDialog.Builder(this)
                .setTitle("keranjang kebutuhan rumah (" + total + "/" + basketCapacity + ")")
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
                                .setMessage("pilih ruangan tujuan untuk " + sItem.name + ":");
                        if (isKitchen) {
                            b.setPositiveButton("masukkan ke ruangan dapur", (d, w) ->
                                    moveStoreItemToRoom(idx, sItem, "ruangan dapur", this::openBasketDialog));
                        } else if (isBedRoom) {
                            b.setPositiveButton("masukkan ke kamar tidur", (d, w) ->
                                    moveStoreItemToRoom(idx, sItem, "ruangan tempat tidur", this::openBasketDialog));
                        } else if (isElec) {
                            b.setPositiveButton("ruangan santai nonton tv", (d, w) ->
                                    moveStoreItemToRoom(idx, sItem, "ruangan santai nonton tv", this::openBasketDialog));
                        } else {
                            b.setPositiveButton("pasang di rumah", (d, w) ->
                                    moveStoreItemToRoom(idx, sItem, "ruangan santai nonton tv", this::openBasketDialog));
                        }
                        if (isElec) {
                            b.setNeutralButton("masukkan ke dapur", (d, w) ->
                                    moveStoreItemToRoom(idx, sItem, "ruangan dapur", this::openBasketDialog));
                        }
                        b.setNegativeButton("batal", (d, w) -> openBasketDialog());
                        b.show();
                    } else {
                        String itemId = basketItems.get(idx);
                        GroceryItem gItem = getGroceryById(itemId);
                        if (gItem == null) return;
                        boolean isBath = CAT_SWALAYAN_MANDI.equals(gItem.category);

                        if (isBath) {
                            new AlertDialog.Builder(this)
                                    .setTitle(gItem.name)
                                    .setMessage("peralatan mandi bisa dipakai hingga 10 kali mandi.")
                                    .setPositiveButton("masukkan ke kamar mandi", (d, w) -> {
                                        basketItems.remove(idx);
                                        inventory.put(itemId, getInvQty(itemId) + 1);
                                        roomBathItems.add(gItem.name);
                                        bathUsesLeft += BATH_MAX_USES_PER_ITEM;
                                        saveState();
                                        refreshUI();
                                        notifyUser(gItem.name + " dimasukkan ke kamar mandi. sisa pakai mandi: "
                                                + bathUsesLeft + " kali.", ToneGenerator.TONE_PROP_ACK);
                                        openBasketDialog();
                                    })
                                    .setNegativeButton("batal", (d, w) -> openBasketDialog())
                                    .show();
                        } else {
                            new AlertDialog.Builder(this)
                                    .setTitle(gItem.name)
                                    .setMessage("pilih tempat menyimpan " + gItem.name + ":")
                                    .setPositiveButton("masukkan ke dapur", (d, w) ->
                                            moveGroceryToKitchen(basketItems, idx, gItem, this::openBasketDialog))
                                    .setNeutralButton("masukkan ke kulkas", (d, w) ->
                                            moveToFridge(basketItems, idx, gItem, this::openBasketDialog))
                                    .setNegativeButton("batal", (d, w) -> openBasketDialog())
                                    .show();
                        }
                    }
                })
                .setNegativeButton("tutup", (dialog, which) -> basketDialog = null)
                .create();
        basketDialog.show();
    }

    private void openSwalayanCategoryDialog() {
        if (!canShowDialog()) return;
        if (activeTrip != null) {
            notifyUser("sedang mengantar penumpang, selesaikan perjalanan dulu.", ToneGenerator.TONE_PROP_NACK);
            return;
        }
        Set<String> cats = new LinkedHashSet<>();
        cats.add(CAT_SWALAYAN_DAPUR);
        cats.add(CAT_SWALAYAN_MANDI);
        cats.add(CAT_SWALAYAN_CAMILAN);
        cats.add(CAT_SWALAYAN_MINUM_ES);
        cats.add(CAT_SWALAYAN_OBAT);
        swalayanDialog = showCategoryMenuDialog(swalayanDialog, swalayanName + " — pilih kebutuhan",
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
            String effect = item.staminaDelta > 0 ? " | sta +" + item.staminaDelta + "%" : "";
            labels.add(item.name + " - " + formatRupiah(item.price) + " (stok: " + getInvQty(item.id) + effect + ")");
        }

        swalayanDialog = new AlertDialog.Builder(this)
                .setTitle(category + " | tas " + backpackItems.size() + "/" + backpackCapacity
                        + " | krj " + getTotalBasketCount() + "/" + basketCapacity)
                .setItems(labels.toArray(new String[0]), (dialog, which) -> {
                    GroceryItem chosen = filtered.get(which);
                    if (savingsBalance < chosen.price) {
                        playTone(ToneGenerator.TONE_PROP_NACK);
                        String failMsg = "pembayaran gagal. saldo tidak cukup untuk " + chosen.name + ".";
                        toast(failMsg);
                        speakQueued(failMsg);
                        openSwalayanItemsDialog(category);
                        return;
                    }

                    new AlertDialog.Builder(this)
                            .setTitle(chosen.name)
                            .setMessage("harga " + formatRupiah(chosen.price) + ". masukkan ke mana?")
                            .setPositiveButton("tas ransel bekal", (d, w) -> {
                                if (backpackItems.size() >= backpackCapacity) {
                                    notifyUser("tas ransel penuh (" + backpackItems.size() + "/" + backpackCapacity + ").",
                                            ToneGenerator.TONE_PROP_NACK);
                                    openSwalayanItemsDialog(category);
                                    return;
                                }
                                savingsBalance -= chosen.price;
                                groceryCount++;
                                backpackItems.add(chosen.id);
                                saveState();
                                refreshUI();
                                announcePayment(chosen.name + " masuk ke tas ransel ("
                                        + backpackItems.size() + "/" + backpackCapacity + ").", true, false);
                                openSwalayanItemsDialog(category);
                            })
                            .setNeutralButton("keranjang rumah", (d, w) -> {
                                if (getTotalBasketCount() >= basketCapacity) {
                                    notifyUser("keranjang penuh (" + getTotalBasketCount() + "/" + basketCapacity + ").",
                                            ToneGenerator.TONE_PROP_NACK);
                                    openSwalayanItemsDialog(category);
                                    return;
                                }
                                savingsBalance -= chosen.price;
                                groceryCount++;
                                basketItems.add(chosen.id);
                                saveState();
                                refreshUI();
                                announcePayment(chosen.name + " masuk ke keranjang rumah ("
                                        + getTotalBasketCount() + "/" + basketCapacity + ").", true, false);
                                openSwalayanItemsDialog(category);
                            })
                            .setNegativeButton("batal", (d, w) -> openSwalayanItemsDialog(category))
                            .show();
                })
                .setNeutralButton("kembali ke kategori", (d, w) -> openSwalayanCategoryDialog())
                .setNegativeButton("tutup", (d, w) -> swalayanDialog = null)
                .create();
        swalayanDialog.show();
    }

    private void openGeneralStoreCategoryDialog() {
        if (!canShowDialog()) return;
        if (activeTrip != null) {
            notifyUser("sedang mengantar penumpang, selesaikan perjalanan dulu.", ToneGenerator.TONE_PROP_NACK);
            return;
        }
        Set<String> cats = new LinkedHashSet<>();
        cats.add(CAT_TOKO_TAS);
        cats.add(CAT_TOKO_RUMAH);
        cats.add(CAT_TOKO_ELEKTRONIK);
        generalStoreDialog = showCategoryMenuDialog(generalStoreDialog, generalStoreName + " — pilih kategori",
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
            labels.add(item.name + " - " + formatRupiah(item.price) + " (dimiliki: " + getStoreQty(item.id) + ")");
        }

        generalStoreDialog = new AlertDialog.Builder(this)
                .setTitle(category + " | krj " + getTotalBasketCount() + "/" + basketCapacity)
                .setItems(labels.toArray(new String[0]), (dialog, which) -> {
                    StoreItem chosen = filtered.get(which);
                    if (savingsBalance < chosen.price) {
                        playTone(ToneGenerator.TONE_PROP_NACK);
                        String failMsg = "saldo tidak cukup untuk membeli " + chosen.name + ".";
                        toast(failMsg);
                        speakQueued(failMsg);
                        openGeneralStoreItemsDialog(category);
                        return;
                    }
                    if (getTotalBasketCount() >= basketCapacity) {
                        notifyUser("keranjang penuh (" + getTotalBasketCount() + "/" + basketCapacity + ").",
                                ToneGenerator.TONE_PROP_NACK);
                        openGeneralStoreItemsDialog(category);
                        return;
                    }
                    savingsBalance -= chosen.price;
                    generalStoreCount++;
                    basketStoreItems.add(chosen.id);
                    saveState();
                    refreshUI();
                    announcePayment("membeli " + chosen.name + ", masuk ke keranjang rumah.", true, false);
                    openGeneralStoreItemsDialog(category);
                })
                .setNeutralButton("kembali ke kategori", (d, w) -> openGeneralStoreCategoryDialog())
                .setNegativeButton("tutup", (d, w) -> generalStoreDialog = null)
                .create();
        generalStoreDialog.show();
    }

    // =========================================================================
    // showroom motor & spbu
    // =========================================================================

    private void openShowroomBrandDialog() {
        if (!canShowDialog()) return;
        if (activeTrip != null) {
            notifyUser("sedang mengantar penumpang.", ToneGenerator.TONE_PROP_NACK);
            return;
        }
        dismissDialogSafely(showroomDialog);

        String[] brands = {BRAND_HONDA, BRAND_YAMAHA, BRAND_SUZUKI, BRAND_KAWASAKI};
        showroomDialog = new AlertDialog.Builder(this)
                .setTitle(showroomName + " — pilih merek (lv." + getDriverLevel() + ")")
                .setItems(brands, (d, which) -> openShowroomModelsDialog(brands[which]))
                .setNegativeButton("tutup", (d, w) -> showroomDialog = null)
                .create();
        showroomDialog.show();
    }

    private void openShowroomModelsDialog(String brand) {
        if (!canShowDialog()) return;
        dismissDialogSafely(showroomDialog);

        int level = getDriverLevel();
        List<Motorcycle> models = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        for (Motorcycle m : showroomMotors) {
            if (!brand.equals(m.brand)) continue;
            models.add(m);
            String status = m.id.equals(activeMotorId) ? " [aktif]" : "";
            String lock = level < m.minLevelToBuy ? " [butuh lv." + m.minLevelToBuy + "]" : "";
            String priceText = m.price == 0L ? "gratis" : formatRupiah(m.price);
            labels.add(m.name + " (" + m.cc + "cc, tangki " + formatLiters(m.tankLiters) + ") - " + priceText + status + lock);
        }

        showroomDialog = new AlertDialog.Builder(this)
                .setTitle(showroomName + " - " + brand)
                .setItems(labels.toArray(new String[0]), (dialog, which) -> {
                    Motorcycle m = models.get(which);
                    if (m.id.equals(activeMotorId)) {
                        notifyUser(m.name + " sudah aktif digunakan.", ToneGenerator.TONE_PROP_ACK);
                        openShowroomModelsDialog(brand);
                        return;
                    }
                    if (level < m.minLevelToBuy) {
                        notifyUser("level belum cukup. butuh level " + m.minLevelToBuy + " untuk membeli " + m.name + ".",
                                ToneGenerator.TONE_PROP_NACK);
                        openShowroomModelsDialog(brand);
                        return;
                    }
                    if (savingsBalance < m.price) {
                        notifyUser("saldo tidak cukup untuk membeli " + m.name + ".", ToneGenerator.TONE_PROP_NACK);
                        openShowroomModelsDialog(brand);
                        return;
                    }
                    savingsBalance -= m.price;
                    activeMotorId = m.id;
                    fuelLiters = m.tankLiters;
                    saveState();
                    refreshUI();
                    announcePayment("berhasil membeli dan mengaktifkan " + m.name + ", tangki penuh.", true, true);
                    openShowroomModelsDialog(brand);
                })
                .setNeutralButton("kembali ke merek", (d, w) -> openShowroomBrandDialog())
                .setNegativeButton("tutup", (d, w) -> showroomDialog = null)
                .create();
        showroomDialog.show();
    }

    private void openSpbuDialog() {
        if (!canShowDialog()) return;
        if (activeTrip != null) {
            notifyUser("sedang mengantar penumpang.", ToneGenerator.TONE_PROP_NACK);
            return;
        }
        dismissDialogSafely(spbuDialog);

        Motorcycle motor = getActiveMotor();
        double needed = Math.max(0.0, motor.tankLiters - fuelLiters);
        if (needed <= 0.05) {
            notifyUser("tangki " + motor.name + " sudah penuh.", ToneGenerator.TONE_PROP_ACK);
            return;
        }

        String[] options = {
                "isi pertalite penuh (" + formatLiters(needed) + " - " + formatRupiah(calcFuelCost(needed, PRICE_PERTALITE_PER_LITER)) + ")",
                "isi pertamax penuh (" + formatLiters(needed) + " - " + formatRupiah(calcFuelCost(needed, PRICE_PERTAMAX_PER_LITER)) + ")",
                "isi pertalite 1 liter (" + formatRupiah(PRICE_PERTALITE_PER_LITER) + ")",
                "isi pertamax 1 liter (" + formatRupiah(PRICE_PERTAMAX_PER_LITER) + ")"
        };

        spbuDialog = new AlertDialog.Builder(this)
                .setTitle("spbu - " + motor.name + " (" + formatLiters(fuelLiters) + "/" + formatLiters(motor.tankLiters) + ")")
                .setItems(options, (d, which) -> {
                    double litersToAdd;
                    long pricePerLiter;
                    String fuelName;

                    if (which == 0) {
                        litersToAdd = needed;
                        pricePerLiter = PRICE_PERTALITE_PER_LITER;
                        fuelName = "pertalite";
                    } else if (which == 1) {
                        litersToAdd = needed;
                        pricePerLiter = PRICE_PERTAMAX_PER_LITER;
                        fuelName = "pertamax";
                    } else if (which == 2) {
                        litersToAdd = Math.min(1.0, needed);
                        pricePerLiter = PRICE_PERTALITE_PER_LITER;
                        fuelName = "pertalite";
                    } else {
                        litersToAdd = Math.min(1.0, needed);
                        pricePerLiter = PRICE_PERTAMAX_PER_LITER;
                        fuelName = "pertamax";
                    }

                    long cost = calcFuelCost(litersToAdd, pricePerLiter);
                    if (savingsBalance < cost) {
                        notifyUser("saldo tidak cukup untuk mengisi " + fuelName + ".", ToneGenerator.TONE_PROP_NACK);
                        return;
                    }
                    savingsBalance -= cost;
                    fuelLiters = Math.min(motor.tankLiters, fuelLiters + litersToAdd);
                    saveState();
                    refreshUI();
                    announcePayment("mengisi " + formatLiters(litersToAdd) + " " + fuelName + ".", false, false);
                })
                .setNegativeButton("tutup", (d, w) -> spbuDialog = null)
                .create();
        spbuDialog.show();
    }

    // =========================================================================
    // rumah (5 ruangan: dapur, kamar tidur, santai tv, kamar mandi, kulkas)
    // =========================================================================

    private void goHome() {
        if (!canShowDialog()) return;
        if (activeTrip != null) {
            notifyUser("selesaikan pengantaran penumpang dulu sebelum pulang.", ToneGenerator.TONE_PROP_NACK);
            return;
        }
        dismissDialogSafely(homeDialog);

        String wifeInfo = hasWife() ? " | istri: " + wifeName + " (" + wifeLove + "%)" : "";
        String[] rooms = {
                "1. ruangan dapur (" + roomKitchenItems.size() + " barang - masak & makan)",
                "2. ruangan tempat tidur (" + roomBedroomItems.size() + " barang - tidur 100%)",
                "3. ruangan santai nonton tv (" + roomTvItems.size() + " barang - istirahat)",
                "4. ruangan kamar mandi (" + roomBathItems.size() + " brg, sisa pakai " + bathUsesLeft + "x)",
                "5. isi kulkas (" + fridgeItems.size() + " barang)"
        };

        homeDialog = new AlertDialog.Builder(this)
                .setTitle("rumah - " + homeAddress + wifeInfo)
                .setItems(rooms, (d, which) -> {
                    if (which == 0) openKitchenRoomDialog();
                    else if (which == 1) openBedroomDialog();
                    else if (which == 2) openTvRoomDialog();
                    else if (which == 3) openBathroomDialog();
                    else openFridgeDialog();
                })
                .setNegativeButton("keluar rumah", (d, w) -> homeDialog = null)
                .create();
        homeDialog.show();
    }

    private void openKitchenRoomDialog() {
        if (!canShowDialog()) return;
        StringBuilder sb = new StringBuilder("isi dapur:\n");
        if (roomKitchenItems.isEmpty()) sb.append("- kosong (pindahkan bahan/alat masak dari keranjang atau ransel)\n");
        else for (String s : roomKitchenItems) sb.append("- ").append(s).append("\n");

        new AlertDialog.Builder(this)
                .setTitle("ruangan dapur")
                .setMessage(sb.toString())
                .setPositiveButton("masak hidangan (+stamina/lapar)", (d, w) -> {
                    hunger = clamp(hunger + 35);
                    thirst = clamp(thirst + 15);
                    stamina = clamp(stamina + 20);
                    saveState();
                    refreshUI();
                    notifyUser("memasak dan makan di dapur. lapar " + hunger + "%, stamina " + stamina + "%.",
                            ToneGenerator.TONE_PROP_ACK);
                })
                .setNegativeButton("kembali", (d, w) -> goHome())
                .show();
    }

    private void openBedroomDialog() {
        if (!canShowDialog()) return;
        new AlertDialog.Builder(this)
                .setTitle("ruangan tempat tidur")
                .setMessage("tidur di rumah memulihkan stamina, lapar, dan haus hingga 100%.")
                .setPositiveButton("tidur pulang kerja (100%)", (d, w) -> {
                    stamina = 100;
                    hunger = 100;
                    thirst = 100;
                    saveState();
                    refreshUI();
                    notifyUser("bangun tidur dengan segar. stamina, lapar, dan haus 100 persen.",
                            ToneGenerator.TONE_PROP_BEEP2);
                })
                .setNegativeButton("kembali", (d, w) -> goHome())
                .show();
    }

    private void openTvRoomDialog() {
        if (!canShowDialog()) return;
        StringBuilder sb = new StringBuilder("perlengkapan santai:\n");
        if (roomTvItems.isEmpty()) sb.append("- belum ada elektronik/perabot terpasang\n");
        else for (String s : roomTvItems) sb.append("- ").append(s).append("\n");

        new AlertDialog.Builder(this)
                .setTitle("ruangan santai nonton tv")
                .setMessage(sb.toString())
                .setPositiveButton("santai nonton tv (+stamina)", (d, w) -> {
                    stamina = clamp(stamina + 25);
                    thirst = clamp(thirst + 5);
                    saveState();
                    refreshUI();
                    notifyUser("bersantai menonton tv. stamina sekarang " + stamina + " persen.",
                            ToneGenerator.TONE_PROP_ACK);
                })
                .setNegativeButton("kembali", (d, w) -> goHome())
                .show();
    }

    private void openBathroomDialog() {
        if (!canShowDialog()) return;
        new AlertDialog.Builder(this)
                .setTitle("ruangan kamar mandi")
                .setMessage("sisa pemakaian perlengkapan mandi: " + bathUsesLeft + " kali.")
                .setPositiveButton("mandi segar", (d, w) -> {
                    if (bathUsesLeft > 0) bathUsesLeft--;
                    stamina = clamp(stamina + 25);
                    thirst = clamp(thirst + 10);
                    saveState();
                    refreshUI();
                    notifyUser("selesai mandi. sisa pakai " + bathUsesLeft + " kali. stamina " + stamina + "%.",
                            ToneGenerator.TONE_PROP_ACK);
                })
                .setNegativeButton("kembali", (d, w) -> goHome())
                .show();
    }

    private void openFridgeDialog() {
        if (!canShowDialog()) return;
        if (!hasFridge()) {
            notifyUser("belum ada kulkas 2 pintu di ruangan dapur.", ToneGenerator.TONE_PROP_NACK);
            goHome();
            return;
        }
        if (fridgeItems.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle("kulkas (kosong)")
                    .setMessage("belum ada makanan atau minuman di dalam kulkas.")
                    .setPositiveButton("kembali", (d, w) -> goHome())
                    .show();
            return;
        }

        List<String> labels = new ArrayList<>();
        for (int i = 0; i < fridgeItems.size(); i++) {
            GroceryItem item = getGroceryById(fridgeItems.get(i));
            if (item != null) labels.add((i + 1) + ". " + item.name);
        }

        new AlertDialog.Builder(this)
                .setTitle("kulkas (" + fridgeItems.size() + " barang)")
                .setItems(labels.toArray(new String[0]), (d, which) -> {
                    GroceryItem item = getGroceryById(fridgeItems.remove(which));
                    if (item != null) {
                        hunger = clamp(hunger + Math.max(10, item.hungerDelta));
                        thirst = clamp(thirst + Math.max(10, item.thirstDelta));
                        stamina = clamp(stamina + Math.max(8, item.staminaDelta));
                    }
                    saveState();
                    refreshUI();
                    notifyUser("mengambil dan menikmati " + (item != null ? item.name : "isi kulkas") + ".",
                            ToneGenerator.TONE_PROP_ACK);
                    openFridgeDialog();
                })
                .setNegativeButton("kembali", (d, w) -> goHome())
                .show();
    }

    // =========================================================================
    // pengaturan (tts & nama-nama)
    // =========================================================================

    private void openSettingsDialog() {
        if (!canShowDialog()) return;
        dismissDialogSafely(settingsDialog);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(16);
        layout.setPadding(pad, pad, pad, pad);

        EditText etDriver = createInput(layout, "nama driver", driverName);
        EditText etHome = createInput(layout, "alamat rumah", homeAddress);
        EditText etWarung = createInput(layout, "nama warung", warungName);
        EditText etSwalayan = createInput(layout, "nama swalayan", swalayanName);
        EditText etToko = createInput(layout, "nama toko serbaguna", generalStoreName);
        EditText etShowroom = createInput(layout, "nama showroom", showroomName);

        TextView tvVol = new TextView(this);
        tvVol.setText("volume tts: " + ttsVolumePercent + "%");
        layout.addView(tvVol);

        SeekBar sbVol = new SeekBar(this);
        sbVol.setMax(MAX_TTS_VOLUME);
        sbVol.setProgress(ttsVolumePercent);
        sbVol.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int p, boolean fromUser) {
                tvVol.setText("volume tts: " + p + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        layout.addView(sbVol);

        TextView tvRate = new TextView(this);
        tvRate.setText("kecepatan tts: " + formatSpeedMultiplier(ttsRatePercent));
        layout.addView(tvRate);

        SeekBar sbRate = new SeekBar(this);
        sbRate.setMax(MAX_TTS_RATE - MIN_TTS_RATE);
        sbRate.setProgress(ttsRatePercent - MIN_TTS_RATE);
        sbRate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int p, boolean fromUser) {
                tvRate.setText("kecepatan tts: " + formatSpeedMultiplier(MIN_TTS_RATE + p));
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        layout.addView(sbRate);

        Spinner spMode = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"default (id-id)", "sistem hp"});
        spMode.setAdapter(adapter);
        spMode.setSelection(TTS_MODE_SYSTEM.equals(ttsSpeechMode) ? 1 : 0);
        layout.addView(spMode);

        ScrollView sv = new ScrollView(this);
        sv.addView(layout);

        settingsDialog = new AlertDialog.Builder(this)
                .setTitle("pengaturan")
                .setView(sv)
                .setPositiveButton("simpan", (d, w) -> {
                    driverName = nonEmptyOrDefault(etDriver.getText().toString(), driverName).toLowerCase(localeId);
                    homeAddress = nonEmptyOrDefault(etHome.getText().toString(), homeAddress).toLowerCase(localeId);
                    warungName = nonEmptyOrDefault(etWarung.getText().toString(), warungName).toLowerCase(localeId);
                    swalayanName = nonEmptyOrDefault(etSwalayan.getText().toString(), swalayanName).toLowerCase(localeId);
                    generalStoreName = nonEmptyOrDefault(etToko.getText().toString(), generalStoreName).toLowerCase(localeId);
                    showroomName = nonEmptyOrDefault(etShowroom.getText().toString(), showroomName).toLowerCase(localeId);

                    ttsVolumePercent = clampVolume(sbVol.getProgress());
                    ttsRatePercent = clampRate(MIN_TTS_RATE + sbRate.getProgress());
                    ttsSpeechMode = spMode.getSelectedItemPosition() == 1 ? TTS_MODE_SYSTEM : TTS_MODE_DEFAULT;

                    applyMediaVolumeBoost(ttsVolumePercent);
                    initToneGenerator();
                    applyTtsModeSettings(ttsSpeechMode, ttsRatePercent);

                    saveState();
                    refreshUI();
                    speak("pengaturan disimpan.");
                })
                .setNegativeButton("batal", (d, w) -> settingsDialog = null)
                .create();
        settingsDialog.show();
    }

    private EditText createInput(LinearLayout parent, String hint, String value) {
        EditText et = new EditText(this);
        et.setHint(hint.toLowerCase(localeId));
        et.setText(value.toLowerCase(localeId));
        et.setInputType(InputType.TYPE_CLASS_TEXT);
        parent.addView(et);
        return et;
    }

    // =========================================================================
    // utilitas & helper
    // =========================================================================

    private Motorcycle getActiveMotor() {
        for (Motorcycle m : showroomMotors) {
            if (m.id.equals(activeMotorId)) return m;
        }
        return showroomMotors.get(0);
    }

    private GroceryItem getGroceryById(String id) {
        for (GroceryItem g : swalayanItems) if (g.id.equals(id)) return g;
        for (GroceryItem g : warungItems) if (g.id.equals(id)) return g;
        return null;
    }

    private StoreItem getStoreItemById(String id) {
        for (StoreItem s : generalStoreItems) if (s.id.equals(id)) return s;
        return null;
    }

    private int getInvQty(String id) {
        Integer v = inventory.get(id);
        return v == null ? 0 : v;
    }

    private int getStoreQty(String id) {
        Integer v = storeInventory.get(id);
        return v == null ? 0 : v;
    }

    private int getTotalBasketCount() {
        return basketItems.size() + basketStoreItems.size();
    }

    private boolean hasFridge() {
        return getStoreQty("kulkas") > 0 || roomKitchenItems.contains("kulkas 2 pintu");
    }

    private String applyCapacityUpgrade(StoreItem sItem) {
        StringBuilder sb = new StringBuilder();
        if (sItem.backpackCapUpgrade > 0 && sItem.backpackCapUpgrade > backpackCapacity) {
            backpackCapacity = Math.min(MAX_CAPACITY, sItem.backpackCapUpgrade);
            sb.append(" kapasitas tas ransel naik menjadi ").append(backpackCapacity).append(".");
        }
        if (sItem.basketCapUpgrade > 0 && sItem.basketCapUpgrade > basketCapacity) {
            basketCapacity = Math.min(MAX_CAPACITY, sItem.basketCapUpgrade);
            sb.append(" kapasitas keranjang naik menjadi ").append(basketCapacity).append(".");
        }
        return sb.toString();
    }

    private int getDriverLevel() {
        return 1 + (completedTrips / 5);
    }

    private String getNextLevelInfo() {
        int rem = 5 - (completedTrips % 5);
        return rem + " trip lagi";
    }

    private long calcFuelCost(double liters, long pricePerLiter) {
        return Math.max(1_000L, Math.round(liters * pricePerLiter));
    }

    private int clamp(int val) {
        return Math.max(0, Math.min(100, val));
    }

    private int clampVolume(int vol) {
        return Math.max(0, Math.min(MAX_TTS_VOLUME, vol));
    }

    private int clampRate(int rate) {
        return Math.max(MIN_TTS_RATE, Math.min(MAX_TTS_RATE, rate));
    }

    private String nonEmptyOrDefault(String value, String fallback) {
        String trimmed = value == null ? "" : value.trim();
        return trimmed.isEmpty() ? fallback : trimmed;
    }

    private String formatRupiah(long amount) {
        return rupiahFormat.format(amount).replace(",00", "").toLowerCase(localeId);
    }

    private String formatLiters(double liters) {
        return String.format(localeId, "%.1f l", liters);
    }

    private String formatSpeedMultiplier(int ratePercent) {
        return String.format(localeId, "%.1fx", ratePercent / 100f);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void toast(String msg) {
        Toast.makeText(this, msg.toLowerCase(localeId), Toast.LENGTH_SHORT).show();
    }

    private boolean canShowDialog() {
        return !isFinishing() && !isDestroyed();
    }

    private void dismissDialogSafely(AlertDialog d) {
        if (d != null && d.isShowing()) {
            try {
                d.dismiss();
            } catch (RuntimeException ignored) {
            }
        }
    }

    private void dismissAllDialogs() {
        dismissDialogSafely(swalayanDialog);
        dismissDialogSafely(generalStoreDialog);
        dismissDialogSafely(warungDialog);
        dismissDialogSafely(showroomDialog);
        dismissDialogSafely(spbuDialog);
        dismissDialogSafely(homeDialog);
        dismissDialogSafely(backpackDialog);
        dismissDialogSafely(basketDialog);
        dismissDialogSafely(settingsDialog);
    }
}
