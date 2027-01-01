package com.osojeksurabaya;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.speech.tts.TextToSpeech;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends Activity implements TextToSpeech.OnInitListener {

    LinearLayout layout;
    TextView teksInfo;
    TextToSpeech tts;
    boolean ttsSiap = false;
    Handler handler = new Handler();
    Random acak = new Random();

    String namaKarakter = "Imam";
    String namaIstri = "Belum menikah";
    String namaKucing = "Mpus";
    String namaSwalayan = "Swalayan Joyoboyo";
    String namaSerbaguna = "Toko Serbaguna Joyoboyo";
    String namaSPBU = "SPBU Joyoboyo";
    int volumeNarator = 90;
    int kecepatanNarator = 100;

    String[] namaHari = {"Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"};
    String[] namaBulan = {"Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"};
    int[] hariPerBulan = {31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
    int indeksHari = 0;
    int tanggal = 1;
    int bulan = 0;
    int tahun = 2030;
    String[] daftarCuaca = {"Panas", "Mendung", "Hujan"};
    String cuaca = "Panas";

    // 160 alamat Surabaya: nama, jarak kilometer dari Joyoboyo
    String[][] daftarLokasi = {
        {"Terminal Joyoboyo", "1"}, {"Stasiun Wonokromo", "2"},
        {"Kebun Binatang Surabaya", "2"}, {"Royal Plaza", "3"},
        {"RSAL Dr Ramelan", "3"}, {"Masjid Al Akbar", "5"},
        {"Terminal Bungurasih", "7"}, {"Bandara Juanda", "15"},
        {"Stasiun Gubeng", "7"}, {"Stasiun Pasar Turi", "8"},
        {"Stasiun Surabaya Kota", "9"}, {"Pelabuhan Tanjung Perak", "12"},
        {"Jembatan Suramadu", "14"}, {"Kenjeran Park", "13"},
        {"Pantai Kenjeran", "14"}, {"Tunjungan Plaza", "6"},
        {"Plaza Surabaya", "6"}, {"Galaxy Mall", "11"},
        {"Pakuwon Mall", "13"}, {"Ciputra World", "10"},
        {"Grand City Mall", "8"}, {"Pasar Atom", "9"},
        {"ITC Surabaya", "9"}, {"WTC Surabaya", "7"},
        {"Surabaya Town Square", "5"}, {"Marvell City", "4"},
        {"City of Tomorrow", "6"}, {"Trans Icon Mall", "5"},
        {"Lenmarc Mall", "11"}, {"East Coast Center", "13"},
        {"Pasar Turi", "8"}, {"Pasar Wonokromo", "2"},
        {"Pasar Keputran", "4"}, {"Pasar Genteng", "7"},
        {"Pasar Blauran", "7"}, {"Pasar Pabean", "10"},
        {"Pasar Kapasan", "9"}, {"Pasar Krukah", "4"},
        {"Pasar Pucang", "6"}, {"Pasar Manyar", "8"},
        {"Pasar Soponyono", "3"}, {"Pasar Pegirian", "11"},
        {"Pasar Dupak", "9"}, {"Pasar Kembang", "7"},
        {"Pasar Simo", "8"}, {"Pasar Tandes", "11"},
        {"Pasar Balongsari", "12"}, {"Pasar Sememi", "13"},
        {"Pasar Lakarsantri", "14"}, {"Pasar Wiyung", "9"},
        {"RSUD Dr Soetomo", "6"}, {"RSUD Dr Mohamad Soewandhie", "10"},
        {"RS Bhayangkara Surabaya", "5"}, {"RS Islam Surabaya", "5"},
        {"RS Premier Surabaya", "9"}, {"RS Siloam Surabaya", "8"},
        {"RS Husada Utama", "7"}, {"RS Adi Husada Undaan", "8"},
        {"RS Mitra Keluarga Waru", "8"}, {"RS Bunda Surabaya", "5"},
        {"RSAL Tanjung Perak", "12"}, {"RS Jiwa Menur", "8"},
        {"Universitas Airlangga Kampus A", "6"},
        {"Universitas Airlangga Kampus B", "7"},
        {"Universitas Airlangga Kampus C", "10"},
        {"ITS Sukolilo", "11"}, {"Universitas Negeri Surabaya Lidah", "12"},
        {"Universitas Negeri Surabaya Ketintang", "4"},
        {"UIN Sunan Ampel", "5"}, {"Universitas Surabaya", "10"},
        {"Universitas Kristen Petra", "6"}, {"Universitas Ciputra", "13"},
        {"Universitas Wijaya Kusuma", "10"}, {"Universitas Narotama", "9"},
        {"Universitas 17 Agustus 1945", "11"},
        {"Universitas Dr Soetomo", "9"}, {"Universitas Muhammadiyah Surabaya", "11"},
        {"Politeknik Elektronika Negeri Surabaya", "11"},
        {"Politeknik Perkapalan Negeri Surabaya", "11"},
        {"Akademi Angkatan Laut", "12"}, {"STIESIA Surabaya", "9"},
        {"Universitas PGRI Adi Buana", "4"},
        {"SMA Negeri 1 Surabaya", "7"}, {"SMA Negeri 2 Surabaya", "5"},
        {"SMA Negeri 5 Surabaya", "5"}, {"SMA Negeri 6 Surabaya", "6"},
        {"SMA Negeri 9 Surabaya", "5"}, {"SMA Negeri 15 Surabaya", "7"},
        {"SMK Negeri 1 Surabaya", "7"}, {"SMK Negeri 2 Surabaya", "7"},
        {"SMK Negeri 5 Surabaya", "9"}, {"SMK Negeri 6 Surabaya", "6"},
        {"SMP Negeri 1 Surabaya", "7"}, {"SMP Negeri 3 Surabaya", "6"},
        {"SMP Negeri 12 Surabaya", "8"}, {"SMP Negeri 19 Surabaya", "4"},
        {"SMP Negeri 22 Surabaya", "5"}, {"Alun Alun Surabaya", "6"},
        {"Taman Bungkul", "3"}, {"Taman Prestasi", "7"},
        {"Taman Flora", "7"}, {"Taman Mundu", "8"},
        {"Taman Pelangi", "5"}, {"Taman Apsari", "6"},
        {"Monumen Kapal Selam", "7"}, {"Monumen Tugu Pahlawan", "8"},
        {"Museum Sepuluh Nopember", "8"}, {"Museum House of Sampoerna", "10"},
        {"Kampung Lawas Maspion", "10"}, {"Kampung Arab Ampel", "11"},
        {"Masjid Ampel", "11"}, {"Masjid Cheng Ho", "8"},
        {"Masjid Al Falah", "3"}, {"Masjid Mujahidin", "4"},
        {"Gereja Kathedral Surabaya", "7"}, {"Klenteng Sanggar Agung", "14"},
        {"Pura Agung Jagat Karana", "11"}, {"Vihara Buddhayana", "6"},
        {"Jalan Tunjungan", "6"}, {"Jalan Darmo", "3"},
        {"Jalan Ahmad Yani", "4"}, {"Jalan Mayjen Sungkono", "6"},
        {"Jalan HR Muhammad", "9"}, {"Jalan Raya Gubeng", "7"},
        {"Jalan Pemuda", "7"}, {"Jalan Basuki Rahmat", "6"},
        {"Jalan Diponegoro", "4"}, {"Jalan Raya Mastrip", "8"},
        {"Jalan Raya Wiyung", "9"}, {"Jalan Raya Menganti", "11"},
        {"Jalan Raya Lakarsantri", "14"}, {"Jalan Kenjeran", "11"},
        {"Jalan Perak Barat", "11"}, {"Jalan Perak Timur", "12"},
        {"Jalan Rajawali", "10"}, {"Jalan Kembang Jepun", "9"},
        {"Jalan Kapasan", "9"}, {"Jalan Undaan", "8"},
        {"Kawasan Rungkut Industri", "10"}, {"Kawasan SIER Rungkut", "10"},
        {"Kawasan Margomulyo", "12"}, {"Kawasan Tandes", "11"},
        {"Kawasan Benowo", "14"}, {"Kawasan Pakal", "15"},
        {"Kawasan Sambikerep", "13"}, {"Kawasan Citraland", "13"},
        {"Kawasan Pakuwon Indah", "13"}, {"Kawasan Graha Famili", "11"},
        {"Kawasan Darmo Permai", "10"}, {"Kawasan Dukuh Kupang", "7"},
        {"Kawasan Kupang Indah", "8"}, {"Kawasan Gayungan", "6"},
        {"Kawasan Ketintang", "4"}, {"Kawasan Pagesangan", "5"},
        {"Kawasan Jambangan", "5"}, {"Kawasan Karang Pilang", "7"},
        {"Kawasan Waru Gunung", "8"}, {"Kawasan Kedurus", "7"},
        {"Kawasan Kebraon", "8"}, {"Kawasan Gunung Anyar", "9"},
        {"Kawasan Medokan Ayu", "10"}, {"Kawasan Wonorejo", "11"},
        {"Kawasan Keputih", "11"}, {"Kawasan Sukolilo", "11"},
        {"Kawasan Mulyorejo", "10"}, {"Kawasan Tambaksari", "10"},
        {"Kawasan Simokerto", "9"}, {"Kawasan Bubutan", "8"},
        {"Kawasan Krembangan", "10"}, {"Kawasan Pabean Cantian", "11"},
        {"Kawasan Semampir", "12"}, {"Kawasan Bulak", "14"},
        {"Kawasan Asemrowo", "11"}, {"Kawasan Sukomanunggal", "10"},
        {"Kawasan Sawahan", "7"}, {"Kawasan Tegalsari", "6"},
        {"Kawasan Genteng", "7"}, {"Kawasan Gubeng", "7"},
        {"Kawasan Wonokromo", "2"}, {"Kawasan Dukuh Pakis", "6"},
        {"Kawasan Wiyung", "9"}, {"Kawasan Lakarsantri", "14"}
    };

    // 22 terminal luar kota: nama, jarak kilometer
    String[][] tujuanLuarKota = {
        {"Terminal Larangan Sidoarjo", "25"},
        {"Terminal Bunder Gresik", "22"},
        {"Terminal Kertajaya Mojokerto", "45"},
        {"Terminal Bayuangga Probolinggo", "95"},
        {"Terminal Arjosari Malang", "85"},
        {"Terminal Landungsari Malang", "90"},
        {"Terminal Batu", "100"},
        {"Terminal Kepuhsari Jombang", "65"},
        {"Terminal Anjuk Ladang Nganjuk", "115"},
        {"Terminal Purboyo Madiun", "165"},
        {"Terminal Seloaji Ponorogo", "190"},
        {"Terminal Gayatri Tulungagung", "150"},
        {"Terminal Patria Blitar", "160"},
        {"Terminal Tamanan Kediri", "125"},
        {"Terminal Rajekwesi Bojonegoro", "110"},
        {"Terminal Kertonegoro Ngawi", "180"},
        {"Terminal Maospati Magetan", "170"},
        {"Terminal Surodakan Trenggalek", "170"},
        {"Terminal Tawang Alun Jember", "200"},
        {"Terminal Minak Koncar Lumajang", "150"},
        {"Terminal Bangkalan Madura", "40"},
        {"Terminal Sri Tanjung Banyuwangi", "280"}
    };

    String[] daftarPenumpang = {
        "Budi", "Sari", "Agus", "Rina", "Dewi",
        "Joko", "Ani", "Rudi", "Maya", "Eko"
    };
    String[] namaWanita = {
        "Putri", "Ayu", "Intan", "Nabila", "Sinta",
        "Rahma", "Diah", "Laras", "Wulan", "Fitri"
    };
    String[] rintangan = {
        "mobil mogok", "pohon tumbang", "gerobak bakso",
        "truk parkir", "jalan berlubang besar", "kucing menyeberang",
        "becak berhenti", "tumpukan pasir"
    };
    String[] daftarJalan = {
        "Jalan Ahmad Yani", "Jalan Diponegoro", "Jalan Darmo",
        "Jalan Raya Gubeng", "Jalan Pemuda", "Jalan Tunjungan",
        "Jalan Basuki Rahmat", "Jalan Mayjen Sungkono",
        "Jalan HR Muhammad", "Jalan Kenjeran", "Jalan Perak Barat",
        "Jalan Raya Mastrip", "Jalan Raya Menganti", "Jalan Raya Wiyung"
    };
    String[] daftarJalanLuarKota = {
        "Jalan Raya Surabaya Sidoarjo", "Jalan Raya Porong",
        "Jalan Raya Gempol", "Jalan Raya Pandaan",
        "Jalan Raya Lawang", "Jalan Raya Singosari",
        "Jalan Raya Mojokerto", "Jalan Raya Jombang",
        "Jalan Raya Babat", "Jalan Raya Lamongan"
    };
    String[] obrolanCinta = {
        "Dia tersenyum. Katanya, enak ya diantar sama Mas, jalannya halus.",
        "Dia cerita tentang pekerjaannya. Mas mendengarkan sambil nyetir.",
        "Dia tertawa dengar cerita Mas. Suasananya jadi akrab.",
        "Dia bilang, kalau order lagi, maunya sama Mas saja.",
        "Dia tanya, Mas tinggal di mana. Mas jawab, di Jalan Bumi Arjo.",
        "Dia diam sebentar, lalu bilang, Mas orangnya sabar ya."
    };
    int urutanObrolan = 0;

    String[][] bumbuDapur = {
        {"Bawang Merah", "8000"}, {"Bawang Putih", "7000"},
        {"Cabai", "10000"}, {"Garam", "3000"}, {"Gula", "15000"},
        {"Merica", "5000"}, {"Ketumbar", "4000"}, {"Kunyit", "3000"},
        {"Jahe", "5000"}, {"Lengkuas", "3000"}, {"Serai", "2000"},
        {"Daun Salam", "2000"}, {"Kecap", "12000"}, {"Saus", "10000"},
        {"Minyak Goreng", "20000"}, {"Tepung", "12000"},
        {"Beras 5 Kilo", "60000"}
    };
    String[][] sayurMayur = {
        {"Kangkung", "3000"}, {"Bayam", "3000"}, {"Sawi", "4000"},
        {"Wortel", "6000"}, {"Kentang", "10000"}, {"Tomat", "6000"},
        {"Terong", "5000"}, {"Kacang Panjang", "5000"},
        {"Buncis", "6000"}, {"Kubis", "5000"}, {"Brokoli", "12000"},
        {"Jagung", "5000"}, {"Labu", "7000"}, {"Timun", "4000"}
    };
    String[][] frozenFood = {
        {"Ikan", "25000"}, {"Ayam", "35000"}, {"Daging Sapi", "90000"},
        {"Daging Kambing", "80000"}, {"Udang", "60000"},
        {"Cumi", "55000"}, {"Bakso", "20000"}, {"Sosis", "25000"},
        {"Nugget", "30000"}, {"Makanan Kucing", "15000"}
    };
    String[][] peralatanMandi = {
        {"Sabun", "5000"}, {"Sampo", "15000"}, {"Pasta Gigi", "10000"},
        {"Sikat Gigi", "5000"}, {"Handuk", "30000"},
        {"Sabun Cuci Muka", "18000"}, {"Deodoran", "20000"},
        {"Tisu", "8000"}
    };
    String[][] minumanEsKrim = {
        {"Air Mineral", "5000"}, {"Teh Botol", "6000"},
        {"Kopi Kaleng", "8000"}, {"Susu", "7000"}, {"Jus", "10000"},
        {"Soda", "7000"}, {"Es Teh", "5000"},
        {"Es Krim Coklat", "10000"}, {"Es Krim Vanila", "10000"},
        {"Es Krim Stroberi", "10000"}
    };
    String[][] pakaianPria = {
        {"Kemeja Pria", "80000"}, {"Kaos Pria", "50000"},
        {"Jaket Pria", "120000"}, {"Celana Panjang Pria", "90000"},
        {"Celana Pendek Pria", "60000"}, {"Celana Jeans Pria", "130000"},
        {"Sarung", "70000"}, {"Peci", "40000"}
    };
    String[][] pakaianWanita = {
        {"Blouse Wanita", "80000"}, {"Kaos Wanita", "50000"},
        {"Gamis", "150000"}, {"Rok", "80000"},
        {"Celana Panjang Wanita", "90000"},
        {"Celana Jeans Wanita", "130000"}, {"Hijab", "50000"},
        {"Daster", "60000"}
    };
    String[][] menuWarung = {
        {"Nasi Rawon", "20000"}, {"Soto Lamongan", "15000"},
        {"Pecel Madiun", "12000"}, {"Rujak Cingur", "18000"},
        {"Tahu Tek", "13000"}, {"Lontong Balap", "12000"},
        {"Sate Madura", "20000"}, {"Nasi Campur", "15000"},
        {"Ayam Goreng", "18000"}, {"Lele Goreng", "15000"},
        {"Mie Goreng", "13000"}, {"Nasi Goreng", "15000"},
        {"Es Teh", "5000"}, {"Es Jeruk", "6000"}, {"Es Degan", "10000"},
        {"Kopi", "5000"}, {"Susu Hangat", "7000"},
        {"Teh Hangat", "4000"}, {"Jeruk Hangat", "5000"}
    };
    String[][] daftarMotor = {
        {"Honda BeAT", "Matik", "0", "90", "1000000"},
        {"Honda Scoopy", "Matik", "0", "90", "1200000"},
        {"Honda Vario 160", "Matik", "0", "110", "1800000"},
        {"Honda PCX 160", "Matik", "0", "115", "2200000"},
        {"Yamaha NMAX", "Matik", "0", "115", "2200000"},
        {"Yamaha Aerox", "Matik", "0", "115", "2000000"},
        {"Honda Supra X", "Bebek", "4", "100", "1200000"},
        {"Honda Revo", "Bebek", "4", "90", "900000"},
        {"Yamaha Jupiter Z1", "Bebek", "4", "100", "1100000"},
        {"Yamaha Vixion", "Kopling", "5", "130", "2500000"},
        {"Honda CBR150R", "Kopling", "5", "140", "3500000"},
        {"Yamaha R15", "Kopling", "5", "140", "3500000"},
        {"Honda CRF150L", "Kopling", "5", "120", "3000000"},
        {"Kawasaki KLX", "Kopling", "5", "120", "3000000"}
    };
    String[][] daftarMobil = {
        {"Daihatsu Ayla", "Mobil", "6", "160", "8000000"},
        {"Toyota Agya", "Mobil", "6", "160", "8500000"},
        {"Honda Brio", "Mobil", "6", "170", "10000000"},
        {"Daihatsu Sigra", "Mobil", "6", "160", "9000000"},
        {"Toyota Calya", "Mobil", "6", "160", "9500000"},
        {"Toyota Avanza", "Mobil", "6", "180", "15000000"},
        {"Daihatsu Xenia", "Mobil", "6", "180", "14000000"},
        {"Suzuki Ertiga", "Mobil", "6", "180", "15000000"},
        {"Toyota Rush", "Mobil", "6", "190", "18000000"},
        {"Daihatsu Terios", "Mobil", "6", "190", "17000000"},
        {"Toyota Innova", "Mobil", "6", "200", "22000000"},
        {"Toyota Fortuner", "Mobil", "6", "220", "30000000"},
        {"Mitsubishi Pajero Sport", "Mobil", "6", "220", "30000000"}
    };

    String lokasiSekarang = "Jalan Bumi Arjo";
    String kendaraanDipakai = "Motor Bebek";
    boolean pakaiMobil = false;
    boolean kendaraanManual = true;
    int jumlahGigi = 4;
    int kecepatanMaksDipakai = 80;
    HashSet<String> kendaraanDimiliki = new HashSet<>();

    String penumpang = "";
    String tujuan = "";
    int jarakKm = 0;
    int tarif = 0;
    boolean orderanLuarKota = false;
    int totalUang = 0;
    int saldoPendapatan = 0;
    int saldoPengeluaran = 0;
    int totalOrderan = 0;
    int bensin = 100;

    ArrayList<String> isiTas = new ArrayList<>();
    boolean kucingLapar = false;

    String wanitaSpesial = "";
    boolean penumpangSpesial = false;
    int orderSejakSpesial = 3;
    int rasaCinta = 0;
    boolean sudahMenikah = false;

    boolean punyaSpringBed = false;
    boolean punyaKulkas2Pintu = false;
    boolean punyaTvBesar = false;
    boolean punyaAC = false;

    boolean sedangMengemudi = false;
    boolean mesinMenyala = false;
    int kecepatan = 0;
    int gigi = 0;
    boolean gasTerkunci = false;
    int sisaMeter = 0;
    int urutanJalan = 0;
    int jarakSejakJalan = 0;
    Button tombolKunciGas;
    Button tombolBelokKiri;
    Button tombolBelokKanan;

    int jedaKejadian = 0;
    boolean adaRintangan = false;
    String namaRintangan = "";
    int jarakRintangan = 0;
    boolean sudahDiingatkan150 = false;
    boolean lampuMerah = false;
    boolean palangKeretaTurun = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        tts = new TextToSpeech(this, this);
        wanitaSpesial = pilih(namaWanita);
        kendaraanDimiliki.add("Motor Bebek");
        cuaca = pilih(daftarCuaca);
        ScrollView scroll = new ScrollView(this);
        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 40, 40, 40);
        scroll.addView(layout);
        setContentView(scroll);
        menuRumah();
        handler.postDelayed(this::jalanTerus, 1000);
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            tts.setLanguage(new Locale("id", "ID"));
            ttsSiap = true;
            bicara("Selamat datang di OS Ojek Surabaya, Mas " + namaKarakter
                + ". Hari ini " + teksTanggal() + ". Cuaca " + cuaca.toLowerCase()
                + ". Kakak di rumah Jalan Bumi Arjo. Ada kucing "
                + namaKucing + ". Keluar rumah, ambil motor di garasi, lalu berangkat.");
        }
    }

    void bicara(String teks) {
        if (!ttsSiap) return;
        tts.setSpeechRate(kecepatanNarator / 100f);
        Bundle params = new Bundle();
        params.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME,
            Math.min(1.0f, volumeNarator / 100f));
        tts.speak(teks, TextToSpeech.QUEUE_FLUSH, params, "ojol");
    }

    String pilih(String[] daftar) {
        return daftar[acak.nextInt(daftar.length)];
    }

    String teksTanggal() {
        return namaHari[indeksHari] + ", " + tanggal + " "
            + namaBulan[bulan] + " " + tahun;
    }

    void hariBerikutnya() {
        indeksHari = (indeksHari + 1) % 7;
        tanggal++;
        int maks = hariPerBulan[bulan];
        if (bulan == 1 && tahun % 4 == 0) maks = 29;
        if (tanggal > maks) {
            tanggal = 1;
            bulan++;
            if (bulan > 11) {
                bulan = 0;
                tahun++;
            }
        }
        cuaca = pilih(daftarCuaca);
        if (acak.nextInt(2) == 0) kucingLapar = true;
    }

    void bersih() {
        layout.removeAllViews();
        teksInfo = new TextView(this);
        teksInfo.setTextSize(20);
        layout.addView(teksInfo);
    }

    Button tombol(String teks, android.view.View.OnClickListener aksi) {
        Button b = new Button(this);
        b.setText(teks);
        b.setTextSize(18);
        b.setOnClickListener(aksi);
        layout.addView(b);
        return b;
    }

    String formatRupiah(int jumlah) {
        return "Rp" + String.format(Locale.GERMANY, "%,d", jumlah)
            .replace(',', '.');
    }

    String teksSaldo() {
        return "Saldo pendapatan: " + formatRupiah(saldoPendapatan) + "\n"
            + "Saldo pengeluaran: " + formatRupiah(saldoPengeluaran) + "\n"
            + "Uang sekarang: " + formatRupiah(totalUang);
    }

    void uangMasuk(int jumlah) {
        totalUang += jumlah;
        saldoPendapatan += jumlah;
    }

    void uangKeluar(int jumlah) {
        totalUang -= jumlah;
        saldoPengeluaran += jumlah;
    }

    String warnaHati() {
        if (rasaCinta >= 100) return "merah";
        if (rasaCinta >= 30) return "pink";
        return "putih";
    }

    EditText kotakNama(String isi) {
        EditText e = new EditText(this);
        e.setText(isi);
        e.setTextSize(18);
        layout.addView(e);
        return e;
    }

    void menuPengaturan() {
        bersih();
        teksInfo.setText("Pengaturan\n"
            + "Volume narator: " + volumeNarator + " persen\n"
            + "Kecepatan narator: " + kecepatanNarator + " persen");
        TextView l1 = new TextView(this); l1.setText("Nama karakter pemain");
        layout.addView(l1);
        EditText eKarakter = kotakNama(namaKarakter);
        TextView l2 = new TextView(this); l2.setText("Nama istri");
        layout.addView(l2);
        EditText eIstri = kotakNama(namaIstri);
        TextView l3 = new TextView(this); l3.setText("Nama kucing");
        layout.addView(l3);
        EditText eKucing = kotakNama(namaKucing);
        TextView l4 = new TextView(this); l4.setText("Nama Swalayan");
        layout.addView(l4);
        EditText eSwalayan = kotakNama(namaSwalayan);
        TextView l5 = new TextView(this); l5.setText("Nama Toko Serbaguna");
        layout.addView(l5);
        EditText eSerbaguna = kotakNama(namaSerbaguna);
        TextView l6 = new TextView(this); l6.setText("Nama SPBU");
        layout.addView(l6);
        EditText eSPBU = kotakNama(namaSPBU);
        tombol("Simpan Semua Nama", v -> {
            if (!eKarakter.getText().toString().trim().isEmpty())
                namaKarakter = eKarakter.getText().toString().trim();
            if (!eIstri.getText().toString().trim().isEmpty())
                namaIstri = eIstri.getText().toString().trim();
            if (!eKucing.getText().toString().trim().isEmpty())
                namaKucing = eKucing.getText().toString().trim();
            if (!eSwalayan.getText().toString().trim().isEmpty())
                namaSwalayan = eSwalayan.getText().toString().trim();
            if (!eSerbaguna.getText().toString().trim().isEmpty())
                namaSerbaguna = eSerbaguna.getText().toString().trim();
            if (!eSPBU.getText().toString().trim().isEmpty())
                namaSPBU = eSPBU.getText().toString().trim();
            menuPengaturan();
            bicara("Nama disimpan. Karakter Mas " + namaKarakter
                + ", kucing " + namaKucing + ", swalayan " + namaSwalayan
                + ", toko serbaguna " + namaSerbaguna
                + ", SPBU " + namaSPBU + ".");
        });
        tombol("Volume Narator 30 Persen", v -> aturVolume(30));
        tombol("Volume Narator 60 Persen", v -> aturVolume(60));
        tombol("Volume Narator 90 Persen", v -> aturVolume(90));
        tombol("Volume Narator 120 Persen", v -> aturVolume(120));
        tombol("Volume Narator 150 Persen", v -> aturVolume(150));
        tombol("Kecepatan Narator 25 Persen Paling Lambat", v -> aturKecepatan(25));
        tombol("Kecepatan Narator 50 Persen Sedang", v -> aturKecepatan(50));
        tombol("Kecepatan Narator 100 Persen Lumayan Cepat", v -> aturKecepatan(100));
        tombol("Kecepatan Narator 150 Persen Paling Cepat", v -> aturKecepatan(150));
        tombol("Tes Suara Narator", v -> bicara(
            "Halo Mas " + namaKarakter + ", ini narator OS Ojek Surabaya. "
            + "Volume " + volumeNarator + " persen, kecepatan "
            + kecepatanNarator + " persen."));
        tombol("Kembali", v -> menuRumah());
        bicara("Pengaturan. Di sini bisa ganti nama karakter, istri, kucing, "
            + "swalayan, toko serbaguna, SPBU, volume narator, "
            + "dan kecepatan narator.");
    }

    void aturVolume(int v) {
        volumeNarator = v;
        menuPengaturan();
        bicara("Volume narator " + v + " persen.");
    }

    void aturKecepatan(int v) {
        kecepatanNarator = v;
        menuPengaturan();
        bicara("Kecepatan narator " + v + " persen.");
    }

    void menuTas(Runnable kembali) {
        bersih();
        teksInfo.setText("Tas Ransel\nIsi: " + isiTas.size() + " barang");
        if (isiTas.isEmpty()) {
            tombol("Tas Kosong", v -> bicara(
                "Tas ransel kosong. Beli bekal di warung atau "
                + namaSwalayan + ", atau masak sendiri di dapur."));
        }
        for (String barang : new ArrayList<>(isiTas)) {
            tombol("Makan atau Pakai " + barang, v -> {
                isiTas.remove(barang);
                menuTas(kembali);
                bicara(barang + " dimakan. Kenyang, tenaga penuh. "
                    + "Sisa isi tas " + isiTas.size() + " barang.");
            });
        }
        tombol("Kembali", v -> kembali.run());
        bicara("Tas ransel selalu dibawa Mas " + namaKarakter
            + ". Isinya " + isiTas.size() + " barang"
            + (isiTas.isEmpty() ? "." : ": " + String.join(", ", isiTas) + "."));
    }

    void menuRumah() {
        lokasiSekarang = "Jalan Bumi Arjo";
        bersih();
        teksInfo.setText("Rumah Jalan Bumi Arjo, Joyoboyo\n"
            + teksTanggal() + "\nCuaca: " + cuaca + "\n"
            + (sudahMenikah ? "Ada istri, " + namaIstri + "\n" : "Tinggal sendiri\n")
            + "Kucing: " + namaKucing + (kucingLapar ? " (lapar)" : "") + "\n"
            + teksSaldo());
        tombol("Masuk Kamar Tidur", v -> menuKamar());
        tombol("Masuk Dapur", v -> menuDapur());
        tombol("Masuk Kamar Mandi", v -> menuKamarMandi());
        tombol("Masuk Ruang Televisi", v -> menuRuangTv());
        tombol("Beri Makan Kucing " + namaKucing, v -> beriMakanKucing());
        tombol("Elus Kucing " + namaKucing, v -> bicara(
            "Mengelus " + namaKucing + ". Dia mendengkur, meong meong, senang."));
        if (sudahMenikah) tombol("Ngobrol Sama Istri", v -> bicara(
            namaIstri + " cerita hari ini. Mas " + namaKarakter
            + " cerita penumpang hari ini. Ketawa bareng."));
        tombol("Tas Ransel", v -> menuTas(this::menuRumah));
        tombol("Dengar Status dan Saldo", v -> bicara(
            teksTanggal() + ". Cuaca " + cuaca.toLowerCase()
            + ". Saldo pendapatan " + formatRupiah(saldoPendapatan)
            + ". Saldo pengeluaran " + formatRupiah(saldoPengeluaran)
            + ". Uang sekarang " + formatRupiah(totalUang)
            + ". Bensin " + bensin + " persen."));
        tombol("Pengaturan", v -> menuPengaturan());
        tombol("Pintu Keluar, Keluar Rumah", v -> menuKeluarRumah());
        bicara("Di dalam rumah Jalan Bumi Arjo. " + teksTanggal()
            + ". Cuaca " + cuaca.toLowerCase() + ". "
            + (sudahMenikah ? namaIstri + " menyambut. " : "")
            + "Kucing " + namaKucing
            + (kucingLapar ? " lapar, meong meong. " : " ada di rumah. ")
            + "Ada kamar tidur, dapur, kamar mandi, ruang televisi, "
            + "dan pintu keluar.");
    }

    void beriMakanKucing() {
        if (isiTas.contains("Ikan")) {
            isiTas.remove("Ikan");
            kucingLapar = false;
            menuRumah();
            bicara(namaKucing + " makan ikan dari tas. Meong, senang.");
        } else if (isiTas.contains("Makanan Kucing")) {
            isiTas.remove("Makanan Kucing");
            kucingLapar = false;
            menuRumah();
            bicara(namaKucing + " makan makanan kucing. Meong, kenyang.");
        } else {
            bicara("Tidak ada ikan atau makanan kucing di tas. "
                + "Beli dulu di " + namaSwalayan + ", bagian frozen food.");
        }
    }

    void menuKamar() {
        bersih();
        teksInfo.setText("Kamar Tidur\n"
            + (punyaSpringBed ? "Ada spring bed" : "Ada tempat tidur lipat")
            + ", lemari pakaian" + (punyaAC ? ", AC" : ", kipas angin"));
        tombol("Tidur", v -> {
            hariBerikutnya();
            menuKamar();
            bicara("Tidur nyenyak di "
                + (punyaSpringBed ? "spring bed empuk" : "tempat tidur lipat")
                + (punyaAC ? ", AC dingin" : "")
                + (sudahMenikah ? ", ditemani " + namaIstri : "")
                + ". Bangun pagi. Hari ini " + teksTanggal()
                + ". Cuaca " + cuaca.toLowerCase() + "."
                + (kucingLapar ? " Kucing " + namaKucing + " lapar, meong meong." : ""));
        });
        tombol("Ganti Baju", v -> bicara(
            "Buka lemari, ganti baju yang bersih. Siap berangkat ngojek."));
        tombol("Lihat Lemari Pakaian", v -> bicara(
            "Di lemari ada baju dan celana. Beli yang baru di lantai 2 "
            + namaSwalayan + "."));
        tombol("Keluar Kamar", v -> menuRumah());
        bicara("Di dalam kamar tidur. Di sini ada "
            + (punyaSpringBed ? "spring bed empuk" : "tempat tidur lipat")
            + ", lemari pakaian, " + (punyaAC ? "AC" : "kipas angin")
            + ". Mau tidur, ganti baju, atau keluar kamar?");
    }

    void menuDapur() {
        bersih();
        teksInfo.setText("Dapur\nKompor tungku, wajan satu, spatula satu, "
            + (punyaKulkas2Pintu ? "kulkas dua pintu" : "kulkas satu pintu")
            + ", tempat cuci piring");
        tombol("Memasak", v -> menuMemasak());
        tombol("Buka Kulkas", v -> bicara(
            "Membuka " + (punyaKulkas2Pintu ? "kulkas dua pintu" : "kulkas satu pintu")
            + ". Bahan makanan dari " + namaSwalayan
            + " disimpan di sini. Di tas ada " + isiTas.size() + " barang."));
        tombol("Cuci Piring", v -> bicara(
            "Cuci piring di tempat cuci piring. Bersih."));
        if (sudahMenikah) tombol("Bantu " + namaIstri + " Masak", v -> {
            isiTas.add("Bekal Masakan " + namaIstri);
            bicara(namaIstri + " memasak, Mas membantu. "
                + "Bekal masakan istri masuk tas ransel.");
        });
        tombol("Keluar Dapur", v -> menuRumah());
        bicara("Di dalam dapur. Di sini ada kompor tungku, wajan satu, "
            + "spatula satu, "
            + (punyaKulkas2Pintu ? "kulkas dua pintu" : "kulkas satu pintu")
            + ", dan tempat cuci piring. Mau memasak, buka kulkas, "
            + "cuci piring, atau keluar dapur?");
    }

    void menuMemasak() {
        bersih();
        teksInfo.setText("Memasak di Dapur");
        String[] masakan = {"Nasi Goreng Sendiri", "Mie Goreng Sendiri",
            "Sayur Bening Sendiri", "Ayam Goreng Sendiri",
            "Ikan Goreng Sendiri", "Bekal Masakan Sendiri"};
        for (String m : masakan) {
            tombol("Masak " + m, v -> {
                isiTas.add(m);
                menuDapur();
                bicara("Masak " + m + " pakai kompor tungku. "
                    + "Sudah matang, masuk tas ransel jadi bekal.");
            });
        }
        tombol("Kembali", v -> menuDapur());
        bicara("Mau masak apa? Hasilnya masuk tas ransel.");
    }

    void menuKamarMandi() {
        bersih();
        teksInfo.setText("Kamar Mandi\nBak mandi, gayung, sabun, sampo, "
            + "sikat gigi, pasta gigi, kloset");
        tombol("Mandi", v -> bicara(
            "Mandi pakai gayung, sabunan, sampoan. Segar, wangi."));
        tombol("Gosok Gigi", v -> bicara(
            "Gosok gigi pakai sikat gigi dan pasta gigi. Bersih."));
        tombol("Buang Air Besar", v -> bicara(
            "Buang air besar di kloset. Lega. Jangan lupa disiram."));
        tombol("Keluar Kamar Mandi", v -> menuRumah());
        bicara("Di dalam kamar mandi. Di sini ada bak mandi, gayung, sabun, "
            + "sampo, sikat gigi, pasta gigi, dan kloset. "
            + "Mau mandi, gosok gigi, buang air besar, atau keluar?");
    }

    void menuRuangTv() {
        bersih();
        teksInfo.setText("Ruang Televisi\n"
            + (punyaTvBesar ? "Televisi besar" : "Televisi kecil")
            + ", tikar, kipas angin");
        tombol("Nyalakan Televisi", v -> bicara(
            "Televisi " + (punyaTvBesar ? "besar" : "kecil") + " menyala. "
            + "Berita Surabaya hari ini. " + teksTanggal() + "."));
        tombol("Dengar Informasi Cuaca", v -> bicara(
            "Informasi cuaca dari televisi. Hari ini " + teksTanggal()
            + ", cuaca " + cuaca.toLowerCase() + " di Surabaya."
            + (cuaca.equals("Hujan") ? " Bawa jas hujan, jalanan licin." : "")));
        tombol("Duduk Santai", v -> bicara(
            "Duduk santai di tikar, kipas angin menyala. Adem."));
        if (sudahMenikah) tombol("Nonton Bareng Istri", v -> bicara(
            "Nonton televisi bareng " + namaIstri + ". Ketawa bareng."));
        tombol("Matikan Televisi", v -> bicara("Televisi dimatikan."));
        tombol("Keluar Ruang Televisi", v -> menuRumah());
        bicara("Di ruang televisi. Di sini ada televisi "
            + (punyaTvBesar ? "besar" : "kecil")
            + ", tikar, dan kipas angin. Mau nyalakan televisi, "
            + "dengar informasi cuaca, duduk santai, atau keluar?");
    }

    void menuKeluarRumah() {
        bersih();
        teksInfo.setText("Di Luar Rumah\nDi depan ada garasi\nCuaca: " + cuaca);
        tombol("Masuk Garasi, Ambil Motor", v -> menuGarasi());
        tombol("Masuk Rumah Lagi", v -> menuRumah());
        bicara("Sudah keluar rumah. Tampilan berubah. Di luar rumah, "
            + "cuaca " + cuaca.toLowerCase()
            + ". Di depan ada garasi. Masuk garasi ambil motor, "
            + "atau masuk rumah lagi?");
    }

    void menuGarasi() {
        bersih();
        teksInfo.setText("Garasi\nKendaraan: "
            + String.join(", ", kendaraanDimiliki)
            + "\nDipakai: " + kendaraanDipakai);
        tombol("Ambil Motor Bebek Gigi 4", v -> pakaiKendaraan(
            "Motor Bebek", false, true, 4, 80));
        for (String[] m : daftarMotor) {
            if (kendaraanDimiliki.contains(m[0])) {
                tombol("Ambil " + m[0], v -> pakaiKendaraan(
                    m[0], false, !m[1].equals("Matik"),
                    Integer.parseInt(m[2]), Integer.parseInt(m[3])));
            }
        }
        for (String[] m : daftarMobil) {
            if (kendaraanDimiliki.contains(m[0])) {
                tombol("Ambil " + m[0], v -> pakaiKendaraan(
                    m[0], true, true, 6, Integer.parseInt(m[3])));
            }
        }
        tombol("Keluar Garasi", v -> menuKeluarRumah());
        bicara("Di dalam garasi. Kendaraan di sini: "
            + String.join(", ", kendaraanDimiliki)
            + ". Ambil yang mana? Yang belum dibeli tidak ada di garasi.");
    }

    void pakaiKendaraan(String nama, boolean mobil, boolean manual,
                        int gigiKendaraan, int maks) {
        kendaraanDipakai = nama;
        pakaiMobil = mobil;
        kendaraanManual = manual;
        jumlahGigi = gigiKendaraan;
        kecepatanMaksDipakai = maks;
        menuBerangkat();
        bicara("Ambil " + nama + " di garasi. Sekarang sudah naik "
            + (mobil ? "mobil" : "motor") + ". "
            + (manual ? "Giginya " + gigiKendaraan + ". " : "Matik, tidak pakai gigi. ")
            + "Mau menuju ke mana?");
    }

    void menuBerangkat() {
        bersih();
        teksInfo.setText("Sudah naik " + kendaraanDipakai + "\n"
            + teksTanggal() + "\nCuaca: " + cuaca + "\n"
            + teksSaldo() + "\nMau menuju ke mana?");
        tombol("Menuju Pangkalan Ojek", v -> {
            lokasiSekarang = "Terminal Joyoboyo";
            cariOrderan();
        });
        tombol("Menuju " + namaSwalayan, v -> menuSwalayan());
        tombol("Menuju " + namaSerbaguna, v -> menuSerbaguna());
        tombol("Menuju " + namaSPBU, v -> menuSPBU());
        tombol("Menuju Warung Makan", v -> menuWarung());
        tombol("Menuju Showroom", v -> menuShowroom());
        tombol("Tas Ransel", v -> menuTas(this::menuBerangkat));
        tombol("Turun Motor, Pulang ke Rumah", v -> menuRumah());
        bicara("Sudah naik " + kendaraanDipakai
            + ". Tujuan-tujuannya: pangkalan ojek, " + namaSwalayan + ", "
            + namaSerbaguna + ", " + namaSPBU
            + ", warung makan, showroom. Mau menuju ke mana?");
    }

    void menuBarang(String judul, String[][] barang, Runnable kembali) {
        bersih();
        teksInfo.setText(judul + "\n" + teksSaldo());
        for (String[] b : barang) {
            int harga = Integer.parseInt(b[1]);
            tombol(b[0] + " " + formatRupiah(harga), v -> {
                if (totalUang < harga) {
                    bicara("Uang tidak cukup buat " + b[0]
                        + ". Harganya " + formatRupiah(harga) + ".");
                } else {
                    uangKeluar(harga);
                    isiTas.add(b[0]);
                    menuBarang(judul, barang, kembali);
                    bicara("Beli " + b[0] + ", bayar " + formatRupiah(harga)
                        + ". Masuk tas ransel. Uang sekarang "
                        + formatRupiah(totalUang)
                        + ". Saldo pengeluaran "
                        + formatRupiah(saldoPengeluaran) + ".");
                }
            });
        }
        tombol("Kembali", v -> kembali.run());
        bicara(judul + ". Pilih itemnya satu-satu. Uang sekarang "
            + formatRupiah(totalUang) + ".");
    }

    void menuSwalayan() {
        bersih();
        teksInfo.setText(namaSwalayan + "\nPilih lantai\n" + teksSaldo());
        tombol("Lantai 1", v -> menuSwalayanLantai1());
        tombol("Lantai 2 Baju dan Celana", v -> menuSwalayanLantai2());
        tombol("Tas Ransel", v -> menuTas(this::menuSwalayan));
        tombol("Keluar " + namaSwalayan, v -> menuBerangkat());
        bicara("Masuk " + namaSwalayan + ". Ada lantai 1 dan lantai 2."
            + (sudahMenikah ? " Belanja bareng " + namaIstri + "." : ""));
    }

    void menuSwalayanLantai1() {
        bersih();
        teksInfo.setText(namaSwalayan + " Lantai 1");
        tombol("Bumbu Dapur", v -> menuBarang("Bumbu Dapur", bumbuDapur, this::menuSwalayanLantai1));
        tombol("Sayur Mayur", v -> menuBarang("Sayur Mayur", sayurMayur, this::menuSwalayanLantai1));
        tombol("Frozen Food Ikan Ayam Daging", v -> menuBarang("Frozen Food", frozenFood, this::menuSwalayanLantai1));
        tombol("Peralatan Mandi", v -> menuBarang("Peralatan Mandi", peralatanMandi, this::menuSwalayanLantai1));
        tombol("Minuman dan Es Krim", v -> menuBarang("Minuman dan Es Krim", minumanEsKrim, this::menuSwalayanLantai1));
        tombol("Kembali", v -> menuSwalayan());
        bicara("Lantai 1. Ada bumbu dapur, sayur mayur, frozen food, "
            + "peralatan mandi, minuman dan es krim.");
    }

    void menuSwalayanLantai2() {
        bersih();
        teksInfo.setText(namaSwalayan + " Lantai 2");
        tombol("Baju dan Celana Pria", v -> menuBarang("Pakaian Pria", pakaianPria, this::menuSwalayanLantai2));
        tombol("Baju dan Celana Wanita", v -> menuBarang("Pakaian Wanita", pakaianWanita, this::menuSwalayanLantai2));
        tombol("Kembali", v -> menuSwalayan());
        bicara("Lantai 2. Ada baju dan celana pria, baju dan celana wanita, per item.");
    }

    void menuSerbaguna() {
        bersih();
        teksInfo.setText(namaSerbaguna + "\n" + teksSaldo());
        tombol("Beli Spring Bed Rp1.500.000", v -> beliBarangRumah("spring bed", 1500000));
        tombol("Beli Kulkas 2 Pintu Rp2.500.000", v -> beliBarangRumah("kulkas dua pintu", 2500000));
        tombol("Beli Televisi Besar Rp2.000.000", v -> beliBarangRumah("televisi besar", 2000000));
        tombol("Beli AC Rp3.000.000", v -> beliBarangRumah("AC", 3000000));
        tombol("Beli Kipas Angin Rp300.000", v -> beliBarangRumah("kipas angin", 300000));
        tombol("Beli Jas Hujan Rp50.000", v -> {
            if (totalUang < 50000) bicara("Uang tidak cukup.");
            else {
                uangKeluar(50000);
                isiTas.add("Jas Hujan");
                menuSerbaguna();
                bicara("Beli jas hujan, masuk tas ransel. "
                    + "Berguna waktu cuaca hujan.");
            }
        });
        tombol("Keluar " + namaSerbaguna, v -> menuBerangkat());
        bicara("Masuk " + namaSerbaguna + ". Ada spring bed, kulkas dua pintu, "
            + "televisi besar, AC, kipas angin, jas hujan.");
    }

    void beliBarangRumah(String barang, int harga) {
        boolean sudah = (barang.equals("spring bed") && punyaSpringBed)
            || (barang.equals("kulkas dua pintu") && punyaKulkas2Pintu)
            || (barang.equals("televisi besar") && punyaTvBesar)
            || (barang.equals("AC") && punyaAC);
        if (sudah) {
            bicara("Sudah punya " + barang + " di rumah.");
        } else if (totalUang < harga) {
            bicara("Uang belum cukup. " + barang + " harganya "
                + formatRupiah(harga) + ".");
        } else {
            uangKeluar(harga);
            if (barang.equals("spring bed")) punyaSpringBed = true;
            if (barang.equals("kulkas dua pintu")) punyaKulkas2Pintu = true;
            if (barang.equals("televisi besar")) punyaTvBesar = true;
            if (barang.equals("AC")) punyaAC = true;
            menuSerbaguna();
            bicara(barang + " dibeli dan diantar ke rumah Jalan Bumi Arjo. "
                + "Saldo pengeluaran " + formatRupiah(saldoPengeluaran) + ".");
        }
    }

    void menuSPBU() {
        bersih();
        int hargaFull = pakaiMobil ? 200000 : 30000;
        teksInfo.setText(namaSPBU + "\nBensin: " + bensin + " persen\n"
            + "Per liter Rp10.000, penuh " + formatRupiah(hargaFull)
            + "\n" + teksSaldo());
        tombol("Isi Bensin 1 Liter Rp10.000", v -> {
            if (bensin >= 100) bicara("Bensin sudah penuh.");
            else if (totalUang < 10000) bicara("Uang tidak cukup.");
            else {
                uangKeluar(10000);
                bensin = Math.min(100, bensin + 10);
                menuSPBU();
                bicara("Isi 1 liter. Bensin " + bensin + " persen.");
            }
        });
        tombol("Isi Bensin Penuh", v -> {
            if (bensin >= 100) bicara("Bensin sudah penuh.");
            else if (totalUang < hargaFull) bicara(
                "Uang tidak cukup. Harganya " + formatRupiah(hargaFull) + ".");
            else {
                uangKeluar(hargaFull);
                bensin = 100;
                menuSPBU();
                bicara("Bensin penuh. Uang sekarang "
                    + formatRupiah(totalUang) + ".");
            }
        });
        tombol("Isi Angin Ban", v -> bicara("Ban diisi angin. Jalan enteng."));
        tombol("Ke Toilet " + namaSPBU, v -> bicara(
            "Ke toilet. Bisa mandi dan buang air besar. Lega."));
        tombol("Keluar " + namaSPBU, v -> menuBerangkat());
        bicara("Di " + namaSPBU + ". Bensin " + bensin + " persen.");
    }

    void menuWarung() {
        bersih();
        teksInfo.setText("Warung Makan\nMenu dan minuman lengkap\n" + teksSaldo());
        for (String[] m : menuWarung) {
            int harga = Integer.parseInt(m[1]);
            tombol(m[0] + " " + formatRupiah(harga),
                v -> menuPilihanWarung(m[0], harga));
        }
        tombol("Keluar Warung", v -> menuBerangkat());
        bicara("Di warung makan. Menu dan minumannya lengkap. Mau pesan apa?");
    }

    void menuPilihanWarung(String makanan, int harga) {
        bersih();
        teksInfo.setText(makanan + " " + formatRupiah(harga));
        tombol("Makan di Warung", v -> {
            if (totalUang < harga) bicara("Uang tidak cukup.");
            else {
                uangKeluar(harga);
                menuWarung();
                bicara(makanan + " dimakan di warung. Kenyang.");
            }
        });
        tombol("Bungkus, Masuk Tas Ransel", v -> {
            if (totalUang < harga) bicara("Uang tidak cukup.");
            else {
                uangKeluar(harga);
                isiTas.add(makanan);
                menuWarung();
                bicara(makanan + " dibungkus, masuk tas ransel buat bekal.");
            }
        });
        tombol("Kembali", v -> menuWarung());
        bicara(makanan + ". Makan di warung, atau dibungkus masuk tas ransel?");
    }

    void menuShowroom() {
        bersih();
        teksInfo.setText("Showroom\n" + teksSaldo());
        tombol("Motor", v -> menuDaftarKendaraan("Motor", daftarMotor, false));
        tombol("Mobil", v -> menuDaftarKendaraan("Mobil", daftarMobil, true));
        tombol("Keluar Showroom", v -> menuBerangkat());
        bicara("Masuk showroom. Ada dua pilihan, motor dan mobil. "
            + "Harganya murah. Uang sekarang " + formatRupiah(totalUang) + ".");
    }

    void menuDaftarKendaraan(String judul, String[][] daftar, boolean mobil) {
        bersih();
        teksInfo.setText("Showroom " + judul);
        for (String[] k : daftar) {
            tombol(k[0] + " " + formatRupiah(Integer.parseInt(k[4])),
                v -> menuDetailKendaraan(k, daftar, mobil));
        }
        tombol("Kembali", v -> menuShowroom());
        bicara("Daftar " + judul.toLowerCase()
            + " terkini di Indonesia, plus harganya. Pilih satu.");
    }

    void menuDetailKendaraan(String[] k, String[][] daftar, boolean mobil) {
        int harga = Integer.parseInt(k[4]);
        int hargaJual = harga * 7 / 10;
        boolean punya = kendaraanDimiliki.contains(k[0]);
        bersih();
        teksInfo.setText(k[0] + "\nJenis: " + k[1]
            + (k[2].equals("0") ? "\nMatik" : "\nGigi " + k[2])
            + "\nMaksimal " + k[3] + " km/jam"
            + "\nHarga beli " + formatRupiah(harga)
            + "\nHarga jual " + formatRupiah(hargaJual)
            + (punya ? "\nSudah punya, ada di garasi" : "\nBelum punya")
            + "\n" + teksSaldo());
        tombol("Beli " + k[0], v -> {
            if (punya) bicara("Sudah punya " + k[0] + ", ada di garasi.");
            else if (totalUang < harga) bicara(
                "Uang belum cukup. Harganya " + formatRupiah(harga)
                + ", uang sekarang " + formatRupiah(totalUang) + ".");
            else {
                uangKeluar(harga);
                kendaraanDimiliki.add(k[0]);
                menuDetailKendaraan(k, daftar, mobil);
                bicara("Selamat, " + k[0] + " dibeli. Masuk garasi. "
                    + "Kendaraan lama tetap disimpan. Saldo pengeluaran "
                    + formatRupiah(saldoPengeluaran) + ".");
            }
        });
        tombol("Jual " + k[0], v -> {
            if (!punya) bicara("Belum punya " + k[0] + ", tidak bisa dijual.");
            else {
                kendaraanDimiliki.remove(k[0]);
                uangMasuk(hargaJual);
                if (kendaraanDipakai.equals(k[0])) {
                    kendaraanDipakai = "Motor Bebek";
                    pakaiMobil = false; kendaraanManual = true;
                    jumlahGigi = 4; kecepatanMaksDipakai = 80;
                }
                menuDetailKendaraan(k, daftar, mobil);
                bicara(k[0] + " dijual ke showroom, dapat "
                    + formatRupiah(hargaJual)
                    + ". Saldo pendapatan "
                    + formatRupiah(saldoPendapatan) + ".");
            }
        });
        if (punya) tombol("Pakai " + k[0], v -> pakaiKendaraan(
            k[0], mobil, !k[1].equals("Matik"),
            Integer.parseInt(k[2]), Integer.parseInt(k[3])));
        tombol("Kembali", v -> menuDaftarKendaraan(
            mobil ? "Mobil" : "Motor", daftar, mobil));
        bicara(k[0] + ", " + k[1]
            + (k[2].equals("0") ? ", matik" : ", gigi " + k[2])
            + ", maksimal " + k[3] + " kilometer per jam. Harga beli "
            + formatRupiah(harga) + ". Mau beli atau jual?");
    }

    void cariOrderan() {
        penumpangSpesial = !sudahMenikah && orderSejakSpesial >= 3;
        if (penumpangSpesial) {
            penumpang = wanitaSpesial;
            orderanLuarKota = false;
            String[] t;
            do {
                t = daftarLokasi[acak.nextInt(daftarLokasi.length)];
            } while (t[0].equals(lokasiSekarang));
            tujuan = t[0];
            jarakKm = Integer.parseInt(t[1]);
        } else {
            penumpang = pilih(daftarPenumpang);
            orderanLuarKota = acak.nextInt(10) < 3;
            if (orderanLuarKota) {
                String[] t = tujuanLuarKota[acak.nextInt(tujuanLuarKota.length)];
                tujuan = t[0];
                jarakKm = Integer.parseInt(t[1]);
            } else {
                String[] t;
                do {
                    t = daftarLokasi[acak.nextInt(daftarLokasi.length)];
                } while (t[0].equals(lokasiSekarang));
                tujuan = t[0];
                jarakKm = Integer.parseInt(t[1]);
            }
        }
        tarif = jarakKm * (pakaiMobil ? 5000 : 3000);
        if (orderanLuarKota) tarif += 20000;
        if (cuaca.equals("Hujan")) tarif = tarif * 120 / 100;

        bersih();
        teksInfo.setText("Orderan masuk!\n" + teksTanggal()
            + "\nCuaca: " + cuaca + "\n"
            + (orderanLuarKota ? "ORDERAN LUAR KOTA\n" : "")
            + "Penumpang: " + penumpang + "\n"
            + (penumpangSpesial ? "Hatinya berwarna " + warnaHati() + "\n" : "")
            + "Dari: " + lokasiSekarang + "\nKe: " + tujuan + "\n"
            + "Jarak: " + jarakKm + " kilometer\n"
            + "Tarif: " + formatRupiah(tarif) + "\n"
            + "Bensin: " + bensin + " persen");
        tombol("Terima Orderan", v -> {
            if (bensin < 20) bicara("Bensin tinggal " + bensin
                + " persen. Isi dulu di " + namaSPBU + ".");
            else mulaiMengemudi();
        });
        tombol("Tolak, Cari Lagi", v -> cariOrderan());
        tombol("Ke " + namaSPBU, v -> menuSPBU());
        tombol("Kembali", v -> menuBerangkat());
        bicara("Orderan masuk. Cuaca " + cuaca.toLowerCase() + ". "
            + (cuaca.equals("Hujan") ? "Hujan, ongkos naik. " : "")
            + (orderanLuarKota ? "Ini orderan luar kota. " : "")
            + (penumpangSpesial
                ? "Penumpang perempuan, namanya " + penumpang
                    + ". Ini yang sering order sama Mas " + namaKarakter
                    + " dan sering ngajak ngobrol. Hatinya berwarna "
                    + warnaHati() + ". "
                : "Penumpang " + penumpang + ". ")
            + "Dari " + lokasiSekarang + " ke " + tujuan
            + ". Jarak " + jarakKm + " kilometer. Tarif "
            + formatRupiah(tarif) + ". Terima atau tolak?");
    }

    void ngobrol() {
        if (penumpangSpesial && !sudahMenikah) {
            rasaCinta = Math.min(100, rasaCinta + 5);
            bicara(obrolanCinta[urutanObrolan % obrolanCinta.length]
                + " Hatinya berwarna " + warnaHati() + ".");
            urutanObrolan++;
        } else {
            bicara(penumpang + " bilang, terima kasih ya Mas "
                + namaKarakter + ", jalannya enak.");
        }
    }

    void mulaiMengemudi() {
        sedangMengemudi = true;
        mesinMenyala = false;
        kecepatan = 0; gigi = 0; gasTerkunci = false;
        sisaMeter = jarakKm * 1000;
        urutanJalan = 0; jarakSejakJalan = 0;
        adaRintangan = false; lampuMerah = false; palangKeretaTurun = false;
        jedaKejadian = 20;
        menuKemudi();
        bicara("Penumpang sudah naik. Cuaca " + cuaca.toLowerCase() + ". "
            + (cuaca.equals("Hujan")
                ? (isiTas.contains("Jas Hujan")
                    ? "Pakai jas hujan dari tas. Jalanan licin, hati-hati. "
                    : "Hujan, tidak bawa jas hujan. Jalanan licin, hati-hati. ")
                : "")
            + "Tekan tombol Starter untuk menyalakan " + kendaraanDipakai
            + ", baru tekan Gas. Tujuan " + tujuan
            + ", jarak " + jarakKm + " kilometer."
            + (penumpangSpesial ? " Jangan lupa ngobrol sama " + penumpang + "." : ""));
    }

    void menuKemudi() {
        bersih();
        perbaruiKemudi();
        tombol("Starter", v -> {
            if (mesinMenyala) bicara("Mesin sudah menyala.");
            else {
                mesinMenyala = true;
                perbaruiKemudi();
                bicara("Cekrek, brum brum. Mesin " + kendaraanDipakai
                    + " menyala. Tekan Gas untuk jalan.");
            }
        });
        tombol("Matikan Mesin", v -> {
            mesinMenyala = false;
            kecepatan = 0; gasTerkunci = false; gigi = 0;
            if (tombolKunciGas != null) tombolKunciGas.setText("Kunci Gas");
            perbaruiKemudi();
            bicara("Mesin dimatikan.");
        });
        tombol("Gas", v -> tekanGas());
        tombolKunciGas = new Button(this);
        tombolKunciGas.setText("Kunci Gas");
        tombolKunciGas.setTextSize(18);
        tombolKunciGas.setOnClickListener(v -> kunciGas());
        layout.addView(tombolKunciGas);
        tombol("Rem", v -> {
            kecepatan = 0; gasTerkunci = false; gigi = 0;
            if (tombolKunciGas != null) tombolKunciGas.setText("Kunci Gas");
            perbaruiKemudi();
            bicara("Rem. Kendaraan berhenti."
                + (kendaraanManual ? " Gigi netral." : ""));
        });
        tombolBelokKiri = new Button(this);
        tombolBelokKiri.setText("Belok Kiri");
        tombolBelokKiri.setTextSize(18);
        tombolBelokKiri.setOnClickListener(v -> belok("kiri"));
        layout.addView(tombolBelokKiri);
        tombolBelokKanan = new Button(this);
        tombolBelokKanan.setText("Belok Kanan");
        tombolBelokKanan.setTextSize(18);
        tombolBelokKanan.setOnClickListener(v -> belok("kanan"));
        layout.addView(tombolBelokKanan);
        tombol("Ngobrol Sama Penumpang", v -> ngobrol());
        tombol("Klakson", v -> bicara("Tin tin."));
        tombol("Dengar Sisa Jarak", v -> bicara(
            "Sisa jarak " + sisaMeter + " meter lagi ke " + tujuan
            + ". Kecepatan " + kecepatan + " kilometer per jam"
            + (kendaraanManual ? ", gigi " + gigi : ", matik")
            + ". Bensin " + bensin + " persen. Cuaca "
            + cuaca.toLowerCase() + "."));
    }

    void perbaruiKemudi() {
        if (teksInfo == null) return;
        teksInfo.setText("Mengantar " + penumpang + " ke " + tujuan + "\n"
            + "Cuaca: " + cuaca + "\n"
            + "Mesin: " + (mesinMenyala ? "menyala" : "mati") + "\n"
            + "Sisa jarak: " + sisaMeter + " meter\n"
            + "Kecepatan: " + kecepatan + " km/jam"
            + (kendaraanManual ? "\nGigi: " + gigi + " dari " + jumlahGigi : "\nMatik")
            + "\nBensin: " + bensin + " persen"
            + (gasTerkunci ? "\nGas terkunci" : ""));
    }

    int hitungGigi() {
        if (!kendaraanManual || kecepatan == 0) return 0;
        int perGigi = Math.max(1, kecepatanMaksDipakai / jumlahGigi);
        int g = (kecepatan + perGigi - 1) / perGigi;
        return Math.min(jumlahGigi, Math.max(1, g));
    }

    void tekanGas() {
        if (!mesinMenyala) {
            bicara("Mesin belum menyala. Tekan tombol Starter dulu.");
            return;
        }
        kecepatan = Math.min(kecepatanMaksDipakai, kecepatan + 15);
        int gigiBaru = hitungGigi();
        if (kendaraanManual && gigiBaru != gigi) {
            gigi = gigiBaru;
            perbaruiKemudi();
            bicara("Naik gigi " + gigi + ". Kecepatan " + kecepatan
                + " kilometer per jam.");
        } else {
            perbaruiKemudi();
            bicara("Gas. Kecepatan " + kecepatan + " kilometer per jam"
                + (kendaraanManual ? ", gigi " + gigi : "") + ".");
        }
    }

    void kunciGas() {
        if (!mesinMenyala) {
            bicara("Mesin belum menyala. Tekan tombol Starter dulu.");
            return;
        }
        gasTerkunci = !gasTerkunci;
        if (gasTerkunci && kecepatan == 0) kecepatan = 15;
        gigi = hitungGigi();
        if (tombolKunciGas != null)
            tombolKunciGas.setText(gasTerkunci ? "Lepas Kunci Gas" : "Kunci Gas");
        perbaruiKemudi();
        bicara(gasTerkunci
            ? "Gas terkunci. Kendaraan otomatis berjalan maju. Kecepatan "
                + kecepatan + " kilometer per jam."
            : "Gas tidak terkunci. Kendaraan melambat.");
    }

    void belok(String arah) {
        boolean berhasil = adaRintangan;
        String r = namaRintangan;
        adaRintangan = false;
        jarakRintangan = 0;
        if (berhasil) jedaKejadian = 60;
        perbaruiKemudi();
        bicara(berhasil
            ? "Belok " + arah + ". Berhasil menghindari " + r + ". Aman."
            : "Belok " + arah + ".");
    }

    void jalanTerus() {
        handler.postDelayed(this::jalanTerus, 1000);
        if (!sedangMengemudi) return;

        if (gasTerkunci && kecepatan < kecepatanMaksDipakai) {
            kecepatan = Math.min(kecepatanMaksDipakai, kecepatan + 5);
            int gigiBaru = hitungGigi();
            if (kendaraanManual && gigiBaru != gigi) {
                gigi = gigiBaru;
                bicara("Naik gigi " + gigi + ". Kecepatan " + kecepatan
                    + " kilometer per jam.");
            }
        }
        if (!gasTerkunci && kecepatan > 0) {
            kecepatan = Math.max(0, kecepatan - 2);
            gigi = hitungGigi();
        }

        if (kecepatan > 0) {
            int meterPerDetik = Math.max(1, kecepatan * 1000 / 3600);
            int potongan = orderanLuarKota
                ? 250 * Math.max(1, kecepatan / 50)
                : 2 * meterPerDetik;
            sisaMeter -= potongan;

            jarakSejakJalan += potongan;
            int jedaSebutJalan = orderanLuarKota ? 5000 : 500;
            if (jarakSejakJalan >= jedaSebutJalan && sisaMeter > 0) {
                jarakSejakJalan = 0;
                String namaJalan = orderanLuarKota
                    ? daftarJalanLuarKota[urutanJalan % daftarJalanLuarKota.length]
                    : daftarJalan[urutanJalan % daftarJalan.length];
                urutanJalan++;
                bicara("Sekarang lewat " + namaJalan
                    + ". Sisa jarak " + sisaMeter + " meter lagi.");
            }

            if (acak.nextInt(10) == 0 && bensin > 0) bensin--;
            if (bensin <= 0) {
                sedangMengemudi = false;
                mesinMenyala = false;
                kecepatan = 0; gasTerkunci = false; gigi = 0;
                menuSPBU();
                bicara("Bensin habis. Kendaraan mogok. Dorong ke "
                    + namaSPBU + ".");
                return;
            }

            if (adaRintangan) {
                jarakRintangan -= meterPerDetik;
                if (jarakRintangan <= 150 && !sudahDiingatkan150) {
                    sudahDiingatkan150 = true;
                    bicara("150 meter lagi ada " + namaRintangan
                        + ". Siap-siap belok kiri atau belok kanan.");
                }
                if (jarakRintangan <= 0) {
                    adaRintangan = false;
                    kecepatan = 0; gasTerkunci = false; gigi = 0;
                    jedaKejadian = 60;
                    if (tombolKunciGas != null) tombolKunciGas.setText("Kunci Gas");
                    perbaruiKemudi();
                    bicara("Aduh, menabrak " + namaRintangan
                        + ". Kendaraan berhenti. Tekan Gas untuk jalan lagi.");
                    return;
                }
            }

            if (jedaKejadian > 0) jedaKejadian--;
            int kejadian = acak.nextInt(60);
            if (jedaKejadian == 0 && sisaMeter > 1000) {
                if (kejadian == 0 && !adaRintangan) {
                    adaRintangan = true;
                    namaRintangan = pilih(rintangan);
                    jarakRintangan = 300;
                    sudahDiingatkan150 = false;
                    jedaKejadian = 60;
                    bicara("Hati-hati, 300 meter di depan ada " + namaRintangan
                        + ". Masih jauh, santai saja. Nanti belok.");
                    if (tombolBelokKiri != null) {
                        tombolBelokKiri.requestFocus();
                        tombolBelokKiri.performAccessibilityAction(
                            AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS, null);
                    }
                } else if (kejadian == 1 && !lampuMerah) {
                    lampuMerah = true;
                    jedaKejadian = 60;
                    bicara("Di depan ada lampu merah, masih jauh. Siap-siap rem.");
                    handler.postDelayed(() -> {
                        lampuMerah = false;
                        if (sedangMengemudi) bicara("Lampu hijau. Silakan jalan.");
                    }, 6000);
                } else if (kejadian == 2 && !palangKeretaTurun) {
                    palangKeretaTurun = true;
                    jedaKejadian = 60;
                    bicara("Di depan ada rel kereta api. Palang pintu turun, "
                        + "bel berbunyi, kereta mau lewat. Berhenti, tunggu.");
                    handler.postDelayed(() -> {
                        palangKeretaTurun = false;
                        if (sedangMengemudi) bicara(
                            "Kereta sudah lewat. Palang pintu naik. Silakan jalan.");
                    }, 8000);
                } else if (kejadian == 3) {
                    cuaca = pilih(daftarCuaca);
                    jedaKejadian = 60;
                    bicara("Cuaca berubah jadi " + cuaca.toLowerCase() + "."
                        + (cuaca.equals("Hujan") ? " Jalanan licin, hati-hati." : ""));
                }
            }
        }

        perbaruiKemudi();
        if (sisaMeter <= 0) sampaiTujuan();
    }

    void sampaiTujuan() {
        sedangMengemudi = false;
        mesinMenyala = false;
        kecepatan = 0; gasTerkunci = false; gigi = 0;
        uangMasuk(tarif);
        totalOrderan++;
        lokasiSekarang = tujuan;
        if (acak.nextInt(3) == 0) kucingLapar = true;

        if (penumpangSpesial && !sudahMenikah) {
            rasaCinta = Math.min(100, rasaCinta + 15);
            orderSejakSpesial = 0;
        } else {
            orderSejakSpesial++;
        }

        if (penumpangSpesial && !sudahMenikah && warnaHati().equals("merah")) {
            bersih();
            teksInfo.setText("Sampai di " + tujuan + "\n"
                + penumpang + " turun, bayar " + formatRupiah(tarif)
                + "\nHatinya berwarna merah\n" + teksSaldo());
            tombol("Mau, Menikah Sama " + penumpang, v -> {
                sudahMenikah = true;
                namaIstri = penumpang;
                penumpangSpesial = false;
                menuRumah();
                bicara("Selamat, Mas " + namaKarakter + " menikah sama "
                    + namaIstri + ". Sekarang " + namaIstri
                    + " tinggal di rumah Jalan Bumi Arjo, sama kucing "
                    + namaKucing + ".");
            });
            tombol("Tidak Dulu", v -> {
                rasaCinta = 70;
                penumpangSpesial = false;
                menuBerangkat();
                bicara("Mas " + namaKarakter + " bilang tidak dulu. "
                    + "Hatinya kembali berwarna pink. "
                    + penumpang + " masih mau order lagi.");
            });
            bicara("Sampai di " + tujuan + ". " + penumpang
                + " turun dan membayar " + formatRupiah(tarif)
                + ". Tapi dia tidak langsung pergi. Hatinya sudah "
                + "berwarna merah. Dia yang sering order sama kamu dan "
                + "sering ngajak ngobrol, sekarang jatuh cinta dan "
                + "ingin mengajak menikah. Mau menikah atau tidak?");
            return;
        }

        bersih();
        teksInfo.setText("Sampai di " + tujuan + "\n"
            + "Penumpang " + penumpang + " turun\n"
            + "Bayar: " + formatRupiah(tarif) + "\n"
            + (penumpangSpesial ? "Hatinya berwarna " + warnaHati() + "\n" : "")
            + teksSaldo());
        tombol("Cari Orderan di " + lokasiSekarang, v -> cariOrderan());
        tombol("Tas Ransel", v -> menuTas(this::menuBerangkat));
        tombol("Pulang ke Rumah", v -> menuRumah());
        tombol("Kembali", v -> menuBerangkat());
        bicara("Sampai di " + tujuan + ". Penumpang " + penumpang
            + " turun dan membayar " + formatRupiah(tarif)
            + ". Saldo pendapatan " + formatRupiah(saldoPendapatan)
            + ". Saldo pengeluaran " + formatRupiah(saldoPengeluaran)
            + ". Uang sekarang " + formatRupiah(totalUang)
            + (penumpangSpesial
                ? ". Hati " + penumpang + " sekarang berwarna "
                    + warnaHati() + "."
                : "."));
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