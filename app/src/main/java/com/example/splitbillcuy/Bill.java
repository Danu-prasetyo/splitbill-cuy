package com.example.splitbillcuy;

/**
 * Data satu tagihan patungan beserta hasil perhitungannya.
 */
public class Bill {

    public final String namaAcara;
    public final String tanggal;
    public final String bank;
    public final String nomorRekening;
    public final long subtotal;
    public final long parkir;
    public final long totalAkhir;
    public final long perOrang;
    public final int jumlahOrang;
    public final boolean dibulatkan;

    private Bill(String namaAcara, String tanggal, String bank, String nomorRekening,
                 long subtotal, long parkir, long totalAkhir, long perOrang, int jumlahOrang,
                 boolean dibulatkan) {
        this.namaAcara = namaAcara;
        this.tanggal = tanggal;
        this.bank = bank;
        this.nomorRekening = nomorRekening;
        this.subtotal = subtotal;
        this.parkir = parkir;
        this.totalAkhir = totalAkhir;
        this.perOrang = perOrang;
        this.jumlahOrang = jumlahOrang;
        this.dibulatkan = dibulatkan;
    }

    /**
     * Hitung patungan:
     * - Total akhir = subtotal + biaya parkir.
     * - Dibagi rata (dibulatkan ke atas ke rupiah), lalu opsional dibulatkan
     *   ke atas ke ribuan terdekat.
     */
    public static Bill hitung(String namaAcara, String tanggal, String bank, String nomorRekening,
                              long subtotal, long parkir, int jumlahOrang, boolean bulatkan) {
        long total = subtotal + parkir;

        long perOrang = (total + jumlahOrang - 1) / jumlahOrang;
        if (bulatkan) {
            perOrang = ((perOrang + 999) / 1000) * 1000;
        }
        return new Bill(namaAcara, tanggal, bank, nomorRekening, subtotal, parkir, total,
                perOrang, jumlahOrang, bulatkan);
    }
}
