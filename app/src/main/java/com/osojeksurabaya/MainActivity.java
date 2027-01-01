package com.osojeksurabaya;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.speech.tts.TextToSpeech;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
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

    // Data permainan
    String[] daftarLokasi = {
        "Stasiun Gubeng", "Tunjungan Plaza", "Kampus UNAIR",
        "Pasar Atom", "Terminal Bungurasih", "Bandara Juanda",
        "Kebun Binatang Surabaya", "Pelabuhan Tanjung Perak",
        "Masjid Al Akbar", "Galaxy Mall"
    };
    String[] daftarPenumpang = {
        "Budi", "Sari", "Agus", "Rina", "Dewi",
        "Joko", "Ani", "Rudi", "Maya", "Eko"
    };
    String[] rintangan = {
        "mobil mogok", "pohon tumbang", "gerobak bakso",
        "truk parkir", "jalan berlubang besar", "kucing menyeberang",
        "becak berhenti", "tumpukan pasir"
    };

    String lokasiSekarang = "Stasiun Gubeng";
    String kendaraanDipakai = "Motor";
    boolean pakaiMobil = false;
    boolean kendaraanManual = true;
    int kecepatanMaksDipakai = 80;

    String penumpang = "";
    String tujuan = "";
    int jarakKm = 0;
    int tarif = 0;
    int totalUang = 0;
    int totalOrderan = 0;

    // Kemudi
    boolean sedangMengemudi = false;
    int kecepatan = 0;
    int gigi = 0;
    boolean gasTerkunci = false;
    int sisaMeter = 0;
    Button tombolKunciGas;
    Button tombolBelokKiri;
    Button tombolBelokKanan;

    // Kejadian di jalan, jarang-jarang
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
            ttsSiap = true;
            bicara("Selamat datang di game ojek online. "
                + "Pilih kendaraan, lalu cari orderan.");
        }
    }

    void bicara(String teks) {
        if (ttsSiap) {
            tts.speak(teks, TextToSpeech.QUEUE_FLUSH, null, "ojol");
        }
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

    // ---------- Menu ----------

    void menuUtama() {
        sedangMengemudi = false;
        bersih();
        teksInfo.setText("Game Ojek Online\n"
            + "Lokasi: " + lokasiSekarang + "\n"
            + "Kendaraan: " + kendaraanDipakai + "\n"
            + "Total uang: " + formatRupiah(totalUang) + "\n"
            + "Orderan selesai: " + totalOrderan);
        tombol("Pilih Motor Manual", v -> {
            kendaraanDipakai = "Motor";
            pakaiMobil = false;
            kendaraanManual = true;
            kecepatanMaksDipakai = 80;
            menuUtama();
            bicara("Kendaraan motor manual. Ada gigi 1 sampai 5.");
        });
        tombol("Pilih Mobil", v -> {
            kendaraanDipakai = "Mobil";
            pakaiMobil = true;
            kendaraanManual = false;
            kecepatanMaksDipakai = 100;
            menuUtama();
            bicara("Kendaraan mobil matik. Tidak pakai gigi.");
        });
        tombol("Cari Orderan di " + lokasiSekarang, v -> cariOrderan());
        tombol("Dengar Total Uang", v -> bicara(
            "Total uang " + formatRupiah(totalUang)
            + ". Orderan selesai " + totalOrderan + "."));
    }

    String formatRupiah(int jumlah) {
        return "Rp" + String.format(Locale.GERMANY, "%,d", jumlah)
            .replace(',', '.');
    }

    void cariOrderan() {
        penumpang = pilih(daftarPenumpang);
        do {
            tujuan = pilih(daftarLokasi);
        } while (tujuan.equals(lokasiSekarang));
        jarakKm = 2 + acak.nextInt(4); // 2 sampai 5 km
        tarif = jarakKm * (pakaiMobil ? 5000 : 3000);

        bersih();
        teksInfo.setText("Orderan masuk!\n"
            + "Penumpang: " + penumpang + "\n"
            + "Dari: " + lokasiSekarang + "\n"
            + "Ke: " + tujuan + "\n"
            + "Jarak: " + jarakKm + " kilometer\n"
            + "Tarif: " + formatRupiah(tarif));
        tombol("Terima Orderan", v -> mulaiMengemudi());
        tombol("Tolak, Cari Lagi", v -> cariOrderan());
        tombol("Kembali ke Menu", v -> menuUtama());
        bicara("Orderan masuk. Penumpang " + penumpang
            + ", dari " + lokasiSekarang + " ke " + tujuan
            + ". Jarak " + jarakKm + " kilometer. Tarif "
            + formatRupiah(tarif) + ". Terima atau tolak?");
    }

    // ---------- Mengemudi ----------

    void mulaiMengemudi() {
        sedangMengemudi = true;
        kecepatan = 0;
        gigi = 0;
        gasTerkunci = false;
        sisaMeter = jarakKm * 1000;
        adaRintangan = false;
        lampuMerah = false;
        palangKeretaTurun = false;
        jedaKejadian = 20; // awal perjalanan kosong dulu
        menuKemudi();
        bicara("Berangkat ke " + tujuan + " naik " + kendaraanDipakai
            + (kendaraanManual
                ? ". Masuk gigi 1, tekan tombol Gas untuk jalan."
                : ". Tekan tombol Gas untuk jalan.")
            + " Ada tombol Kunci Gas kalau mau jalan otomatis."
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
            kecepatan = 0;
            gasTerkunci = false;
            gigi = 0;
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
        tombol("Klakson", v -> bicara("Tin tin."));
        tombol("Dengar Sisa Jarak", v -> bicara(
            "Sisa jarak " + sisaMeter + " meter lagi ke " + tujuan
            + ". Kecepatan " + kecepatan + " kilometer per jam"
            + (kendaraanManual ? ", gigi " + gigi : "") + "."));
    }

    void perbaruiKemudi() {
        if (teksInfo == null) return;
        teksInfo.setText("Mengantar " + penumpang + " ke " + tujuan + "\n"
            + "Sisa jarak: " + sisaMeter + " meter\n"
            + "Kecepatan: " + kecepatan + " km/jam"
            + (kendaraanManual ? "\nGigi: " + gigi : "")
            + (gasTerkunci ? "\nGas terkunci" : ""));
    }

    int hitungGigi() {
        if (!kendaraanManual) return 0;
        if (kecepatan == 0) return 0;
        if (kecepatan <= 15) return 1;
        if (kecepatan <= 30) return 2;
        if (kecepatan <= 45) return 3;
        if (kecepatan <= 65) return 4;
        return 5;
    }

    void tekanGas() {
        if (kecepatan < kecepatanMaksDipakai) kecepatan += 15;
        if (kecepatan > kecepatanMaksDipakai) kecepatan = kecepatanMaksDipakai;
        int gigiBaru = hitungGigi();
        if (kendaraanManual && gigiBaru != gigi) {
            gigi = gigiBaru;
            perbaruiKemudi();
            bicara("Naik gigi " + gigi + ". Kecepatan "
                + kecepatan + " kilometer per jam.");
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
        if (tombolKunciGas != null) {
            tombolKunciGas.setText(gasTerkunci ? "Lepas Kunci Gas" : "Kunci Gas");
        }
        perbaruiKemudi();
        if (gasTerkunci) {
            bicara("Gas terkunci. Kendaraan otomatis berjalan maju."
                + (kendaraanManual ? " Gigi " + gigi + "." : "")
                + " Kecepatan " + kecepatan + " kilometer per jam.");
        } else {
            bicara("Gas tidak terkunci. Kendaraan melambat.");
        }
    }

    void belok(String arah) {
        boolean berhasil = adaRintangan;
        String r = namaRintangan;
        adaRintangan = false;
        jarakRintangan = 0;
        if (berhasil) jedaKejadian = 60;
        perbaruiKemudi();
        bicara(berhasil
            ? "Belok " + arah + ". Berhasil menghindari " + r
                + ". Aman, jalan kosong."
            : "Belok " + arah + ".");
    }

    // Berjalan tiap 1 detik
    void jalanTerus() {
        handler.postDelayed(this::jalanTerus, 1000);
        if (!sedangMengemudi) return;

        // Gas terkunci: kecepatan naik pelan-pelan
        if (gasTerkunci && kecepatan < kecepatanMaksDipakai) {
            kecepatan += 5;
            if (kecepatan > kecepatanMaksDipakai) kecepatan = kecepatanMaksDipakai;
            int gigiBaru = hitungGigi();
            if (kendaraanManual && gigiBaru != gigi) {
                gigi = gigiBaru;
                bicara("Naik gigi " + gigi + ". Kecepatan "
                    + kecepatan + " kilometer per jam.");
            }
        }
        // Gas tidak terkunci: melambat pelan-pelan
        if (!gasTerkunci && kecepatan > 0) {
            kecepatan -= 2;
            if (kecepatan < 0) kecepatan = 0;
            gigi = hitungGigi();
        }

        if (kecepatan > 0) {
            int meterPerDetik = kecepatan * 1000 / 3600;
            if (meterPerDetik < 1) meterPerDetik = 1;
            // Jarak tujuan dibuat 5 kali lebih cepat biar tidak kelamaan
            sisaMeter -= meterPerDetik * 5;

            // Jarak rintangan berkurang mengikuti kecepatan
            if (adaRintangan) {
                jarakRintangan -= meterPerDetik;
                if (jarakRintangan <= 150 && !sudahDiingatkan150) {
                    sudahDiingatkan150 = true;
                    bicara("150 meter lagi ada " + namaRintangan
                        + ". Siap-siap belok kiri atau belok kanan.");
                }
                if (jarakRintangan <= 0) {
                    adaRintangan = false;
                    kecepatan = 0;
                    gasTerkunci = false;
                    gigi = 0;
                    jedaKejadian = 60;
                    if (tombolKunciGas != null) {
                        tombolKunciGas.setText("Kunci Gas");
                    }
                    perbaruiKemudi();
                    bicara("Aduh, menabrak " + namaRintangan
                        + ". Kendaraan berhenti. Tekan Gas untuk jalan lagi.");
                    return;
                }
            }

            // Kejadian jarang-jarang, satu pintu jeda 60 detik
            if (jedaKejadian > 0) jedaKejadian--;
            int kejadian = acak.nextInt(60);
            if (jedaKejadian == 0 && sisaMeter > 1000) {
                if (kejadian == 0 && !adaRintangan) {
                    adaRintangan = true;
                    namaRintangan = pilih(rintangan);
                    jarakRintangan = 300;
                    sudahDiingatkan150 = false;
                    jedaKejadian = 60;
                    bicara("Hati-hati, 300 meter di depan ada "
                        + namaRintangan
                        + ". Masih jauh, santai saja. "
                        + "Nanti belok kiri atau belok kanan.");
                    if (tombolBelokKiri != null) {
                        tombolBelokKiri.requestFocus();
                        tombolBelokKiri.performAccessibilityAction(
                            AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS,
                            null);
                    }
                } else if (kejadian == 1 && !lampuMerah) {
                    lampuMerah = true;
                    jedaKejadian = 60;
                    bicara("Di depan ada lampu merah, masih jauh. "
                        + "Siap-siap rem, berhenti.");
                    handler.postDelayed(() -> {
                        lampuMerah = false;
                        if (sedangMengemudi) {
                            bicara("Lampu hijau. Silakan jalan.");
                        }
                    }, 6000);
                } else if (kejadian == 2 && !palangKeretaTurun) {
                    palangKeretaTurun = true;
                    jedaKejadian = 60;
                    bicara("Di depan ada rel kereta api. "
                        + "Palang pintu turun, bel berbunyi, "
                        + "kereta mau lewat. Berhenti, tunggu.");
                    handler.postDelayed(() -> {
                        palangKeretaTurun = false;
                        if (sedangMengemudi) {
                            bicara("Kereta sudah lewat. "
                                + "Palang pintu naik. Silakan jalan.");
                        }
                    }, 8000);
                }
            }
        }

        perbaruiKemudi();

        if (sisaMeter <= 0) {
            sampaiTujuan();
        }
    }

    void sampaiTujuan() {
        sedangMengemudi = false;
        kecepatan = 0;
        gasTerkunci = false;
        gigi = 0;
        totalUang += tarif;
        totalOrderan++;
        lokasiSekarang = tujuan;

        bersih();
        teksInfo.setText("Sampai di " + tujuan + "\n"
            + "Penumpang " + penumpang + " turun\n"
            + "Bayar: " + formatRupiah(tarif) + "\n"
            + "Total uang: " + formatRupiah(totalUang));
        tombol("Cari Orderan di " + lokasiSekarang, v -> cariOrderan());
        tombol("Kembali ke Menu", v -> menuUtama());
        bicara("Sampai di " + tujuan + ". Penumpang " + penumpang
            + " turun dan membayar " + formatRupiah(tarif)
            + ". Total uang Kakak sekarang " + formatRupiah(totalUang)
            + ". Kakak sekarang di " + lokasiSekarang
            + ", cari orderan di sini saja.");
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