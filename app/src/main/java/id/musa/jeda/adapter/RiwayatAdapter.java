package id.musa.jeda.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import id.musa.jeda.R;
import id.musa.jeda.model.RiwayatItem;

public class RiwayatAdapter extends RecyclerView.Adapter<RiwayatAdapter.RiwayatViewHolder> {

    public interface OnRiwayatActionListener {
        void onEditClick(int position, RiwayatItem item);
        void onDeleteClick(int position, RiwayatItem item);
    }

    private List<RiwayatItem> listRiwayat;
    private OnRiwayatActionListener listener;

    public RiwayatAdapter(List<RiwayatItem> listRiwayat, OnRiwayatActionListener listener) {
        this.listRiwayat = listRiwayat;
        this.listener = listener;
    }

    @NonNull
    @Override
    public RiwayatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_riwayat, parent, false);
        return new RiwayatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RiwayatViewHolder holder, int position) {
        RiwayatItem item = listRiwayat.get(position);
        holder.tvRiwayatNama.setText(item.getNama() + " (" + item.getJumlah() + "x)");
        holder.tvRiwayatTanggal.setText(item.getTanggal());

        holder.btnEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int pos = holder.getAdapterPosition();
                if (listener != null && pos != RecyclerView.NO_POSITION) {
                    listener.onEditClick(pos, listRiwayat.get(pos));
                }
            }
        });

        holder.btnHapus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int pos = holder.getAdapterPosition();
                if (listener != null && pos != RecyclerView.NO_POSITION) {
                    listener.onDeleteClick(pos, listRiwayat.get(pos));
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return listRiwayat.size();
    }

    public class RiwayatViewHolder extends RecyclerView.ViewHolder {
        TextView tvRiwayatNama, tvRiwayatTanggal;
        Button btnEdit, btnHapus;

        public RiwayatViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRiwayatNama = itemView.findViewById(R.id.tvRiwayatNama);
            tvRiwayatTanggal = itemView.findViewById(R.id.tvRiwayatTanggal);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnHapus = itemView.findViewById(R.id.btnHapus);
        }
    }
}
