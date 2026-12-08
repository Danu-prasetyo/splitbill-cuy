package com.example.splitbillcuy;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Adapter RecyclerView untuk daftar "Riwayat Tagihan".
 */
public class BillAdapter extends RecyclerView.Adapter<BillAdapter.BillViewHolder> {

    public interface OnBillActionListener {
        // Item diklik: buka halaman detail
        void onBillClick(Bill bill);

        // Tombol hapus diklik
        void onBillDelete(Bill bill, int position);
    }

    private final List<Bill> daftarBill;
    private final OnBillActionListener listener;

    public BillAdapter(List<Bill> daftarBill, OnBillActionListener listener) {
        this.daftarBill = daftarBill;
        this.listener = listener;
    }

    @NonNull
    @Override
    public BillViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_bill, parent, false);
        return new BillViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BillViewHolder holder, int position) {
        Bill bill = daftarBill.get(position);
        Context context = holder.itemView.getContext();

        holder.tvNama.setText(bill.namaAcara);
        holder.tvMeta.setText(context.getString(R.string.item_bill_meta, bill.tanggal, bill.jumlahOrang));
        holder.tvTotal.setText(context.getString(R.string.item_bill_total,
                Utils.formatRupiah(context, bill.totalAkhir)));
        holder.tvPerOrang.setText(context.getString(R.string.item_bill_per_orang,
                Utils.formatRupiah(context, bill.perOrang)));

        holder.itemView.setOnClickListener(v -> listener.onBillClick(bill));
        holder.btnHapus.setOnClickListener(v -> {
            int posisi = holder.getBindingAdapterPosition();
            if (posisi != RecyclerView.NO_POSITION) {
                listener.onBillDelete(daftarBill.get(posisi), posisi);
            }
        });
    }

    @Override
    public int getItemCount() {
        return daftarBill.size();
    }

    static class BillViewHolder extends RecyclerView.ViewHolder {
        final TextView tvNama;
        final TextView tvMeta;
        final TextView tvTotal;
        final TextView tvPerOrang;
        final ImageButton btnHapus;

        BillViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNama = itemView.findViewById(R.id.tvBillNama);
            tvMeta = itemView.findViewById(R.id.tvBillMeta);
            tvTotal = itemView.findViewById(R.id.tvBillTotal);
            tvPerOrang = itemView.findViewById(R.id.tvBillPerOrang);
            btnHapus = itemView.findViewById(R.id.btnHapus);
        }
    }
}
