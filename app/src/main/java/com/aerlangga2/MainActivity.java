package com.aerlangga2;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "BecakSurabayaPrefs";
    private static final String KEY_SALDO = "total_saldo";
    private static final String KEY_TRIP = "total_trip";
    private static final long ONGKOS_TETAP = 25000L;

    private static final String[] LOKASI_SURABAYA = {
            "Wonokromo",
            "Joyoboyo",
            "Stasiun Gubeng",
            "Kenjeran",
            "Perak",
            "Tunjungan Plaza",
            "Delta Plaza",
            "Pasar Turi",
            "Pasar Kembang",
            "Banyu Urip",
            "Kebun Binatang Surabaya"
    };

    private TextView tvSaldo;
    private TextView tvStatusBecak;
    private TextView tvLog;
    private Spinner spinnerAsal;
    private Spinner spinnerTujuan;
    private Button btnAmbilPenumpang;
    private Button btnTurunkanBayar;
    private Button btnResetSaldo;

    private boolean adaPenumpang = false;
    private String penumpangAsal = "";
    private String penumpangTujuan = "";
    private long totalSaldo = 0L;
    private int totalTrip = 0;

    private final List<String> riwayatLog = new ArrayList<>();
    private final Locale localeID = new Locale("in", "ID");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        loadData();
        View rootView = buildUI();
        setContentView(rootView);

        refreshUI();
    }

    private void loadData() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        totalSaldo = prefs.getLong(KEY_SALDO, 0L);
        totalTrip = prefs.getInt(KEY_TRIP, 0);
    }

    private void saveData() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        prefs.edit()
                .putLong(KEY_SALDO, totalSaldo)
                .putInt(KEY_TRIP, totalTrip)
                .apply();
    }

    private View buildUI() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(Color.parseColor("#F4F6F9"));

        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(16);
        container.setPadding(pad, pad, pad, pad);
        scrollView.addView(container);

        // Judul Game
        TextView tvTitle = new TextView(this);
        tvTitle.setText("🚲 Game Tarik Becak Surabaya");
        tvTitle.setTextSize(22f);
        tvTitle.setTypeface(Typeface.DEFAULT_BOLD);
        tvTitle.setTextColor(Color.parseColor("#1B365D"));
        tvTitle.setGravity(Gravity.CENTER);
        container.addView(tvTitle);

        TextView tvSubtitle = new TextView(this);
        tvSubtitle.setText("Semua rute Surabaya • Ongkos tetap Rp25.000");
        tvSubtitle.setTextSize(13f);
        tvSubtitle.setTextColor(Color.parseColor("#5A6872"));
        tvSubtitle.setGravity(Gravity.CENTER);
        tvSubtitle.setPadding(0, dp(4), 0, dp(16));
        container.addView(tvSubtitle);

        // Kartu Saldo
        LinearLayout saldoCard = createCard("#0F5132");
        tvSaldo = new TextView(this);
        tvSaldo.setTextSize(24f);
        tvSaldo.setTypeface(Typeface.DEFAULT_BOLD);
        tvSaldo.setTextColor(Color.WHITE);
        tvSaldo.setGravity(Gravity.CENTER);
        saldoCard.addView(tvSaldo);
        container.addView(saldoCard);

        addSpacer(container, 12);

        // Kartu Status Becak
        LinearLayout statusCard = createCard("#FFFFFF");
        tvStatusBecak = new TextView(this);
        tvStatusBecak.setTextSize(16f);
        tvStatusBecak.setTypeface(Typeface.DEFAULT_BOLD);
        tvStatusBecak.setTextColor(Color.parseColor("#212529"));
        statusCard.addView(tvStatusBecak);
        container.addView(statusCard);

        addSpacer(container, 12);

        // Panel Pilih Rute
        LinearLayout ruteCard = createCard("#FFFFFF");
        TextView lblAsal = new TextView(this);
        lblAsal.setText("Lokasi Asal:");
        lblAsal.setTypeface(Typeface.DEFAULT_BOLD);
        lblAsal.setTextColor(Color.parseColor("#333333"));
        ruteCard.addView(lblAsal);

        spinnerAsal = new Spinner(this);
        ArrayAdapter<String> adapterAsal = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, LOKASI_SURABAYA
        );
        spinnerAsal.setAdapter(adapterAsal);
        spinnerAsal.setSelection(0); // Wonokromo
        ruteCard.addView(spinnerAsal);

        addSpacer(ruteCard, 10);

        TextView lblTujuan = new TextView(this);
        lblTujuan.setText("Lokasi Tujuan:");
        lblTujuan.setTypeface(Typeface.DEFAULT_BOLD);
        lblTujuan.setTextColor(Color.parseColor("#333333"));
        ruteCard.addView(lblTujuan);

        spinnerTujuan = new Spinner(this);
        ArrayAdapter<String> adapterTujuan = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, LOKASI_SURABAYA
        );
        spinnerTujuan.setAdapter(adapterTujuan);
        spinnerTujuan.setSelection(1); // Joyoboyo
        ruteCard.addView(spinnerTujuan);

        container.addView(ruteCard);

        addSpacer(container, 16);

        // Tombol Aksi
        btnAmbilPenumpang = createButton("🙋 Ambil Penumpang", "#0D6EFD");
        btnAmbilPenumpang.setOnClickListener(v -> ambilPenumpang());
        container.addView(btnAmbilPenumpang);

        addSpacer(container, 10);

        btnTurunkanBayar = createButton("💰 Turunkan & Terima Rp25.000", "#198754");
        btnTurunkanBayar.setOnClickListener(v -> turunkanPenumpangDanBayar());
        container.addView(btnTurunkanBayar);

        addSpacer(container, 10);

        btnResetSaldo = createButton("🔄 Reset Saldo & Riwayat", "#DC3545");
        btnResetSaldo.setOnClickListener(v -> resetSaldo());
        container.addView(btnResetSaldo);

        addSpacer(container, 16);

        // Riwayat Perjalanan
        LinearLayout logCard = createCard("#FFFFFF");
        TextView lblLog = new TextView(this);
        lblLog.setText("Riwayat Pembayaran:");
        lblLog.setTypeface(Typeface.DEFAULT_BOLD);
        lblLog.setTextColor(Color.parseColor("#1B365D"));
        logCard.addView(lblLog);

        addSpacer(logCard, 6);

        tvLog = new TextView(this);
        tvLog.setTextSize(13f);
        tvLog.setTextColor(Color.parseColor("#495057"));
        tvLog.setText("Belum ada penumpang yang diturunkan.");
        logCard.addView(tvLog);

        container.addView(logCard);

        return scrollView;
    }

    private void ambilPenumpang() {
        if (adaPenumpang) {
            Toast.makeText(
                    this,
                    "Becak sudah ada penumpang! Turunkan dulu sebelum ambil yang lain.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        String asal = (String) spinnerAsal.getSelectedItem();
        String tujuan = (String) spinnerTujuan.getSelectedItem();

        if (asal.equals(tujuan)) {
            Toast.makeText(
                    this,
                    "Asal dan tujuan tidak boleh sama!",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        adaPenumpang = true;
        penumpangAsal = asal;
        penumpangTujuan = tujuan;

        Toast.makeText(
                this,
                "Penumpang naik: " + asal + " → " + tujuan,
                Toast.LENGTH_SHORT
        ).show();
        refreshUI();
    }

    private void turunkanPenumpangDanBayar() {
        if (!adaPenumpang) {
            Toast.makeText(
                    this,
                    "Tidak ada penumpang di becak.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        totalSaldo += ONGKOS_TETAP;
        totalTrip += 1;

        String catatan = "Trip #" + totalTrip + ": " + penumpangAsal + " → " + penumpangTujuan
                + " (+" + formatRupiah(ONGKOS_TETAP) + ")";
        riwayatLog.add(0, catatan);

        adaPenumpang = false;
        penumpangAsal = "";
        penumpangTujuan = "";

        saveData();
        Toast.makeText(
                this,
                "Penumpang turun! Pembayaran " + formatRupiah(ONGKOS_TETAP) + " tersimpan.",
                Toast.LENGTH_SHORT
        ).show();
        refreshUI();
    }

    private void resetSaldo() {
        if (adaPenumpang) {
            Toast.makeText(
                    this,
                    "Selesaikan perjalanan penumpang saat ini dulu.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        totalSaldo = 0L;
        totalTrip = 0;
        riwayatLog.clear();
        saveData();
        Toast.makeText(this, "Saldo dan riwayat direset.", Toast.LENGTH_SHORT).show();
        refreshUI();
    }

    private void refreshUI() {
        tvSaldo.setText("Total Pendapatan: " + formatRupiah(totalSaldo) + " (" + totalTrip + " trip)");

        if (adaPenumpang) {
            tvStatusBecak.setText("Status: PENUH (Ada Penumpang)\nRute: " + penumpangAsal + " → " + penumpangTujuan);
            tvStatusBecak.setTextColor(Color.parseColor("#B02A37"));
            btnAmbilPenumpang.setEnabled(false);
            btnAmbilPenumpang.setAlpha(0.5f);
            btnTurunkanBayar.setEnabled(true);
            btnTurunkanBayar.setAlpha(1.0f);
            spinnerAsal.setEnabled(false);
            spinnerTujuan.setEnabled(false);
        } else {
            tvStatusBecak.setText("Status: KOSONG (Siap ambil penumpang)");
            tvStatusBecak.setTextColor(Color.parseColor("#146C43"));
            btnAmbilPenumpang.setEnabled(true);
            btnAmbilPenumpang.setAlpha(1.0f);
            btnTurunkanBayar.setEnabled(false);
            btnTurunkanBayar.setAlpha(0.5f);
            spinnerAsal.setEnabled(true);
            spinnerTujuan.setEnabled(true);
        }

        if (riwayatLog.isEmpty()) {
            tvLog.setText("Belum ada penumpang yang diturunkan.");
        } else {
            StringBuilder sb = new StringBuilder();
            for (String item : riwayatLog) {
                sb.append("• ").append(item).append("\n");
            }
            tvLog.setText(sb.toString().trim());
        }
    }

    private String formatRupiah(long amount) {
        NumberFormat formatter = NumberFormat.getCurrencyInstance(localeID);
        formatter.setMaximumFractionDigits(0);
        return formatter.format(amount).replace("Rp", "Rp");
    }

    private LinearLayout createCard(String bgHex) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        int p = dp(14);
        card.setPadding(p, p, p, p);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(bgHex));
        bg.setCornerRadius(dp(12));
        card.setBackground(bg);
        return card;
    }

    private Button createButton(String text, String bgHex) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextColor(Color.WHITE);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setTextSize(15f);
        btn.setPadding(dp(14), dp(14), dp(14), dp(14));

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(bgHex));
        bg.setCornerRadius(dp(10));
        btn.setBackground(bg);
        return btn;
    }

    private void addSpacer(LinearLayout parent, int heightDp) {
        View spacer = new View(this);
        spacer.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(heightDp)
        ));
        parent.addView(spacer);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
 