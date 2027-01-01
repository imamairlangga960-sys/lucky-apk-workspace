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

import java.util.Locale;
import java.util.Random;

public class MainActivity extends Activity implements TextToSpeech.OnInitListener {

    LinearLayout layout;
    TextView teksInfo;
    TextToSpeech tts;
    boolean ttsSiap = false;
    Handler handler = new Handler();
    Random acak = new Random();

    // Pengaturan
    String namaKarakter = "Imam";
    float kecepatanNarator = 1.0f;
    float nadaNarator = 1.0f;

    String[] daftarLokasi = {
        "Stasiun Gubeng", "Tunjungan Plaza", "Kampus UNAIR",
        "Pasar Atom", "Terminal Bungurasih", "Bandara Juanda",
        "Kebun Binatang Surabaya", "Pelabuhan Tanjung Perak",
        "Masjid Al Akbar", "Galaxy Mall", "Terminal Joyoboyo"
    };
    String[][] tujuanLuarKota = {
        {"Terminal Larangan Sidoarjo", "25"},
        {"Terminal Bunder Gresik", "22"},
        {"Terminal Kertajaya Mojokerto", "45"},
        {"Terminal Arjosari Malang", "85"},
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
    String[] obrolanCinta = {
        "Dia tersenyum. Katanya, enak ya diantar sama Mas, jalannya halus.",
        "Dia cerita tentang pekerjaannya. Mas mendengarkan sambil nyetir.",
        "Dia tertawa dengar cerita Mas. Suasananya jadi akrab.",
        "Dia bilang, kalau order lagi, maunya sama Mas saja.",
        "Dia tanya, Mas tinggal di mana. Mas jawab, di Jalan Bumi Arjo.",
        "Dia diam sebentar, lalu bilang, Mas orangnya sabar ya."
    };
    int urutanObrolan = 0;

    String lokasiSekarang = "Terminal Joyoboyo";
    // Awalnya cuma punya motor, mobil belum punya
    String kendaraanDipakai = "Motor";
    boolean pakaiMobil = false;
    boolean kendaraanManual = true;
    int kecepatanMaksDipakai = 80;
    boolean punyaMotorSport = false;
    boolean punyaMobil = false;
    boolean punyaMobilKeluarga = false;

    String penumpang = "";
    String tujuan = "";
    int jarakKm = 0;
    int tarif = 0;
    boolean orderanLuarKota = false;
    int totalUang = 0;
    int totalOrderan = 0;
    int bensin = 100;

    // Percintaan
    String wanitaSpesial = "";
    boolean penumpangSpesial = false;
    int orderSejakSpesial = 3;
    int rasaCinta = 0;
    boolean sudahMenikah = false;
    String namaIstri = "";

    // Barang rumah
    boolean punyaSpringBed = false;
    boolean punyaKulkas2Pintu = false;
    boolean punyaTvBesar = false;
    boolean punyaAC = false;

    boolean sedangMengemudi = false;
    int kecepatan = 0;
    int gigi = 0;
    boolean gasTerkunci = false;
    int sisaMeter = 0;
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
        ScrollView scroll = new ScrollView(this);
        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 40, 40, 40);
        scroll.addView(layout);
        setContentView(scroll);
        menuUtama();
        handler.postDelayed(this::jalanTerus, 1000);
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            tts.setLanguage(new Locale("id", "ID"));
            tts.setSpeechRate(kecepatanNarator);
            tts.setPitch(nadaNarator);
            ttsSiap = true;
            bicara("Selamat datang di OS Ojek Surabaya, Mas " + namaKarakter
                + ". Kakak di pangkalan Terminal Joyoboyo. "
                + "Cari orderan, atau pulang ke rumah di Jalan Bumi Arjo.");
        }
    }

    void bicara(String teks) {
        if (ttsSiap) tts.speak(teks, TextToSpeech.QUEUE_FLUSH, null, "ojol");
    }

    String pilih(String[] daftar) {
        return daftar[acak.nextInt(daftar.length)];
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

    // ---------- Pengaturan ----------

    void menuPengaturan() {
        bersih();
        teksInfo.setText("Pengaturan\n"
            + "Nama karakter: " + namaKarakter + "\n"
            + "Kecepatan narator: " + kecepatanNarator + "\n"
            + "Nada narator: " + nadaNarator);
        EditText isiNama = new EditText(this);
        isiNama.setHint("Tulis nama karakter");
        isiNama.setText(namaKarakter);
        isiNama.setTextSize(18);
        layout.addView(isiNama);
        tombol("Simpan Nama Karakter", v -> {
            String namaBaru = isiNama.getText().toString().trim();
            if (!namaBaru.isEmpty()) namaKarakter = namaBaru;
            menuPengaturan();
            bicara("Nama karakter sekarang Mas " + namaKarakter + ".");
        });
        tombol("Kecepatan Narator Lebih Cepat", v -> {
            kecepatanNarator = Math.min(2.0f, kecepatanNarator + 0.1f);
            if (ttsSiap) tts.setSpeechRate(kecepatanNarator);
            menuPengaturan();
            bicara("Kecepatan narator sekarang " + kecepatanNarator + ".");
        });
        tombol("Kecepatan Narator Lebih Lambat", v -> {
            kecepatanNarator = Math.max(0.5f, kecepatanNarator - 0.1f);
            if (ttsSiap) tts.setSpeechRate(kecepatanNarator);
            menuPengaturan();
            bicara("Kecepatan narator sekarang " + kecepatanNarator + ".");
        });
        tombol("Nada Narator Lebih Tinggi", v -> {
            nadaNarator = Math.min(2.0f, nadaNarator + 0.1f);
            if (ttsSiap) tts.setPitch(nadaNarator);
            menuPengaturan();
            bicara("Nada narator sekarang " + nadaNarator + ".");
        });
        tombol("Nada Narator Lebih Rendah", v -> {
            nadaNarator = Math.max(0.5f, nadaNarator - 0.1f);
            if (ttsSiap) tts.setPitch(nadaNarator);
            menuPengaturan();
            bicara("Nada narator sekarang " + nadaNarator + ".");
        });
        tombol("Tes Suara Narator", v -> bicara(
            "Halo Mas " + namaKarakter
            + ", ini suara narator OS Ojek Surabaya. "
            + "Kecepatan dan nadanya sudah enak belum?"));
        tombol("Kembali ke Menu", v -> menuUtama());
        bicara("Pengaturan. Nama karakter Mas " + namaKarakter
            + ". Di sini bisa ganti nama, atur kecepatan narator, "
            + "dan atur nada narator.");
    }

    // ---------- Menu utama ----------

    void menuUtama() {
        sedangMengemudi = false;
        bersih();
        teksInfo.setText("OS Ojek Surabaya\n"
            + "Mas " + namaKarakter + "\n"
            + "Lokasi: " + lokasiSekarang + "\n"
            + "Kendaraan: " + kendaraanDipakai + "\n"
            + "Bensin: " + bensin + " persen\n"
            + "Total uang: " + formatRupiah(totalUang) + "\n"
            + "Orderan selesai: " + totalOrderan
            + (sudahMenikah ? "\nIstri: " + namaIstri : ""));
        tombol("Cari Orderan di " + lokasiSekarang, v -> cariOrderan());
        tombol("Pulang ke Rumah Jalan Bumi Arjo", v -> menuRumah());
        tombol("Ke SPBU", v -> menuSPBU());
        tombol("Ke Toko Swalayan", v -> menuSwalayan());
        tombol("Ke Toko Serbaguna", v -> menuSerbaguna());
        tombol("Ke Showroom", v -> menuShowroom());
        tombol("Ke Garasi", v -> menuGarasi());
        tombol("Pengaturan", v -> menuPengaturan());
        tombol("Dengar Status", v -> bicara(
            "Mas " + namaKarakter + ". Uang " + formatRupiah(totalUang)
            + ". Bensin " + bensin + " persen. Kendaraan "
            + kendaraanDipakai + ". Orderan selesai " + totalOrderan
            + (sudahMenikah ? ". Istri namanya " + namaIstri
                            : ". Belum menikah") + "."));
    }

    // ---------- Rumah dan garasi ----------

    void menuRumah() {
        lokasiSekarang = "Jalan Bumi Arjo";
        bersih();
        teksInfo.setText("Rumah Jalan Bumi Arjo, Joyoboyo\n"
            + (sudahMenikah ? "Ada istri, " + namaIstri + "\n" : "Tinggal sendiri\n")
            + "Total uang: " + formatRupiah(totalUang));
        tombol("Ke Kamar Tidur", v -> bicara(punyaSpringBed
            ? "Kamar tidur. Tidur di spring bed empuk"
                + (punyaAC ? ", AC dingin" : "") + ". Nyenyak."
            : "Kamar tidur. Tidurnya masih di tempat tidur lipat. "
                + "Beli spring bed di toko serbaguna kalau ada uang."));
        tombol("Ke Kamar Mandi", v -> bicara(
            "Masuk kamar mandi. Mandi, gosok gigi, buang air besar. Segar lagi."));
        tombol("Ke Dapur", v -> bicara(sudahMenikah
            ? "Ke dapur. " + namaIstri + " sudah masak. Makan bareng."
            : "Ke dapur. Masak sendiri pakai kompor tungku, wajan satu, "
                + "spatula satu. Bahan di kulkas "
                + (punyaKulkas2Pintu ? "dua pintu" : "satu pintu") + "."));
        tombol("Ke Ruang Santai", v -> bicara(
            "Nonton televisi " + (punyaTvBesar ? "besar" : "kecil")
            + ". Ada informasi cuaca dan jalanan Surabaya."
            + (sudahMenikah ? " Nonton bareng " + namaIstri + "." : "")));
        if (sudahMenikah) tombol("Ngobrol Sama Istri", v -> bicara(
            namaIstri + " cerita hari ini. Mas " + namaKarakter
            + " cerita penumpang hari ini. Ketawa bareng."));
        tombol("Ke Garasi", v -> menuGarasi());
        tombol("Keluar Rumah", v -> {
            lokasiSekarang = "Terminal Joyoboyo";
            menuUtama();
            bicara("Keluar rumah, berangkat ke pangkalan Terminal Joyoboyo.");
        });
        bicara("Sampai di rumah Jalan Bumi Arjo. "
            + (sudahMenikah
                ? namaIstri + " menyambut. Selamat pulang, Mas " + namaKarakter + "."
                : "Rumah sepi, tinggal sendiri.")
            + " Ada kamar tidur, kamar mandi, dapur, ruang santai, garasi.");
    }

    void menuGarasi() {
        bersih();
        teksInfo.setText("Garasi\nKendaraan dipakai: " + kendaraanDipakai);
        tombol("Pakai Motor", v -> {
            kendaraanDipakai = "Motor";
            pakaiMobil = false; kendaraanManual = true;
            kecepatanMaksDipakai = 80;
            menuGarasi();
            bicara("Pakai motor. Gigi 1 sampai 5, maksimal 80.");
        });
        // Tombol kendaraan lain hanya muncul kalau sudah beli
        if (punyaMotorSport) tombol("Pakai Motor Sport", v -> {
            kendaraanDipakai = "Motor Sport";
            pakaiMobil = false; kendaraanManual = true;
            kecepatanMaksDipakai = 140;
            menuGarasi();
            bicara("Pakai motor sport. Maksimal 140.");
        });
        if (punyaMobil) tombol("Pakai Mobil", v -> {
            kendaraanDipakai = "Mobil";
            pakaiMobil = true; kendaraanManual = false;
            kecepatanMaksDipakai = 160;
            menuGarasi();
            bicara("Pakai mobil matik. Maksimal 160.");
        });
        if (punyaMobilKeluarga) tombol("Pakai Mobil Keluarga", v -> {
            kendaraanDipakai = "Mobil Keluarga";
            pakaiMobil = true; kendaraanManual = false;
            kecepatanMaksDipakai = 220;
            menuGarasi();
            bicara("Pakai mobil keluarga. Maksimal 220.");
        });
        tombol("Masuk Rumah", v -> menuRumah());
        tombol("Keluar Garasi ke Menu", v -> menuUtama());
        bicara("Di garasi. Yang dipakai sekarang " + kendaraanDipakai + "."
            + (!punyaMobil && !punyaMotorSport
                ? " Di garasi cuma ada motor. Mobil belum punya, "
                    + "beli dulu di showroom."
                : ""));
    }

    // ---------- SPBU, toko, showroom ----------

    void menuSPBU() {
        bersih();
        int hargaFull = pakaiMobil ? 200000 : 30000;
        teksInfo.setText("SPBU\nBensin: " + bensin + " persen\n"
            + "Per liter Rp10.000, penuh " + formatRupiah(hargaFull)
            + "\nTotal uang: " + formatRupiah(totalUang));
        tombol("Isi Bensin 1 Liter Rp10.000", v -> {
            if (bensin >= 100) bicara("Bensin sudah penuh.");
            else if (totalUang < 10000) bicara("Uang tidak cukup.");
            else {
                totalUang -= 10000;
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
                totalUang -= hargaFull;
                bensin = 100;
                menuSPBU();
                bicara("Bensin penuh. Bayar " + formatRupiah(hargaFull)
                    + ". Sisa uang " + formatRupiah(totalUang) + ".");
            }
        });
        tombol("Isi Angin Ban", v -> bicara("Ban diisi angin. Jalan enteng."));
        tombol("Ke Toilet SPBU", v -> bicara(
            "Ke toilet SPBU. Bisa mandi dan buang air besar. Lega."));
        tombol("Keluar SPBU", v -> menuUtama());
        bicara("Di SPBU. Bensin " + bensin + " persen.");
    }

    void menuSwalayan() {
        bersih();
        teksInfo.setText("Toko Swalayan\nKebutuhan rumah lengkap\n"
            + "Total uang: " + formatRupiah(totalUang));
        tombol("Beli Beras 5 Kilo Rp60.000", v -> belanja("beras", 60000, this::menuSwalayan));
        tombol("Beli Telur Rp25.000", v -> belanja("telur", 25000, this::menuSwalayan));
        tombol("Beli Minyak Goreng Rp20.000", v -> belanja("minyak goreng", 20000, this::menuSwalayan));
        tombol("Beli Sabun dan Sampo Rp15.000", v -> belanja("sabun dan sampo", 15000, this::menuSwalayan));
        tombol("Beli Kopi dan Gula Rp18.000", v -> belanja("kopi dan gula", 18000, this::menuSwalayan));
        tombol("Beli Mie Instan Rp4.000", v -> belanja("mie instan", 4000, this::menuSwalayan));
        tombol("Keluar Toko", v -> menuUtama());
        bicara("Masuk toko swalayan. Kebutuhan rumah lengkap."
            + (sudahMenikah ? " Belanja bareng " + namaIstri + "." : "")
            + " Mau beli apa?");
    }

    void menuSerbaguna() {
        bersih();
        teksInfo.setText("Toko Serbaguna\nRumah tangga dan elektronik\n"
            + "Total uang: " + formatRupiah(totalUang));
        tombol("Beli Spring Bed Rp1.500.000", v -> {
            if (punyaSpringBed) bicara("Sudah punya spring bed.");
            else if (totalUang < 1500000) bicara("Uang belum cukup, 1 juta 500 ribu.");
            else {
                totalUang -= 1500000; punyaSpringBed = true;
                menuSerbaguna();
                bicara("Spring bed dibeli. Tempat tidur lipat pensiun.");
            }
        });
        tombol("Beli Kulkas 2 Pintu Rp2.500.000", v -> {
            if (punyaKulkas2Pintu) bicara("Sudah punya kulkas dua pintu.");
            else if (totalUang < 2500000) bicara("Uang belum cukup, 2 juta 500 ribu.");
            else {
                totalUang -= 2500000; punyaKulkas2Pintu = true;
                menuSerbaguna();
                bicara("Kulkas dua pintu dibeli.");
            }
        });
        tombol("Beli Televisi Besar Rp2.000.000", v -> {
            if (punyaTvBesar) bicara("Sudah punya televisi besar.");
            else if (totalUang < 2000000) bicara("Uang belum cukup, 2 juta.");
            else {
                totalUang -= 2000000; punyaTvBesar = true;
                menuSerbaguna();
                bicara("Televisi besar dibeli.");
            }
        });
        tombol("Beli AC Rp3.000.000", v -> {
            if (punyaAC) bicara("Sudah punya AC.");
            else if (totalUang < 3000000) bicara("Uang belum cukup, 3 juta.");
            else {
                totalUang -= 3000000; punyaAC = true;
                menuSerbaguna();
                bicara("AC dibeli, dipasang di kamar tidur. Dingin.");
            }
        });
        tombol("Beli Jas Hujan Rp50.000", v -> belanja("jas hujan", 50000, this::menuSerbaguna));
        tombol("Beli Helm Baru Rp150.000", v -> belanja("helm baru", 150000, this::menuSerbaguna));
        tombol("Keluar Toko", v -> menuUtama());
        bicara("Masuk toko serbaguna. Ada spring bed, kulkas dua pintu, "
            + "televisi besar, AC. Uang " + formatRupiah(totalUang) + ".");
    }

    void belanja(String barang, int harga, Runnable kembali) {
        if (totalUang < harga) {
            bicara("Uang tidak cukup buat " + barang
                + ". Harganya " + formatRupiah(harga) + ".");
        } else {
            totalUang -= harga;
            kembali.run();
            bicara("Beli " + barang + ", bayar " + formatRupiah(harga)
                + ". Sisa uang " + formatRupiah(totalUang) + ".");
        }
    }

    void menuShowroom() {
        bersih();
        teksInfo.setText("Showroom\nSegala motor dan mobil, harga murah\n"
            + "Kendaraan sekarang: " + kendaraanDipakai + "\n"
            + "Total uang: " + formatRupiah(totalUang));
        tombol("Beli Motor Sport Rp5.000.000, Maksimal 140", v -> {
            if (punyaMotorSport) bicara("Sudah punya motor sport, di garasi.");
            else if (totalUang < 5000000) bicara(
                "Harganya 5 juta. Uang " + formatRupiah(totalUang) + ", belum cukup.");
            else {
                totalUang -= 5000000; punyaMotorSport = true;
                kendaraanDipakai = "Motor Sport";
                pakaiMobil = false; kendaraanManual = true;
                kecepatanMaksDipakai = 140;
                menuShowroom();
                bicara("Selamat, motor sport baru. Motor lama tetap di garasi.");
            }
        });
        tombol("Beli Mobil Rp15.000.000, Maksimal 160", v -> {
            if (punyaMobil) bicara("Sudah punya mobil, di garasi.");
            else if (totalUang < 15000000) bicara(
                "Harganya 15 juta. Uang " + formatRupiah(totalUang) + ", belum cukup.");
            else {
                totalUang -= 15000000; punyaMobil = true;
                kendaraanDipakai = "Mobil";
                pakaiMobil = true; kendaraanManual = false;
                kecepatanMaksDipakai = 160;
                menuShowroom();
                bicara("Selamat, sekarang baru punya mobil. "
                    + "Bisa bergantian motor dan mobil di garasi.");
            }
        });
        tombol("Beli Mobil Keluarga Rp25.000.000, Maksimal 220", v -> {
            if (punyaMobilKeluarga) bicara("Sudah punya mobil keluarga, di garasi.");
            else if (totalUang < 25000000) bicara(
                "Harganya 25 juta. Uang " + formatRupiah(totalUang) + ", belum cukup.");
            else {
                totalUang -= 25000000; punyaMobilKeluarga = true;
                kendaraanDipakai = "Mobil Keluarga";
                pakaiMobil = true; kendaraanManual = false;
                kecepatanMaksDipakai = 220;
                menuShowroom();
                bicara("Selamat, mobil keluarga baru. Maksimal 220.");
            }
        });
        tombol("Keluar Showroom", v -> menuUtama());
        bicara("Masuk showroom. Motor sport 5 juta, mobil 15 juta, "
            + "mobil keluarga 25 juta. Uang " + formatRupiah(totalUang) + ".");
    }

    // ---------- Orderan dan percintaan ----------

    void cariOrderan() {
        penumpangSpesial = !sudahMenikah && orderSejakSpesial >= 3;
        if (penumpangSpesial) {
            penumpang = wanitaSpesial;
            orderanLuarKota = false;
            do {
                tujuan = pilih(daftarLokasi);
            } while (tujuan.equals(lokasiSekarang));
            jarakKm = 2 + acak.nextInt(4);
        } else {
            penumpang = pilih(daftarPenumpang);
            orderanLuarKota = acak.nextInt(10) < 3;
            if (orderanLuarKota) {
                String[] t = tujuanLuarKota[acak.nextInt(tujuanLuarKota.length)];
                tujuan = t[0];
                jarakKm = Integer.parseInt(t[1]);
            } else {
                do {
                    tujuan = pilih(daftarLokasi);
                } while (tujuan.equals(lokasiSekarang));
                jarakKm = 2 + acak.nextInt(4);
            }
        }
        tarif = jarakKm * (pakaiMobil ? 5000 : 3000);
        if (orderanLuarKota) tarif += 20000;

        bersih();
        teksInfo.setText("Orderan masuk!\n"
            + (orderanLuarKota ? "ORDERAN LUAR KOTA\n" : "")
            + "Penumpang: " + penumpang + "\n"
            + "Dari: " + lokasiSekarang + "\nKe: " + tujuan + "\n"
            + "Jarak: " + jarakKm + " kilometer\n"
            + "Tarif: " + formatRupiah(tarif) + "\n"
            + "Bensin: " + bensin + " persen");
        tombol("Terima Orderan", v -> {
            if (bensin < 20) bicara("Bensin tinggal " + bensin
                + " persen. Isi dulu di SPBU.");
            else mulaiMengemudi();
        });
        tombol("Tolak, Cari Lagi", v -> cariOrderan());
        tombol("Ke SPBU Isi Bensin", v -> menuSPBU());
        tombol("Kembali ke Menu", v -> menuUtama());
        bicara("Orderan masuk. "
            + (orderanLuarKota ? "Ini orderan luar kota. " : "")
            + (penumpangSpesial
                ? "Penumpang perempuan, namanya " + penumpang
                    + ". Ini yang sering order sama Mas " + namaKarakter + ". "
                : "Penumpang " + penumpang + ". ")
            + "Dari " + lokasiSekarang + " ke " + tujuan
            + ". Jarak " + jarakKm + " kilometer. Tarif "
            + formatRupiah(tarif) + ". Terima atau tolak?");
    }

    void ngobrol() {
        if (penumpangSpesial && !sudahMenikah) {
            rasaCinta = Math.min(100, rasaCinta + 5);
            bicara(obrolanCinta[urutanObrolan % obrolanCinta.length]);
            urutanObrolan++;
        } else {
            bicara(penumpang + " bilang, terima kasih ya Mas "
                + namaKarakter + ", jalannya enak.");
        }
    }

    // ---------- Mengemudi ----------

    void mulaiMengemudi() {
        sedangMengemudi = true;
        kecepatan = 0; gigi = 0; gasTerkunci = false;
        sisaMeter = jarakKm * 1000;
        adaRintangan = false; lampuMerah = false; palangKeretaTurun = false;
        jedaKejadian = 20;
        menuKemudi();
        bicara("Berangkat ke " + tujuan + " naik " + kendaraanDipakai
            + (kendaraanManual ? ". Masuk gigi 1, tekan tombol Gas untuk jalan."
                               : ". Tekan tombol Gas untuk jalan.")
            + " Ada tombol Kunci Gas kalau mau jalan otomatis."
            + (penumpangSpesial ? " Jangan lupa ngobrol sama " + penumpang + "." : "")
            + " Jarak " + jarakKm + " kilometer.");
    }

    void menuKemudi() {
        bersih();
        perbaruiKemudi();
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
            + (kendaraanManual ? ", gigi " + gigi : "")
            + ". Bensin " + bensin + " persen."));
    }

    void perbaruiKemudi() {
        if (teksInfo == null) return;
        teksInfo.setText("Mengantar " + penumpang + " ke " + tujuan + "\n"
            + "Sisa jarak: " + sisaMeter + " meter\n"
            + "Kecepatan: " + kecepatan + " km/jam"
            + (kendaraanManual ? "\nGigi: " + gigi : "")
            + "\nBensin: " + bensin + " persen"
            + (gasTerkunci ? "\nGas terkunci" : ""));
    }

    int hitungGigi() {
        if (!kendaraanManual || kecepatan == 0) return 0;
        if (kecepatan <= 15) return 1;
        if (kecepatan <= 30) return 2;
        if (kecepatan <= 45) return 3;
        if (kecepatan <= 65) return 4;
        return 5;
    }

    void tekanGas() {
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
        gasTerkunci = !gasTerkunci;
        if (gasTerkunci && kecepatan == 0) kecepatan = 15;
        gigi = hitungGigi();
        if (tombolKunciGas != null)
            tombolKunciGas.setText(gasTerkunci ? "Lepas Kunci Gas" : "Kunci Gas");
        perbaruiKemudi();
        bicara(gasTerkunci
            ? "Gas terkunci. Kendaraan otomatis berjalan maju."
                + (kendaraanManual ? " Gigi " + gigi + "." : "")
                + " Kecepatan " + kecepatan + " kilometer per jam."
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
            ? "Belok " + arah + ". Berhasil menghindari " + r + ". Aman, jalan kosong."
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
            sisaMeter -= meterPerDetik * 5;

            if (acak.nextInt(10) == 0 && bensin > 0) bensin--;
            if (bensin <= 0) {
                sedangMengemudi = false;
                kecepatan = 0; gasTerkunci = false; gigi = 0;
                menuSPBU();
                bicara("Bensin habis. Kendaraan mogok. Dorong ke SPBU terdekat.");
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
                        + ". Masih jauh, santai saja. Nanti belok kiri atau belok kanan.");
                    if (tombolBelokKiri != null) {
                        tombolBelokKiri.requestFocus();
                        tombolBelokKiri.performAccessibilityAction(
                            AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS, null);
                    }
                } else if (kejadian == 1 && !lampuMerah) {
                    lampuMerah = true;
                    jedaKejadian = 60;
                    bicara("Di depan ada lampu merah, masih jauh. Siap-siap rem, berhenti.");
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
                }
            }
        }

        perbaruiKemudi();
        if (sisaMeter <= 0) sampaiTujuan();
    }

    void sampaiTujuan() {
        sedangMengemudi = false;
        kecepatan = 0; gasTerkunci = false; gigi = 0;
        totalUang += tarif;
        totalOrderan++;
        lokasiSekarang = tujuan;

        if (penumpangSpesial && !sudahMenikah) {
            rasaCinta = Math.min(100, rasaCinta + 15);
            orderSejakSpesial = 0;
        } else {
            orderSejakSpesial++;
        }

        if (penumpangSpesial && !sudahMenikah && rasaCinta >= 100) {
            bersih();
            teksInfo.setText("Sampai di " + tujuan + "\n"
                + penumpang + " turun, bayar " + formatRupiah(tarif) + "\n"
                + "Total uang: " + formatRupiah(totalUang));
            tombol("Terima, Menikah Sama " + penumpang, v -> {
                sudahMenikah = true;
                namaIstri = penumpang;
                penumpangSpesial = false;
                menuRumah();
                bicara("Selamat, Mas " + namaKarakter + " menikah sama "
                    + namaIstri + ". Sekarang " + namaIstri
                    + " tinggal di rumah Jalan Bumi Arjo.");
            });
            tombol("Tolak Dulu", v -> {
                rasaCinta = 70;
                penumpangSpesial = false;
                menuUtama();
                bicara("Mas " + namaKarakter + " menolak dulu. "
                    + penumpang + " sedih, tapi masih mau order lagi.");
            });
            bicara("Sampai di " + tujuan + ". " + penumpang
                + " turun dan membayar " + formatRupiah(tarif)
                + ". Tapi dia tidak langsung pergi. Narator memberi sinyal: "
                + "penumpangmu ini sering order sama kamu dan sering "
                + "interaksi sama kamu. Dia jatuh cinta dan ingin "
                + "mengajak menikah. Terima atau tolak?");
            return;
        }

        bersih();
        teksInfo.setText("Sampai di " + tujuan + "\n"
            + "Penumpang " + penumpang + " turun\n"
            + "Bayar: " + formatRupiah(tarif) + "\n"
            + "Total uang: " + formatRupiah(totalUang));
        tombol("Cari Orderan di " + lokasiSekarang, v -> cariOrderan());
        tombol("Pulang ke Rumah", v -> menuRumah());
        tombol("Kembali ke Menu", v -> menuUtama());
        bicara("Sampai di " + tujuan + ". Penumpang " + penumpang
            + " turun dan membayar " + formatRupiah(tarif)
            + ". Total uang sekarang " + formatRupiah(totalUang)
            + (penumpangSpesial
                ? ". " + penumpang + " senyum-senyum waktu turun."
                : ". Kakak sekarang di " + lokasiSekarang
                    + ", cari orderan di sini saja."));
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