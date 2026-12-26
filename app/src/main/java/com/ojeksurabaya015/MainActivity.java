package com.ojeksurabaya015;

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
import java.util.Arrays;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends Activity implements TextToSpeech.OnInitListener {

    private static final String PREFS_NAME = "OjekGamePrefs";
    private static final String KEY_DRIVER_NAME = "driver_name";
    private static final String KEY_SPBU_NAME = "spbu_name";
    private static final String KEY_SUPERMARKET_NAME = "supermarket_name";
    private static final String KEY_GENERAL_STORE_NAME = "general_store_name";
    private static final String KEY_HOSPITAL_NAME = "hospital_name";
    private static final String KEY_SHOWROOM_NAME = "showroom_name";
    private static final String KEY_TTS_VOLUME = "tts_volume";
    private static final String KEY_TTS_RATE = "tts_rate";
    private static final String KEY_KITCHEN_EQ = "kitchen_eq_stock";
    private static final String KEY_ELECTRONICS_EQ = "electronics_stock";
    private static final String KEY_FURNITURE_EQ = "furniture_stock";
    private static final String KEY_BATH_SUPPLY = "bath_supply_stock";
    private static final String KEY_RAW_MEAT = "raw_meat_stock";
    private static final String KEY_HAS_FAN = "has_fan";
    private static final String KEY_HAS_FRIDGE = "has_fridge";
    private static final String KEY_HAS_WASHER = "has_washer";
    private static final String KEY_HAS_BEDDING = "has_bedding";
    private static final String KEY_HAS_MATTRESS = "has_mattress";
    private static final String KEY_HAS_CAR = "has_car";
    private static final String KEY_CAR_NAME = "car_name";
    private static final String KEY_BIKE_TYPE = "bike_type";
    private static final String KEY_OLD_MOTOR_NAME = "old_motor_name";
    private static final String KEY_NEW_MOTOR_NAME = "new_motor_name";
    private static final String KEY_HAS_OLD_MOTOR = "has_old_motor";
    private static final String KEY_HAS_NEW_MOTOR = "has_new_motor";
    private static final String KEY_BACKPACK = "backpack_items";
    private static final String KEY_FRIDGE_ITEMS = "fridge_items";
    private static final String KEY_GARAGE_MOTORS = "garage_motors";
    private static final String KEY_GARAGE_CARS = "garage_cars";

    private static final String KEY_SALDO = "saldo_long";
    private static final String KEY_STAMINA = "stamina";
    private static final String KEY_LAPAR = "lapar";
    private static final String KEY_HAUS = "haus";
    private static final String KEY_MULAS = "mulas";
    private static final String KEY_FUEL = "fuel_liters";
    private static final String KEY_MAX_FUEL = "max_fuel";
    private static final String KEY_LOC_IDX = "driver_loc_idx";
    private static final String KEY_IS_SICK = "is_sick";
    private static final String KEY_ILLNESS_NAME = "illness_name";
    private static final String KEY_ILLNESS_FEE = "illness_fee";

    private static final int BACKPACK_CAPACITY = 20;
    private static final int FRIDGE_CAPACITY = 50;
    private static final int GARAGE_MOTOR_CAPACITY = 2;
    private static final int GARAGE_CAR_CAPACITY = 1;

    private static final long SELL_PRICE_OLD_MOTOR = 10_000_000L;
    private static final long SELL_PRICE_NEW_MOTOR = 16_500_000L;
    private static final long SELL_PRICE_CAR = 100_000_000L;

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
    private Button btnTopGarage, btnFindOrder, btnStartRide, btnSwitchVehicle, btnSpbu, btnHome, btnHospital, btnSupermarket, btnGeneralStore, btnShowroom, btnBackpack, btnRest, btnSettings;

    // Dialog aktif
    private AlertDialog activeSpbuDialog;
    private AlertDialog activeGarageDialog;
    private AlertDialog activeHomeDialog;
    private AlertDialog activeBedroomDialog;
    private AlertDialog activeKitchenDialog;
    private AlertDialog activeFridgeDialog;
    private AlertDialog activeBathroomDialog;
    private AlertDialog activeHospitalDialog;
    private AlertDialog activeSupermarketDialog;
    private AlertDialog activeGeneralStoreDialog;
    private AlertDialog activeShowroomDialog;
    private AlertDialog activeBackpackDialog;

    // Nama lokasi yang bisa diubah di Pengaturan
    private String driverName = "Pak Joko";
    private String spbuName = "SPBU Pertamina";
    private String supermarketName = "Swalayan";
    private String generalStoreName = "Toko Serbaguna";
    private String hospitalName = "Rumah Sakit";
    private String showroomName = "Showroom Motor & Mobil";

    // Status Tukang Ojek
    private int stamina = 100;
    private int lapar = 0;
    private int haus = 0;
    private int mulas = 0;
    private long saldo = 1_000_000L;

    // Stok Dapur, Mandi & Swalayan
    private int stapleStock = 1;
    private int spiceStock = 1;
    private int vegetableStock = 1;
    private int saltStock = 1;
    private int sugarStock = 1;
    private int chiliStock = 1;
    private int veggiePackStock = 1;
    private int rawMeatStock = 0;
    private int snackStock = 0;
    private int drinkStock = 0;
    private int bathSupplyStock = 1;

    // Stok Toko Serbaguna
    private int kitchenEquipStock = 0;
    private int electronicsStock = 0;
    private int furnitureStock = 0;
    private boolean hasFan = false;
    private boolean hasFridge = false;
    private boolean hasWasher = false;
    private boolean hasBedding = false;
    private boolean hasMattress = false;

    // Kendaraan Motor & Mobil
    private String bikeType = "Honda Supra X 125";
    private String oldMotorName = "Honda Supra X 125";
    private String newMotorName = "";
    private boolean hasOldMotor = true;
    private boolean hasNewMotor = false;
    private boolean hasCar = false;
    private String carName = "";
    private boolean usingCar = false;
    private boolean activeVehicleParkedInGarage = false;
    private double fuelLiters = 4.0;
    private double maxFuel = 5.0;
    private final int pertalitePrice = 10000;
    private final int pertamaxPrice = 13000;

    // Isi Garasi (maks 2 motor, 1 mobil)
    private final List<String> garageMotors = new ArrayList<>();
    private final List<String> garageCars = new ArrayList<>();

    private static class VehicleItem {
        final String brand;
        final String model;
        final int price;
        final boolean isCar;
        final double tankCapacity;
        final int passengerCapacity;

        VehicleItem(String brand, String model, int price, boolean isCar, double tankCapacity, int passengerCapacity) {
            this.brand = brand;
            this.model = model;
            this.price = price;
            this.isCar = isCar;
            this.tankCapacity = tankCapacity;
            this.passengerCapacity = passengerCapacity;
        }
    }

    private final VehicleItem[] motorCatalog = {
            new VehicleItem("Honda", "Beat CBS", 18500000, false, 4.2, 1),
            new VehicleItem("Yamaha", "Mio M3 125", 17800000, false, 4.2, 1),
            new VehicleItem("Honda", "Supra X 125", 19900000, false, 5.0, 1),
            new VehicleItem("Yamaha", "NMAX 155", 32500000, false, 7.1, 1),
            new VehicleItem("Honda", "PCX 160", 33800000, false, 8.1, 1)
    };

    private final VehicleItem[] carCatalog = {
            new VehicleItem("Daihatsu", "Sigra 1.0 D", 138000000, true, 36.0, 4),
            new VehicleItem("Toyota", "Agya 1.2 E", 167000000, true, 33.0, 3),
            new VehicleItem("Honda", "Brio Satya S", 168000000, true, 35.0, 3),
            new VehicleItem("Toyota", "Avanza 1.3 E", 239000000, true, 43.0, 6),
            new VehicleItem("Mitsubishi", "Xpander GLS", 265000000, true, 45.0, 6)
    };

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

    private static class BackpackItem {
        final String name;
        final String kind;
        final int tag;

        BackpackItem(String name, String kind, int tag) {
            this.name = name;
            this.kind = kind;
            this.tag = tag;
        }
    }

    private final List<BackpackItem> backpackItems = new ArrayList<>();
    private final List<BackpackItem> fridgeItems = new ArrayList<>();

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
            new GroceryItem("Tepung Terigu 1kg", 13000, 0, 0)
    };

    private final GroceryItem[] spiceItems = {
            new GroceryItem("Garam Dapur 500g", 5000, 1, 1),
            new GroceryItem("Cabai Rawit Merah 250g", 18000, 1, 3),
            new GroceryItem("Cabai Merah Keriting 250g", 15000, 1, 3),
            new GroceryItem("Bawang Merah & Bawang Putih", 16000, 1, 0),
            new GroceryItem("Kecap Manis, Saus & Terasi", 18000, 1, 0)
    };

    private final GroceryItem[] vegetableItems = {
            new GroceryItem("Sayur-Mayur Campur", 14000, 2, 4),
            new GroceryItem("Sayur Asem & Lodeh Pack", 13000, 2, 4),
            new GroceryItem("Bayam & Kangkung Segar", 7000, 2, 4),
            new GroceryItem("Wortel & Kentang 500g", 12000, 2, 0)
    };

    private final GroceryItem[] rawMeatItems = {
            new GroceryItem("Ayam Potong Segar 1kg", 36000, 6, 0),
            new GroceryItem("Ikan Nila / Lele Segar 1kg", 30000, 6, 0),
            new GroceryItem("Ikan Tongkol Segar 1kg", 34000, 6, 0),
            new GroceryItem("Daging Sapi Segar 500g", 68000, 6, 0)
    };

    private final GroceryItem[] snackItems = {
            new GroceryItem("Keripik Singkong Pedas", 12000, 3, 0),
            new GroceryItem("Gorengan Campur", 10000, 3, 0),
            new GroceryItem("Kue Lapis & Ondeh-Ondeh", 12000, 3, 0)
    };

    private final GroceryItem[] drinkItems = {
            new GroceryItem("Air Mineral Botol 600ml", 4000, 4, 0),
            new GroceryItem("Teh Botol / Teh Kotak", 5000, 4, 0),
            new GroceryItem("Es Jeruk Segar", 6000, 4, 0),
            new GroceryItem("Wedang Jahe / Bandrek", 9000, 4, 0)
    };

    private final GroceryItem[] bathItems = {
            new GroceryItem("Sabun, Sikat Gigi & Handuk Set", 22000, 5, 0),
            new GroceryItem("Shampoo & Sabun Cair", 18000, 5, 0)
    };

    // Rumah Sakit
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

    private static class LocationPoint {
        final String name;
        final int zone;
        final int posKm;
        final boolean carOnlyEastJava;

        LocationPoint(String name, int zone, int posKm, boolean carOnlyEastJava) {
            this.name = name;
            this.zone = zone;
            this.posKm = posKm;
            this.carOnlyEastJava = carOnlyEastJava;
        }
    }

    private final LocationPoint[] locations = {
            new LocationPoint("Stasiun Gubeng, Surabaya", 0, 8, false),
            new LocationPoint("Stasiun Pasar Turi, Surabaya", 0, 6, false),
            new LocationPoint("Terminal Bungurasih (Purabaya), Surabaya", 0, 20, false),
            new LocationPoint("Tunjungan Plaza, Surabaya Pusat", 0, 9, false),
            new LocationPoint("Royal Plaza, Surabaya Selatan", 0, 15, false),
            new LocationPoint("Kebun Binatang Surabaya, Wonokromo", 0, 14, false),
            new LocationPoint("Alun-Alun Sidoarjo Kota", 1, 28, false),
            new LocationPoint("Stasiun Sidoarjo Kota", 1, 29, false),
            new LocationPoint("Lippo Plaza Sidoarjo", 1, 27, false),
            new LocationPoint("Alun-Alun Mojokerto Kota", 2, 52, false),
            new LocationPoint("Stasiun Mojokerto Kota", 2, 51, false),
            new LocationPoint("Situs Trowulan (Majapahit), Mojokerto", 2, 62, false),
            new LocationPoint("Alun-Alun Gresik", 1, 26, true),
            new LocationPoint("Kota Pasuruan", 2, 66, true),
            new LocationPoint("Kota Malang (Kayutangan)", 3, 95, true),
            new LocationPoint("Kota Batu (Alun-Alun)", 3, 108, true),
            new LocationPoint("Kota Kediri (Simpang Lima Gumul)", 3, 128, true),
            new LocationPoint("Kota Blitar", 4, 165, true),
            new LocationPoint("Kota Probolinggo", 3, 105, true),
            new LocationPoint("Kota Madiun", 4, 168, true),
            new LocationPoint("Kabupaten Jember", 5, 200, true),
            new LocationPoint("Kabupaten Banyuwangi", 6, 290, true)
    };

    private int currentDriverLocationIdx = 0;

    private final String[] maleNames = {"Budi", "Rizky", "Dimas", "Agus", "Hendra", "Fajar"};
    private final String[] femaleNames = {"Siti", "Dewi", "Ayu", "Rina", "Nadia", "Putri"};
    private final String[] maleTitles = {"Mas", "Bapak", "Kakek"};
    private final String[] femaleTitles = {"Mbak", "Ibu", "Nenek"};
    private final String[] jobs = {"Mahasiswa", "Pegawai Kantoran", "Pedagang Pasar", "Guru", "Perawat"};

    private String passengerTitle = "";
    private String passengerName = "";
    private String passengerGender = "";
    private String passengerJob = "";
    private int passengerCount = 1;

    private boolean hasOrder = false;
    private boolean isRiding = false;
    private int originIdx = 0;
    private int destIdx = 0;
    private String origin = "";
    private String destination = "";
    private int distanceKm = 0;
    private long currentFare = 0L;
    private int progressKm = 0;

    private final Random random = new Random();
    private final NumberFormat rupiahFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Arrays.sort(motorCatalog, Comparator.comparingInt(v -> v.price));
        Arrays.sort(carCatalog, Comparator.comparingInt(v -> v.price));

        loadSavedSettings();
        tts = new TextToSpeech(this, this);

        buildUI();
        startClock();
        updateStatusUI();

        tvOrderInfo.setText("Posisi saat ini: " + locations[currentDriverLocationIdx].name +
                "\nKendaraan: " + getActiveVehicleLabel() +
                "\nStatus: Menunggu orderan penumpang...");

        speakAndLog("Halo " + driverName + ". Selamat bekerja di wilayah Jawa Timur.");
    }

    private String getActiveVehicleLabel() {
        return usingCar && hasCar ? "Mobil " + carName : "Motor " + bikeType;
    }

    private int getActiveCarPassengerCapacity() {
        String lower = carName.toLowerCase(Locale.ROOT);
        if (lower.contains("avanza") || lower.contains("xpander")) return 6;
        if (lower.contains("sigra")) return 4;
        return 3;
    }

    private void loadSavedSettings() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        driverName = prefs.getString(KEY_DRIVER_NAME, "Pak Joko");
        spbuName = prefs.getString(KEY_SPBU_NAME, "SPBU Pertamina");
        supermarketName = prefs.getString(KEY_SUPERMARKET_NAME, "Swalayan");
        generalStoreName = prefs.getString(KEY_GENERAL_STORE_NAME, "Toko Serbaguna");
        hospitalName = prefs.getString(KEY_HOSPITAL_NAME, "Rumah Sakit");
        showroomName = prefs.getString(KEY_SHOWROOM_NAME, "Showroom Motor & Mobil");

        ttsVolume = prefs.getFloat(KEY_TTS_VOLUME, 1.0f);
        ttsRate = prefs.getFloat(KEY_TTS_RATE, 1.0f);

        saldo = prefs.getLong(KEY_SALDO, 1_000_000L);
        stamina = prefs.getInt(KEY_STAMINA, 100);
        lapar = prefs.getInt(KEY_LAPAR, 0);
        haus = prefs.getInt(KEY_HAUS, 0);
        mulas = prefs.getInt(KEY_MULAS, 0);
        maxFuel = prefs.getFloat(KEY_MAX_FUEL, 5.0f);
        fuelLiters = prefs.getFloat(KEY_FUEL, 4.0f);
        currentDriverLocationIdx = Math.max(0, Math.min(locations.length - 1, prefs.getInt(KEY_LOC_IDX, 0)));
        isSick = prefs.getBoolean(KEY_IS_SICK, false);
        currentIllness = prefs.getString(KEY_ILLNESS_NAME, "");
        currentIllnessFee = prefs.getInt(KEY_ILLNESS_FEE, 0);

        kitchenEquipStock = prefs.getInt(KEY_KITCHEN_EQ, 0);
        electronicsStock = prefs.getInt(KEY_ELECTRONICS_EQ, 0);
        furnitureStock = prefs.getInt(KEY_FURNITURE_EQ, 0);
        bathSupplyStock = prefs.getInt(KEY_BATH_SUPPLY, 1);
        rawMeatStock = prefs.getInt(KEY_RAW_MEAT, 0);

        hasFan = prefs.getBoolean(KEY_HAS_FAN, false);
        hasFridge = prefs.getBoolean(KEY_HAS_FRIDGE, false);
        hasWasher = prefs.getBoolean(KEY_HAS_WASHER, false);
        hasBedding = prefs.getBoolean(KEY_HAS_BEDDING, false);
        hasMattress = prefs.getBoolean(KEY_HAS_MATTRESS, false);

        bikeType = prefs.getString(KEY_BIKE_TYPE, "Honda Supra X 125");
        oldMotorName = prefs.getString(KEY_OLD_MOTOR_NAME, bikeType);
        newMotorName = prefs.getString(KEY_NEW_MOTOR_NAME, "");
        hasOldMotor = prefs.getBoolean(KEY_HAS_OLD_MOTOR, true);
        hasNewMotor = prefs.getBoolean(KEY_HAS_NEW_MOTOR, false);

        hasCar = prefs.getBoolean(KEY_HAS_CAR, false);
        carName = prefs.getString(KEY_CAR_NAME, "");
        usingCar = false;
        activeVehicleParkedInGarage = false;

        loadItemList(prefs.getString(KEY_BACKPACK, ""), backpackItems, BACKPACK_CAPACITY);
        loadItemList(prefs.getString(KEY_FRIDGE_ITEMS, ""), fridgeItems, FRIDGE_CAPACITY);
        loadStringList(prefs.getString(KEY_GARAGE_MOTORS, ""), garageMotors, GARAGE_MOTOR_CAPACITY);
        loadStringList(prefs.getString(KEY_GARAGE_CARS, ""), garageCars, GARAGE_CAR_CAPACITY);
    }

    private void loadStringList(String raw, List<String> target, int maxCapacity) {
        target.clear();
        if (raw == null || raw.isEmpty()) return;
        String[] parts = raw.split(";;");
        for (String p : parts) {
            if (!p.isEmpty() && target.size() < maxCapacity) {
                target.add(p);
            }
        }
    }

    private String serializeStringList(List<String> list) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(";;");
            sb.append(list.get(i).replace(";;", "/"));
        }
        return sb.toString();
    }

    private void loadItemList(String raw, List<BackpackItem> target, int maxCapacity) {
        target.clear();
        if (raw == null || raw.isEmpty()) return;
        String[] entries = raw.split(";;");
        for (String entry : entries) {
            String[] parts = entry.split("\\|");
            if (parts.length == 3 && target.size() < maxCapacity) {
                int tag = 0;
                try {
                    tag = Integer.parseInt(parts[2]);
                } catch (NumberFormatException ignored) {
                }
                target.add(new BackpackItem(parts[0], parts[1], tag));
            }
        }
    }

    private String serializeItemList(List<BackpackItem> list) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            BackpackItem item = list.get(i);
            if (i > 0) sb.append(";;");
            sb.append(item.name.replace("|", "/")).append("|").append(item.kind).append("|").append(item.tag);
        }
        return sb.toString();
    }

    private void saveSettings() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        prefs.edit()
                .putString(KEY_DRIVER_NAME, driverName)
                .putString(KEY_SPBU_NAME, spbuName)
                .putString(KEY_SUPERMARKET_NAME, supermarketName)
                .putString(KEY_GENERAL_STORE_NAME, generalStoreName)
                .putString(KEY_HOSPITAL_NAME, hospitalName)
                .putString(KEY_SHOWROOM_NAME, showroomName)
                .putFloat(KEY_TTS_VOLUME, ttsVolume)
                .putFloat(KEY_TTS_RATE, ttsRate)
                .putLong(KEY_SALDO, saldo)
                .putInt(KEY_STAMINA, stamina)
                .putInt(KEY_LAPAR, lapar)
                .putInt(KEY_HAUS, haus)
                .putInt(KEY_MULAS, mulas)
                .putFloat(KEY_MAX_FUEL, (float) maxFuel)
                .putFloat(KEY_FUEL, (float) fuelLiters)
                .putInt(KEY_LOC_IDX, currentDriverLocationIdx)
                .putBoolean(KEY_IS_SICK, isSick)
                .putString(KEY_ILLNESS_NAME, currentIllness)
                .putInt(KEY_ILLNESS_FEE, currentIllnessFee)
                .putInt(KEY_KITCHEN_EQ, kitchenEquipStock)
                .putInt(KEY_ELECTRONICS_EQ, electronicsStock)
                .putInt(KEY_FURNITURE_EQ, furnitureStock)
                .putInt(KEY_BATH_SUPPLY, bathSupplyStock)
                .putInt(KEY_RAW_MEAT, rawMeatStock)
                .putBoolean(KEY_HAS_FAN, hasFan)
                .putBoolean(KEY_HAS_FRIDGE, hasFridge)
                .putBoolean(KEY_HAS_WASHER, hasWasher)
                .putBoolean(KEY_HAS_BEDDING, hasBedding)
                .putBoolean(KEY_HAS_MATTRESS, hasMattress)
                .putString(KEY_BIKE_TYPE, bikeType)
                .putString(KEY_OLD_MOTOR_NAME, oldMotorName)
                .putString(KEY_NEW_MOTOR_NAME, newMotorName)
                .putBoolean(KEY_HAS_OLD_MOTOR, hasOldMotor)
                .putBoolean(KEY_HAS_NEW_MOTOR, hasNewMotor)
                .putBoolean(KEY_HAS_CAR, hasCar)
                .putString(KEY_CAR_NAME, carName)
                .putString(KEY_BACKPACK, serializeItemList(backpackItems))
                .putString(KEY_FRIDGE_ITEMS, serializeItemList(fridgeItems))
                .putString(KEY_GARAGE_MOTORS, serializeStringList(garageMotors))
                .putString(KEY_GARAGE_CARS, serializeStringList(garageCars))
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
        topBar.setPadding(12, 12, 12, 12);
        LinearLayout.LayoutParams topBarParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        topBarParams.setMargins(0, 0, 0, 20);
        topBar.setLayoutParams(topBarParams);

        tvClock = new TextView(this);
        tvClock.setTextColor(Color.parseColor("#00E676"));
        tvClock.setTextSize(10);
        tvClock.setTypeface(null, Typeface.BOLD);
        tvClock.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
        topBar.addView(tvClock);

        tvDriverStatus = new TextView(this);
        tvDriverStatus.setTextColor(Color.WHITE);
        tvDriverStatus.setTextSize(10);
        tvDriverStatus.setGravity(Gravity.CENTER);
        tvDriverStatus.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.6f));
        topBar.addView(tvDriverStatus);

        tvBikeInfo = new TextView(this);
        tvBikeInfo.setTextColor(Color.parseColor("#FFD600"));
        tvBikeInfo.setTextSize(10);
        tvBikeInfo.setTypeface(null, Typeface.BOLD);
        tvBikeInfo.setGravity(Gravity.END);
        tvBikeInfo.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
        topBar.addView(tvBikeInfo);

        btnTopGarage = new Button(this);
        btnTopGarage.setText("Garasi\nM:0/2 Mb:0/1");
        btnTopGarage.setTextColor(Color.WHITE);
        btnTopGarage.setBackgroundColor(Color.parseColor("#00695C"));
        btnTopGarage.setAllCaps(false);
        btnTopGarage.setTextSize(9);
        LinearLayout.LayoutParams garageParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.1f);
        garageParams.setMargins(6, 0, 0, 0);
        btnTopGarage.setLayoutParams(garageParams);
        btnTopGarage.setOnClickListener(v -> openGarageDialog());
        topBar.addView(btnTopGarage);

        rootLayout.addView(topBar);

        tvOrderInfo = new TextView(this);
        tvOrderInfo.setTextColor(Color.WHITE);
        tvOrderInfo.setTextSize(15);
        tvOrderInfo.setBackgroundColor(Color.parseColor("#263238"));
        tvOrderInfo.setPadding(20, 20, 20, 20);
        LinearLayout.LayoutParams orderParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        orderParams.setMargins(0, 0, 0, 14);
        tvOrderInfo.setLayoutParams(orderParams);
        rootLayout.addView(tvOrderInfo);

        btnFindOrder = createStyledButton("Cari Order", "#0288D1");
        btnFindOrder.setOnClickListener(v -> findPassenger());
        rootLayout.addView(btnFindOrder);

        btnStartRide = createStyledButton("Antarkan Penumpang", "#388E3C");
        btnStartRide.setEnabled(false);
        btnStartRide.setOnClickListener(v -> startRide());
        rootLayout.addView(btnStartRide);

        btnSwitchVehicle = createStyledButton("Mode: Motor (Ganti Motor/Mobil)", "#6A1B9A");
        btnSwitchVehicle.setOnClickListener(v -> toggleVehicleMode());
        rootLayout.addView(btnSwitchVehicle);

        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        row1.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        btnSpbu = createSmallButton("SPBU\n(BBM & WC)", "#F57C00");
        btnSpbu.setOnClickListener(v -> openSpbuDialog());
        row1.addView(btnSpbu);

        btnHome = createSmallButton("Rumah", "#00796B");
        btnHome.setOnClickListener(v -> tryEnterHome());
        row1.addView(btnHome);

        btnHospital = createSmallButton(hospitalName, "#C62828");
        btnHospital.setOnClickListener(v -> openHospitalDialog());
        row1.addView(btnHospital);

        btnSupermarket = createSmallButton(supermarketName, "#1976D2");
        btnSupermarket.setOnClickListener(v -> openSupermarketDialog());
        row1.addView(btnSupermarket);
        rootLayout.addView(row1);

        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams row2Params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        row2Params.setMargins(0, 8, 0, 10);
        row2.setLayoutParams(row2Params);

        btnGeneralStore = createSmallButton(generalStoreName, "#5D4037");
        btnGeneralStore.setOnClickListener(v -> openGeneralStoreDialog());
        row2.addView(btnGeneralStore);

        btnShowroom = createSmallButton("Showroom", "#00838F");
        btnShowroom.setOnClickListener(v -> openShowroomDialog());
        row2.addView(btnShowroom);

        btnBackpack = createSmallButton("Tas\n(" + backpackItems.size() + "/20)", "#D32F2F");
        btnBackpack.setOnClickListener(v -> openBackpackDialog());
        row2.addView(btnBackpack);

        btnRest = createSmallButton("Istirahat", "#7B1FA2");
        btnRest.setOnClickListener(v -> takeRest());
        row2.addView(btnRest);
        rootLayout.addView(row2);

        btnSettings = createStyledButton("Pengaturan (Nama Lokasi & TTS)", "#455A64");
        btnSettings.setOnClickListener(v -> openSettingsDialog());
        rootLayout.addView(btnSettings);

        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(Color.parseColor("#1A1A1A"));
        scrollView.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f));

        tvLog = new TextView(this);
        tvLog.setTextColor(Color.parseColor("#E0E0E0"));
        tvLog.setTextSize(13);
        tvLog.setPadding(16, 16, 16, 16);
        scrollView.addView(tvLog);
        rootLayout.addView(scrollView);

        setContentView(rootLayout);
    }

    private void refreshLocationButtonLabels() {
        if (btnHospital != null) btnHospital.setText(hospitalName);
        if (btnSupermarket != null) btnSupermarket.setText(supermarketName);
        if (btnGeneralStore != null) btnGeneralStore.setText(generalStoreName);
        if (btnShowroom != null) btnShowroom.setText(showroomName.length() > 14 ? "Showroom" : showroomName);
        if (btnSwitchVehicle != null) {
            btnSwitchVehicle.setText("Mode: " + (usingCar && hasCar ? "Mobil (" + carName + ")" : "Motor (" + bikeType + ")"));
        }
        if (btnTopGarage != null) {
            btnTopGarage.setText("Garasi\nM:" + garageMotors.size() + "/" + GARAGE_MOTOR_CAPACITY +
                    " Mb:" + garageCars.size() + "/" + GARAGE_CAR_CAPACITY);
        }
    }

    private void toggleVehicleMode() {
        if (isRiding) {
            speakAndLog("Tidak bisa mengganti kendaraan saat sedang mengantar penumpang.");
            return;
        }
        if (!usingCar) {
            if (!hasCar) {
                speakAndLog("Anda belum punya mobil. Silakan beli mobil di " + showroomName + " terlebih dahulu.");
                return;
            }
            usingCar = true;
            activeVehicleParkedInGarage = garageCars.contains(carName);
            speakAndLog("Sekarang Anda memakai mobil " + carName + ". Rute diperluas ke Jawa Timur dan bisa bawa rombongan.");
        } else {
            usingCar = false;
            activeVehicleParkedInGarage = garageMotors.contains(bikeType);
            speakAndLog("Sekarang Anda memakai motor " + bikeType + ".");
        }
        refreshLocationButtonLabels();
        updateStatusUI();
    }

    private Button createStyledButton(String text, String colorHex) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextColor(Color.WHITE);
        btn.setBackgroundColor(Color.parseColor(colorHex));
        btn.setAllCaps(false);
        btn.setTextSize(14);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, 10);
        btn.setLayoutParams(params);
        return btn;
    }

    private Button createSmallButton(String text, String colorHex) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextColor(Color.WHITE);
        btn.setBackgroundColor(Color.parseColor(colorHex));
        btn.setAllCaps(false);
        btn.setTextSize(10);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        params.setMargins(2, 0, 2, 0);
        btn.setLayoutParams(params);
        return btn;
    }

    private boolean isActivityAlive() {
        return !isFinishing() && !isDestroyed();
    }

    private void dismissDialogSafely(AlertDialog dialog) {
        if (dialog != null && dialog.isShowing()) dialog.dismiss();
    }

    private void dismissAllDialogs() {
        dismissDialogSafely(activeSpbuDialog);
        dismissDialogSafely(activeGarageDialog);
        dismissDialogSafely(activeHomeDialog);
        dismissDialogSafely(activeBedroomDialog);
        dismissDialogSafely(activeKitchenDialog);
        dismissDialogSafely(activeFridgeDialog);
        dismissDialogSafely(activeBathroomDialog);
        dismissDialogSafely(activeHospitalDialog);
        dismissDialogSafely(activeSupermarketDialog);
        dismissDialogSafely(activeGeneralStoreDialog);
        dismissDialogSafely(activeShowroomDialog);
        dismissDialogSafely(activeBackpackDialog);
    }

    private void setActionButtonsEnabled(boolean enabled) {
        btnTopGarage.setEnabled(enabled);
        btnFindOrder.setEnabled(enabled);
        btnStartRide.setEnabled(enabled && hasOrder);
        btnSwitchVehicle.setEnabled(enabled);
        btnSpbu.setEnabled(enabled);
        btnHome.setEnabled(enabled);
        btnHospital.setEnabled(enabled);
        btnSupermarket.setEnabled(enabled);
        btnGeneralStore.setEnabled(enabled);
        btnShowroom.setEnabled(enabled);
        btnBackpack.setEnabled(enabled);
        btnRest.setEnabled(enabled);
        btnSettings.setEnabled(enabled);
    }

    private void updateBackpackButtonText() {
        if (btnBackpack != null) {
            btnBackpack.setText("Tas\n(" + backpackItems.size() + "/" + BACKPACK_CAPACITY + ")");
        }
    }

    private void triggerOvereatingMulasIfNeeded(boolean ateFood) {
        if (!ateFood) return;
        int gain = (lapar <= 15) ? 35 : 15;
        mulas = Math.min(100, mulas + gain);
        if (mulas >= 70) {
            speakAndLog("Perut Anda mulas karena kebanyakan makan! Segera buang air besar di WC Rumah atau Kamar Mandi WC di " + spbuName + ".");
        }
    }

    // ==========================================
    // GARASI (MAKS 2 MOTOR, 1 MOBIL)
    // ==========================================
    private void openGarageDialog() {
        if (!isActivityAlive() || isRiding) return;
        dismissDialogSafely(activeGarageDialog);

        String[] options = {
                "Keluarkan motor",
                "Ambil kendaraan (termasuk kendaraan bawaan tukang ojek)",
                "Ambil motor atau mobil dari garasi",
                "Pakai motor",
                "Naik mobil",
                "Jual kendaraan"
        };

        StringBuilder isi = new StringBuilder();
        isi.append("Motor di garasi (").append(garageMotors.size()).append("/").append(GARAGE_MOTOR_CAPACITY).append("): ");
        isi.append(garageMotors.isEmpty() ? "-" : String.join(", ", garageMotors));
        isi.append("\nMobil di garasi (").append(garageCars.size()).append("/").append(GARAGE_CAR_CAPACITY).append("): ");
        isi.append(garageCars.isEmpty() ? "-" : String.join(", ", garageCars));

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Garasi Rumah");
        builder.setMessage(isi.toString());
        builder.setCancelable(false);
        builder.setItems(options, (dialog, which) -> {
            if (which == 0) {
                openTakeMotorOutDialog();
            } else if (which == 1) {
                openTakeAnyVehicleDialog();
            } else if (which == 2) {
                openTakeVehicleFromGarageDialog();
            } else if (which == 3) {
                openGarageMotorChoiceDialog();
            } else if (which == 4) {
                useGarageCar();
            } else {
                openSellVehicleDialog();
            }
        });
        builder.setNeutralButton("Taruh Kendaraan ke Garasi", (dialog, which) -> {
            parkCurrentVehicleInGarage();
            openGarageDialog();
        });
        builder.setNegativeButton("Tutup", (dialog, which) -> dismissDialogSafely(activeGarageDialog));

        activeGarageDialog = builder.create();
        activeGarageDialog.show();
    }

    private void openTakeMotorOutDialog() {
        if (!isActivityAlive()) return;
        dismissDialogSafely(activeGarageDialog);

        final List<String> labels = new ArrayList<>();
        final List<String> names = new ArrayList<>();

        for (String gm : garageMotors) {
            if (gm != null && !gm.isEmpty() && !names.contains(gm)) {
                labels.add("Garasi: " + gm);
                names.add(gm);
            }
        }

        if (hasNewMotor && newMotorName != null && !newMotorName.isEmpty() && !names.contains(newMotorName)) {
            labels.add("Motor Baru: " + newMotorName);
            names.add(newMotorName);
        }

        String bawaanMotor = (oldMotorName != null && !oldMotorName.isEmpty()) ? oldMotorName : bikeType;
        if (bawaanMotor != null && !bawaanMotor.isEmpty() && !names.contains(bawaanMotor)) {
            labels.add("Motor Bawaan: " + bawaanMotor);
            names.add(bawaanMotor);
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Keluarkan Motor");
        builder.setCancelable(false);
        builder.setItems(labels.toArray(new String[0]), (dialog, which) -> {
            String chosen = names.get(which);
            bikeType = chosen;
            if (chosen.equalsIgnoreCase(bawaanMotor)) {
                hasOldMotor = true;
                oldMotorName = chosen;
            }
            usingCar = false;
            activeVehicleParkedInGarage = false;
            garageMotors.remove(chosen);

            saveSettings();
            refreshLocationButtonLabels();
            updateStatusUI();
            speakAndLog("Motor " + chosen + " dikeluarkan dari garasi dan siap dipakai.");
        });
        builder.setNegativeButton("Kembali", (dialog, which) -> openGarageDialog());

        activeGarageDialog = builder.create();
        activeGarageDialog.show();
    }

    private void openTakeAnyVehicleDialog() {
        if (!isActivityAlive()) return;
        dismissDialogSafely(activeGarageDialog);

        final List<String> labels = new ArrayList<>();
        final List<String> kinds = new ArrayList<>();
        final List<String> names = new ArrayList<>();

        String bawaanMotor = (oldMotorName != null && !oldMotorName.isEmpty()) ? oldMotorName : bikeType;
        labels.add("Motor Bawaan Tukang Ojek: " + bawaanMotor);
        kinds.add("DEFAULT_MOTOR");
        names.add(bawaanMotor);

        if (hasNewMotor && newMotorName != null && !newMotorName.isEmpty()
                && !newMotorName.equalsIgnoreCase(bawaanMotor)) {
            labels.add("Motor Baru: " + newMotorName);
            kinds.add("NEW_MOTOR");
            names.add(newMotorName);
        }

        for (String gm : garageMotors) {
            if (!gm.equalsIgnoreCase(bawaanMotor) && !gm.equalsIgnoreCase(newMotorName)) {
                labels.add("Garasi Motor: " + gm);
                kinds.add("GARAGE_MOTOR");
                names.add(gm);
            }
        }

        if (hasCar && carName != null && !carName.isEmpty()) {
            labels.add("Mobil: " + carName);
            kinds.add("CAR");
            names.add(carName);
        } else {
            for (String gc : garageCars) {
                labels.add("Garasi Mobil: " + gc);
                kinds.add("GARAGE_CAR");
                names.add(gc);
            }
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Ambil Kendaraan (Termasuk Bawaan)");
        builder.setCancelable(false);
        builder.setItems(labels.toArray(new String[0]), (dialog, which) -> {
            String kind = kinds.get(which);
            String chosen = names.get(which);

            if ("CAR".equals(kind) || "GARAGE_CAR".equals(kind)) {
                carName = chosen;
                hasCar = true;
                usingCar = true;
                garageCars.remove(chosen);
            } else {
                bikeType = chosen;
                if ("DEFAULT_MOTOR".equals(kind)) {
                    hasOldMotor = true;
                    oldMotorName = chosen;
                }
                usingCar = false;
                garageMotors.remove(chosen);
            }

            activeVehicleParkedInGarage = false;
            saveSettings();
            refreshLocationButtonLabels();
            updateStatusUI();
            speakAndLog("Kendaraan " + chosen + " diambil dan siap dipakai.");
        });
        builder.setNegativeButton("Kembali", (dialog, which) -> openGarageDialog());

        activeGarageDialog = builder.create();
        activeGarageDialog.show();
    }

    private void openTakeVehicleFromGarageDialog() {
        if (!isActivityAlive()) return;
        dismissDialogSafely(activeGarageDialog);

        String[] opts = {
                "Ambil motor dari garasi (" + garageMotors.size() + "/" + GARAGE_MOTOR_CAPACITY + ")",
                "Ambil mobil dari garasi (" + garageCars.size() + "/" + GARAGE_CAR_CAPACITY + ")"
        };

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Ambil Kendaraan dari Garasi");
        builder.setCancelable(false);
        builder.setItems(opts, (dialog, which) -> {
            if (which == 0) {
                if (garageMotors.isEmpty()) {
                    speakAndLog("Tidak ada motor di dalam garasi.");
                    openTakeVehicleFromGarageDialog();
                    return;
                }
                String[] motorList = garageMotors.toArray(new String[0]);
                new AlertDialog.Builder(this)
                        .setTitle("Pilih Motor")
                        .setItems(motorList, (d, idx) -> {
                            String chosen = garageMotors.remove(idx);
                            bikeType = chosen;
                            usingCar = false;
                            activeVehicleParkedInGarage = false;
                            saveSettings();
                            updateStatusUI();
                            speakAndLog("Motor " + chosen + " diambil dari garasi.");
                        })
                        .setNegativeButton("Kembali", (d, w) -> openTakeVehicleFromGarageDialog())
                        .show();
            } else {
                if (garageCars.isEmpty()) {
                    speakAndLog("Tidak ada mobil di dalam garasi.");
                    openTakeVehicleFromGarageDialog();
                    return;
                }
                String chosen = garageCars.remove(0);
                carName = chosen;
                hasCar = true;
                usingCar = true;
                activeVehicleParkedInGarage = false;
                saveSettings();
                updateStatusUI();
                speakAndLog("Mobil " + chosen + " diambil dari garasi.");
            }
        });
        builder.setNegativeButton("Kembali", (dialog, which) -> openGarageDialog());

        activeGarageDialog = builder.create();
        activeGarageDialog.show();
    }

    private void openGarageMotorChoiceDialog() {
        if (!isActivityAlive()) return;
        dismissDialogSafely(activeGarageDialog);

        String oldLabel = hasOldMotor
                ? "Motor lama: " + oldMotorName
                : "Motor lama: Tidak ada (" + oldMotorName + " sudah terjual)";
        String newLabel = hasNewMotor && !newMotorName.isEmpty()
                ? "Motor baru: " + newMotorName
                : "Motor baru: Belum punya (beli di " + showroomName + ")";

        String[] motorOpts = {oldLabel, newLabel};

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Pilih Motor di Garasi");
        builder.setCancelable(false);
        builder.setItems(motorOpts, (dialog, which) -> {
            if (which == 0) {
                if (!hasOldMotor) {
                    speakAndLog("Motor lama " + oldMotorName + " sudah tidak ada di garasi.");
                    openGarageMotorChoiceDialog();
                    return;
                }
                bikeType = oldMotorName;
                usingCar = false;
                activeVehicleParkedInGarage = false;
                garageMotors.remove(oldMotorName);
                saveSettings();
                refreshLocationButtonLabels();
                updateStatusUI();
                speakAndLog("Anda memakai motor lama " + oldMotorName + ".");
            } else {
                if (!hasNewMotor || newMotorName.isEmpty()) {
                    speakAndLog("Anda belum punya motor baru. Silakan beli di " + showroomName + ".");
                    openGarageMotorChoiceDialog();
                    return;
                }
                bikeType = newMotorName;
                usingCar = false;
                activeVehicleParkedInGarage = false;
                garageMotors.remove(newMotorName);
                saveSettings();
                refreshLocationButtonLabels();
                updateStatusUI();
                speakAndLog("Anda memakai motor baru " + newMotorName + ".");
            }
        });
        builder.setNegativeButton("Kembali", (dialog, which) -> openGarageDialog());

        activeGarageDialog = builder.create();
        activeGarageDialog.show();
    }

    private void useGarageCar() {
        if (!hasCar || carName.isEmpty()) {
            speakAndLog("Anda belum punya mobil. Silakan beli mobil terlebih dahulu di " + showroomName + ".");
            openGarageDialog();
            return;
        }
        usingCar = true;
        activeVehicleParkedInGarage = false;
        garageCars.remove(carName);
        saveSettings();
        refreshLocationButtonLabels();
        updateStatusUI();
        speakAndLog("Anda naik mobil " + carName + " dari garasi.");
        openGarageDialog();
    }

    private void openSellVehicleDialog() {
        if (!isActivityAlive()) return;
        dismissDialogSafely(activeGarageDialog);

        String[] sellOptions = {
                "Jual motor (Baru / Lama)",
                "Jual mobil (" + (hasCar ? carName + " - " + formatRupiah(SELL_PRICE_CAR) : "Tidak punya mobil") + ")"
        };

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Jual Kendaraan (Pasaran Indonesia)");
        builder.setCancelable(false);
        builder.setItems(sellOptions, (dialog, which) -> {
            if (which == 0) {
                openSellMotorVariantDialog();
            } else {
                sellCar();
                openGarageDialog();
            }
        });
        builder.setNegativeButton("Kembali", (dialog, which) -> openGarageDialog());

        activeGarageDialog = builder.create();
        activeGarageDialog.show();
    }

    private void openSellMotorVariantDialog() {
        if (!isActivityAlive()) return;
        dismissDialogSafely(activeGarageDialog);

        String[] variants = {
                "Jual motor baru (" + (hasNewMotor ? newMotorName + " - " + formatRupiah(SELL_PRICE_NEW_MOTOR) : "Tidak ada") + ")",
                "Jual motor lama (" + (hasOldMotor ? oldMotorName + " - " + formatRupiah(SELL_PRICE_OLD_MOTOR) : "Tidak ada") + ")"
        };

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Pilih Motor yang Dijual");
        builder.setCancelable(false);
        builder.setItems(variants, (dialog, which) -> {
            if (which == 0) {
                if (!hasNewMotor || newMotorName.isEmpty()) {
                    speakAndLog("Anda tidak memiliki motor baru untuk dijual.");
                } else {
                    saldo += SELL_PRICE_NEW_MOTOR;
                    garageMotors.remove(newMotorName);
                    speakAndLog("Motor baru " + newMotorName + " terjual seharga " + formatRupiah(SELL_PRICE_NEW_MOTOR) + ".");
                    hasNewMotor = false;
                    newMotorName = "";
                    if (hasOldMotor) {
                        bikeType = oldMotorName;
                        usingCar = false;
                    }
                    saveSettings();
                    updateStatusUI();
                }
            } else {
                if (!hasOldMotor) {
                    speakAndLog("Anda tidak memiliki motor lama untuk dijual.");
                } else {
                    saldo += SELL_PRICE_OLD_MOTOR;
                    garageMotors.remove(oldMotorName);
                    speakAndLog("Motor lama " + oldMotorName + " terjual seharga " + formatRupiah(SELL_PRICE_OLD_MOTOR) + ".");
                    hasOldMotor = false;
                    if (hasNewMotor && !newMotorName.isEmpty()) {
                        bikeType = newMotorName;
                        usingCar = false;
                    }
                    saveSettings();
                    updateStatusUI();
                }
            }
            openSellVehicleDialog();
        });
        builder.setNegativeButton("Kembali", (dialog, which) -> openSellVehicleDialog());

        activeGarageDialog = builder.create();
        activeGarageDialog.show();
    }

    private void sellCar() {
        if (!hasCar || carName.isEmpty()) {
            speakAndLog("Anda tidak memiliki mobil untuk dijual.");
            return;
        }
        saldo += SELL_PRICE_CAR;
        garageCars.remove(carName);
        speakAndLog("Mobil " + carName + " terjual seharga " + formatRupiah(SELL_PRICE_CAR) + ".");
        hasCar = false;
        carName = "";
        usingCar = false;
        bikeType = hasOldMotor ? oldMotorName : newMotorName;
        saveSettings();
        updateStatusUI();
    }

    private void parkCurrentVehicleInGarage() {
        if (usingCar && hasCar) {
            if (garageCars.contains(carName)) {
                activeVehicleParkedInGarage = true;
                speakAndLog("Mobil " + carName + " sudah berada di dalam garasi.");
                return;
            }
            if (garageCars.size() >= GARAGE_CAR_CAPACITY) {
                speakAndLog("Garasi mobil sudah penuh! Kapasitas maksimal hanya 1 mobil.");
                return;
            }
            garageCars.add(carName);
            activeVehicleParkedInGarage = true;
            saveSettings();
            refreshLocationButtonLabels();
            speakAndLog("Mobil " + carName + " berhasil ditaruh di garasi. Sekarang Anda bisa pulang ke rumah.");
        } else {
            if (garageMotors.contains(bikeType)) {
                activeVehicleParkedInGarage = true;
                speakAndLog("Motor " + bikeType + " sudah berada di dalam garasi.");
                return;
            }
            if (garageMotors.size() >= GARAGE_MOTOR_CAPACITY) {
                speakAndLog("Garasi motor sudah penuh! Kapasitas maksimal hanya 2 motor.");
                return;
            }
            garageMotors.add(bikeType);
            activeVehicleParkedInGarage = true;
            saveSettings();
            refreshLocationButtonLabels();
            speakAndLog("Motor " + bikeType + " berhasil ditaruh di garasi. Sekarang Anda bisa pulang ke rumah.");
        }
    }

    private void tryEnterHome() {
        if (isRiding) {
            speakAndLog("Tidak bisa pulang ke rumah saat sedang mengantar penumpang.");
            return;
        }
        if (!activeVehicleParkedInGarage) {
            speakAndLog("Anda tidak bisa pulang ke rumah sebelum masuk garasi dan menaruh " +
                    getActiveVehicleLabel() + " di sana.");
            openGarageDialog();
            return;
        }
        openHomeDialog();
    }

    // ==========================================
    // SHOWROOM MOTOR & MOBIL
    // ==========================================
    private void openShowroomDialog() {
        if (!isActivityAlive() || isRiding) return;
        dismissDialogSafely(activeShowroomDialog);

        String[] options = {
                "Beli Motor (Urut termurah -> termahal)",
                "Beli Mobil (Urut termurah -> termahal)"
        };

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(showroomName + " | Saldo: " + formatRupiah(saldo));
        builder.setCancelable(false);
        builder.setItems(options, (dialog, which) -> openVehicleListDialog(which == 1));
        builder.setNegativeButton("Keluar", (dialog, which) -> dismissDialogSafely(activeShowroomDialog));

        activeShowroomDialog = builder.create();
        activeShowroomDialog.show();
    }

    private void openVehicleListDialog(boolean cars) {
        if (!isActivityAlive()) return;
        dismissDialogSafely(activeShowroomDialog);

        VehicleItem[] list = cars ? carCatalog : motorCatalog;
        String[] labels = new String[list.length];
        for (int i = 0; i < list.length; i++) {
            VehicleItem v = list[i];
            labels[i] = (i + 1) + ". " + v.brand + " " + v.model + " - " + formatRupiah(v.price) +
                    " (Tangki " + (int) v.tankCapacity + " L, Kap. " + v.passengerCapacity + " org)";
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle((cars ? "Mobil" : "Motor") + " di " + showroomName);
        builder.setCancelable(false);
        builder.setItems(labels, (dialog, which) -> {
            buyVehicle(list[which]);
            openVehicleListDialog(cars);
        });
        builder.setNeutralButton("Kembali", (dialog, which) -> openShowroomDialog());
        builder.setNegativeButton("Keluar", (dialog, which) -> dismissDialogSafely(activeShowroomDialog));

        activeShowroomDialog = builder.create();
        activeShowroomDialog.show();
    }

    private void buyVehicle(VehicleItem v) {
        if (saldo < v.price) {
            speakAndLog("Saldo tidak cukup untuk membeli " + v.brand + " " + v.model + ".");
            return;
        }
        saldo -= v.price;
        maxFuel = v.tankCapacity;
        fuelLiters = Math.min(maxFuel, Math.max(fuelLiters, 5.0));
        activeVehicleParkedInGarage = false;

        if (v.isCar) {
            hasCar = true;
            carName = v.brand + " " + v.model;
            usingCar = true;
        } else {
            newMotorName = v.brand + " " + v.model;
            hasNewMotor = true;
            bikeType = newMotorName;
            usingCar = false;
        }

        saveSettings();
        refreshLocationButtonLabels();
        updateStatusUI();
        speakAndLog("Selamat! Anda membeli " + (v.isCar ? "mobil " : "motor ") + v.brand + " " + v.model +
                " di " + showroomName + ".");
    }

    // ==========================================
    // TAS RANSEL & KULKAS
    // ==========================================
    private boolean addToBackpack(String name, String kind, int tag) {
        if (tag == 2 || tag == 3 || tag == 4) {
            speakAndLog(name + " tidak bisa dimasukkan ke Tas Ransel.");
            return false;
        }
        if (backpackItems.size() >= BACKPACK_CAPACITY) {
            speakAndLog("Tas Ransel sudah penuh.");
            return false;
        }
        backpackItems.add(new BackpackItem(name, kind, tag));
        saveSettings();
        updateBackpackButtonText();
        return true;
    }

    private void openBackpackDialog() {
        if (!isActivityAlive()) return;
        dismissDialogSafely(activeBackpackDialog);

        if (backpackItems.isEmpty()) {
            speakAndLog("Tas Ransel masih kosong.");
            return;
        }

        String[] labels = new String[backpackItems.size()];
        for (int i = 0; i < backpackItems.size(); i++) {
            BackpackItem item = backpackItems.get(i);
            labels[i] = (i + 1) + ". " + item.name;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Tas Ransel (" + backpackItems.size() + "/" + BACKPACK_CAPACITY + ")");
        builder.setCancelable(false);
        builder.setItems(labels, (dialog, which) -> {
            BackpackItem item = backpackItems.get(which);
            if ("FOOD".equals(item.kind) || "DRINK".equals(item.kind)) {
                String[] opts = {"Konsumsi sekarang", "Taruh di kulkas 1 pintu"};
                new AlertDialog.Builder(this)
                        .setTitle(item.name)
                        .setItems(opts, (d, opt) -> {
                            backpackItems.remove(which);
                            if (opt == 0) {
                                boolean isFood = "FOOD".equals(item.kind);
                                if (isFood) {
                                    lapar = Math.max(0, lapar - 30);
                                    triggerOvereatingMulasIfNeeded(true);
                                } else {
                                    haus = Math.max(0, haus - 45);
                                }
                                speakAndLog("Mengonsumsi " + item.name + ".");
                            } else if (hasFridge && fridgeItems.size() < FRIDGE_CAPACITY) {
                                fridgeItems.add(item);
                                speakAndLog(item.name + " disimpan ke kulkas 1 pintu.");
                            } else {
                                backpackItems.add(which, item);
                                speakAndLog("Kulkas belum ada atau penuh.");
                            }
                            saveSettings();
                            updateBackpackButtonText();
                            updateStatusUI();
                            openBackpackDialog();
                        })
                        .show();
            } else {
                backpackItems.remove(which);
                if ("KITCHEN".equals(item.kind)) kitchenEquipStock++;
                else if ("ELECTRONIC".equals(item.kind)) electronicsStock++;
                else furnitureStock++;
                saveSettings();
                updateBackpackButtonText();
                speakAndLog(item.name + " ditaruh di rumah.");
                openBackpackDialog();
            }
        });
        builder.setNegativeButton("Tutup", (dialog, which) -> dismissDialogSafely(activeBackpackDialog));

        activeBackpackDialog = builder.create();
        activeBackpackDialog.show();
    }

    // ==========================================
    // TOKO SERBAGUNA
    // ==========================================
    private void openGeneralStoreDialog() {
        if (!isActivityAlive() || isRiding) return;
        dismissDialogSafely(activeGeneralStoreDialog);

        String[] cats = {"Peralatan Dapur", "Elektronik", "Perabotan Rumah"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(generalStoreName + " | Saldo: " + formatRupiah(saldo));
        builder.setCancelable(false);
        builder.setItems(cats, (dialog, which) -> openStoreItems(which));
        builder.setNegativeButton("Keluar", (dialog, which) -> dismissDialogSafely(activeGeneralStoreDialog));

        activeGeneralStoreDialog = builder.create();
        activeGeneralStoreDialog.show();
    }

    private void openStoreItems(int cat) {
        StoreItem[] items = (cat == 0) ? kitchenEquipItems : (cat == 1 ? electronicsItems : furnitureItems);
        String[] labels = new String[items.length];
        for (int i = 0; i < items.length; i++) {
            labels[i] = items[i].name + " - " + formatRupiah(items[i].price);
        }
        new AlertDialog.Builder(this)
                .setTitle(generalStoreName)
                .setItems(labels, (d, which) -> {
                    StoreItem item = items[which];
                    if (saldo < item.price) {
                        speakAndLog("Saldo tidak cukup.");
                        return;
                    }
                    saldo -= item.price;
                    if (cat == 0) kitchenEquipStock++;
                    else if (cat == 1) {
                        electronicsStock++;
                        if (item.tag == 1) hasFan = true;
                        if (item.tag == 2) hasFridge = true;
                        if (item.tag == 3) hasWasher = true;
                    } else {
                        furnitureStock++;
                        if (item.tag == 5) {
                            hasBedding = true;
                            if (item.name.toLowerCase(Locale.ROOT).contains("kasur")) hasMattress = true;
                        }
                    }
                    if (item.fitsInBackpack) {
                        addToBackpack(item.name, cat == 0 ? "KITCHEN" : (cat == 1 ? "ELECTRONIC" : "FURNITURE"), item.tag);
                    }
                    saveSettings();
                    updateStatusUI();
                    speakAndLog("Membeli " + item.name + " di " + generalStoreName + ".");
                    openStoreItems(cat);
                })
                .setNegativeButton("Kembali", (d, w) -> openGeneralStoreDialog())
                .show();
    }

    // ==========================================
    // SWALAYAN
    // ==========================================
    private void openSupermarketDialog() {
        if (!isActivityAlive() || isRiding) return;
        dismissDialogSafely(activeSupermarketDialog);

        String[] cats = {
                "Kebutuhan Pokok",
                "Bumbu Masak",
                "Sayur-Mayur",
                "Lauk-Pauk Mentah (Ayam, Ikan, Daging) - Stok: " + rawMeatStock,
                "Cemilan",
                "Minuman",
                "Peralatan Mandi - Stok: " + bathSupplyStock
        };

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(supermarketName + " | Saldo: " + formatRupiah(saldo));
        builder.setCancelable(false);
        builder.setItems(cats, (dialog, which) -> openGroceryItems(which));
        builder.setNegativeButton("Keluar", (dialog, which) -> dismissDialogSafely(activeSupermarketDialog));

        activeSupermarketDialog = builder.create();
        activeSupermarketDialog.show();
    }

    private void openGroceryItems(int cat) {
        GroceryItem[] items;
        if (cat == 0) items = stapleItems;
        else if (cat == 1) items = spiceItems;
        else if (cat == 2) items = vegetableItems;
        else if (cat == 3) items = rawMeatItems;
        else if (cat == 4) items = snackItems;
        else if (cat == 5) items = drinkItems;
        else items = bathItems;

        String[] labels = new String[items.length];
        for (int i = 0; i < items.length; i++) {
            labels[i] = items[i].name + " - " + formatRupiah(items[i].price);
        }

        new AlertDialog.Builder(this)
                .setTitle(supermarketName)
                .setItems(labels, (d, which) -> {
                    GroceryItem item = items[which];
                    if (saldo < item.price) {
                        speakAndLog("Saldo tidak cukup.");
                        return;
                    }
                    saldo -= item.price;
                    if (cat == 0) stapleStock++;
                    else if (cat == 1) spiceStock++;
                    else if (cat == 2) vegetableStock++;
                    else if (cat == 3) rawMeatStock++;
                    else if (cat == 4) {
                        snackStock++;
                        addToBackpack(item.name, "FOOD", 0);
                    } else if (cat == 5) {
                        drinkStock++;
                        addToBackpack(item.name, "DRINK", 0);
                    } else {
                        bathSupplyStock++;
                    }
                    if (item.tag == 1) saltStock++;
                    if (item.tag == 2) sugarStock++;
                    if (item.tag == 3) chiliStock++;
                    if (item.tag == 4) veggiePackStock++;
                    saveSettings();
                    updateStatusUI();
                    speakAndLog("Membeli " + item.name + " di " + supermarketName + ".");
                    openGroceryItems(cat);
                })
                .setNegativeButton("Kembali", (d, w) -> openSupermarketDialog())
                .show();
    }

    // ==========================================
    // RUMAH SAKIT
    // ==========================================
    private void triggerRandomIllnessIfNeeded() {
        if (isSick) return;
        if (random.nextInt(100) < ((stamina < 35 || lapar > 75 || haus > 75) ? 40 : 15)) {
            IllnessInfo chosen = illnesses[random.nextInt(illnesses.length)];
            isSick = true;
            currentIllness = chosen.name;
            currentIllnessFee = chosen.fee;
            hasOrder = false;
            btnStartRide.setEnabled(false);
            saveSettings();
            updateStatusUI();
            speakAndLog(driverName + " sakit " + currentIllness + ". Berobat ke " + hospitalName + ".");
        }
    }

    private void openHospitalDialog() {
        if (!isActivityAlive() || isRiding) return;
        dismissDialogSafely(activeHospitalDialog);

        String[] opts = isSick
                ? new String[]{"Berobat " + currentIllness + " (" + formatRupiah(currentIllnessFee) + ")"}
                : new String[]{"Kondisi sehat (tidak perlu berobat)"};

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(hospitalName);
        builder.setCancelable(false);
        builder.setItems(opts, (dialog, which) -> {
            if (isSick && saldo >= currentIllnessFee) {
                saldo -= currentIllnessFee;
                isSick = false;
                stamina = Math.max(stamina, 65);
                saveSettings();
                updateStatusUI();
                speakAndLog("Sembuh dari " + currentIllness + " di " + hospitalName + ".");
            }
        });
        builder.setNegativeButton("Keluar", (dialog, which) -> dismissDialogSafely(activeHospitalDialog));

        activeHospitalDialog = builder.create();
        activeHospitalDialog.show();
    }

    // ==========================================
    // RUMAH, KAMAR TIDUR, DAPUR, KULKAS & KAMAR MANDI WC
    // ==========================================
    private void openHomeDialog() {
        if (!isActivityAlive() || isRiding) return;
        dismissDialogSafely(activeHomeDialog);

        String[] rooms = {"Kamar Tidur", "Dapur", "Kulkas", "Kamar Mandi dan WC", "Cek Garasi"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Rumah " + driverName);
        builder.setCancelable(false);
        builder.setItems(rooms, (dialog, which) -> {
            if (which == 0) openBedroomDialog();
            else if (which == 1) openKitchenDialog();
            else if (which == 2) openFridgeDialog();
            else if (which == 3) openBathroomDialog(false);
            else openGarageDialog();
        });
        builder.setNegativeButton("Keluar Rumah", (dialog, which) -> dismissDialogSafely(activeHomeDialog));

        activeHomeDialog = builder.create();
        activeHomeDialog.show();
    }

    private void openBedroomDialog() {
        if (!isActivityAlive()) return;
        dismissDialogSafely(activeBedroomDialog);

        String[] opts = {
                hasMattress ? "Tidur di kasur" : "Tidur di kasur (Belum punya - beli di " + generalStoreName + ")",
                "Tidur di tikar gulung"
        };

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Kamar Tidur");
        builder.setCancelable(false);
        builder.setItems(opts, (dialog, which) -> {
            if (which == 0) {
                if (!hasMattress) {
                    speakAndLog("Belum punya kasur. Beli di " + generalStoreName + " atau tidur di tikar gulung.");
                    openBedroomDialog();
                    return;
                }
                stamina = Math.min(100, stamina + 55 + (hasBedding ? 10 : 0));
                speakAndLog("Tidur nyenyak di kasur. Stamina " + stamina + "%.");
            } else {
                stamina = Math.min(100, stamina + 25);
                speakAndLog("Tidur di tikar gulung. Stamina " + stamina + "%.");
            }
            saveSettings();
            updateStatusUI();
            openHomeDialog();
        });
        builder.setNegativeButton("Kembali", (dialog, which) -> openHomeDialog());

        activeBedroomDialog = builder.create();
        activeBedroomDialog.show();
    }

    private void openKitchenDialog() {
        if (!isActivityAlive()) return;
        dismissDialogSafely(activeKitchenDialog);

        String info = "Alat masak: " + kitchenEquipStock +
                " | Lauk mentah: " + rawMeatStock +
                " | Bumbu: " + spiceStock + " | Sayur: " + (vegetableStock + veggiePackStock) +
                " | Kulkas: " + (hasFridge ? fridgeItems.size() + "/" + FRIDGE_CAPACITY : "Tidak ada");

        String[] labels = new String[kitchenMenus.length];
        for (int i = 0; i < kitchenMenus.length; i++) {
            labels[i] = kitchenMenus[i].name + " (Instan " + formatRupiah(kitchenMenus[i].instantCost) + ")";
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Dapur " + driverName);
        builder.setMessage(info);
        builder.setCancelable(false);
        builder.setItems(labels, (dialog, which) -> {
            KitchenMenuItem m = kitchenMenus[which];
            String[] opts = {
                    "Masak sendiri",
                    "Masakan instan langsung makan (" + formatRupiah(m.instantCost) + ")"
            };
            new AlertDialog.Builder(this)
                    .setTitle(m.name)
                    .setItems(opts, (d, opt) -> {
                        if (opt == 0) {
                            if (kitchenEquipStock <= 0) {
                                speakAndLog("Tidak punya peralatan memasak. Beli di " + generalStoreName + ".");
                            } else {
                                if (!m.isDrink && rawMeatStock > 0) rawMeatStock--;
                                lapar = Math.max(0, lapar - m.hungerRelief);
                                haus = Math.max(0, haus - m.thirstRelief);
                                stamina = Math.min(100, stamina + m.staminaGain + 10);
                                triggerOvereatingMulasIfNeeded(!m.isDrink);
                                saveSettings();
                                updateStatusUI();
                                speakAndLog("Memasak sendiri " + m.name + ".");
                            }
                        } else if (saldo >= m.instantCost) {
                            saldo -= m.instantCost;
                            lapar = Math.max(0, lapar - m.hungerRelief);
                            haus = Math.max(0, haus - m.thirstRelief);
                            stamina = Math.min(100, stamina + m.staminaGain);
                            triggerOvereatingMulasIfNeeded(!m.isDrink);
                            saveSettings();
                            updateStatusUI();
                            speakAndLog("Menyantap masakan instan " + m.name + ".");
                        } else {
                            speakAndLog("Saldo tidak cukup.");
                        }
                        openKitchenDialog();
                    })
                    .show();
        });
        builder.setNegativeButton("Kembali", (dialog, which) -> openHomeDialog());

        activeKitchenDialog = builder.create();
        activeKitchenDialog.show();
    }

    private void openFridgeDialog() {
        if (!isActivityAlive()) return;
        dismissDialogSafely(activeFridgeDialog);

        if (!hasFridge) {
            speakAndLog("Belum punya kulkas 1 pintu. Beli di " + generalStoreName + ".");
            openHomeDialog();
            return;
        }
        if (fridgeItems.isEmpty()) {
            speakAndLog("Kulkas 1 pintu (50 item) masih kosong.");
            openHomeDialog();
            return;
        }

        String[] labels = new String[fridgeItems.size()];
        for (int i = 0; i < fridgeItems.size(); i++) labels[i] = "Ambil " + fridgeItems.get(i).name;

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Kulkas 1 Pintu (" + fridgeItems.size() + "/" + FRIDGE_CAPACITY + ")");
        builder.setCancelable(false);
        builder.setItems(labels, (dialog, which) -> {
            BackpackItem item = fridgeItems.remove(which);
            boolean isFood = "FOOD".equals(item.kind);
            if (isFood) {
                lapar = Math.max(0, lapar - 40);
                triggerOvereatingMulasIfNeeded(true);
            } else {
                haus = Math.max(0, haus - 55);
            }
            saveSettings();
            updateStatusUI();
            speakAndLog("Mengambil " + item.name + " dari kulkas.");
            openFridgeDialog();
        });
        builder.setNegativeButton("Kembali", (dialog, which) -> openHomeDialog());

        activeFridgeDialog = builder.create();
        activeFridgeDialog.show();
    }

    private void openBathroomDialog(boolean fromSpbu) {
        if (!isActivityAlive()) return;
        dismissDialogSafely(activeBathroomDialog);

        String[] opts = fromSpbu
                ? new String[]{"Buang air besar di WC SPBU"}
                : new String[]{
                        bathSupplyStock > 0 ? "Mandi (Stok: " + bathSupplyStock + ")" : "Mandi (Beli di " + supermarketName + ")",
                        "Buang air besar"
                };

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(fromSpbu ? "Kamar Mandi WC " + spbuName : "Kamar Mandi dan WC");
        builder.setCancelable(false);
        builder.setItems(opts, (dialog, which) -> {
            if (!fromSpbu && which == 0) {
                if (bathSupplyStock <= 0) {
                    speakAndLog("Belum punya peralatan mandi. Beli di " + supermarketName + ".");
                    openBathroomDialog(false);
                    return;
                }
                bathSupplyStock--;
                stamina = Math.min(100, stamina + 20);
                haus = Math.max(0, haus - 15);
                saveSettings();
                updateStatusUI();
                speakAndLog("Mandi selesai. Badan segar.");
                openHomeDialog();
            } else {
                mulas = 0;
                stamina = Math.min(100, stamina + 10);
                saveSettings();
                updateStatusUI();
                speakAndLog("Buang air besar selesai. Perut yang mulas sudah lega.");
                if (fromSpbu) openSpbuDialog();
                else openHomeDialog();
            }
        });
        builder.setNegativeButton("Kembali", (dialog, which) -> {
            if (fromSpbu) openSpbuDialog();
            else openHomeDialog();
        });

        activeBathroomDialog = builder.create();
        activeBathroomDialog.show();
    }

    // ==========================================
    // ORDER & PERJALANAN (MOTOR & MOBIL JAWA TIMUR)
    // ==========================================
    private void findPassenger() {
        if (isRiding || isSick) return;
        if (activeVehicleParkedInGarage) {
            speakAndLog("Kendaraan masih di garasi. Keluarkan dulu dari Garasi sebelum mencari order.");
            return;
        }
        if (fuelLiters <= 0.1) {
            speakAndLog("BBM habis. Isi di " + spbuName + ".");
            return;
        }
        boolean isMale = random.nextBoolean();
        passengerGender = isMale ? "Laki-laki" : "Perempuan";
        passengerTitle = isMale ? maleTitles[random.nextInt(maleTitles.length)] : femaleTitles[random.nextInt(femaleTitles.length)];
        passengerName = isMale ? maleNames[random.nextInt(maleNames.length)] : femaleNames[random.nextInt(femaleNames.length)];
        passengerJob = jobs[random.nextInt(jobs.length)];

        originIdx = currentDriverLocationIdx;
        boolean carMode = usingCar && hasCar;

        List<Integer> candidates = new ArrayList<>();
        for (int i = 0; i < locations.length; i++) {
            if (i == originIdx) continue;
            if (!carMode && locations[i].carOnlyEastJava) continue;
            candidates.add(i);
        }
        destIdx = candidates.get(random.nextInt(candidates.size()));

        origin = locations[originIdx].name;
        destination = locations[destIdx].name;
        distanceKm = Math.max(3, Math.abs(locations[originIdx].posKm - locations[destIdx].posKm) + random.nextInt(6));

        if (carMode) {
            int maxCap = getActiveCarPassengerCapacity();
            passengerCount = 2 + random.nextInt(Math.max(1, maxCap - 1));
            long ratePerKm = 5500L;
            long zoneBonus = Math.abs(locations[originIdx].zone - locations[destIdx].zone) * 25000L;
            currentFare = (long) ((distanceKm * ratePerKm + zoneBonus) * (1.0 + (passengerCount - 1) * 0.35));
        } else {
            passengerCount = 1;
            long ratePerKm = 2500L;
            long zoneBonus = Math.abs(locations[originIdx].zone - locations[destIdx].zone) * 5000L;
            currentFare = distanceKm * ratePerKm + zoneBonus;
        }

        hasOrder = true;
        btnStartRide.setEnabled(true);

        tvOrderInfo.setText("Kendaraan: " + getActiveVehicleLabel() +
                "\nPenumpang: " + passengerCount + " orang (Ketua: " + passengerTitle + " " + passengerName + ", " + passengerJob + ")" +
                "\nDari: " + origin + "\nKe: " + destination +
                "\nJarak: " + distanceKm + " km | Tarif: " + formatRupiah(currentFare));
        speakAndLog("Order masuk untuk " + passengerCount + " penumpang dengan " + getActiveVehicleLabel() +
                " ke " + destination + ". Tarif " + formatRupiah(currentFare) + ".");
    }

    private void startRide() {
        if (!hasOrder || isRiding) return;
        isRiding = true;
        hasOrder = false;
        progressKm = 0;
        setActionButtonsEnabled(false);

        double kmPerLiter = (usingCar && hasCar) ? 14.0 : 45.0;
        rideRunnable = new Runnable() {
            @Override
            public void run() {
                int step = Math.max(1, distanceKm / 5);
                progressKm = Math.min(distanceKm, progressKm + step);
                fuelLiters = Math.max(0.0, fuelLiters - (step / kmPerLiter));
                tvOrderInfo.setText("Mengantar " + passengerCount + " penumpang dengan " + getActiveVehicleLabel() +
                        " -> " + destination + "\nProgres: " + progressKm + "/" + distanceKm + " km");
                updateStatusUI();
                if (progressKm < distanceKm) handler.postDelayed(this, 1500);
                else finishRide();
            }
        };
        handler.postDelayed(rideRunnable, 1500);
    }

    private void finishRide() {
        isRiding = false;
        currentDriverLocationIdx = destIdx;
        saldo += currentFare;
        stamina = Math.max(0, stamina - (usingCar && hasCar ? 12 : 8));
        lapar = Math.min(100, lapar + 6);
        haus = Math.min(100, haus + 8);
        saveSettings();
        updateStatusUI();
        setActionButtonsEnabled(true);
        speakAndLog("Sampai di " + destination + ". Tarif " + formatRupiah(currentFare) + " diterima.");
        triggerRandomIllnessIfNeeded();
    }

    // ==========================================
    // SPBU (TERMASUK KAMAR MANDI WC)
    // ==========================================
    private void openSpbuDialog() {
        if (!isActivityAlive() || isRiding) return;
        dismissDialogSafely(activeSpbuDialog);

        String[] opts = {
                "Pertalite (" + formatRupiah(pertalitePrice) + "/L)",
                "Pertamax (" + formatRupiah(pertamaxPrice) + "/L)",
                "Kamar Mandi WC (Buang Air Besar)"
        };

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(spbuName + " | BBM: " + String.format(Locale.US, "%.2f", fuelLiters) + "/" + (int) maxFuel + " L");
        builder.setCancelable(false);
        builder.setItems(opts, (dialog, which) -> {
            if (which == 2) {
                openBathroomDialog(true);
            } else {
                int price = (which == 1) ? pertamaxPrice : pertalitePrice;
                int liters = (usingCar && hasCar) ? 10 : 2;
                long cost = (long) liters * price;
                if (saldo >= cost && fuelLiters < maxFuel) {
                    saldo -= cost;
                    fuelLiters = Math.min(maxFuel, fuelLiters + liters);
                    saveSettings();
                    updateStatusUI();
                    speakAndLog("Mengisi " + liters + " liter di " + spbuName + ".");
                } else {
                    speakAndLog("Saldo tidak cukup atau tangki sudah penuh.");
                }
                openSpbuDialog();
            }
        });
        builder.setNegativeButton("Keluar SPBU", (dialog, which) -> dismissDialogSafely(activeSpbuDialog));

        activeSpbuDialog = builder.create();
        activeSpbuDialog.show();
    }

    private void takeRest() {
        if (isRiding) return;
        stamina = Math.min(100, stamina + 35);
        saveSettings();
        updateStatusUI();
        speakAndLog("Istirahat selesai. Stamina " + stamina + "%.");
    }

    // ==========================================
    // PENGATURAN (NAMA LOKASI & TTS)
    // ==========================================
    private void openSettingsDialog() {
        if (!isActivityAlive() || isRiding) return;

        ScrollView scroll = new ScrollView(this);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(36, 20, 36, 20);
        scroll.addView(layout);

        EditText inDriver = addLabeledEdit(layout, "Nama Tukang Ojek", driverName);
        EditText inSpbu = addLabeledEdit(layout, "Nama SPBU", spbuName);
        EditText inSuper = addLabeledEdit(layout, "Nama Swalayan", supermarketName);
        EditText inStore = addLabeledEdit(layout, "Nama Toko Serbaguna", generalStoreName);
        EditText inHospital = addLabeledEdit(layout, "Nama Rumah Sakit", hospitalName);
        EditText inShowroom = addLabeledEdit(layout, "Nama Showroom Motor & Mobil", showroomName);

        TextView tvVol = new TextView(this);
        tvVol.setText("Volume Suara TTS (" + Math.round(ttsVolume * 100f) + "%)");
        tvVol.setTypeface(null, Typeface.BOLD);
        layout.addView(tvVol);

        SeekBar seekVol = new SeekBar(this);
        seekVol.setMax(100);
        seekVol.setProgress(Math.round(ttsVolume * 100f));
        layout.addView(seekVol);

        TextView tvRate = new TextView(this);
        tvRate.setText("Kecepatan Bicara TTS (" + String.format(Locale.US, "%.2f", ttsRate) + "x)");
        tvRate.setTypeface(null, Typeface.BOLD);
        layout.addView(tvRate);

        SeekBar seekRate = new SeekBar(this);
        seekRate.setMax(200);
        seekRate.setProgress(Math.max(50, Math.round(ttsRate * 100f)));
        layout.addView(seekRate);

        new AlertDialog.Builder(this)
                .setTitle("Pengaturan")
                .setView(scroll)
                .setPositiveButton("Simpan", (d, w) -> {
                    driverName = nonEmpty(inDriver.getText().toString(), driverName);
                    spbuName = nonEmpty(inSpbu.getText().toString(), spbuName);
                    supermarketName = nonEmpty(inSuper.getText().toString(), supermarketName);
                    generalStoreName = nonEmpty(inStore.getText().toString(), generalStoreName);
                    hospitalName = nonEmpty(inHospital.getText().toString(), hospitalName);
                    showroomName = nonEmpty(inShowroom.getText().toString(), showroomName);
                    ttsVolume = seekVol.getProgress() / 100f;
                    ttsRate = Math.max(50, seekRate.getProgress()) / 100f;
                    saveSettings();
                    applyTtsSettings();
                    refreshLocationButtonLabels();
                    updateStatusUI();
                    speakAndLog("Pengaturan lokasi dan suara disimpan.");
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private EditText addLabeledEdit(LinearLayout parent, String label, String value) {
        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTypeface(null, Typeface.BOLD);
        parent.addView(tv);
        EditText et = new EditText(this);
        et.setText(value);
        et.setSingleLine(true);
        parent.addView(et);
        return et;
    }

    private String nonEmpty(String val, String fallback) {
        String trimmed = val.trim();
        return trimmed.isEmpty() ? fallback : trimmed;
    }

    // ==========================================
    // JAM, UI & TTS
    // ==========================================
    private void startClock() {
        clockRunnable = new Runnable() {
            @Override
            public void run() {
                Locale id = new Locale("id", "ID");
                Date now = new Date();
                Calendar cal = Calendar.getInstance(id);
                cal.setTime(now);
                int h = cal.get(Calendar.HOUR_OF_DAY);
                String atm = (h >= 4 && h < 11) ? "Pagi Cerah" : (h < 15 ? "Siang Terik" : (h < 18 ? "Sore Teduh" : "Malam Tenang"));
                tvClock.setText(new SimpleDateFormat("HH:mm:ss", id).format(now) + "\n" + atm);
                handler.postDelayed(this, 1000);
            }
        };
        handler.post(clockRunnable);
    }

    private void updateStatusUI() {
        refreshLocationButtonLabels();
        tvDriverStatus.setText(driverName + (isSick ? " [SAKIT]" : "") +
                "\nSt:" + stamina + "% Lp:" + lapar + "% Hs:" + haus + "% Mul:" + mulas + "%" +
                "\nSaldo: " + formatRupiah(saldo));
        tvBikeInfo.setText(getActiveVehicleLabel() +
                (activeVehicleParkedInGarage ? " [Garasi]" : "") +
                "\nBBM: " + String.format(Locale.US, "%.1f", fuelLiters) + "L");
    }

    private String formatRupiah(long amount) {
        return rupiahFormat.format(amount).replace(",00", "");
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            int res = tts.setLanguage(new Locale("id", "ID"));
            if (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED) {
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
        String ts = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
        String updated = "[" + ts + "] " + message + "\n\n" + tvLog.getText().toString();
        if (updated.length() > 8000) updated = updated.substring(0, 8000);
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
    protected void onPause() {
        super.onPause();
        dismissAllDialogs();
        saveSettings();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        dismissAllDialogs();
        handler.removeCallbacks(clockRunnable);
        if (rideRunnable != null) handler.removeCallbacks(rideRunnable);
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
    }
}
