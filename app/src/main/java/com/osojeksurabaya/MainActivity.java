package com.osojeksurabaya;

import android.app.Activity;
import android.content.SharedPreferences;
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
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends Activity implements TextToSpeech.OnInitListener {

    LinearLayout layout;
    TextView teksInfo;
    TextToSpeech tts;
    boolean ttsSiap = false;
    boolean aplikasiAktif = true;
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

    String[] namaHari = {"Senin","Selasa","Rabu","Kamis","Jumat","Sabtu","Minggu"};
    String[] namaBulan = {"Januari","Februari","Maret","April","Mei","Juni",
        "Juli","Agustus","September","Oktober","November","Desember"};
    int[] hariPerBulan = {31,28,31,30,31,30,31,31,30,31,30,31};
    int indeksHari = 0, tanggal = 1, bulan = 0, tahun = 2030;
    int jam = 5, menit = 0;
    String[] daftarCuaca = {"Panas","Mendung","Hujan"};
    String cuaca = "Panas";
    int stamina = 100, lapar = 100, kondisiKendaraan = 100;

    String[][] daftarLokasi = {
        {"Terminal Joyoboyo","1"},{"Stasiun Wonokromo","2"},
        {"Kebun Binatang Surabaya","2"},{"Royal Plaza","3"},
        {"RSAL Dr Ramelan","3"},{"Masjid Al Akbar","5"},
        {"Terminal Bungurasih","7"},{"Bandara Juanda","15"},
        {"Stasiun Gubeng","7"},{"Stasiun Pasar Turi","8"},
        {"Stasiun Surabaya Kota","9"},{"Pelabuhan Tanjung Perak","12"},
        {"Jembatan Suramadu","14"},{"Kenjeran Park","13"},
        {"Pantai Kenjeran","14"},{"Tunjungan Plaza","6"},
        {"Plaza Surabaya","6"},{"Galaxy Mall","11"},
        {"Pakuwon Mall","13"},{"Ciputra World","10"},
        {"Grand City Mall","8"},{"Pasar Atom","9"},
        {"ITC Surabaya","9"},{"WTC Surabaya","7"},
        {"Surabaya Town Square","5"},{"Marvell City","4"},
        {"City of Tomorrow","6"},{"Trans Icon Mall","5"},
        {"Lenmarc Mall","11"},{"East Coast Center","13"},
        {"Pasar Turi","8"},{"Pasar Wonokromo","2"},
        {"Pasar Keputran","4"},{"Pasar Genteng","7"},
        {"Pasar Blauran","7"},{"Pasar Pabean","10"},
        {"Pasar Kapasan","9"},{"Pasar Krukah","4"},
        {"Pasar Pucang","6"},{"Pasar Manyar","8"},
        {"Pasar Soponyono","3"},{"Pasar Pegirian","11"},
        {"Pasar Dupak","9"},{"Pasar Kembang","7"},
        {"Pasar Simo","8"},{"Pasar Tandes","11"},
        {"Pasar Balongsari","12"},{"Pasar Sememi","13"},
        {"Pasar Lakarsantri","14"},{"Pasar Wiyung","9"},
        {"RSUD Dr Soetomo","6"},{"RSUD Dr Mohamad Soewandhie","10"},
        {"RS Bhayangkara Surabaya","5"},{"RS Islam Surabaya","5"},
        {"RS Premier Surabaya","9"},{"RS Siloam Surabaya","8"},
        {"RS Husada Utama","7"},{"RS Adi Husada Undaan","8"},
        {"RS Mitra Keluarga Waru","8"},{"RS Bunda Surabaya","5"},
        {"RSAL Tanjung Perak","12"},{"RS Jiwa Menur","8"},
        {"Universitas Airlangga Kampus A","6"},
        {"Universitas Airlangga Kampus B","7"},
        {"Universitas Airlangga Kampus C","10"},
        {"ITS Sukolilo","11"},{"Universitas Negeri Surabaya Lidah","12"},
        {"Universitas Negeri Surabaya Ketintang","4"},
        {"UIN Sunan Ampel","5"},{"Universitas Surabaya","10"},
        {"Universitas Kristen Petra","6"},{"Universitas Ciputra","13"},
        {"Universitas Wijaya Kusuma","10"},{"Universitas Narotama","9"},
        {"Universitas 17 Agustus 1945","11"},
        {"Universitas Dr Soetomo","9"},{"Universitas Muhammadiyah Surabaya","11"},
        {"Politeknik Elektronika Negeri Surabaya","11"},
        {"Politeknik Perkapalan Negeri Surabaya","11"},
        {"Akademi Angkatan Laut","12"},{"STIESIA Surabaya","9"},
        {"Universitas PGRI Adi Buana","4"},
        {"SMA Negeri 1 Surabaya","7"},{"SMA Negeri 2 Surabaya","5"},
        {"SMA Negeri 5 Surabaya","5"},{"SMA Negeri 6 Surabaya","6"},
        {"SMA Negeri 9 Surabaya","5"},{"SMA Negeri 15 Surabaya","7"},
        {"SMK Negeri 1 Surabaya","7"},{"SMK Negeri 2 Surabaya","7"},
        {"SMK Negeri 5 Surabaya","9"},{"SMK Negeri 6 Surabaya","6"},
        {"SMP Negeri 1 Surabaya","7"},{"SMP Negeri 3 Surabaya","6"},
        {"SMP Negeri 12 Surabaya","8"},{"SMP Negeri 19 Surabaya","4"},
        {"SMP Negeri 22 Surabaya","5"},{"Alun Alun Surabaya","6"},
        {"Taman Bungkul","3"},{"Taman Prestasi","7"},
        {"Taman Flora","7"},{"Taman Mundu","8"},
        {"Taman Pelangi","5"},{"Taman Apsari","6"},
        {"Monumen Kapal Selam","7"},{"Monumen Tugu Pahlawan","8"},
        {"Museum Sepuluh Nopember","8"},{"Museum House of Sampoerna","10"},
        {"Kampung Lawas Maspion","10"},{"Kampung Arab Ampel","11"},
        {"Masjid Ampel","11"},{"Masjid Cheng Ho","8"},
        {"Masjid Al Falah","3"},{"Masjid Mujahidin","4"},
        {"Gereja Kathedral Surabaya","7"},{"Klenteng Sanggar Agung","14"},
        {"Pura Agung Jagat Karana","11"},{"Vihara Buddhayana","6"},
        {"Jalan Tunjungan","6"},{"Jalan Darmo","3"},
        {"Jalan Ahmad Yani","4"},{"Jalan Mayjen Sungkono","6"},
        {"Jalan HR Muhammad","9"},{"Jalan Raya Gubeng","7"},
        {"Jalan Pemuda","7"},{"Jalan Basuki Rahmat","6"},
        {"Jalan Diponegoro","4"},{"Jalan Raya Mastrip","8"},
        {"Jalan Raya Wiyung","9"},{"Jalan Raya Menganti","11"},
        {"Jalan Raya Lakarsantri","14"},{"Jalan Kenjeran","11"},
        {"Jalan Perak Barat","11"},{"Jalan Perak Timur","12"},
        {"Jalan Rajawali","10"},{"Jalan Kembang Jepun","9"},
        {"Jalan Kapasan","9"},{"Jalan Undaan","8"},
        {"Kawasan Rungkut Industri","10"},{"Kawasan SIER Rungkut","10"},
        {"Kawasan Margomulyo","12"},{"Kawasan Tandes","11"},
        {"Kawasan Benowo","14"},{"Kawasan Pakal","15"},
        {"Kawasan Sambikerep","13"},{"Kawasan Citraland","13"},
        {"Kawasan Pakuwon Indah","13"},{"Kawasan Graha Famili","11"},
        {"Kawasan Darmo Permai","10"},{"Kawasan Dukuh Kupang","7"},
        {"Kawasan Kupang Indah","8"},{"Kawasan Gayungan","6"},
        {"Kawasan Ketintang","4"},{"Kawasan Pagesangan","5"},
        {"Kawasan Jambangan","5"},{"Kawasan Karang Pilang","7"},
        {"Kawasan Waru Gunung","8"},{"Kawasan Kedurus","7"},
        {"Kawasan Kebraon","8"},{"Kawasan Gunung Anyar","9"},
        {"Kawasan Medokan Ayu","10"},{"Kawasan Wonorejo","11"},
        {"Kawasan Keputih","11"},{"Kawasan Sukolilo","11"},
        {"Kawasan Mulyorejo","10"},{"Kawasan Tambaksari","10"},
        {"Kawasan Simokerto","9"},{"Kawasan Bubutan","8"},
        {"Kawasan Krembangan","10"},{"Kawasan Pabean Cantian","11"},
        {"Kawasan Semampir","12"},{"Kawasan Bulak","14"},
        {"Kawasan Asemrowo","11"},{"Kawasan Sukomanunggal","10"},
        {"Kawasan Sawahan","7"},{"Kawasan Tegalsari","6"},
        {"Kawasan Genteng","7"},{"Kawasan Gubeng","7"},
        {"Kawasan Wonokromo","2"},{"Kawasan Dukuh Pakis","6"},
        {"Kawasan Wiyung","9"},{"Kawasan Lakarsantri","14"}
    };

    String[][] tujuanLuarKota = {
        {"Terminal Larangan Sidoarjo","25"},{"Terminal Bunder Gresik","22"},
        {"Terminal Kertajaya Mojokerto","45"},
        {"Terminal Bayuangga Probolinggo","95"},
        {"Terminal Arjosari Malang","85"},{"Terminal Landungsari Malang","90"},
        {"Terminal Batu","100"},{"Terminal Kepuhsari Jombang","65"},
        {"Terminal Anjuk Ladang Nganjuk","115"},
        {"Terminal Purboyo Madiun","165"},{"Terminal Seloaji Ponorogo","190"},
        {"Terminal Gayatri Tulungagung","150"},
        {"Terminal Patria Blitar","160"},{"Terminal Tamanan Kediri","125"},
        {"Terminal Rajekwesi Bojonegoro","110"},
        {"Terminal Kertonegoro Ngawi","180"},
        {"Terminal Maospati Magetan","170"},
        {"Terminal Surodakan Trenggalek","170"},
        {"Terminal Tawang Alun Jember","200"},
        {"Terminal Minak Koncar Lumajang","150"},
        {"Terminal Bangkalan Madura","40"},
        {"Terminal Sri Tanjung Banyuwangi","280"}
    };

    String[] ruteDipakai = {"Jalan Joyoboyo","Jalan Darmo","Jalan Basuki Rahmat"};
    String persimpangan = "";
    String arahBenar = "";
    boolean sudahPersimpangan = false;

    String[] daftarPenumpang = {"Budi","Sari","Agus","Rina","Dewi",
        "Joko","Ani","Rudi","Maya","Eko"};
    String[] namaWanita = {"Putri","Ayu","Intan","Nabila","Sinta",
        "Rahma","Diah","Laras","Wulan","Fitri"};
    String[] jenisPenumpangDaftar = {"Anak Sekolah","Mahasiswa",
        "Orang Kantoran Buru-Buru","Ibu-Ibu Bawa Belanjaan","Orang Tua",
        "Turis","Penumpang Biasa","Penumpang Biasa"};
    String jenisPenumpang = "Penumpang Biasa";
    String[] rintangan = {"mobil mogok","pohon tumbang","gerobak bakso",
        "truk parkir","jalan berlubang besar","kucing menyeberang",
        "becak berhenti","tumpukan pasir"};
    String[] obrolanCinta = {
        "Dia tersenyum. Katanya, enak ya diantar sama Mas, jalannya halus.",
        "Dia cerita tentang pekerjaannya. Mas mendengarkan sambil nyetir.",
        "Dia tertawa dengar cerita Mas. Suasananya jadi akrab.",
        "Dia bilang, kalau order lagi, maunya sama Mas saja.",
        "Dia tanya, Mas tinggal di mana. Mas jawab, di Jalan Bumi Arjo.",
        "Dia diam sebentar, lalu bilang, Mas orangnya sabar ya."};
    int urutanObrolan = 0;

    String[][] bumbuDapur = {
        {"Bawang Merah","8000"},{"Bawang Putih","7000"},{"Cabai","10000"},
        {"Garam","3000"},{"Gula","15000"},{"Merica","5000"},
        {"Ketumbar","4000"},{"Kunyit","3000"},{"Jahe","5000"},
        {"Lengkuas","3000"},{"Serai","2000"},{"Daun Salam","2000"},
        {"Kecap","12000"},{"Saus","10000"},{"Minyak Goreng","20000"},
        {"Tepung","12000"},{"Beras 5 Kilo","60000"},{"Kopi Bubuk","15000"},
        {"Teh Celup","8000"}};
    String[][] sayurMayur = {
        {"Kangkung","3000"},{"Bayam","3000"},{"Sawi","4000"},
        {"Wortel","6000"},{"Kentang","10000"},{"Tomat","6000"},
        {"Terong","5000"},{"Kacang Panjang","5000"},{"Buncis","6000"},
        {"Kubis","5000"},{"Brokoli","12000"},{"Jagung","5000"},
        {"Labu","7000"},{"Timun","4000"}};
    String[][] frozenFood = {
        {"Ikan","25000"},{"Ayam","35000"},{"Daging Sapi","90000"},
        {"Daging Kambing","80000"},{"Udang","60000"},{"Cumi","55000"},
        {"Bakso","20000"},{"Sosis","25000"},{"Nugget","30000"},
        {"Makanan Kucing","15000"}};
    String[][] peralatanMandi = {
        {"Sabun","5000"},{"Sampo","15000"},{"Pasta Gigi","10000"},
        {"Sikat Gigi","5000"},{"Handuk","30000"},{"Sabun Cuci Muka","18000"},
        {"Deodoran","20000"},{"Tisu","8000"}};
    String[][] minumanEsKrim = {
        {"Air Mineral","5000"},{"Teh Botol","6000"},{"Kopi Kaleng","8000"},
        {"Susu","7000"},{"Jus","10000"},{"Soda","7000"},{"Es Teh","5000"},
        {"Es Krim Coklat","10000"},{"Es Krim Vanila","10000"},
        {"Es Krim Stroberi","10000"}};
    // nama, harga, model dan warna
    String[][] pakaianPria = {
        {"Kemeja Pria Biru Muda","80000","kemeja lengan panjang warna biru muda, kancing putih, kantong dada kiri"},
        {"Kemeja Pria Putih","80000","kemeja lengan panjang warna putih, kancing hitam"},
        {"Kemeja Pria Hijau Kotak","75000","kemeja lengan pendek warna hijau daun motif kotak-kotak"},
        {"Kaos Pria Hitam Motor","50000","kaos lengan pendek warna hitam gambar motor besar"},
        {"Kaos Pria Merah Surabaya","50000","kaos lengan pendek warna merah tulisan Surabaya"},
        {"Kaos Pria Abu-Abu Panjang","55000","kaos lengan panjang warna abu-abu polos"},
        {"Jaket Pria Coklat","120000","jaket warna coklat tua resleting depan ada tudung"},
        {"Jaket Pria Hitam","120000","jaket warna hitam resleting depan kantong kiri kanan"},
        {"Hoodie Pria Biru Tua","110000","hoodie warna biru tua kantong depan tudung kepala"},
        {"Celana Panjang Pria Hitam","90000","celana panjang kain warna hitam"},
        {"Celana Panjang Pria Coklat","90000","celana panjang kain warna coklat muda"},
        {"Celana Pendek Pria Abu-Abu","60000","celana pendek selutut warna abu-abu kantong cargo"},
        {"Celana Pendek Pria Hitam","60000","celana pendek warna hitam"},
        {"Celana Jeans Pria Biru Tua","130000","celana jeans panjang warna biru tua jahitan kuning"},
        {"Celana Jeans Pria Hitam","130000","celana jeans panjang warna hitam"},
        {"Sarung Hijau Hitam","70000","sarung kotak-kotak hijau dan hitam"},
        {"Sarung Biru Putih","70000","sarung kotak-kotak biru dan putih"},
        {"Peci Hitam","40000","peci hitam beludru"},
        {"Topi Merah","45000","topi warna merah"},
        {"Sepatu Kets Pria Hitam","150000","sepatu kets warna hitam sol putih"},
        {"Sepatu Kets Pria Putih","150000","sepatu kets warna putih garis biru di samping"},
        {"Sepatu Kulit Pria Coklat","200000","sepatu kulit warna coklat tua tali coklat"},
        {"Sepatu Pantofel Pria Hitam","180000","sepatu pantofel warna hitam mengkilap"},
        {"Sandal Jepit Pria Biru","30000","sandal jepit warna biru"},
        {"Sandal Gunung Pria Hitam","90000","sandal gunung warna hitam tali pengikat"}};
    String[][] pakaianWanita = {
        {"Blouse Wanita Putih","80000","blouse lengan panjang warna putih pita kecil di leher"},
        {"Blouse Wanita Pink","80000","blouse lengan panjang warna pink kancing depan"},
        {"Kaos Wanita Pink Bunga","50000","kaos lengan pendek warna pink gambar bunga"},
        {"Kaos Wanita Kuning Kupu","50000","kaos lengan pendek warna kuning gambar kupu-kupu"},
        {"Kaos Wanita Ungu Panjang","55000","kaos lengan panjang warna ungu muda polos"},
        {"Gamis Hijau","150000","gamis panjang warna hijau daun lengan panjang"},
        {"Gamis Biru Tua Bunga","150000","gamis panjang warna biru tua motif bunga kecil"},
        {"Daster Batik Ungu","60000","daster batik warna ungu kancing depan"},
        {"Daster Pink Polkadot","60000","daster warna merah muda motif polkadot"},
        {"Rok Coklat Muda","80000","rok panjang warna coklat muda lipit-lipit"},
        {"Rok Hitam","80000","rok panjang warna hitam"},
        {"Celana Panjang Wanita Krem","90000","celana panjang kain warna krem"},
        {"Celana Panjang Wanita Hitam","90000","celana panjang kain warna hitam"},
        {"Celana Jeans Wanita Biru Muda","130000","celana jeans panjang warna biru muda"},
        {"Celana Jeans Wanita Putih","130000","celana jeans panjang warna putih"},
        {"Hijab Pink Lembut","50000","hijab segi empat warna pink lembut"},
        {"Hijab Coklat Susu","50000","hijab segi empat warna coklat susu"},
        {"Hijab Instan Hitam","55000","hijab instan warna hitam"},
        {"Kerudung Putih","45000","kerudung warna putih"},
        {"Sepatu Kets Wanita Putih Pink","150000","sepatu kets warna putih garis pink di samping"},
        {"Sepatu Flat Wanita Krem","120000","sepatu flat warna krem pita kecil di depan"},
        {"Sepatu Hak Wanita Hitam","140000","sepatu hak rendah warna hitam"},
        {"Sandal Wanita Pink","70000","sandal wanita warna pink bunga kecil di atasnya"},
        {"Sandal Jepit Wanita Ungu","30000","sandal jepit warna ungu"}};
    String[][] menuWarung = {
        {"Nasi Rawon","20000"},{"Soto Lamongan","15000"},
        {"Pecel Madiun","12000"},{"Rujak Cingur","18000"},
        {"Tahu Tek","13000"},{"Lontong Balap","12000"},
        {"Sate Madura","20000"},{"Nasi Campur","15000"},
        {"Ayam Goreng","18000"},{"Lele Goreng","15000"},
        {"Mie Goreng","13000"},{"Nasi Goreng","15000"},
        {"Es Teh","5000"},{"Es Jeruk","6000"},{"Es Degan","10000"},
        {"Kopi","5000"},{"Susu Hangat","7000"},{"Teh Hangat","4000"},
        {"Jeruk Hangat","5000"}};
    String[][] daftarMotor = {
        {"Honda BeAT","Matik","0","90","1000000"},
        {"Honda Scoopy","Matik","0","90","1200000"},
        {"Honda Vario 160","Matik","0","110","1800000"},
        {"Honda PCX 160","Matik","0","115","2200000"},
        {"Yamaha NMAX","Matik","0","115","2200000"},
        {"Yamaha Aerox","Matik","0","115","2000000"},
        {"Honda Supra X","Bebek","4","100","1200000"},
        {"Honda Revo","Bebek","4","90","900000"},
        {"Yamaha Jupiter Z1","Bebek","4","100","1100000"},
        {"Yamaha Vixion","Kopling","5","130","2500000"},
        {"Honda CBR150R","Kopling","5","140","3500000"},
        {"Yamaha R15","Kopling","5","140","3500000"},
        {"Honda CRF150L","Kopling","5","120","3000000"},
        {"Kawasaki KLX","Kopling","5","120","3000000"}};
    String[][] daftarMobil = {
        {"Daihatsu Ayla","Mobil","6","160","8000000"},
        {"Toyota Agya","Mobil","6","160","8500000"},
        {"Honda Brio","Mobil","6","170","10000000"},
        {"Daihatsu Sigra","Mobil","6","160","9000000"},
        {"Toyota Calya","Mobil","6","160","9500000"},
        {"Toyota Avanza","Mobil","6","180","15000000"},
        {"Daihatsu Xenia","Mobil","6","180","14000000"},
        {"Suzuki Ertiga","Mobil","6","180","15000000"},
        {"Toyota Rush","Mobil","6","190","18000000"},
        {"Daihatsu Terios","Mobil","6","190","17000000"},
        {"Toyota Innova","Mobil","6","200","22000000"},
        {"Toyota Fortuner","Mobil","6","220","30000000"},
        {"Mitsubishi Pajero Sport","Mobil","6","220","30000000"}};

    String lokasiSekarang = "Jalan Bumi Arjo";
    String kendaraanDipakai = "Motor Bebek";
    boolean pakaiMobil = false, kendaraanManual = true;
    int jumlahGigi = 4, kecepatanMaksDipakai = 80;
    HashSet<String> kendaraanDimiliki = new HashSet<>();

    String penumpang = "", tujuan = "";
    int jarakKm = 0, tarif = 0;
    boolean orderanLuarKota = false;
    int totalUang = 1000000, saldoPendapatan = 0, saldoPengeluaran = 0;
    int totalOrderan = 0, bensin = 100;

    ArrayList<String> isiTas = new ArrayList<>();
    ArrayList<String> isiKulkas = new ArrayList<>();
    ArrayList<String> isiRakBumbu = new ArrayList<>();
    ArrayList<String> isiLemari = new ArrayList<>();
    ArrayList<String> mejaMakan = new ArrayList<>();
    String bajuDipakai = "kaos biasa", celanaDipakai = "celana biasa";
    String sepatuDipakai = "sandal biasa";
    boolean kucingLapar = false;

    String wanitaSpesial = "";
    boolean penumpangSpesial = false;
    int orderSejakSpesial = 3, rasaCinta = 0;
    boolean sudahMenikah = false;
    boolean punyaSpringBed = false, punyaKulkas2Pintu = false;
    boolean punyaTvBesar = false, punyaAC = false;

    boolean sedangMengemudi = false, mesinMenyala = false;
    int kecepatan = 0, gigi = 0;
    boolean gasTerkunci = false;
    int sisaMeter = 0, urutanJalan = 0, jarakSejakJalan = 0, hitungDetik = 0;
    boolean jasHujanDipakai = false, lampuMenyala = false;
    boolean sudahDiingatkanLampu = false, sudahDiingatkanHujan = false;
    Button tombolKunciGas, tombolBelokKiri, tombolBelokKanan;
    Button tombolJasHujan, tombolLampu;

    int jedaKejadian = 0;
    boolean adaRintangan = false;
    String namaRintangan = "";
    int jarakRintangan = 0;
    boolean sudahDiingatkan150 = false;
    boolean lampuMerah = false;
    int detikLampuMerah = 0;
    boolean palangKeretaTurun = false;
    boolean sedangTilang = false;

    String masakanDipilih = "";
    String[] tahapMasak = new String[0];
    int urutanTahap = 0;

    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        tts = new TextToSpeech(this, this);
        wanitaSpesial = pilih(namaWanita);
        kendaraanDimiliki.add("Motor Bebek");
        cuaca = pilih(daftarCuaca);
        muatProfileOtomatis();
        ScrollView scroll = new ScrollView(this);
        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40,40,40,40);
        scroll.addView(layout);
        setContentView(scroll);
        menuRumah();
        handler.postDelayed(this::jalanTerus, 1000);
    }

    @Override public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            tts.setLanguage(new Locale("id","ID"));
            ttsSiap = true;
            bicara("Selamat datang di OS Ojek Surabaya, Mas " + namaKarakter
                + ". Hari ini " + teksTanggal() + ". " + teksJam()
                + ". Cuaca " + cuaca.toLowerCase() + ". Uang sekarang "
                + formatRupiah(totalUang) + ". Stamina " + stamina
                + ", lapar " + lapar + ". Kakak di rumah Jalan Bumi Arjo. "
                + "Ada kucing " + namaKucing
                + ". Keluar rumah, ambil motor di garasi, lalu berangkat.");
        }
    }

    @Override protected void onPause() {
        super.onPause(); aplikasiAktif = false;
        if (tts != null) tts.stop(); simpanProfile();
    }
    @Override protected void onResume() {
        super.onResume(); aplikasiAktif = true;
    }
    @Override public void onBackPressed() { menuKeluarGame(); }

    void menuKeluarGame() {
        bersih();
        teksInfo.setText("Keluar dari game?\nJika kamu keluar dari game, "
            + "profile akan tersimpan otomatis.");
        tombol("Keluar", v -> { simpanProfile();
            bicara("Profile tersimpan otomatis. Sampai jumpa, Mas "
                + namaKarakter + ".");
            handler.postDelayed(this::finish, 1500); });
        tombol("Lanjutkan", v -> { menuRumah(); bicara("Lanjutkan permainan."); });
        bicara("Jika kamu keluar dari game, profile akan tersimpan otomatis. "
            + "Keluar atau lanjutkan?");
    }

    String faseJam() {
        if (jam >= 5 && jam < 11) return "pagi";
        if (jam >= 11 && jam < 15) return "siang";
        if (jam >= 15 && jam < 19) return "sore";
        return "malam";
    }
    String teksJam() {
        return "Jam " + String.format(Locale.US,"%02d.%02d",jam,menit)
            + " " + faseJam();
    }
    void tambahWaktu(int tambahMenit) {
        menit += tambahMenit;
        while (menit >= 60) {
            menit -= 60; jam++;
            lapar = Math.max(0, lapar - 4);
            stamina = Math.max(0, stamina - 3);
            if (jam >= 24) { jam -= 24; hariBerikutnyaTanpaJam(); }
        }
    }
    void hariBerikutnyaTanpaJam() {
        indeksHari = (indeksHari + 1) % 7; tanggal++;
        int maks = hariPerBulan[bulan];
        if (bulan == 1 && tahun % 4 == 0) maks = 29;
        if (tanggal > maks) { tanggal = 1; bulan++;
            if (bulan > 11) { bulan = 0; tahun++; } }
        cuaca = pilih(daftarCuaca);
        if (acak.nextInt(2) == 0) kucingLapar = true;
    }
    void hariBerikutnya() {
        hariBerikutnyaTanpaJam(); jam = 5; menit = 0;
        stamina = 100; lapar = Math.max(lapar, 70);
        lampuMenyala = false; sudahDiingatkanLampu = false;
    }
    String teksBadan() {
        return "Stamina: " + stamina + "\nLapar: " + lapar
            + "\nKondisi kendaraan: " + kondisiKendaraan + " persen";
    }
    String peringatanBadan() {
        String s = "";
        if (lapar < 30) s += " Perut bunyi, lapar. Makan bekal di tas atau mampir warung.";
        if (stamina < 30) s += " Badan capek, istirahat atau tidur.";
        if (kondisiKendaraan < 30) s += " Kendaraan bunyi-bunyi, servis dulu di bengkel.";
        if (jam >= 22) s += " Sudah malam, pulang istirahat.";
        return s;
    }

    void simpanProfile() {
        SharedPreferences.Editor e =
            getSharedPreferences("profile", MODE_PRIVATE).edit();
        e.putBoolean("ada", true);
        e.putString("namaKarakter", namaKarakter);
        e.putString("namaIstri", namaIstri);
        e.putString("namaKucing", namaKucing);
        e.putString("namaSwalayan", namaSwalayan);
        e.putString("namaSerbaguna", namaSerbaguna);
        e.putString("namaSPBU", namaSPBU);
        e.putString("wanitaSpesial", wanitaSpesial);
        e.putString("cuaca", cuaca);
        e.putString("kendaraanDipakai", kendaraanDipakai);
        e.putString("bajuDipakai", bajuDipakai);
        e.putString("celanaDipakai", celanaDipakai);
        e.putString("sepatuDipakai", sepatuDipakai);
        e.putInt("volumeNarator", volumeNarator);
        e.putInt("kecepatanNarator", kecepatanNarator);
        e.putInt("indeksHari", indeksHari); e.putInt("tanggal", tanggal);
        e.putInt("bulan", bulan); e.putInt("tahun", tahun);
        e.putInt("jam", jam); e.putInt("menit", menit);
        e.putInt("stamina", stamina); e.putInt("lapar", lapar);
        e.putInt("kondisiKendaraan", kondisiKendaraan);
        e.putInt("totalUang", totalUang);
        e.putInt("saldoPendapatan", saldoPendapatan);
        e.putInt("saldoPengeluaran", saldoPengeluaran);
        e.putInt("totalOrderan", totalOrderan);
        e.putInt("bensin", bensin); e.putInt("rasaCinta", rasaCinta);
        e.putBoolean("sudahMenikah", sudahMenikah);
        e.putBoolean("punyaSpringBed", punyaSpringBed);
        e.putBoolean("punyaKulkas2Pintu", punyaKulkas2Pintu);
        e.putBoolean("punyaTvBesar", punyaTvBesar);
        e.putBoolean("punyaAC", punyaAC);
        e.putBoolean("pakaiMobil", pakaiMobil);
        e.putBoolean("kendaraanManual", kendaraanManual);
        e.putInt("jumlahGigi", jumlahGigi);
        e.putInt("kecepatanMaksDipakai", kecepatanMaksDipakai);
        e.putStringSet("kendaraanDimiliki", kendaraanDimiliki);
        e.putString("isiTas", String.join("\n", isiTas));
        e.putString("isiKulkas", String.join("\n", isiKulkas));
        e.putString("isiRakBumbu", String.join("\n", isiRakBumbu));
        e.putString("isiLemari", String.join("\n", isiLemari));
        e.putString("mejaMakan", String.join("\n", mejaMakan));
        e.apply();
    }
    ArrayList<String> pecah(String s) {
        return s == null || s.isEmpty() ? new ArrayList<>()
            : new ArrayList<>(Arrays.asList(s.split("\n")));
    }
    void muatProfileOtomatis() {
        SharedPreferences p = getSharedPreferences("profile", MODE_PRIVATE);
        if (!p.getBoolean("ada", false)) return;
        namaKarakter = p.getString("namaKarakter", namaKarakter);
        namaIstri = p.getString("namaIstri", namaIstri);
        namaKucing = p.getString("namaKucing", namaKucing);
        namaSwalayan = p.getString("namaSwalayan", namaSwalayan);
        namaSerbaguna = p.getString("namaSerbaguna", namaSerbaguna);
        namaSPBU = p.getString("namaSPBU", namaSPBU);
        wanitaSpesial = p.getString("wanitaSpesial", wanitaSpesial);
        cuaca = p.getString("cuaca", cuaca);
        kendaraanDipakai = p.getString("kendaraanDipakai", kendaraanDipakai);
        bajuDipakai = p.getString("bajuDipakai", bajuDipakai);
        celanaDipakai = p.getString("celanaDipakai", celanaDipakai);
        sepatuDipakai = p.getString("sepatuDipakai", sepatuDipakai);
        volumeNarator = p.getInt("volumeNarator", volumeNarator);
        kecepatanNarator = p.getInt("kecepatanNarator", kecepatanNarator);
        indeksHari = p.getInt("indeksHari", indeksHari);
        tanggal = p.getInt("tanggal", tanggal);
        bulan = p.getInt("bulan", bulan); tahun = p.getInt("tahun", tahun);
        jam = p.getInt("jam", jam); menit = p.getInt("menit", menit);
        stamina = p.getInt("stamina", stamina);
        lapar = p.getInt("lapar", lapar);
        kondisiKendaraan = p.getInt("kondisiKendaraan", kondisiKendaraan);
        totalUang = p.getInt("totalUang", totalUang);
        saldoPendapatan = p.getInt("saldoPendapatan", 0);
        saldoPengeluaran = p.getInt("saldoPengeluaran", 0);
        totalOrderan = p.getInt("totalOrderan", 0);
        bensin = p.getInt("bensin", 100);
        rasaCinta = p.getInt("rasaCinta", 0);
        sudahMenikah = p.getBoolean("sudahMenikah", false);
        punyaSpringBed = p.getBoolean("punyaSpringBed", false);
        punyaKulkas2Pintu = p.getBoolean("punyaKulkas2Pintu", false);
        punyaTvBesar = p.getBoolean("punyaTvBesar", false);
        punyaAC = p.getBoolean("punyaAC", false);
        pakaiMobil = p.getBoolean("pakaiMobil", false);
        kendaraanManual = p.getBoolean("kendaraanManual", true);
        jumlahGigi = p.getInt("jumlahGigi", 4);
        kecepatanMaksDipakai = p.getInt("kecepatanMaksDipakai", 80);
        kendaraanDimiliki = new HashSet<>(
            p.getStringSet("kendaraanDimiliki", kendaraanDimiliki));
        isiTas = pecah(p.getString("isiTas",""));
        isiKulkas = pecah(p.getString("isiKulkas",""));
        isiRakBumbu = pecah(p.getString("isiRakBumbu",""));
        isiLemari = pecah(p.getString("isiLemari",""));
        mejaMakan = pecah(p.getString("mejaMakan",""));
    }

    void bicara(String teks) {
        if (!ttsSiap || !aplikasiAktif) return;
        tts.setSpeechRate(kecepatanNarator / 100f);
        Bundle params = new Bundle();
        params.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME,
            Math.min(1.0f, volumeNarator / 100f));
        tts.speak(teks, TextToSpeech.QUEUE_FLUSH, params, "ojol");
    }
    String pilih(String[] d) { return d[acak.nextInt(d.length)]; }
    String teksTanggal() {
        return namaHari[indeksHari] + ", " + tanggal + " "
            + namaBulan[bulan] + " " + tahun;
    }
    void bersih() {
        layout.removeAllViews();
        teksInfo = new TextView(this);
        teksInfo.setTextSize(20);
        layout.addView(teksInfo);
    }
    Button tombol(String teks, android.view.View.OnClickListener aksi) {
        Button b = new Button(this);
        b.setText(teks); b.setTextSize(18); b.setOnClickListener(aksi);
        layout.addView(b); return b;
    }
    String formatRupiah(int j) {
        return "Rp" + String.format(Locale.GERMANY,"%,d",j).replace(',','.');
    }
    String teksSaldo() {
        return "Saldo pendapatan: " + formatRupiah(saldoPendapatan)
            + "\nSaldo pengeluaran: " + formatRupiah(saldoPengeluaran)
            + "\nUang sekarang: " + formatRupiah(totalUang);
    }
    void uangMasuk(int j) { totalUang += j; saldoPendapatan += j; }
    void uangKeluar(int j) { totalUang -= j; saldoPengeluaran += j; }
    String warnaHati() {
        if (rasaCinta >= 100) return "merah";
        if (rasaCinta >= 30) return "pink";
        return "putih";
    }

    boolean adaDi(String nama, String[][] daftar) {
        for (String[] d : daftar) if (d[0].equals(nama)) return true;
        return false;
    }
    String modelPakaian(String nama) {
        for (String[] d : pakaianPria) if (d[0].equals(nama)) return d[2];
        for (String[] d : pakaianWanita) if (d[0].equals(nama)) return d[2];
        return nama;
    }
    boolean barangDapur(String n) { return adaDi(n, bumbuDapur); }
    boolean barangKulkas(String n) {
        return adaDi(n, frozenFood) || adaDi(n, sayurMayur)
            || adaDi(n, minumanEsKrim);
    }
    boolean barangLemari(String n) {
        return adaDi(n, pakaianPria) || adaDi(n, pakaianWanita);
    }
    boolean minuman(String n) {
        String b = n.toLowerCase();
        return b.contains("teh") || b.contains("kopi") || b.contains("susu")
            || b.contains("jus") || b.contains("soda")
            || b.contains("air mineral") || b.contains("degan")
            || b.contains("jeruk hangat") || b.contains("es jeruk");
    }
    String kataMakanMinum(String n) {
        return minuman(n) ? "diminum" : "dimakan";
    }
    String labelMakanMinum(String n) {
        return (minuman(n) ? "Minum " : "Makan ") + n;
    }
    void makanMinum(String barang) {
        tambahWaktu(15);
        if (minuman(barang)) {
            stamina = Math.min(100, stamina + 15);
            lapar = Math.min(100, lapar + 10);
        } else {
            lapar = Math.min(100, lapar + 40);
            stamina = Math.min(100, stamina + 10);
        }
    }

    String[] tentukanRute(String tuj, boolean luarKota) {
        persimpangan = ""; arahBenar = ""; sudahPersimpangan = false;
        String t = tuj.toLowerCase();
        if (luarKota) {
            if (t.contains("tulungagung") || t.contains("trenggalek")
                || t.contains("ponorogo")) {
                persimpangan = "Kediri"; arahBenar = "lurus";
                return new String[]{"Jalan Ahmad Yani","Bundaran Waru","Krian",
                    "Mojokerto","Jombang","Kediri","Tulungagung",tuj};
            }
            if (t.contains("ngawi") || t.contains("madiun")
                || t.contains("magetan") || t.contains("nganjuk")) {
                persimpangan = "Kediri"; arahBenar = "kanan";
                return new String[]{"Jalan Ahmad Yani","Bundaran Waru","Krian",
                    "Mojokerto","Jombang","Kediri","Nganjuk","Madiun",tuj};
            }
            if (t.contains("blitar")) {
                persimpangan = "Kediri"; arahBenar = "kiri";
                return new String[]{"Jalan Ahmad Yani","Bundaran Waru","Krian",
                    "Mojokerto","Jombang","Kediri","Blitar",tuj};
            }
            if (t.contains("malang") || t.contains("batu")) {
                persimpangan = "Porong"; arahBenar = "lurus";
                return new String[]{"Jalan Ahmad Yani","Bundaran Waru",
                    "Kota Sidoarjo","Porong","Pandaan","Raya Singosari",
                    "Jalan Raya Malang Batu",tuj};
            }
            if (t.contains("pasuruan") || t.contains("probolinggo")
                || t.contains("lumajang") || t.contains("jember")
                || t.contains("banyuwangi")) {
                persimpangan = "Porong"; arahBenar = "kiri";
                return new String[]{"Jalan Ahmad Yani","Bundaran Waru",
                    "Kota Sidoarjo","Porong","Pasuruan","Probolinggo",
                    "Situbondo","Bondowoso",tuj};
            }
            if (t.contains("bangkalan")) {
                return new String[]{"Jalan Raya Darmo","Jalan Basuki Rahmat",
                    "Jalan Tunjungan","Jalan Bubutan","Jalan Rajawali",
                    "Jembatan Suramadu",tuj};
            }
            if (t.contains("gresik") || t.contains("lamongan")
                || t.contains("bojonegoro")) {
                return new String[]{"Jalan Diponegoro","Jalan Simo",
                    "Jalan Margomulyo","Jalan Raya Gresik","Lamongan",
                    "Tuban",tuj};
            }
            if (t.contains("sidoarjo")) {
                return new String[]{"Jalan Ahmad Yani","Bundaran Waru",
                    "Kota Sidoarjo",tuj};
            }
            if (t.contains("mojokerto") || t.contains("jombang")
                || t.contains("kediri")) {
                return new String[]{"Jalan Ahmad Yani","Bundaran Waru","Krian",
                    "Mojokerto","Jombang",tuj};
            }
            return new String[]{"Jalan Ahmad Yani","Bundaran Waru",tuj};
        }
        if (t.contains("bungurasih")) return new String[]{"Jalan Joyoboyo",
            "Jalan Ahmad Yani","Frontage Ahmad Yani","Jalan Raya Waru",tuj};
        if (t.contains("juanda")) return new String[]{"Jalan Joyoboyo",
            "Jalan Ahmad Yani","Jalan Raya Waru","Jalan Raya Bandara Juanda",tuj};
        if (t.contains("rungkut") || t.contains("sier"))
            return new String[]{"Jalan Joyoboyo","Jalan Ahmad Yani",
                "Jalan Jagir Wonokromo","Jalan Raya Prapen",
                "Jalan Raya Rungkut",tuj};
        if (t.contains("tanjung perak") || t.contains("perak"))
            return new String[]{"Jalan Joyoboyo","Jalan Darmo",
                "Jalan Basuki Rahmat","Jalan Tunjungan","Jalan Bubutan",
                "Jalan Rajawali","Jalan Perak Barat",tuj};
        if (t.contains("stasiun gubeng")) return new String[]{"Jalan Joyoboyo",
            "Jalan Darmo","Jalan Basuki Rahmat","Jalan Pemuda",
            "Jalan Raya Gubeng",tuj};
        if (t.contains("pasar turi")) return new String[]{"Jalan Joyoboyo",
            "Jalan Darmo","Jalan Diponegoro","Jalan Pasar Kembang",
            "Jalan Bubutan","Jalan Semarang",tuj};
        if (t.contains("kenjeran")) return new String[]{"Jalan Joyoboyo",
            "Jalan Ahmad Yani","Jalan Jagir Wonokromo","Jalan Ngagel",
            "Jalan Manyar","Jalan Kenjeran",tuj};
        if (t.contains("galaxy")) return new String[]{"Jalan Joyoboyo",
            "Jalan Ahmad Yani","Jalan Jagir Wonokromo","Jalan Ngagel",
            "Jalan Manyar","Jalan Dharmahusada",tuj};
        if (t.contains("pakuwon") || t.contains("citraland"))
            return new String[]{"Jalan Joyoboyo","Jalan Mayjen Sungkono",
                "Jalan HR Muhammad","Jalan Bukit Darmo",
                "Jalan Puncak Indah Lontar",tuj};
        if (t.contains("al akbar")) return new String[]{"Jalan Joyoboyo",
            "Jalan Ahmad Yani","Jalan Gayungan",tuj};
        if (t.contains("airlangga kampus c")) return new String[]{
            "Jalan Joyoboyo","Jalan Ahmad Yani","Jalan Jagir Wonokromo",
            "Jalan Ngagel","Jalan Manyar","Jalan Mulyorejo",tuj};
        if (t.contains("its") || t.contains("sukolilo")
            || t.contains("keputih")) return new String[]{"Jalan Joyoboyo",
            "Jalan Ahmad Yani","Jalan Jagir Wonokromo","Jalan Ngagel",
            "Jalan Manyar","Jalan Keputih",tuj};
        if (t.contains("pasar atom")) return new String[]{"Jalan Joyoboyo",
            "Jalan Darmo","Jalan Basuki Rahmat","Jalan Tunjungan",
            "Jalan Gemblongan","Jalan Bubutan",tuj};
        if (t.contains("tunjungan")) return new String[]{"Jalan Joyoboyo",
            "Jalan Darmo","Jalan Basuki Rahmat",tuj};
        if (t.contains("ampel") || t.contains("kapasan")
            || t.contains("pabean") || t.contains("kembang jepun")
            || t.contains("suramadu")) return new String[]{"Jalan Joyoboyo",
            "Jalan Darmo","Jalan Basuki Rahmat","Jalan Tunjungan",
            "Jalan Bubutan","Jalan Rajawali",tuj};
        if (t.contains("wiyung") || t.contains("lakarsantri")
            || t.contains("menganti") || t.contains("benowo")
            || t.contains("pakal") || t.contains("sambikerep"))
            return new String[]{"Jalan Joyoboyo","Jalan Mayjen Sungkono",
                "Jalan HR Muhammad","Jalan Raya Menganti",tuj};
        if (t.contains("tandes") || t.contains("margomulyo")
            || t.contains("balongsari") || t.contains("sememi"))
            return new String[]{"Jalan Joyoboyo","Jalan Diponegoro",
                "Jalan Simo","Jalan Margomulyo",tuj};
        if (t.contains("manyar") || t.contains("mulyorejo")
            || t.contains("tambaksari") || t.contains("gunung anyar")
            || t.contains("medokan") || t.contains("wonorejo")
            || t.contains("east coast")) return new String[]{"Jalan Joyoboyo",
            "Jalan Ahmad Yani","Jalan Jagir Wonokromo","Jalan Ngagel",
            "Jalan Manyar",tuj};
        if (t.contains("gayungan") || t.contains("ketintang")
            || t.contains("pagesangan") || t.contains("jambangan")
            || t.contains("karang pilang") || t.contains("waru")
            || t.contains("ahmad yani") || t.contains("royal")
            || t.contains("city of tomorrow") || t.contains("trans icon"))
            return new String[]{"Jalan Joyoboyo","Jalan Ahmad Yani",
                "Frontage Ahmad Yani",tuj};
        return new String[]{"Jalan Joyoboyo","Jalan Darmo",
            "Jalan Basuki Rahmat",tuj};
    }

    EditText kotakNama(String isi) {
        EditText e = new EditText(this);
        e.setText(isi); e.setTextSize(18); layout.addView(e); return e;
    }

    void menuPengaturan() {
        bersih();
        teksInfo.setText("Pengaturan\nVolume narator: " + volumeNarator
            + " persen\nKecepatan narator: " + kecepatanNarator
            + " persen\n" + teksSaldo());
        tombol("Simpan Profile", v -> { simpanProfile();
            bicara("Profile disimpan. Semuanya aman."); });
        tombol("Muat Profile", v -> { muatProfileOtomatis(); menuPengaturan();
            bicara("Profile dimuat. Mas " + namaKarakter + ", " + teksTanggal()
                + ", " + teksJam() + ", uang sekarang "
                + formatRupiah(totalUang) + "."); });
        TextView l1 = new TextView(this); l1.setText("Nama karakter pemain");
        layout.addView(l1); EditText eKarakter = kotakNama(namaKarakter);
        TextView l2 = new TextView(this); l2.setText("Nama istri");
        layout.addView(l2); EditText eIstri = kotakNama(namaIstri);
        TextView l3 = new TextView(this); l3.setText("Nama kucing");
        layout.addView(l3); EditText eKucing = kotakNama(namaKucing);
        TextView l4 = new TextView(this); l4.setText("Nama Swalayan");
        layout.addView(l4); EditText eSwalayan = kotakNama(namaSwalayan);
        TextView l5 = new TextView(this); l5.setText("Nama Toko Serbaguna");
        layout.addView(l5); EditText eSerbaguna = kotakNama(namaSerbaguna);
        TextView l6 = new TextView(this); l6.setText("Nama SPBU");
        layout.addView(l6); EditText eSPBU = kotakNama(namaSPBU);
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
            simpanProfile(); menuPengaturan();
            bicara("Nama disimpan ke profile."); });
        tombol("Volume Narator 30 Persen", v -> aturVolume(30));
        tombol("Volume Narator 60 Persen", v -> aturVolume(60));
        tombol("Volume Narator 90 Persen", v -> aturVolume(90));
        tombol("Volume Narator 120 Persen", v -> aturVolume(120));
        tombol("Volume Narator 150 Persen", v -> aturVolume(150));
        tombol("Kecepatan Narator 25 Persen Paling Lambat", v -> aturKecepatan(25));
        tombol("Kecepatan Narator 50 Persen Sedang", v -> aturKecepatan(50));
        tombol("Kecepatan Narator 100 Persen Lumayan Cepat", v -> aturKecepatan(100));
        tombol("Kecepatan Narator 150 Persen Paling Cepat", v -> aturKecepatan(150));
        tombol("Tes Suara Narator", v -> bicara("Halo Mas " + namaKarakter
            + ", ini narator OS Ojek Surabaya."));
        tombol("Keluar Game", v -> menuKeluarGame());
        tombol("Kembali", v -> menuRumah());
        bicara("Pengaturan. Ada simpan profile dan muat profile, ganti nama, "
            + "volume narator, dan kecepatan narator.");
    }
    void aturVolume(int v) { volumeNarator = v; simpanProfile();
        menuPengaturan(); bicara("Volume narator " + v + " persen."); }
    void aturKecepatan(int v) { kecepatanNarator = v; simpanProfile();
        menuPengaturan(); bicara("Kecepatan narator " + v + " persen."); }

    void menuTas(Runnable kembali) {
        bersih();
        teksInfo.setText("Tas Ransel\n" + teksJam() + "\n" + teksBadan()
            + "\nIsi: " + isiTas.size() + " barang");
        if (isiTas.isEmpty()) tombol("Tas Kosong", v -> bicara(
            "Tas ransel kosong. Beli bekal di warung atau " + namaSwalayan
            + ", atau masak sendiri di dapur."));
        for (String barang : new ArrayList<>(isiTas)) {
            tombol(labelMakanMinum(barang), v -> {
                isiTas.remove(barang); makanMinum(barang); simpanProfile();
                menuTas(kembali);
                bicara(barang + " " + kataMakanMinum(barang) + ". " + teksJam()
                    + ". Lapar sekarang " + lapar + ", stamina " + stamina
                    + ". Sisa isi tas " + isiTas.size() + " barang."); });
        }
        tombol("Kembali", v -> kembali.run());
        bicara("Tas ransel selalu dibawa Mas " + namaKarakter + ". Isinya "
            + isiTas.size() + " barang"
            + (isiTas.isEmpty() ? "." : ": " + String.join(", ", isiTas) + ".")
            + peringatanBadan());
    }

    void menuRumah() {
        lokasiSekarang = "Jalan Bumi Arjo";
        bersih();
        teksInfo.setText("Rumah Jalan Bumi Arjo, Joyoboyo\n" + teksTanggal()
            + "\n" + teksJam() + "\nCuaca: " + cuaca + "\n"
            + (sudahMenikah ? "Ada istri, " + namaIstri + "\n" : "Tinggal sendiri\n")
            + "Kucing: " + namaKucing + (kucingLapar ? " (lapar)" : "") + "\n"
            + teksBadan() + "\n" + teksSaldo());
        tombol("Masuk Kamar Tidur", v -> menuKamar());
        tombol("Masuk Dapur", v -> menuDapur());
        tombol("Masuk Ruang Makan", v -> menuRuangMakan());
        tombol("Masuk Ruang Televisi", v -> menuRuangTv());
        tombol("Masuk Kamar Mandi", v -> menuKamarMandi());
        tombol("Beri Makan Kucing " + namaKucing, v -> beriMakanKucing());
        tombol("Elus Kucing " + namaKucing, v -> bicara("Mengelus " + namaKucing
            + ". Dia mendengkur, meong meong, senang."));
        if (sudahMenikah) tombol("Ngobrol Sama Istri", v -> {
            tambahWaktu(15);
            bicara(namaIstri + " cerita hari ini. Ketawa bareng. "
                + teksJam() + "."); });
        tombol("Tas Ransel", v -> menuTas(this::menuRumah));
        tombol("Dengar Status dan Saldo", v -> bicara(teksTanggal() + ". "
            + teksJam() + ". Cuaca " + cuaca.toLowerCase() + ". Stamina "
            + stamina + ". Lapar " + lapar + ". Kondisi kendaraan "
            + kondisiKendaraan + " persen. Saldo pendapatan "
            + formatRupiah(saldoPendapatan) + ". Saldo pengeluaran "
            + formatRupiah(saldoPengeluaran) + ". Uang sekarang "
            + formatRupiah(totalUang) + ". Bensin " + bensin + " persen."
            + peringatanBadan()));
        tombol("Pengaturan", v -> menuPengaturan());
        tombol("Pintu Keluar, Keluar Rumah", v -> menuKeluarRumah());
        tombol("Keluar Game", v -> menuKeluarGame());
        bicara("Di dalam rumah Jalan Bumi Arjo. " + teksTanggal() + ". "
            + teksJam() + ". Cuaca " + cuaca.toLowerCase() + ". "
            + (sudahMenikah ? namaIstri + " menyambut. " : "")
            + "Kucing " + namaKucing
            + (kucingLapar ? " lapar, meong meong. " : " ada di rumah. ")
            + "Ada kamar tidur, dapur, ruang makan, ruang televisi, "
            + "kamar mandi, dan pintu keluar." + peringatanBadan());
    }

    void beriMakanKucing() {
        if (isiKulkas.contains("Ikan") || isiTas.contains("Ikan")) {
            isiKulkas.remove("Ikan"); isiTas.remove("Ikan");
            kucingLapar = false; menuRumah();
            bicara(namaKucing + " makan ikan. Meong, senang.");
        } else if (isiKulkas.contains("Makanan Kucing")
            || isiTas.contains("Makanan Kucing")) {
            isiKulkas.remove("Makanan Kucing");
            isiTas.remove("Makanan Kucing");
            kucingLapar = false; menuRumah();
            bicara(namaKucing + " makan makanan kucing. Meong, kenyang.");
        } else bicara("Tidak ada ikan atau makanan kucing di kulkas dan tas. "
            + "Beli dulu di " + namaSwalayan + ", bagian frozen food.");
    }

    void menuKamar() {
        bersih();
        teksInfo.setText("Kamar Tidur\n" + teksJam() + "\n"
            + (punyaSpringBed ? "Ada spring bed" : "Ada tempat tidur lipat")
            + ", lemari pakaian" + (punyaAC ? ", AC" : ", kipas angin")
            + "\nDipakai: " + bajuDipakai + ", " + celanaDipakai
            + ", " + sepatuDipakai);
        tombol("Tidur", v -> { hariBerikutnya(); simpanProfile(); menuKamar();
            bicara("Tidur nyenyak. Bangun pagi. Hari ini " + teksTanggal()
                + ". " + teksJam() + ". Cuaca " + cuaca.toLowerCase()
                + ". Stamina penuh " + stamina + ", lapar " + lapar + "."
                + (kucingLapar ? " Kucing " + namaKucing + " lapar." : "")); });
        tombol("Buka Lemari Pakaian", v -> menuLemari());
        tombol("Lihat yang Dipakai", v -> bicara("Mas " + namaKarakter
            + " pakai " + bajuDipakai + ", " + celanaDipakai + ", dan "
            + sepatuDipakai + "."));
        tombol("Keluar Kamar", v -> menuRumah());
        bicara("Di dalam kamar tidur. " + teksJam() + ". Di sini ada "
            + (punyaSpringBed ? "spring bed empuk" : "tempat tidur lipat")
            + ", lemari pakaian, " + (punyaAC ? "AC" : "kipas angin")
            + ". Mau tidur, buka lemari pakaian, atau keluar kamar?");
    }

    void menuLemari() {
        bersih();
        teksInfo.setText("Lemari Pakaian\nIsi: " + isiLemari.size() + " barang"
            + (isiLemari.isEmpty() ? "\nLemari kosong"
                : "\n" + String.join("\n", isiLemari))
            + "\nDipakai: " + bajuDipakai + ", " + celanaDipakai
            + ", " + sepatuDipakai);
        tombol("Keluarkan Baju Celana Sepatu dari Tas ke Lemari",
            v -> menuKeluarkanLemari());
        tombol("Pakai Baju", v -> menuPakai("baju"));
        tombol("Pakai Celana", v -> menuPakai("celana"));
        tombol("Pakai Sepatu", v -> menuPakai("sepatu"));
        tombol("Tutup Lemari", v -> menuKamar());
        bicara("Di depan lemari pakaian. "
            + (isiLemari.isEmpty()
                ? "Lemari kosong. Beli baju celana sepatu di lantai 2 "
                    + namaSwalayan + ", keluarkan dari tas ke lemari."
                : "Isinya " + isiLemari.size() + " barang: "
                    + String.join(", ", isiLemari) + ".")
            + " Mau keluarkan dari tas, pakai baju, pakai celana, "
            + "pakai sepatu, atau tutup lemari?");
    }
    void menuKeluarkanLemari() {
        bersih();
        teksInfo.setText("Keluarkan dari Tas ke Lemari");
        boolean ada = false;
        for (String b : new ArrayList<>(isiTas)) {
            if (barangLemari(b)) {
                ada = true;
                tombol("Keluarkan " + b, v -> {
                    isiTas.remove(b); isiLemari.add(b); simpanProfile();
                    menuKeluarkanLemari();
                    bicara(b + ", " + modelPakaian(b)
                        + ", dikeluarkan dari tas, "
                        + (b.toLowerCase().contains("sepatu")
                            || b.toLowerCase().contains("sandal")
                            ? "ditaruh di rak sepatu bawah lemari."
                            : b.toLowerCase().contains("celana")
                            || b.toLowerCase().contains("rok")
                            ? "dilipat di lemari." : "digantung di lemari.")); });
            }
        }
        if (!ada) tombol("Tidak Ada Baju di Tas", v -> bicara(
            "Di tas tidak ada baju celana sepatu. Beli dulu di lantai 2 "
            + namaSwalayan + "."));
        tombol("Kembali", v -> menuLemari());
        bicara("Pilih baju celana sepatu dari tas yang mau dikeluarkan ke lemari.");
    }
    boolean jenisPakaian(String nama, String jenis) {
        String n = nama.toLowerCase();
        if (jenis.equals("sepatu"))
            return n.contains("sepatu") || n.contains("sandal");
        if (jenis.equals("celana"))
            return n.contains("celana") || n.contains("rok")
                || n.contains("sarung");
        return !jenisPakaian(nama,"sepatu") && !jenisPakaian(nama,"celana");
    }
    void menuPakai(String jenis) {
        bersih();
        teksInfo.setText("Pakai " + jenis);
        boolean ada = false;
        for (String b : new ArrayList<>(isiLemari)) {
            if (jenisPakaian(b, jenis)) {
                ada = true;
                tombol("Pakai " + b, v -> {
                    tambahWaktu(5);
                    if (jenis.equals("baju")) bajuDipakai = modelPakaian(b);
                    else if (jenis.equals("celana"))
                        celanaDipakai = modelPakaian(b);
                    else sepatuDipakai = modelPakaian(b);
                    simpanProfile(); menuLemari();
                    bicara("Mas " + namaKarakter + " ganti " + jenis
                        + ". Sekarang pakai " + modelPakaian(b)
                        + ". Sekarang pakai " + bajuDipakai + ", "
                        + celanaDipakai + ", dan " + sepatuDipakai + "."); });
            }
        }
        if (!ada) tombol("Belum Ada di Lemari", v -> bicara(
            "Belum ada " + jenis + " di lemari. Beli di lantai 2 "
            + namaSwalayan + ", keluarkan dari tas ke lemari dulu."));
        tombol("Kembali", v -> menuLemari());
        bicara("Pilih " + jenis + " dari lemari yang mau dipakai. "
            + "Model dan warnanya akan dijelaskan.");
    }

    void menuDapur() {
        bersih();
        teksInfo.setText("Dapur\n" + teksJam()
            + "\nKompor tungku, wajan satu, spatula satu, rak bumbu dapur, "
            + (punyaKulkas2Pintu ? "kulkas dua pintu" : "kulkas satu pintu")
            + ", tempat cuci piring");
        tombol("Memasak", v -> menuMemasak());
        tombol("Buat Minuman", v -> menuBuatMinuman());
        tombol("Keluarkan Barang dari Tas ke Dapur", v -> menuKeluarkanDapur());
        tombol("Lihat Rak Bumbu Dapur", v -> bicara(isiRakBumbu.isEmpty()
            ? "Rak bumbu dapur kosong. Belanja dulu di " + namaSwalayan
                + " lantai 1 bagian bumbu dapur, keluarkan dari tas ke dapur."
            : "Di rak bumbu dapur ada " + isiRakBumbu.size() + " barang: "
                + String.join(", ", isiRakBumbu) + "."));
        tombol("Buka Kulkas", v -> menuKulkas());
        tombol("Cuci Piring", v -> { tambahWaktu(10);
            bicara("Cuci piring di tempat cuci piring. Bersih. "
                + teksJam() + "."); });
        if (sudahMenikah) tombol("Bantu " + namaIstri + " Masak", v -> {
            tambahWaktu(30); mejaMakan.add("Bekal Masakan " + namaIstri);
            bicara(namaIstri + " memasak, Mas membantu. Masakannya ditaruh "
                + "di meja ruang makan. " + teksJam() + "."); });
        tombol("Keluar Dapur", v -> menuRumah());
        bicara("Di dalam dapur. " + teksJam()
            + ". Di sini ada kompor tungku, wajan satu, spatula satu, "
            + "rak bumbu dapur, "
            + (punyaKulkas2Pintu ? "kulkas dua pintu" : "kulkas satu pintu")
            + ", dan tempat cuci piring. Mau memasak, buat minuman, "
            + "keluarkan barang dari tas, lihat rak bumbu, buka kulkas, "
            + "cuci piring, atau keluar dapur?");
    }
    void menuKeluarkanDapur() {
        bersih();
        teksInfo.setText("Keluarkan dari Tas ke Dapur");
        if (isiTas.isEmpty()) tombol("Tas Kosong", v -> bicara(
            "Tas kosong. Belanja dulu di " + namaSwalayan + "."));
        for (String b : new ArrayList<>(isiTas)) {
            tombol("Keluarkan " + b, v -> {
                if (barangDapur(b)) {
                    isiTas.remove(b); isiRakBumbu.add(b); simpanProfile();
                    menuKeluarkanDapur();
                    bicara(b + " dikeluarkan dari tas, ditaruh di rak bumbu dapur.");
                } else if (barangKulkas(b)) {
                    bicara(b + " tempatnya di kulkas, bukan di rak dapur. "
                        + "Masukkan lewat menu buka kulkas.");
                } else if (barangLemari(b)) {
                    bicara(b + " tempatnya di lemari pakaian, bukan di dapur.");
                } else bicara(b + " tidak bisa dikeluarkan di dapur.");
            });
        }
        tombol("Kembali", v -> menuDapur());
        bicara("Pilih barang dari tas. Bumbu dapur, beras, minyak goreng, "
            + "tepung, kecap, saus masuk rak bumbu dapur.");
    }

    void menuKulkas() {
        bersih();
        teksInfo.setText("Di Dalam Kulkas "
            + (punyaKulkas2Pintu ? "Dua Pintu" : "Satu Pintu")
            + "\nIsi: " + isiKulkas.size() + " barang"
            + (isiKulkas.isEmpty() ? "\nKulkas kosong"
                : "\n" + String.join("\n", isiKulkas)));
        tombol("Masukkan Barang dari Tas ke Kulkas", v -> menuMasukkanKulkas());
        if (isiKulkas.isEmpty()) tombol("Kulkas Kosong", v -> bicara(
            "Kulkas kosong. Belanja frozen food, sayur mayur, minuman, "
            + "es krim di " + namaSwalayan + ", masukkan dari tas ke kulkas."));
        for (String b : new ArrayList<>(isiKulkas)) {
            tombol("Ambil " + b + " dari Kulkas", v -> {
                isiKulkas.remove(b); isiTas.add(b); simpanProfile();
                menuKulkas();
                bicara(b + " diambil dari kulkas, masuk tas ransel. "
                    + "Sisa isi kulkas " + isiKulkas.size() + " barang."); });
        }
        tombol("Tutup Kulkas", v -> menuDapur());
        bicara("Tampilan berubah, sekarang di dalam kulkas "
            + (punyaKulkas2Pintu
                ? "dua pintu. Di pintu atas ada es krim dan frozen food, "
                    + "di pintu bawah ada sayur mayur dan minuman. "
                : "satu pintu. Di rak atas ada frozen food, di rak bawah "
                    + "ada sayur mayur, di pintu kulkas ada minuman. ")
            + (isiKulkas.isEmpty() ? "Kulkasnya kosong."
                : "Isinya " + isiKulkas.size() + " barang: "
                    + String.join(", ", isiKulkas) + ".")
            + " Mau masukkan barang dari tas, ambil barang, atau tutup kulkas?");
    }
    void menuMasukkanKulkas() {
        bersih();
        teksInfo.setText("Masukkan dari Tas ke Kulkas");
        if (isiTas.isEmpty()) tombol("Tas Kosong", v -> bicara(
            "Tas kosong. Belanja dulu di " + namaSwalayan + "."));
        for (String b : new ArrayList<>(isiTas)) {
            tombol("Masukkan " + b, v -> {
                if (barangKulkas(b)) {
                    isiTas.remove(b); isiKulkas.add(b); simpanProfile();
                    menuMasukkanKulkas();
                    String tempat = adaDi(b, frozenFood) ? "di rak atas"
                        : adaDi(b, sayurMayur) ? "di rak bawah"
                        : b.toLowerCase().contains("es krim") ? "di freezer"
                        : "di pintu kulkas";
                    bicara(b + " dimasukkan ke kulkas, " + tempat + ".");
                } else if (barangDapur(b)) {
                    bicara(b + " tempatnya di rak bumbu dapur, bukan kulkas.");
                } else if (barangLemari(b)) {
                    bicara(b + " tempatnya di lemari pakaian, bukan kulkas.");
                } else bicara(b + " tidak bisa dimasukkan ke kulkas.");
            });
        }
        tombol("Kembali", v -> menuKulkas());
        bicara("Pilih barang dari tas. Frozen food, sayur mayur, minuman, "
            + "es krim masuk kulkas.");
    }

    String[] bahanMasakan(String masakan) {
        if (masakan.equals("Ayam Goreng"))
            return new String[]{"Ayam","Bawang Putih","Ketumbar","Kunyit",
                "Garam","Minyak Goreng"};
        if (masakan.equals("Ikan Goreng"))
            return new String[]{"Ikan","Bawang Putih","Kunyit","Garam",
                "Minyak Goreng"};
        if (masakan.equals("Nasi Goreng"))
            return new String[]{"Beras 5 Kilo","Bawang Merah","Cabai",
                "Kecap","Garam","Minyak Goreng"};
        if (masakan.equals("Sayur Bening"))
            return new String[]{"Bayam","Bawang Merah","Garam"};
        if (masakan.equals("Mie Goreng"))
            return new String[]{"Tepung","Bawang Merah","Cabai","Kecap",
                "Minyak Goreng"};
        return new String[]{"Beras 5 Kilo","Garam"};
    }
    String[] tahapMasakan(String masakan) {
        if (masakan.equals("Ayam Goreng")) return new String[]{
            "Siapkan Bahan: ambil ayam dari kulkas, bawang putih, ketumbar, kunyit, garam dari rak bumbu dapur.",
            "Cuci Ayam: ayam dicuci bersih di tempat cuci piring.",
            "Olah Bumbu: bawang putih, ketumbar, kunyit, garam diulek sampai halus di cobek.",
            "Lumuri Bumbu: ayam dilumuri bumbu halus, didiamkan sebentar biar meresap.",
            "Panaskan Minyak: kompor tungku dinyalakan, wajan ditaruh, minyak goreng dituang, tunggu panas.",
            "Goreng Ayam: ayam dimasukkan ke minyak panas, suaranya cesss. Dibalik biar matang merata.",
            "Angkat dan Tiriskan: ayam sudah kuning kecoklatan, diangkat, ditiriskan.",
            "Selesai: ayam goreng selesai, ditaruh di piring, dibawa ke ruang makan."};
        if (masakan.equals("Ikan Goreng")) return new String[]{
            "Siapkan Bahan: ambil ikan dari kulkas, bawang putih, kunyit, garam dari rak bumbu dapur.",
            "Cuci Ikan: ikan dicuci bersih, sisiknya dibersihkan.",
            "Olah Bumbu: bawang putih, kunyit, garam diulek sampai halus.",
            "Lumuri Bumbu: ikan dilumuri bumbu halus biar tidak amis.",
            "Panaskan Minyak: kompor dinyalakan, minyak dituang di wajan.",
            "Goreng Ikan: ikan dimasukkan, suaranya cesss. Dibalik pelan-pelan.",
            "Angkat dan Tiriskan: ikan sudah matang, diangkat, ditiriskan.",
            "Selesai: ikan goreng selesai, ditaruh di piring, dibawa ke ruang makan."};
        if (masakan.equals("Nasi Goreng")) return new String[]{
            "Siapkan Bahan: ambil beras, bawang merah, cabai, kecap, garam.",
            "Masak Nasi: beras dicuci, dimasak jadi nasi.",
            "Iris Bumbu: bawang merah dan cabai diiris tipis.",
            "Olah Bumbu: bumbu diulek kasar di cobek.",
            "Panaskan Minyak: kompor dinyalakan, minyak dituang di wajan.",
            "Tumis Bumbu: bumbu ditumis sampai harum.",
            "Masukkan Nasi: nasi dimasukkan, tuang kecap, aduk rata.",
            "Selesai: nasi goreng selesai, ditaruh di piring, dibawa ke ruang makan."};
        if (masakan.equals("Sayur Bening")) return new String[]{
            "Siapkan Bahan: ambil bayam dari kulkas, bawang merah dan garam dari rak.",
            "Petik Bayam: daun bayam dipetik satu-satu.",
            "Cuci Sayur: bayam dicuci bersih.",
            "Iris Bumbu: bawang merah diiris tipis.",
            "Rebus Air: air direbus di panci sampai mendidih.",
            "Masukkan Bumbu: bawang merah dan garam dimasukkan.",
            "Masukkan Bayam: bayam dimasukkan, tunggu layu.",
            "Selesai: sayur bening selesai, ditaruh di mangkok, dibawa ke ruang makan."};
        return new String[]{
            "Siapkan Bahan: ambil tepung, bawang merah, cabai, kecap.",
            "Buat Mie: tepung diuleni, dipotong jadi mie.",
            "Rebus Mie: mie direbus sampai lunak, ditiriskan.",
            "Iris Bumbu: bawang merah dan cabai diiris.",
            "Tumis Bumbu: bumbu ditumis sampai harum.",
            "Masukkan Mie: mie dimasukkan, tuang kecap, aduk rata.",
            "Selesai: mie goreng selesai, ditaruh di piring, dibawa ke ruang makan."};
    }
    void menuMemasak() {
        bersih();
        teksInfo.setText("Memasak Step by Step\n" + teksJam());
        String[] masakan = {"Ayam Goreng","Ikan Goreng","Nasi Goreng",
            "Sayur Bening","Mie Goreng"};
        for (String m : masakan) tombol("Masak " + m, v -> mulaiMasak(m));
        tombol("Kembali", v -> menuDapur());
        bicara("Mau masak apa? Masaknya step by step, dari siapkan bahan, "
            + "olah bumbu, sampai selesai, lalu ditaruh di ruang makan.");
    }
    void mulaiMasak(String masakan) {
        for (String bahan : bahanMasakan(masakan)) {
            if (!isiKulkas.contains(bahan) && !isiRakBumbu.contains(bahan)) {
                bicara("Tidak bisa masak " + masakan + ". " + bahan
                    + " tidak ada di kulkas dan rak bumbu dapur. "
                    + "Beli dulu di " + namaSwalayan
                    + ", keluarkan di dapur atau masukkan ke kulkas.");
                return;
            }
        }
        for (String bahan : bahanMasakan(masakan)) {
            isiKulkas.remove(bahan); isiRakBumbu.remove(bahan);
        }
        masakanDipilih = masakan;
        tahapMasak = tahapMasakan(masakan);
        urutanTahap = 0;
        menuTahapMasak();
    }
    void menuTahapMasak() {
        bersih();
        teksInfo.setText("Masak " + masakanDipilih + "\nTahap "
            + (urutanTahap + 1) + " dari " + tahapMasak.length
            + "\n" + tahapMasak[urutanTahap]);
        boolean terakhir = urutanTahap == tahapMasak.length - 1;
        tombol(terakhir ? "Selesai, Taruh di Ruang Makan" : "Lanjut Tahap Berikutnya",
            v -> {
                tambahWaktu(5);
                bicara(tahapMasak[urutanTahap] + " " + teksJam() + ".");
                if (terakhir) {
                    mejaMakan.add(masakanDipilih);
                    simpanProfile();
                    handler.postDelayed(this::menuRuangMakan, 2500);
                } else {
                    urutanTahap++;
                    handler.postDelayed(this::menuTahapMasak, 2500);
                }
            });
        tombol("Berhenti Masak", v -> menuDapur());
        bicara("Tahap " + (urutanTahap + 1) + ". " + tahapMasak[urutanTahap]
            + " Tekan tombol lanjut kalau sudah.");
    }
    void menuBuatMinuman() {
        bersih();
        teksInfo.setText("Buat Minuman di Dapur");
        String[][] minumanBuat = {{"Teh Hangat","Teh Celup"},
            {"Kopi Hangat","Kopi Bubuk"},{"Es Teh Buatan Sendiri","Teh Celup"}};
        for (String[] m : minumanBuat) {
            tombol("Buat " + m[0], v -> {
                if (!isiRakBumbu.contains(m[1])) {
                    bicara("Tidak bisa buat " + m[0] + ". " + m[1]
                        + " tidak ada di rak bumbu dapur.");
                } else {
                    isiRakBumbu.remove(m[1]);
                    tambahWaktu(10); mejaMakan.add(m[0]); simpanProfile();
                    menuRuangMakan();
                    bicara(m[0] + " dibuat di dapur, ditaruh di meja ruang makan.");
                } });
        }
        tombol("Kembali", v -> menuDapur());
        bicara("Mau buat minuman apa? Hasilnya ditaruh di ruang makan.");
    }

    void menuRuangMakan() {
        bersih();
        teksInfo.setText("Ruang Makan\n" + teksJam()
            + "\nMeja makan dan kursi\nDi meja: " + mejaMakan.size() + " sajian"
            + (mejaMakan.isEmpty() ? "\nMeja kosong"
                : "\n" + String.join("\n", mejaMakan))
            + "\n" + teksBadan());
        tombol("Lihat Makanan dan Minuman di Meja", v -> bicara(
            mejaMakan.isEmpty()
                ? "Meja makan kosong. Masak dulu di dapur."
                : "Di meja ada " + String.join(", ", mejaMakan) + "."));
        for (String b : new ArrayList<>(mejaMakan)) {
            tombol(labelMakanMinum(b) + " di Ruang Makan", v -> {
                mejaMakan.remove(b); makanMinum(b); simpanProfile();
                menuRuangMakan();
                bicara("Duduk di kursi ruang makan. " + b + " "
                    + kataMakanMinum(b) + ". "
                    + (minuman(b) ? "Segar. " : "Kenyang. ")
                    + "Lapar " + lapar + ", stamina " + stamina + ". "
                    + teksJam() + "."); });
            tombol("Masukkan " + b + " ke Tas Ransel", v -> {
                mejaMakan.remove(b); isiTas.add(b); simpanProfile();
                menuRuangMakan();
                bicara(b + " dimasukkan ke tas ransel jadi bekal."); });
        }
        tombol("Keluar Ruang Makan", v -> menuRumah());
        bicara("Di ruang makan, di antara dapur dan ruang televisi. "
            + "Di sini ada meja makan dan kursi. "
            + (mejaMakan.isEmpty() ? "Mejanya kosong."
                : "Di meja ada " + String.join(", ", mejaMakan)
                    + ". Bisa langsung dimakan atau diminum, "
                    + "atau dimasukkan ke tas ransel."));
    }

    void menuKamarMandi() {
        bersih();
        teksInfo.setText("Kamar Mandi\n" + teksJam()
            + "\nBak mandi, gayung, sabun, sampo, sikat gigi, pasta gigi, kloset");
        tombol("Mandi", v -> { tambahWaktu(15);
            stamina = Math.min(100, stamina + 5);
            bicara("Mandi pakai gayung, sabunan, sampoan. Segar, wangi. "
                + teksJam() + "."); });
        tombol("Gosok Gigi", v -> { tambahWaktu(5);
            bicara("Gosok gigi pakai sikat gigi dan pasta gigi. Bersih. "
                + teksJam() + "."); });
        tombol("Buang Air Besar", v -> { tambahWaktu(10);
            bicara("Buang air besar di kloset. Lega. Jangan lupa disiram. "
                + teksJam() + "."); });
        tombol("Keluar Kamar Mandi", v -> menuRumah());
        bicara("Di dalam kamar mandi. " + teksJam()
            + ". Ada bak mandi, gayung, sabun, sampo, sikat gigi, pasta gigi, "
            + "dan kloset. Mau mandi, gosok gigi, buang air besar, atau keluar?");
    }

    void menuRuangTv() {
        bersih();
        teksInfo.setText("Ruang Televisi\n" + teksJam() + "\n"
            + (punyaTvBesar ? "Televisi besar" : "Televisi kecil")
            + ", tikar, kipas angin");
        tombol("Nyalakan Televisi", v -> { tambahWaktu(30);
            bicara("Televisi menyala. Berita Surabaya hari ini. "
                + teksTanggal() + ". " + teksJam() + "."); });
        tombol("Dengar Informasi Cuaca", v -> bicara(
            "Informasi cuaca dari televisi. " + teksTanggal() + ", "
            + teksJam() + ", cuaca " + cuaca.toLowerCase() + " di Surabaya."
            + (cuaca.equals("Hujan") ? " Bawa jas hujan, jalanan licin." : "")));
        tombol("Duduk Santai", v -> { tambahWaktu(30);
            stamina = Math.min(100, stamina + 10);
            bicara("Duduk santai di tikar. Stamina naik jadi " + stamina
                + ". " + teksJam() + "."); });
        if (sudahMenikah) tombol("Nonton Bareng Istri", v -> {
            tambahWaktu(30);
            bicara("Nonton televisi bareng " + namaIstri + ". " + teksJam() + "."); });
        tombol("Matikan Televisi", v -> bicara("Televisi dimatikan."));
        tombol("Keluar Ruang Televisi", v -> menuRumah());
        bicara("Di ruang televisi. " + teksJam() + ". Ada televisi "
            + (punyaTvBesar ? "besar" : "kecil")
            + ", tikar, dan kipas angin.");
    }

    void menuKeluarRumah() {
        bersih();
        teksInfo.setText("Di Luar Rumah\n" + teksJam()
            + "\nDi depan ada garasi\nCuaca: " + cuaca);
        tombol("Masuk Garasi, Ambil Motor", v -> menuGarasi());
        tombol("Masuk Rumah Lagi", v -> menuRumah());
        bicara("Sudah keluar rumah. Tampilan berubah. Di luar rumah, "
            + teksJam() + ", cuaca " + cuaca.toLowerCase()
            + ". Di depan ada garasi.");
    }
    void menuGarasi() {
        bersih();
        teksInfo.setText("Garasi\nKendaraan: "
            + String.join(", ", kendaraanDimiliki)
            + "\nDipakai: " + kendaraanDipakai
            + "\nKondisi: " + kondisiKendaraan + " persen");
        tombol("Ambil Motor Bebek Gigi 4", v -> pakaiKendaraan(
            "Motor Bebek", false, true, 4, 80));
        for (String[] m : daftarMotor) if (kendaraanDimiliki.contains(m[0]))
            tombol("Ambil " + m[0], v -> pakaiKendaraan(m[0], false,
                !m[1].equals("Matik"), Integer.parseInt(m[2]),
                Integer.parseInt(m[3])));
        for (String[] m : daftarMobil) if (kendaraanDimiliki.contains(m[0]))
            tombol("Ambil " + m[0], v -> pakaiKendaraan(m[0], true, true, 6,
                Integer.parseInt(m[3])));
        tombol("Keluar Garasi", v -> menuKeluarRumah());
        bicara("Di dalam garasi. Kendaraan di sini: "
            + String.join(", ", kendaraanDimiliki) + ". Kondisi "
            + kondisiKendaraan + " persen. Ambil yang mana?");
    }
    void pakaiKendaraan(String nama, boolean mobil, boolean manual,
                        int gigiK, int maks) {
        kendaraanDipakai = nama; pakaiMobil = mobil;
        kendaraanManual = manual; jumlahGigi = gigiK;
        kecepatanMaksDipakai = maks; simpanProfile(); menuBerangkat();
        bicara("Ambil " + nama + " di garasi. Sekarang sudah naik "
            + (mobil ? "mobil" : "motor") + ". "
            + (manual ? "Giginya " + gigiK + ". " : "Matik. ")
            + "Mau menuju ke mana?");
    }

    void menuBerangkat() {
        bersih();
        teksInfo.setText("Sudah naik " + kendaraanDipakai + "\n" + teksTanggal()
            + "\n" + teksJam() + "\nCuaca: " + cuaca + "\n" + teksBadan()
            + "\n" + teksSaldo() + "\nMau menuju ke mana?");
        tombol("Menuju Pangkalan Ojek", v -> menuPangkalan());
        tombol("Menuju " + namaSwalayan, v -> menuSwalayan());
        tombol("Menuju " + namaSerbaguna, v -> menuSerbaguna());
        tombol("Menuju " + namaSPBU, v -> menuSPBU());
        tombol("Menuju Warung Makan", v -> menuWarung());
        tombol("Menuju Showroom", v -> menuShowroom());
        tombol("Menuju Bengkel", v -> menuBengkel());
        tombol("Tas Ransel", v -> menuTas(this::menuBerangkat));
        tombol("Turun Motor, Pulang ke Rumah", v -> menuRumah());
        tombol("Keluar Game", v -> menuKeluarGame());
        bicara("Sudah naik " + kendaraanDipakai + ". " + teksJam()
            + ". Tujuan-tujuannya: pangkalan ojek, " + namaSwalayan + ", "
            + namaSerbaguna + ", " + namaSPBU
            + ", warung makan, showroom, bengkel. Mau menuju ke mana?"
            + peringatanBadan());
    }

    void menuBengkel() {
        bersih();
        teksInfo.setText("Bengkel\n" + teksJam() + "\nKendaraan: "
            + kendaraanDipakai + "\nKondisi: " + kondisiKendaraan
            + " persen\n" + teksSaldo());
        tombol("Tambal Ban Rp20.000", v -> servisBengkel("Tambal ban",20000,20));
        tombol("Ganti Ban Rp150.000", v -> servisBengkel("Ganti ban baru",150000,40));
        tombol("Servis Kendaraan Rp100.000", v -> servisBengkel("Servis kendaraan",100000,100));
        tombol("Ganti Oli Rp50.000", v -> servisBengkel("Ganti oli",50000,25));
        tombol("Isi Angin Ban Rp5.000", v -> servisBengkel("Isi angin ban",5000,5));
        tombol("Keluar Bengkel", v -> menuBerangkat());
        bicara("Di bengkel. Kondisi " + kendaraanDipakai + " "
            + kondisiKendaraan + " persen. Ada tambal ban, ganti ban, "
            + "servis kendaraan, ganti oli, isi angin ban.");
    }
    void servisBengkel(String layanan, int harga, int tambah) {
        if (totalUang < harga) bicara("Uang tidak cukup. " + layanan
            + " harganya " + formatRupiah(harga) + ".");
        else { uangKeluar(harga); tambahWaktu(30);
            kondisiKendaraan = Math.min(100, kondisiKendaraan + tambah);
            simpanProfile(); menuBengkel();
            bicara(layanan + " selesai. Bayar " + formatRupiah(harga)
                + ". Kondisi kendaraan sekarang " + kondisiKendaraan
                + " persen. " + teksJam() + "."); }
    }

    void menuPangkalan() {
        lokasiSekarang = "Terminal Joyoboyo";
        bersih();
        teksInfo.setText("Pangkalan Ojek Terminal Joyoboyo\n" + teksTanggal()
            + "\n" + teksJam() + "\nCuaca: " + cuaca + "\n" + teksBadan()
            + "\n" + teksSaldo());
        tombol("Ambil Order Dalam Kota", v -> cariOrderan(false));
        tombol("Ambil Order Luar Kota", v -> cariOrderan(true));
        tombol("Ke " + namaSPBU, v -> menuSPBU());
        tombol("Ke Bengkel", v -> menuBengkel());
        tombol("Tas Ransel", v -> menuTas(this::menuPangkalan));
        tombol("Kembali", v -> menuBerangkat());
        bicara("Sudah di pangkalan ojek Terminal Joyoboyo. " + teksJam()
            + ". Ada dua pilihan: ambil order dalam kota, atau ambil order "
            + "luar kota. Mau ambil yang mana?" + peringatanBadan());
    }

    void menuBarang(String judul, String[][] barang, Runnable kembali) {
        bersih();
        teksInfo.setText(judul + "\n" + teksJam() + "\n" + teksSaldo());
        for (String[] b : barang) {
            int harga = Integer.parseInt(b[1]);
            tombol(b[0] + " " + formatRupiah(harga), v -> {
                if (totalUang < harga) bicara("Uang tidak cukup buat " + b[0]
                    + ". Harganya " + formatRupiah(harga) + ".");
                else { uangKeluar(harga); tambahWaktu(5); isiTas.add(b[0]);
                    simpanProfile(); menuBarang(judul, barang, kembali);
                    bicara("Beli " + b[0]
                        + (b.length > 2 ? ", " + b[2] : "")
                        + ", bayar " + formatRupiah(harga)
                        + ". Masuk tas ransel. Nanti keluarkan di "
                        + (barangDapur(b[0]) ? "dapur ke rak bumbu."
                            : barangKulkas(b[0]) ? "kulkas."
                            : barangLemari(b[0]) ? "lemari pakaian."
                            : "rumah.")
                        + " " + teksJam() + ". Uang sekarang "
                        + formatRupiah(totalUang) + "."); } });
        }
        tombol("Kembali", v -> kembali.run());
        bicara(judul + ". Pilih itemnya satu-satu, warna dan modelnya "
            + "dijelaskan. Uang sekarang " + formatRupiah(totalUang) + ".");
    }

    void menuSwalayan() {
        bersih();
        teksInfo.setText(namaSwalayan + "\n" + teksJam()
            + "\nPilih lantai\n" + teksSaldo());
        tombol("Lantai 1", v -> menuSwalayanLantai1());
        tombol("Lantai 2 Baju Celana Sepatu", v -> menuSwalayanLantai2());
        tombol("Tas Ransel", v -> menuTas(this::menuSwalayan));
        tombol("Keluar " + namaSwalayan, v -> menuBerangkat());
        bicara("Masuk " + namaSwalayan + ". " + teksJam()
            + ". Ada lantai 1 dan lantai 2."
            + (sudahMenikah ? " Belanja bareng " + namaIstri + "." : ""));
    }
    void menuSwalayanLantai1() {
        bersih(); teksInfo.setText(namaSwalayan + " Lantai 1");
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
        bersih(); teksInfo.setText(namaSwalayan + " Lantai 2");
        tombol("Baju Celana Sepatu Cowok", v -> menuBarang(
            "Pakaian Cowok", pakaianPria, this::menuSwalayanLantai2));
        tombol("Baju Celana Sepatu Wanita", v -> menuBarang(
            "Pakaian Wanita", pakaianWanita, this::menuSwalayanLantai2));
        tombol("Kembali", v -> menuSwalayan());
        bicara("Lantai 2. Ada baju celana sepatu cowok dan wanita, "
            + "macam-macam warna dan modelnya, per item.");
    }

    void menuSerbaguna() {
        bersih();
        teksInfo.setText(namaSerbaguna + "\n" + teksJam() + "\n" + teksSaldo());
        tombol("Beli Spring Bed Rp1.500.000", v -> beliBarangRumah("spring bed",1500000));
        tombol("Beli Kulkas 2 Pintu Rp2.500.000", v -> beliBarangRumah("kulkas dua pintu",2500000));
        tombol("Beli Televisi Besar Rp2.000.000", v -> beliBarangRumah("televisi besar",2000000));
        tombol("Beli AC Rp3.000.000", v -> beliBarangRumah("AC",3000000));
        tombol("Beli Kipas Angin Rp300.000", v -> beliBarangRumah("kipas angin",300000));
        tombol("Beli Jas Hujan Rp50.000", v -> {
            if (totalUang < 50000) bicara("Uang tidak cukup.");
            else { uangKeluar(50000); isiTas.add("Jas Hujan");
                simpanProfile(); menuSerbaguna();
                bicara("Beli jas hujan, masuk tas ransel. Berguna waktu hujan."); } });
        tombol("Keluar " + namaSerbaguna, v -> menuBerangkat());
        bicara("Masuk " + namaSerbaguna + ". Ada spring bed, kulkas dua pintu, "
            + "televisi besar, AC, kipas angin, jas hujan.");
    }
    void beliBarangRumah(String barang, int harga) {
        boolean sudah = (barang.equals("spring bed") && punyaSpringBed)
            || (barang.equals("kulkas dua pintu") && punyaKulkas2Pintu)
            || (barang.equals("televisi besar") && punyaTvBesar)
            || (barang.equals("AC") && punyaAC);
        if (sudah) bicara("Sudah punya " + barang + " di rumah.");
        else if (totalUang < harga) bicara("Uang belum cukup. " + barang
            + " harganya " + formatRupiah(harga) + ".");
        else { uangKeluar(harga); tambahWaktu(15);
            if (barang.equals("spring bed")) punyaSpringBed = true;
            if (barang.equals("kulkas dua pintu")) punyaKulkas2Pintu = true;
            if (barang.equals("televisi besar")) punyaTvBesar = true;
            if (barang.equals("AC")) punyaAC = true;
            simpanProfile(); menuSerbaguna();
            bicara(barang + " dibeli dan diantar ke rumah Jalan Bumi Arjo."); }
    }

    void menuSPBU() {
        bersih();
        int hargaFull = pakaiMobil ? 200000 : 30000;
        teksInfo.setText(namaSPBU + "\n" + teksJam() + "\nBensin: " + bensin
            + " persen\nPer liter Rp10.000, penuh " + formatRupiah(hargaFull)
            + "\n" + teksSaldo());
        for (int liter = 1; liter <= 5; liter++) {
            final int l = liter;
            tombol("Beli " + l + " Liter " + formatRupiah(l * 10000), v -> {
                if (bensin >= 100) bicara("Bensin sudah penuh.");
                else if (totalUang < l * 10000) bicara("Uang tidak cukup. "
                    + l + " liter harganya " + formatRupiah(l * 10000)
                    + ", uang sekarang " + formatRupiah(totalUang) + ".");
                else { uangKeluar(l * 10000); tambahWaktu(5);
                    bensin = Math.min(100, bensin + l * 10);
                    simpanProfile(); menuSPBU();
                    bicara("Beli " + l + " liter, bayar "
                        + formatRupiah(l * 10000) + ". Bensin sekarang "
                        + bensin + " persen."); } });
        }
        tombol("Isi Penuh " + formatRupiah(hargaFull), v -> {
            if (bensin >= 100) bicara("Bensin sudah penuh.");
            else if (totalUang < hargaFull) bicara("Uang tidak cukup. "
                + "Harganya " + formatRupiah(hargaFull) + ".");
            else { uangKeluar(hargaFull); tambahWaktu(10); bensin = 100;
                simpanProfile(); menuSPBU();
                bicara("Isi penuh. Bensin 100 persen. Uang sekarang "
                    + formatRupiah(totalUang) + "."); } });
        tombol("Isi Angin Ban", v -> bicara("Ban diisi angin. Jalan enteng."));
        tombol("Ke Toilet " + namaSPBU, v -> { tambahWaktu(10);
            bicara("Ke toilet. Lega. " + teksJam() + "."); });
        tombol("Keluar " + namaSPBU, v -> menuBerangkat());
        bicara("Di " + namaSPBU + ". Bensin " + bensin + " persen. "
            + "Ada beli 1 liter, 2 liter, 3 liter, 4 liter, 5 liter, "
            + "dan isi penuh.");
    }

    void menuWarung() {
        bersih();
        teksInfo.setText("Warung Makan\n" + teksJam()
            + "\nMenu dan minuman lengkap\n" + teksBadan() + "\n" + teksSaldo());
        for (String[] m : menuWarung) {
            int harga = Integer.parseInt(m[1]);
            tombol(m[0] + " " + formatRupiah(harga),
                v -> menuPilihanWarung(m[0], harga));
        }
        tombol("Keluar Warung", v -> menuBerangkat());
        bicara("Di warung makan. " + teksJam() + ". Lapar " + lapar
            + ", stamina " + stamina + ". Mau pesan apa?");
    }
    void menuPilihanWarung(String makanan, int harga) {
        bersih();
        teksInfo.setText(makanan + " " + formatRupiah(harga));
        tombol(labelMakanMinum(makanan) + " di Warung", v -> {
            if (totalUang < harga) bicara("Uang tidak cukup.");
            else { uangKeluar(harga); makanMinum(makanan); tambahWaktu(15);
                simpanProfile(); menuWarung();
                bicara(makanan + " " + kataMakanMinum(makanan) + " di warung. "
                    + (minuman(makanan) ? "Segar. " : "Kenyang. ")
                    + "Lapar " + lapar + ", stamina " + stamina + ". "
                    + teksJam() + "."); } });
        tombol("Bungkus, Masuk Tas Ransel", v -> {
            if (totalUang < harga) bicara("Uang tidak cukup.");
            else { uangKeluar(harga); tambahWaktu(5); isiTas.add(makanan);
                simpanProfile(); menuWarung();
                bicara(makanan + " dibungkus, masuk tas ransel buat bekal."); } });
        tombol("Kembali", v -> menuWarung());
        bicara(makanan + ". " + labelMakanMinum(makanan)
            + " di warung, atau dibungkus masuk tas ransel?");
    }

    void menuShowroom() {
        bersih();
        teksInfo.setText("Showroom\n" + teksJam() + "\n" + teksSaldo());
        tombol("Motor", v -> menuDaftarKendaraan("Motor", daftarMotor, false));
        tombol("Mobil", v -> menuDaftarKendaraan("Mobil", daftarMobil, true));
        tombol("Keluar Showroom", v -> menuBerangkat());
        bicara("Masuk showroom. Ada Motor dan Mobil. Harganya murah.");
    }
    void menuDaftarKendaraan(String judul, String[][] daftar, boolean mobil) {
        bersih(); teksInfo.setText("Showroom " + judul);
        for (String[] k : daftar)
            tombol(k[0] + " " + formatRupiah(Integer.parseInt(k[4])),
                v -> menuDetailKendaraan(k, daftar, mobil));
        tombol("Kembali", v -> menuShowroom());
        bicara("Daftar " + judul.toLowerCase() + " terkini di Indonesia.");
    }
    void menuDetailKendaraan(String[] k, String[][] daftar, boolean mobil) {
        int harga = Integer.parseInt(k[4]);
        int hargaJual = harga * 7 / 10;
        boolean punya = kendaraanDimiliki.contains(k[0]);
        bersih();
        teksInfo.setText(k[0] + "\nJenis: " + k[1]
            + (k[2].equals("0") ? "\nMatik" : "\nGigi " + k[2])
            + "\nMaksimal " + k[3] + " km/jam\nHarga beli "
            + formatRupiah(harga) + "\nHarga jual " + formatRupiah(hargaJual)
            + (punya ? "\nSudah punya, ada di garasi" : "\nBelum punya")
            + "\n" + teksSaldo());
        tombol("Beli " + k[0], v -> {
            if (punya) bicara("Sudah punya " + k[0] + ", ada di garasi.");
            else if (totalUang < harga) bicara("Uang belum cukup. Harganya "
                + formatRupiah(harga) + ".");
            else { uangKeluar(harga); tambahWaktu(30);
                kendaraanDimiliki.add(k[0]); kondisiKendaraan = 100;
                simpanProfile(); menuDetailKendaraan(k, daftar, mobil);
                bicara("Selamat, " + k[0] + " dibeli. Masuk garasi."); } });
        tombol("Jual " + k[0], v -> {
            if (!punya) bicara("Belum punya " + k[0] + ".");
            else { kendaraanDimiliki.remove(k[0]); uangMasuk(hargaJual);
                tambahWaktu(15);
                if (kendaraanDipakai.equals(k[0])) {
                    kendaraanDipakai = "Motor Bebek"; pakaiMobil = false;
                    kendaraanManual = true; jumlahGigi = 4;
                    kecepatanMaksDipakai = 80; }
                simpanProfile(); menuDetailKendaraan(k, daftar, mobil);
                bicara(k[0] + " dijual, dapat " + formatRupiah(hargaJual) + "."); } });
        if (punya) tombol("Pakai " + k[0], v -> pakaiKendaraan(k[0], mobil,
            !k[1].equals("Matik"), Integer.parseInt(k[2]),
            Integer.parseInt(k[3])));
        tombol("Kembali", v -> menuDaftarKendaraan(
            mobil ? "Mobil" : "Motor", daftar, mobil));
        bicara(k[0] + ", " + k[1]
            + (k[2].equals("0") ? ", matik" : ", gigi " + k[2])
            + ", maksimal " + k[3] + " kilometer per jam. Harga beli "
            + formatRupiah(harga) + ". Mau beli atau jual?");
    }

    String[] tujuanSesuaiJenis(String jenis) {
        ArrayList<String[]> cocok = new ArrayList<>();
        for (String[] l : daftarLokasi) {
            String n = l[0].toLowerCase(); boolean masuk = false;
            if (jenis.equals("Anak Sekolah"))
                masuk = n.startsWith("sma") || n.startsWith("smk")
                    || n.startsWith("smp");
            else if (jenis.equals("Mahasiswa"))
                masuk = n.contains("universitas") || n.contains("its")
                    || n.contains("politeknik") || n.contains("uin")
                    || n.contains("stiesia");
            else if (jenis.equals("Ibu-Ibu Bawa Belanjaan"))
                masuk = n.startsWith("pasar");
            else if (jenis.equals("Turis"))
                masuk = n.contains("taman") || n.contains("museum")
                    || n.contains("monumen") || n.contains("kenjeran")
                    || n.contains("kebun binatang") || n.contains("alun")
                    || n.contains("kampung") || n.contains("masjid ampel");
            else if (jenis.equals("Orang Tua"))
                masuk = n.contains("masjid") || n.contains("gereja")
                    || n.startsWith("pasar") || n.startsWith("rs");
            else if (jenis.equals("Orang Kantoran Buru-Buru"))
                masuk = n.contains("tunjungan") || n.contains("plaza")
                    || n.contains("mall") || n.contains("kawasan")
                    || n.contains("stasiun") || n.contains("bandara");
            if (masuk && !l[0].equals(lokasiSekarang)) cocok.add(l);
        }
        if (cocok.isEmpty())
            return daftarLokasi[acak.nextInt(daftarLokasi.length)];
        return cocok.get(acak.nextInt(cocok.size()));
    }

    void cariOrderan(boolean luarKotaDipilih) {
        if (lapar <= 0) { bicara("Lapar habis. Makan dulu baru bisa "
            + "terima orderan."); menuPangkalan(); return; }
        if (stamina <= 0) { bicara("Stamina habis. Pulang istirahat dulu.");
            menuPangkalan(); return; }
        orderanLuarKota = luarKotaDipilih;
        penumpangSpesial = !luarKotaDipilih && !sudahMenikah
            && orderSejakSpesial >= 3;
        if (penumpangSpesial) {
            penumpang = wanitaSpesial;
            jenisPenumpang = "Penumpang Wanita Spesial";
            String[] t;
            do { t = daftarLokasi[acak.nextInt(daftarLokasi.length)]; }
            while (t[0].equals(lokasiSekarang));
            tujuan = t[0]; jarakKm = Integer.parseInt(t[1]);
        } else {
            penumpang = pilih(daftarPenumpang);
            jenisPenumpang = luarKotaDipilih ? "Penumpang Biasa"
                : pilih(jenisPenumpangDaftar);
            if (orderanLuarKota) {
                String[] t = tujuanLuarKota[acak.nextInt(tujuanLuarKota.length)];
                tujuan = t[0]; jarakKm = Integer.parseInt(t[1]);
            } else {
                String[] t = tujuanSesuaiJenis(jenisPenumpang);
                tujuan = t[0]; jarakKm = Integer.parseInt(t[1]);
            }
        }
        ruteDipakai = tentukanRute(tujuan, orderanLuarKota);
        tarif = jarakKm * (pakaiMobil ? 5000 : 3000);
        if (jenisPenumpang.equals("Anak Sekolah")) tarif = tarif * 70 / 100;
        if (jenisPenumpang.equals("Orang Kantoran Buru-Buru"))
            tarif = tarif * 150 / 100;
        if (jenisPenumpang.equals("Turis")) tarif = tarif * 140 / 100;
        if (orderanLuarKota) tarif += 20000;
        if (cuaca.equals("Hujan")) tarif = tarif * 120 / 100;
        if (faseJam().equals("malam")) tarif = tarif * 120 / 100;

        bersih();
        teksInfo.setText("Orderan masuk!\n" + teksTanggal() + "\n" + teksJam()
            + "\nCuaca: " + cuaca + "\n"
            + (orderanLuarKota ? "ORDERAN LUAR KOTA\n" : "ORDERAN DALAM KOTA\n")
            + "Jenis penumpang: " + jenisPenumpang + "\nPenumpang: "
            + penumpang + "\n"
            + (penumpangSpesial ? "Hatinya berwarna " + warnaHati() + "\n" : "")
            + "Dari: " + lokasiSekarang + "\nKe: " + tujuan + "\nRute: "
            + String.join(", ", ruteDipakai) + "\nJarak: " + jarakKm
            + " kilometer\nTarif: " + formatRupiah(tarif) + "\nBensin: "
            + bensin + " persen\n" + teksBadan());
        tombol("Terima Orderan", v -> {
            if (bensin < 20) bicara("Bensin tinggal " + bensin
                + " persen. Isi dulu di " + namaSPBU + ".");
            else if (kondisiKendaraan < 15) bicara("Kondisi kendaraan "
                + kondisiKendaraan + " persen, bahaya. Servis dulu di bengkel.");
            else mulaiMengemudi(); });
        tombol("Tolak, Cari Lagi", v -> cariOrderan(orderanLuarKota));
        tombol("Ganti Pilihan Order", v -> menuPangkalan());
        tombol("Ke " + namaSPBU, v -> menuSPBU());
        tombol("Ke Bengkel", v -> menuBengkel());
        tombol("Kembali", v -> menuBerangkat());
        String pesanJenis = "";
        if (jenisPenumpang.equals("Anak Sekolah"))
            pesanJenis = "Anak sekolah, ongkosnya lebih murah. ";
        else if (jenisPenumpang.equals("Mahasiswa"))
            pesanJenis = "Mahasiswa, tujuannya kampus. ";
        else if (jenisPenumpang.equals("Orang Kantoran Buru-Buru"))
            pesanJenis = "Orang kantoran buru-buru, ongkosnya besar, minta cepat. ";
        else if (jenisPenumpang.equals("Ibu-Ibu Bawa Belanjaan"))
            pesanJenis = "Ibu-ibu bawa belanjaan banyak, minta pelan-pelan. ";
        else if (jenisPenumpang.equals("Orang Tua"))
            pesanJenis = "Orang tua, minta pelan-pelan saja. ";
        else if (jenisPenumpang.equals("Turis"))
            pesanJenis = "Turis, mau lihat tempat wisata Surabaya, ongkosnya besar. ";
        bicara("Orderan " + (orderanLuarKota ? "luar kota" : "dalam kota")
            + " masuk. " + teksJam() + ". Cuaca " + cuaca.toLowerCase() + ". "
            + (cuaca.equals("Hujan") ? "Hujan, ongkos naik. " : "")
            + (faseJam().equals("malam") ? "Malam, ongkos naik. " : "")
            + pesanJenis
            + (penumpangSpesial
                ? "Penumpang perempuan, namanya " + penumpang
                    + ". Hatinya berwarna " + warnaHati() + ". "
                : "Penumpang " + penumpang + ". ")
            + "Dari " + lokasiSekarang + " ke " + tujuan + ". Rutenya lewat "
            + String.join(", ", ruteDipakai) + ". Jarak " + jarakKm
            + " kilometer. Tarif " + formatRupiah(tarif)
            + ". Terima atau tolak?");
    }

    void ngobrol() {
        if (penumpangSpesial && !sudahMenikah) {
            rasaCinta = Math.min(100, rasaCinta + 5);
            bicara(obrolanCinta[urutanObrolan % obrolanCinta.length]
                + " Hatinya berwarna " + warnaHati() + ".");
            urutanObrolan++;
        } else if (jenisPenumpang.equals("Turis"))
            bicara("Turisnya tanya tempat wisata Surabaya. Mas jawab, "
                + "Kebun Binatang, Kenjeran, Tugu Pahlawan, Jalan Tunjungan.");
        else if (jenisPenumpang.equals("Mahasiswa"))
            bicara("Mahasiswanya cerita soal kuliah dan tugas.");
        else if (jenisPenumpang.equals("Anak Sekolah"))
            bicara("Anak sekolahnya cerita soal pelajaran hari ini.");
        else if (jenisPenumpang.equals("Orang Kantoran Buru-Buru"))
            bicara("Orang kantorannya bilang, cepat ya Mas, saya ada rapat.");
        else if (jenisPenumpang.equals("Ibu-Ibu Bawa Belanjaan"))
            bicara("Ibunya cerita harga cabai dan bawang di pasar.");
        else if (jenisPenumpang.equals("Orang Tua"))
            bicara("Orang tuanya bilang, pelan-pelan saja Nak.");
        else bicara(penumpang + " bilang, terima kasih ya Mas "
            + namaKarakter + ", jalannya enak.");
    }

    void mulaiMengemudi() {
        sedangMengemudi = true; mesinMenyala = false;
        kecepatan = 0; gigi = 0; gasTerkunci = false;
        sisaMeter = jarakKm * 1000;
        urutanJalan = 0; jarakSejakJalan = 0; hitungDetik = 0;
        adaRintangan = false; lampuMerah = false; palangKeretaTurun = false;
        jedaKejadian = 20; sudahDiingatkanHujan = false;
        sudahDiingatkanLampu = false;
        menuKemudi();
        String pesan = "Penumpang sudah naik. " + jenisPenumpang + ", "
            + penumpang + ". " + teksJam() + ". Cuaca "
            + cuaca.toLowerCase() + ". ";
        if (cuaca.equals("Hujan"))
            pesan += "Sekarang turun hujan, segera pakai jas hujan. ";
        if (faseJam().equals("malam"))
            pesan += "Ini sudah malam. Nyalakan lampu kendaraan kamu agar "
                + "jalan terlihat terang. ";
        pesan += "Rute ke " + tujuan + " lewat "
            + String.join(", ", ruteDipakai)
            + ". Tekan Starter, baru Gas. Jarak " + jarakKm + " kilometer."
            + (penumpangSpesial ? " Jangan lupa ngobrol sama " + penumpang + "." : "");
        bicara(pesan);
    }

    void menuKemudi() {
        bersih(); perbaruiKemudi();
        tombol("Starter", v -> {
            if (mesinMenyala) bicara("Mesin sudah menyala.");
            else { mesinMenyala = true; perbaruiKemudi();
                bicara("Cekrek, brum brum. Mesin " + kendaraanDipakai
                    + " menyala. Tekan Gas untuk jalan."); } });
        tombol("Matikan Mesin", v -> {
            mesinMenyala = false; kecepatan = 0; gasTerkunci = false; gigi = 0;
            if (tombolKunciGas != null) tombolKunciGas.setText("Kunci Gas");
            perbaruiKemudi(); bicara("Mesin dimatikan."); });
        tombol("Gas", v -> tekanGas());
        tombolKunciGas = new Button(this);
        tombolKunciGas.setText(gasTerkunci ? "Lepas Kunci Gas" : "Kunci Gas");
        tombolKunciGas.setTextSize(18);
        tombolKunciGas.setOnClickListener(v -> kunciGas());
        layout.addView(tombolKunciGas);
        tombol("Rem", v -> { kecepatan = 0; gasTerkunci = false; gigi = 0;
            if (tombolKunciGas != null) tombolKunciGas.setText("Kunci Gas");
            perbaruiKemudi();
            bicara("Rem. Kendaraan berhenti."
                + (kendaraanManual ? " Gigi netral." : "")); });
        tombolBelokKiri = new Button(this);
        tombolBelokKiri.setText("Belok Kiri"); tombolBelokKiri.setTextSize(18);
        tombolBelokKiri.setOnClickListener(v -> belok("kiri"));
        layout.addView(tombolBelokKiri);
        tombolBelokKanan = new Button(this);
        tombolBelokKanan.setText("Belok Kanan"); tombolBelokKanan.setTextSize(18);
        tombolBelokKanan.setOnClickListener(v -> belok("kanan"));
        layout.addView(tombolBelokKanan);
        tombolJasHujan = new Button(this);
        tombolJasHujan.setText(jasHujanDipakai ? "Lepas Jas Hujan" : "Pakai Jas Hujan");
        tombolJasHujan.setTextSize(18);
        tombolJasHujan.setOnClickListener(v -> pakaiJasHujan());
        layout.addView(tombolJasHujan);
        tombolLampu = new Button(this);
        tombolLampu.setText(lampuMenyala ? "Matikan Lampu" : "Nyalakan Lampu");
        tombolLampu.setTextSize(18);
        tombolLampu.setOnClickListener(v -> nyalakanLampu());
        layout.addView(tombolLampu);
        tombol("Ngobrol Sama Penumpang", v -> ngobrol());
        tombol("Klakson", v -> bicara("Tin tin."));
        tombol("Dengar Sisa Jarak", v -> bicara("Sisa jarak " + sisaMeter
            + " meter lagi ke " + tujuan + ". " + teksJam() + ". Kecepatan "
            + kecepatan + " kilometer per jam"
            + (kendaraanManual ? ", gigi " + gigi : ", matik")
            + ". Bensin " + bensin + " persen. Kondisi kendaraan "
            + kondisiKendaraan + " persen. Stamina " + stamina + ", lapar "
            + lapar + ". Cuaca " + cuaca.toLowe