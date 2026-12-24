package id.musa.jeda.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import id.musa.jeda.R;
import id.musa.jeda.model.DzikirItem;

public class DzikirAdapter extends RecyclerView.Adapter<DzikirAdapter.DzikirViewHolder> {

    private List<DzikirItem> listDzikir;
    private OnDzikirClickListener listener;

    public interface OnDzikirClickListener {
        void onClick(View view, int position);
    }

    public DzikirAdapter(List<DzikirItem> listDzikir) {
        this.listDzikir = listDzikir;
    }

    public void setListener(OnDzikirClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public DzikirViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_dzikir, parent, false);
        return new DzikirViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DzikirViewHolder holder, int position) {
        DzikirItem item = listDzikir.get(position);
        holder.tvItemNama.setText(item.getNama());
        holder.tvItemArab.setText(item.getArab());
        holder.tvItemArti.setText(item.getArti());
        holder.tvItemTarget.setText(item.getTarget() + "x");
    }

    @Override
    public int getItemCount() {
        return listDzikir.size();
    }

    public class DzikirViewHolder extends RecyclerView.ViewHolder {
        TextView tvItemNama, tvItemArab, tvItemArti, tvItemTarget;

        public DzikirViewHolder(@NonNull View itemView) {
            super(itemView);
            tvItemNama = itemView.findViewById(R.id.tvItemNama);
            tvItemArab = itemView.findViewById(R.id.tvItemArab);
            tvItemArti = itemView.findViewById(R.id.tvItemArti);
            tvItemTarget = itemView.findViewById(R.id.tvItemTarget);

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                        listener.onClick(v, getAdapterPosition());
                    }
                }
            });
        }
    }
}
