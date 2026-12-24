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

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import id.musa.jeda.R;
import id.musa.jeda.adapter.DzikirAdapter;
import id.musa.jeda.database.DataHelper;
import id.musa.jeda.model.DzikirItem;

public class DzikirFragment extends Fragment implements DzikirAdapter.OnDzikirClickListener {

    private TextView tvDzikirArab, tvDzikirNama, tvHitungan, tvTarget;
    private Button btnHitung, btnReset, btnSimpanDzikir;
    private RecyclerView rvDzikir;

    private List<DzikirItem> listDzikir = new ArrayList<>();
    private DzikirAdapter dzikirAdapter;

    private SharedPreferences prefs;
    private DataHelper dbHelper;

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
        btnSimpanDzikir = view.findViewById(R.id.btnSimpanDzikir);
        rvDzikir = view.findViewById(R.id.rvDzikir);

        // SharedPreferences untuk simpan hitungan tasbih
        prefs = requireContext().getSharedPreferences("jeda_prefs", Context.MODE_PRIVATE);
        hitungan = prefs.getInt("hitungan", 0);
        target = prefs.getInt("target", 33);
        namaAktif = prefs.getString("nama_dzikir", "Subhanallah");
        arabAktif = prefs.getString("arab_dzikir", "سُبْحَانَ اللَّهِ");
        updateTampilan();

        // Buka database assets/jeda_dzikir.db3 memakai DataHelper (seperti SqlLitePraktikum)
        dbHelper = new DataHelper(requireContext());
        ambilDB();

        // Data daftar dzikir
        listDzikir.clear();
        listDzikir.add(new DzikirItem("Subhanallah", "سُبْحَانَ اللَّهِ", "Maha Suci Allah", 33));
        listDzikir.add(new DzikirItem("Alhamdulillah", "الْحَمْدُ لِلَّهِ", "Segala puji bagi Allah", 33));
        listDzikir.add(new DzikirItem("Allahu Akbar", "اللَّهُ أَكْبَرُ", "Allah Maha Besar", 33));
        listDzikir.add(new DzikirItem("Astaghfirullah", "أَسْتَغْفِرُ اللَّهَ", "Aku memohon ampun kepada Allah", 33));
        listDzikir.add(new DzikirItem("La ilaha illallah", "لَا إِلَهَ إِلَّا اللَّهُ", "Tiada Tuhan selain Allah", 100));
        listDzikir.add(new DzikirItem("Shalawat Nabi", "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ", "Ya Allah, limpahkan shalawat atas Nabi Muhammad", 33));

        // Setup RecyclerView
        dzikirAdapter = new DzikirAdapter(listDzikir);
        dzikirAdapter.setListener(this);
        rvDzikir.setLayoutManager(new LinearLayoutManager(getContext()));
        rvDzikir.setAdapter(dzikirAdapter);

        // Tombol + Hitung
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

        // Tombol Reset
        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hitungan = 0;
                simpanPrefs();
                updateTampilan();
            }
        });

        // Tombol Simpan ke SQLite memakai qryExec()
        btnSimpanDzikir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (hitungan == 0) {
                    Toast.makeText(getContext(), "Hitungan masih 0", Toast.LENGTH_SHORT).show();
                    return;
                }
                SimpleDateFormat sdf = new SimpleDateFormat("d MMM yyyy HH:mm", new Locale("id", "ID"));
                String tanggal = sdf.format(new Date());

                dbHelper.qryExec(
                        "INSERT INTO riwayat (nama, jumlah, tanggal) VALUES (?, ?, ?)",
                        new Object[]{namaAktif, hitungan, tanggal}
                );
                Toast.makeText(getContext(),
                        "Disimpan ke riwayat: " + namaAktif + " (" + hitungan + "x)",
                        Toast.LENGTH_SHORT).show();

                hitungan = 0;
                simpanPrefs();
                updateTampilan();
            }
        });
    }

    private void ambilDB() {
        try {
            dbHelper.createDatabase();
            dbHelper.openDataBase();
        } catch (IOException e) {
            throw new Error("Database tidak bisa dibuat: " + e.getMessage());
        }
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

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}
