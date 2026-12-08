package com.example.splitbillcuy;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

/**
 * Halaman rincian patungan + tagih ke grup WA.
 */
public class BillResultActivity extends AppCompatActivity {

    public static final String EXTRA_NAMA_ACARA = "extra_nama_acara";
    public static final String EXTRA_TANGGAL = "extra_tanggal";
    public static final String EXTRA_SUBTOTAL = "extra_subtotal";
    public static final String EXTRA_PARKIR = "extra_parkir";
    public static final String EXTRA_JUMLAH_ORANG = "extra_jumlah_orang";
    public static final String EXTRA_TOTAL_AKHIR = "extra_total_akhir";
    public static final String EXTRA_PER_ORANG = "extra_per_orang";
    public static final String EXTRA_DIBULATKAN = "extra_dibulatkan";
    public static final String EXTRA_BANK = "extra_bank";
    public static final String EXTRA_NOMOR_REKENING = "extra_nomor_rekening";

    private static final String KEY_INFO_REKENING = "key_info_rekening";

    private EditText etRekening;

    private String namaAcara;
    private String tanggal;
    private long subtotal;
    private long parkir;
    private long totalAkhir;
    private long perOrang;
    private int jumlahOrang;

    // Bungkus seluruh rincian tagihan ke Explicit Intent menuju halaman ini.
    public static Intent buatIntent(Context context, Bill bill) {
        Intent intent = new Intent(context, BillResultActivity.class);
        intent.putExtra(EXTRA_NAMA_ACARA, bill.namaAcara);
        intent.putExtra(EXTRA_TANGGAL, bill.tanggal);
        intent.putExtra(EXTRA_SUBTOTAL, bill.subtotal);
        intent.putExtra(EXTRA_PARKIR, bill.parkir);
        intent.putExtra(EXTRA_JUMLAH_ORANG, bill.jumlahOrang);
        intent.putExtra(EXTRA_TOTAL_AKHIR, bill.totalAkhir);
        intent.putExtra(EXTRA_PER_ORANG, bill.perOrang);
        intent.putExtra(EXTRA_DIBULATKAN, bill.dibulatkan);
        intent.putExtra(EXTRA_BANK, bill.bank);
        intent.putExtra(EXTRA_NOMOR_REKENING, bill.nomorRekening);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Utils.aktifkanEdgeToEdge(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_result);
        Log.d(Utils.TAG, "BillResultActivity onCreate (savedInstanceState "
                + (savedInstanceState == null ? "null" : "ada") + ")");

        MaterialToolbar toolbar = findViewById(R.id.toolbarResult);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        Utils.terapkanInsets(findViewById(R.id.rootResult), findViewById(R.id.appBarResult));

        // Terima data dari Intent.
        Intent intent = getIntent();
        namaAcara = ambilTeks(intent, EXTRA_NAMA_ACARA);
        tanggal = ambilTeks(intent, EXTRA_TANGGAL);
        subtotal = intent.getLongExtra(EXTRA_SUBTOTAL, 0);
        parkir = intent.getLongExtra(EXTRA_PARKIR, 0);
        totalAkhir = intent.getLongExtra(EXTRA_TOTAL_AKHIR, 0);
        perOrang = intent.getLongExtra(EXTRA_PER_ORANG, 0);
        jumlahOrang = intent.getIntExtra(EXTRA_JUMLAH_ORANG, 1);
        boolean dibulatkan = intent.getBooleanExtra(EXTRA_DIBULATKAN, false);
        String bank = ambilTeks(intent, EXTRA_BANK);
        String nomorRekening = ambilTeks(intent, EXTRA_NOMOR_REKENING);
        Log.d(Utils.TAG, "Data diterima: " + namaAcara + ", total=" + totalAkhir
                + ", perOrang=" + perOrang + ", rekening=" + bank + " " + nomorRekening);

        TextView tvNamaAcara = findViewById(R.id.tvNamaAcara);
        TextView tvTanggal = findViewById(R.id.tvTanggal);
        TextView tvSubtotal = findViewById(R.id.tvSubtotal);
        TextView tvParkir = findViewById(R.id.tvParkir);
        TextView tvJumlahOrang = findViewById(R.id.tvJumlahOrang);
        TextView tvTotalAkhir = findViewById(R.id.tvTotalAkhir);
        TextView tvPerOrang = findViewById(R.id.tvPerOrang);
        TextView tvCatatanBulat = findViewById(R.id.tvCatatanBulat);

        tvNamaAcara.setText(namaAcara);
        tvTanggal.setText(tanggal);
        tvSubtotal.setText(Utils.formatRupiah(this, subtotal));
        tvParkir.setText(Utils.formatRupiah(this, parkir));
        tvJumlahOrang.setText(getString(R.string.jumlah_orang_value, jumlahOrang));
        tvTotalAkhir.setText(Utils.formatRupiah(this, totalAkhir));
        tvPerOrang.setText(Utils.formatRupiah(this, perOrang));
        tvCatatanBulat.setText(dibulatkan ? R.string.note_dibulatkan : R.string.note_tidak_dibulatkan);

        // Nilai awal dari bank + nomor rekening; kalau layar diputar, ditimpa di onRestoreInstanceState.
        etRekening = findViewById(R.id.etRekening);
        etRekening.setText(Utils.formatRekening(this, bank, nomorRekening));

        MaterialButton btnTagihWa = findViewById(R.id.btnTagihWa);
        MaterialButton btnSelesai = findViewById(R.id.btnSelesai);
        btnTagihWa.setOnClickListener(this::tagihKeGrup);
        btnSelesai.setOnClickListener(v -> {
            Log.d(Utils.TAG, "Tombol Selesai & Kembali diklik");
            kembaliKeMain();
        });
    }

