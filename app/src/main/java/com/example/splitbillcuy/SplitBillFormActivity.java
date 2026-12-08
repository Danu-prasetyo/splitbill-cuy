package com.example.splitbillcuy;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Calendar;

/**
 * Form hitung split bill baru.
 */
public class SplitBillFormActivity extends AppCompatActivity {

    private static final String KEY_TAHUN = "key_tahun";
    private static final String KEY_BULAN = "key_bulan";
    private static final String KEY_HARI = "key_hari";

    // Index opsi "2 Orang" sampe "6 Orang" di spinner; opsi terakhir "Custom".
    private static final int MIN_ORANG_SPINNER = 2;
    private static final int INDEX_DEFAULT_SPINNER = 2; // "4 Orang"

    private EditText etNamaAcara;
    private EditText etSubtotal;
    private EditText etParkir;
    private Spinner spinnerJumlahOrang;
    private EditText etJumlahCustom;
    private EditText etBank;
    private EditText etNomorRekening;
    private SwitchCompat switchBulatkan;
    private MaterialButton btnTanggal;

    private final Calendar tanggalDipilih = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        DataStore.isiDataAwal(this);
        Utils.aktifkanEdgeToEdge(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_split_bill_form);
        Log.d(Utils.TAG, "SplitBillFormActivity onCreate (savedInstanceState "
                + (savedInstanceState == null ? "null" : "ada") + ")");

        MaterialToolbar toolbar = findViewById(R.id.toolbarForm);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        Utils.terapkanInsets(findViewById(R.id.rootForm), findViewById(R.id.appBarForm));

        etNamaAcara = findViewById(R.id.etNamaAcara);
        etSubtotal = findViewById(R.id.etSubtotal);
        etParkir = findViewById(R.id.etParkir);
        spinnerJumlahOrang = findViewById(R.id.spinnerJumlahOrang);
        etJumlahCustom = findViewById(R.id.etJumlahCustom);
        etBank = findViewById(R.id.etBank);
        etNomorRekening = findViewById(R.id.etNomorRekening);
        switchBulatkan = findViewById(R.id.switchBulatkan);
        btnTanggal = findViewById(R.id.btnTanggal);
        MaterialButton btnHitung = findViewById(R.id.btnHitung);

        siapkanSpinner(savedInstanceState == null);

        if (savedInstanceState != null) {
            tanggalDipilih.set(
                    savedInstanceState.getInt(KEY_TAHUN, tanggalDipilih.get(Calendar.YEAR)),
                    savedInstanceState.getInt(KEY_BULAN, tanggalDipilih.get(Calendar.MONTH)),
                    savedInstanceState.getInt(KEY_HARI, tanggalDipilih.get(Calendar.DAY_OF_MONTH)));
        }
        tampilkanTanggal();

