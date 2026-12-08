package com.example.splitbillcuy;

import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

/**
 * Halaman utama: daftar Riwayat Tagihan (klik = tampilkan detail, ikon sampah = hapus) dan action button ke form.
 */
public class MainActivity extends AppCompatActivity implements BillAdapter.OnBillActionListener {

    private RecyclerView rvRiwayat;
    private TextView tvKosong;
    private BillAdapter adapter;
    private int jumlahTerakhir;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        DataStore.isiDataAwal(this);
        Utils.aktifkanEdgeToEdge(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Log.d(Utils.TAG, "MainActivity onCreate (savedInstanceState "
                + (savedInstanceState == null ? "null" : "ada") + ")");

        MaterialToolbar toolbar = findViewById(R.id.toolbarMain);
        setSupportActionBar(toolbar);
        Utils.terapkanInsets(findViewById(R.id.rootMain), findViewById(R.id.appBarMain));

        rvRiwayat = findViewById(R.id.rvRiwayat);
        tvKosong = findViewById(R.id.tvRiwayatKosong);
        adapter = new BillAdapter(DataStore.RIWAYAT_TAGIHAN, this);
        rvRiwayat.setLayoutManager(new LinearLayoutManager(this));
        rvRiwayat.setAdapter(adapter);
        jumlahTerakhir = DataStore.RIWAYAT_TAGIHAN.size();
        perbaruiTampilanKosong();

        FloatingActionButton fab = findViewById(R.id.fabTambah);
        fab.setOnClickListener(v -> {
            Log.d(Utils.TAG, "FAB diklik: buka SplitBillFormActivity");
            startActivity(new Intent(this, SplitBillFormActivity.class));
        });
    }

    // Setiap balik ke halaman ini, daftar tagihan  direfresh agar data baru dari form langsung muncul.
    @SuppressLint("NotifyDataSetChanged")
    @Override
    protected void onResume() {
        super.onResume();
        int jumlahSekarang = DataStore.RIWAYAT_TAGIHAN.size();
        adapter.notifyDataSetChanged();
        if (jumlahSekarang > jumlahTerakhir) {
            rvRiwayat.scrollToPosition(0);
            Log.d(Utils.TAG, "Riwayat Tagihan diperbarui: " + jumlahTerakhir + " -> " + jumlahSekarang);
        }
        jumlahTerakhir = jumlahSekarang;
        perbaruiTampilanKosong();
    }

    @Override
    protected void onNewIntent(@NonNull Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        Log.d(Utils.TAG, "MainActivity onNewIntent");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(Utils.TAG, "MainActivity onPause");
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        Log.d(Utils.TAG, "MainActivity onSaveInstanceState (jumlah riwayat: "
                + DataStore.RIWAYAT_TAGIHAN.size() + ")");
    }

    private void perbaruiTampilanKosong() {
        boolean kosong = DataStore.RIWAYAT_TAGIHAN.isEmpty();
        tvKosong.setVisibility(kosong ? View.VISIBLE : View.GONE);
        rvRiwayat.setVisibility(kosong ? View.GONE : View.VISIBLE);
    }

    // ---------- Aksi item riwayat ----------

    @Override
    public void onBillClick(Bill bill) {
        Log.d(Utils.TAG, "Item riwayat diklik: buka detail " + bill.namaAcara);
        startActivity(BillResultActivity.buatIntent(this, bill));
    }

    @Override
    public void onBillDelete(Bill bill, int position) {
        Log.d(Utils.TAG, "Tombol hapus diklik: " + bill.namaAcara);
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_hapus_title)
                .setMessage(getString(R.string.dialog_hapus_message, bill.namaAcara))
                .setNegativeButton(R.string.dialog_batal, null)
                .setPositiveButton(R.string.dialog_hapus_ya, (dialog, which) -> hapusRiwayat(bill))
                .show();
    }

    private void hapusRiwayat(Bill bill) {
        int posisi = DataStore.RIWAYAT_TAGIHAN.indexOf(bill);
        if (posisi < 0) {
            return;
        }
        DataStore.RIWAYAT_TAGIHAN.remove(posisi);
        adapter.notifyItemRemoved(posisi);
        jumlahTerakhir = DataStore.RIWAYAT_TAGIHAN.size();
        perbaruiTampilanKosong();
        Log.d(Utils.TAG, "Riwayat dihapus: " + bill.namaAcara + " (sisa " + jumlahTerakhir + ")");
        Toast.makeText(this, getString(R.string.toast_terhapus, bill.namaAcara), Toast.LENGTH_SHORT).show();
    }

    // Batas Options menu

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_cara_hitung) {
            Log.d(Utils.TAG, "Menu diklik: Cara Hitung Patungan");
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.dialog_cara_hitung_title)
                    .setMessage(R.string.dialog_cara_hitung_message)
                    .setPositiveButton(R.string.dialog_oke, null)
                    .show();
            return true;
        } else if (id == R.id.menu_hubungi_bendahara) {
            Log.d(Utils.TAG, "Menu diklik: Hubungi Bendahara Grup");
            hubungiBendahara();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void hubungiBendahara() {
        Intent dial = new Intent(Intent.ACTION_DIAL,
                Uri.parse("tel:" + getString(R.string.bendahara_phone)));
        try {
            startActivity(dial);
        } catch (ActivityNotFoundException e) {
            Log.d(Utils.TAG, "Tidak ada aplikasi telepon untuk ACTION_DIAL");
            Toast.makeText(this, R.string.toast_no_dialer, Toast.LENGTH_SHORT).show();
        }
    }
}