    private String ambilTeks(Intent intent, String key) {
        String nilai = intent.getStringExtra(key);
        return nilai != null ? nilai : "-";
    }

    private void tagihKeGrup(View view) {
        Log.d(Utils.TAG, "Tombol Tagih ke Grup WA diklik");
        String rekening = etRekening.getText().toString().trim();
        if (rekening.isEmpty()) {
            rekening = "-";
        }
        String pesan = getString(R.string.share_message,
                namaAcara,
                tanggal,
                Utils.formatRupiah(this, subtotal),
                Utils.formatRupiah(this, parkir),
                Utils.formatRupiah(this, totalAkhir),
                jumlahOrang,
                Utils.formatRupiah(this, perOrang),
                rekening);

        Intent kirim = new Intent(Intent.ACTION_SEND);
        kirim.setType("text/plain");
        kirim.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.share_subject, namaAcara));
        kirim.putExtra(Intent.EXTRA_TEXT, pesan);
        startActivity(Intent.createChooser(kirim, getString(R.string.chooser_tagih)));
    }

    // Kembali ke MainActivity yang udah ada (daftar riwayat direfresh di onResume).
    private void kembaliKeMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        Log.d(Utils.TAG, "Tombol Up diklik di BillResultActivity");
        kembaliKeMain();
        return true;
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(Utils.TAG, "BillResultActivity onPause");
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        String rekening = etRekening.getText().toString();
        outState.putString(KEY_INFO_REKENING, rekening);
        Log.d(Utils.TAG, "BillResultActivity onSaveInstanceState (rekening: " + rekening + ")");
    }

    @Override
    protected void onRestoreInstanceState(@NonNull Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        String rekening = savedInstanceState.getString(KEY_INFO_REKENING);
        if (rekening != null) {
            etRekening.setText(rekening);
            etRekening.setSelection(rekening.length());
        }
        Log.d(Utils.TAG, "BillResultActivity onRestoreInstanceState (rekening: " + rekening + ")");
    }
}
