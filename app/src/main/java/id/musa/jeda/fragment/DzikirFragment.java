package id.musa.jeda.fragment;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import id.musa.jeda.R;
import id.musa.jeda.adapter.DzikirAdapter;
import id.musa.jeda.model.DzikirItem;

public class DzikirFragment extends Fragment implements DzikirAdapter.OnDzikirClickListener {

    private TextView tvDzikirArab, tvDzikirNama, tvHitungan, tvTarget;
    private Button btnHitung, btnReset;
    private RecyclerView rvDzikir;

    private List<DzikirItem> listDzikir = new ArrayList<>();
    private DzikirAdapter dzikirAdapter;

    private SharedPreferences prefs;

    private int hitungan = 0;
    private int target = 33;
    private String namaAktif = "Subhanallah";
    private String arabAktif = "سُبْحَانَ اللَّهِ";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dzikir, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvDzikirArab = view.findViewById(R.id.tvDzikirArab);
        tvDzikirNama = view.findViewById(R.id.tvDzikirNama);
        tvHitungan = view.findViewById(R.id.tvHitungan);
        tvTarget = view.findViewById(R.id.tvTarget);
        btnHitung = view.findViewById(R.id.btnHitung);
        btnReset = view.findViewById(R.id.btnReset);
        rvDzikir = view.findViewById(R.id.rvDzikir);

        prefs = requireContext().getSharedPreferences("jeda_prefs", Context.MODE_PRIVATE);
        hitungan = prefs.getInt("hitungan", 0);
        target = prefs.getInt("target", 33);
        namaAktif = prefs.getString("nama_dzikir", "Subhanallah");
        arabAktif = prefs.getString("arab_dzikir", "سُبْحَانَ اللَّهِ");
        updateTampilan();

        listDzikir.clear();
        listDzikir.add(new DzikirItem("Subhanallah", "سُبْحَانَ اللَّهِ", "Maha Suci Allah", 33));
        listDzikir.add(new DzikirItem("Alhamdulillah", "الْحَمْدُ لِلَّهِ", "Segala puji bagi Allah", 33));
        listDzikir.add(new DzikirItem("Allahu Akbar", "اللَّهُ أَكْبَرُ", "Allah Maha Besar", 33));
        listDzikir.add(new DzikirItem("Astaghfirullah", "أَسْتَغْفِرُ اللَّهَ", "Aku memohon ampun kepada Allah", 33));
        listDzikir.add(new DzikirItem("La ilaha illallah", "لَا إِلَهَ إِلَّا اللَّهُ", "Tiada Tuhan selain Allah", 100));
        listDzikir.add(new DzikirItem("Shalawat Nabi", "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ", "Ya Allah, limpahkan shalawat atas Nabi Muhammad", 33));

        dzikirAdapter = new DzikirAdapter(listDzikir);
        dzikirAdapter.setListener(this);
        rvDzikir.setLayoutManager(new LinearLayoutManager(getContext()));
        rvDzikir.setAdapter(dzikirAdapter);

        btnHitung.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hitungan++;
                simpanPrefs();
                updateTampilan();

                if (hitungan == target) {
                    Toast.makeText(getContext(),
                            "Target " + target + "x " + namaAktif + " tercapai!",
                            Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hitungan = 0;
                simpanPrefs();
                updateTampilan();
            }
        });
    }

    @Override
    public void onClick(View view, int position) {
        DzikirItem item = listDzikir.get(position);
        namaAktif = item.getNama();
        arabAktif = item.getArab();
        target = item.getTarget();
        hitungan = 0;
        simpanPrefs();
        updateTampilan();
        Toast.makeText(getContext(), "Dipilih: " + namaAktif, Toast.LENGTH_SHORT).show();
    }

    private void simpanPrefs() {
        prefs.edit()
                .putInt("hitungan", hitungan)
                .putInt("target", target)
                .putString("nama_dzikir", namaAktif)
                .putString("arab_dzikir", arabAktif)
                .apply();
    }

    private void updateTampilan() {
        tvDzikirArab.setText(arabAktif);
        tvDzikirNama.setText(namaAktif);
        tvHitungan.setText(String.valueOf(hitungan));
        tvTarget.setText("Target: " + target);
    }
}
