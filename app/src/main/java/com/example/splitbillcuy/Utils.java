package com.example.splitbillcuy;

import android.content.Context;
import android.graphics.Color;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Helper
 */
public final class Utils {

    public static final String TAG = "SplitBillCuy";
    public static final Locale LOCALE_ID = Locale.forLanguageTag("id-ID");

    private Utils() {
    }

    // Format Rupiah
    public static String formatRupiah(Context context, long nominal) {
        String angka = NumberFormat.getIntegerInstance(LOCALE_ID).format(nominal);
        return context.getString(R.string.format_rupiah, angka);
    }

    // Concat bank dan nomor rekening
    public static String formatRekening(Context context, String bank, String nomorRekening) {
        return context.getString(R.string.format_rekening, bank, nomorRekening);
    }

    /**
     * Aktifkan tampilan edge-to-edge dengan ikon status bar terang,
     * karena app bar berwarna gelap.
     */
    public static void aktifkanEdgeToEdge(AppCompatActivity activity) {
        EdgeToEdge.enable(activity, SystemBarStyle.dark(Color.TRANSPARENT));
    }

    /**
     * Kasih padding sesuai system bar: atas untuk app bar (di belakang status bar),
     * kiri/kanan/bawah untuk konten agar tidak tertutup navigation bar.
     */
    public static void terapkanInsets(View root, View appBar) {
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            appBar.setPadding(0, bars.top, 0, 0);
            v.setPadding(bars.left, 0, bars.right, Math.max(bars.bottom, ime.bottom));
            return insets;
        });
    }
}
