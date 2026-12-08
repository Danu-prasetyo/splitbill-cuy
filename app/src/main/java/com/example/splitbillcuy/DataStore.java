package com.example.splitbillcuy;

import android.content.Context;
import android.util.Log;

import java.util.ArrayList;

/**
 * Penyimpanan sederhana di memori (static ArrayList). Data hilang saat aplikasi ditutup.
 */
public final class DataStore {

    public static final ArrayList<Bill> RIWAYAT_TAGIHAN = new ArrayList<>();

    private static boolean sudahDiisi = false;

    private DataStore() {
    }

    // tampilkan data dummy
    public static void isiDataAwal(Context context) {
        if (sudahDiisi) {
            return;
        }
        sudahDiisi = true;


        RIWAYAT_TAGIHAN.add(Bill.hitung(
                context.getString(R.string.dummy_bill_1),
                context.getString(R.string.dummy_bill_1_date),
                context.getString(R.string.dummy_bank_1),
                context.getString(R.string.dummy_rekening_1),
                120000, 2000, 4, true));
        RIWAYAT_TAGIHAN.add(Bill.hitung(
                context.getString(R.string.dummy_bill_2),
                context.getString(R.string.dummy_bill_2_date),
                context.getString(R.string.dummy_bank_2),
                context.getString(R.string.dummy_rekening_2),
                95000, 2000, 5, false));

        Log.d(Utils.TAG, "DataStore: data dummy diisi, riwayat=" + RIWAYAT_TAGIHAN.size());
    }
}
