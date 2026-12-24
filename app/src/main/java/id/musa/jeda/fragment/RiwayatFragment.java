package id.musa.jeda.fragment;

import android.content.DialogInterface;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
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
import id.musa.jeda.adapter.RiwayatAdapter;
import id.musa.jeda.database.DataHelper;
import id.musa.jeda.model.RiwayatItem;

public class RiwayatFragment extends Fragment implements RiwayatAdapter.OnRiwayatActionListener {

    private EditText etNamaRiwayat, etJumlahRiwayat;
    private Button btnTambahRiwayat;
    private TextView tvTotalDzikir, tvKosong;
    private RecyclerView rvRiwayat;

    private List<RiwayatItem> listRiwayat = new ArrayList<>();
    private RiwayatAdapter riwayatAdapter;
    private DataHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_riwayat, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etNamaRiwayat = view.findViewById(R.id.etNamaRiwayat);
        etJumlahRiwayat = view.findViewById(R.id.etJumlahRiwayat);
        btnTambahRiwayat = view.findViewById(R.id.btnTambahRiwayat);
        tvTotalDzikir = view.findViewById(R.id.tvTotalDzikir);
        tvKosong = view.findViewById(R.id.tvKosong);
        rvRiwayat = view.findViewById(R.id.rvRiwayat);

        // Buka database assets/jeda_dzikir.db3 memakai DataHelper (seperti SqlLitePraktikum)
        dbHelper = new DataHelper(requireContext());
        ambilDB();

        riwayatAdapter = new RiwayatAdapter(listRiwayat, this);
        rvRiwayat.setLayoutManager(new LinearLayoutManager(getContext()));
        rvRiwayat.setAdapter(riwayatAdapter);

        // Tombol Tambah manual ke SQLite
        btnTambahRiwayat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String nama = etNamaRiwayat.getText().toString().trim();
                String jumlahStr = etJumlahRiwayat.getText().toString().trim();

                if (nama.isEmpty() || jumlahStr.isEmpty()) {
                    Toast.makeText(getContext(), "Isi nama dan jumlah dzikir", Toast.LENGTH_SHORT).show();
                    return;
                }

                int jumlah = Integer.parseInt(jumlahStr);
                SimpleDateFormat sdf = new SimpleDateFormat("d MMM yyyy HH:mm", new Locale("id", "ID"));
                String tanggal = sdf.format(new Date());

                dbHelper.qryExec(
                        "INSERT INTO riwayat (nama, jumlah, tanggal) VALUES (?, ?, ?)",
                        new Object[]{nama, jumlah, tanggal}
                );

                etNamaRiwayat.setText("");
                etJumlahRiwayat.setText("");
                muatData();
                Toast.makeText(getContext(), "Data ditambahkan", Toast.LENGTH_SHORT).show();
            }
        });

        muatData();
    }

    private void ambilDB() {
        try {
            dbHelper.createDatabase();
            dbHelper.openDataBase();
        } catch (IOException e) {
            throw new Error("Database tidak bisa dibuat: " + e.getMessage());
        }
    }

    private void muatData() {
        listRiwayat.clear();
        Cursor cursor = dbHelper.selectTable("SELECT * FROM riwayat ORDER BY id DESC");
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String nama = cursor.getString(1);
                int jumlah = cursor.getInt(2);
                String tanggal = cursor.getString(3);
                listRiwayat.add(new RiwayatItem(id, nama, jumlah, tanggal));
            } while (cursor.moveToNext());
        }
        cursor.close();
        riwayatAdapter.notifyDataSetChanged();

        int total = 0;
        Cursor cursorTotal = dbHelper.selectTable("SELECT SUM(jumlah) FROM riwayat");
        if (cursorTotal.moveToFirst()) {
            total = cursorTotal.getInt(0);
        }
        cursorTotal.close();

        tvTotalDzikir.setText("Total Dzikir: " + total);

        if (listRiwayat.isEmpty()) {
            tvKosong.setVisibility(View.VISIBLE);
        } else {
            tvKosong.setVisibility(View.GONE);
        }
    }

    @Override
    public void onEditClick(int position, RiwayatItem item) {
        EditText inputEdit = new EditText(getContext());
        inputEdit.setText(item.getNama());

        new AlertDialog.Builder(requireContext())
                .setTitle("Edit Nama Dzikir")
                .setView(inputEdit)
                .setPositiveButton("Simpan", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String namaBaru = inputEdit.getText().toString().trim();
                        if (!namaBaru.isEmpty()) {
                            dbHelper.qryExec(
                                    "UPDATE riwayat SET nama = ? WHERE id = ?",
                                    new Object[]{namaBaru, item.getId()}
                            );
                            muatData();
                            Toast.makeText(getContext(), "Data diperbarui", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    @Override
    public void onDeleteClick(int position, RiwayatItem item) {
        dbHelper.qryExec(
                "DELETE FROM riwayat WHERE id = ?",
                new Object[]{item.getId()}
        );
        muatData();
        Toast.makeText(getContext(), "Data dihapus", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}
