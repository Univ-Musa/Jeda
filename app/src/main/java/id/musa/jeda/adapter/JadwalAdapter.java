package id.musa.jeda.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import id.musa.jeda.R;
import id.musa.jeda.model.JadwalItem;

public class JadwalAdapter extends RecyclerView.Adapter<JadwalAdapter.JadwalViewHolder> {

    private List<JadwalItem> listJadwal;

    public JadwalAdapter(List<JadwalItem> listJadwal) {
        this.listJadwal = listJadwal;
    }

    @NonNull
    @Override
    public JadwalViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_jadwal, parent, false);
        return new JadwalViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull JadwalViewHolder holder, int position) {
        JadwalItem item = listJadwal.get(position);
        holder.tvNamaSholat.setText(item.getNama());
        holder.tvWaktuSholat.setText(item.getWaktu());
    }

    @Override
    public int getItemCount() {
        return listJadwal.size();
    }

    public class JadwalViewHolder extends RecyclerView.ViewHolder {
        TextView tvNamaSholat, tvWaktuSholat;

        public JadwalViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNamaSholat = itemView.findViewById(R.id.tvNamaSholat);
            tvWaktuSholat = itemView.findViewById(R.id.tvWaktuSholat);
        }
    }
}