        btnTanggal.setOnClickListener(v -> bukaDatePicker());
        switchBulatkan.setOnCheckedChangeListener((buttonView, isChecked) ->
                Log.d(Utils.TAG, "Switch bulatkan ke ribuan: " + isChecked));
        btnHitung.setOnClickListener(v -> hitungPatungan());
    }

    private void siapkanSpinner(boolean pakaiDefault) {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.jumlah_orang_options, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerJumlahOrang.setAdapter(adapter);
        if (pakaiDefault) {
            spinnerJumlahOrang.setSelection(INDEX_DEFAULT_SPINNER);
        }

        spinnerJumlahOrang.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                boolean custom = isOpsiCustom(position);
                etJumlahCustom.setVisibility(custom ? View.VISIBLE : View.GONE);
                if (custom) {
                    etJumlahCustom.requestFocus();
                } else {
                    etJumlahCustom.setError(null);
                }
                Log.d(Utils.TAG, "Spinner jumlah orang dipilih: " + parent.getItemAtPosition(position));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                etJumlahCustom.setVisibility(View.GONE);
            }
        });
    }

    private boolean isOpsiCustom(int position) {
        return position == spinnerJumlahOrang.getCount() - 1;
    }

    private void bukaDatePicker() {
        Log.d(Utils.TAG, "Tombol Tanggal Nongkrong diklik: buka DatePickerDialog");
        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    tanggalDipilih.set(year, month, dayOfMonth);
                    tampilkanTanggal();
                    Log.d(Utils.TAG, "Tanggal dipilih: " + formatTanggal());
                },
                tanggalDipilih.get(Calendar.YEAR),
                tanggalDipilih.get(Calendar.MONTH),
                tanggalDipilih.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    private String formatTanggal() {
        return new SimpleDateFormat("EEEE, d MMM yyyy", Utils.LOCALE_ID).format(tanggalDipilih.getTime());
    }

    private void tampilkanTanggal() {
        btnTanggal.setText(formatTanggal());
    }

    /**
     * Ambil jumlah orang dari spinner/custom. Mengembalikan -1 jika input custom tidak valid
     * (error message langsung dipasang ke EditText).
     */
    private int ambilJumlahOrang() {
        int posisi = spinnerJumlahOrang.getSelectedItemPosition();
        if (!isOpsiCustom(posisi)) {
            return posisi + MIN_ORANG_SPINNER;
        }
        String teks = etJumlahCustom.getText().toString().trim();
        if (teks.isEmpty()) {
            etJumlahCustom.setError(getString(R.string.error_custom_kosong));
            return -1;
        }
        int jumlah;
        try {
            jumlah = Integer.parseInt(teks);
        } catch (NumberFormatException e) {
            jumlah = 0;
        }
        if (jumlah < 1) {
            etJumlahCustom.setError(getString(R.string.error_custom_invalid));
            return -1;
        }
        return jumlah;
    }


    // Ambil biaya parkir. Kosong dianggap 0 (tanpa parkir). Mengembalikan -1 jika bukan angka.
    private long ambilBiayaParkir() {
        String teks = etParkir.getText().toString().trim();
        if (teks.isEmpty()) {
            return 0;
        }
        try {
            return Long.parseLong(teks);
        } catch (NumberFormatException e) {
            etParkir.setError(getString(R.string.error_parkir_invalid));
            return -1;
        }
    }

    private void hitungPatungan() {
        Log.d(Utils.TAG, "Tombol Hitung Patungan diklik");
        boolean valid = true;

        String namaAcara = etNamaAcara.getText().toString().trim();
        if (namaAcara.isEmpty()) {
            etNamaAcara.setError(getString(R.string.error_nama_kosong));
            valid = false;
        }

        long subtotal = 0;
        String teksSubtotal = etSubtotal.getText().toString().trim();
        if (teksSubtotal.isEmpty()) {
            etSubtotal.setError(getString(R.string.error_subtotal_kosong));
            valid = false;
        } else {
            try {
                subtotal = Long.parseLong(teksSubtotal);
            } catch (NumberFormatException e) {
                subtotal = 0;
            }
            if (subtotal <= 0) {
                etSubtotal.setError(getString(R.string.error_subtotal_invalid));
                valid = false;
            }
        }

        long parkir = ambilBiayaParkir();
        if (parkir < 0) {
            valid = false;
        }

        int jumlahOrang = ambilJumlahOrang();
        if (jumlahOrang < 1) {
            valid = false;
        }

        String bank = etBank.getText().toString().trim();
        if (bank.isEmpty()) {
            etBank.setError(getString(R.string.error_bank_kosong));
            valid = false;
        }

        String nomorRekening = etNomorRekening.getText().toString().trim();
        if (nomorRekening.isEmpty()) {
            etNomorRekening.setError(getString(R.string.error_rekening_kosong));
            valid = false;
        }

        if (!valid) {
            Log.d(Utils.TAG, "Validasi gagal, perhitungan dibatalkan");
            Toast.makeText(this, R.string.toast_cek_input, Toast.LENGTH_SHORT).show();
            return;
        }

        Bill bill = Bill.hitung(namaAcara, formatTanggal(), bank, nomorRekening, subtotal, parkir,
                jumlahOrang, switchBulatkan.isChecked());

        // Simpan ke riwayat di memori (paling atas = terbaru).
        DataStore.RIWAYAT_TAGIHAN.add(0, bill);
        Log.d(Utils.TAG, "Patungan dihitung: " + bill.namaAcara + " total=" + bill.totalAkhir
                + " perOrang=" + bill.perOrang + " (" + bill.jumlahOrang + " orang), rekening="
                + bill.bank + " " + bill.nomorRekening);
        Toast.makeText(this, getString(R.string.toast_tersimpan, bill.namaAcara), Toast.LENGTH_SHORT).show();

        // Kirim seluruh rincian ke halaman hasil via Explicit Intent (putExtra).
        startActivity(BillResultActivity.buatIntent(this, bill));

        // Form ditutup agar tombol back dari halaman hasil langsung ke MainActivity
        // dan ga nyimpen data duplikat.
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        Log.d(Utils.TAG, "Tombol Up diklik di SplitBillFormActivity");
        finish();
        return true;
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(Utils.TAG, "SplitBillFormActivity onPause");
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_TAHUN, tanggalDipilih.get(Calendar.YEAR));
        outState.putInt(KEY_BULAN, tanggalDipilih.get(Calendar.MONTH));
        outState.putInt(KEY_HARI, tanggalDipilih.get(Calendar.DAY_OF_MONTH));
        Log.d(Utils.TAG, "SplitBillFormActivity onSaveInstanceState (tanggal: " + formatTanggal() + ")");
    }
}
