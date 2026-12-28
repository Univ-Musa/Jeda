package id.musa.jeda.fragment;

import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import id.musa.jeda.R;
import id.musa.jeda.adapter.JadwalAdapter;
import id.musa.jeda.model.JadwalItem;

public class JadwalFragment extends Fragment {

    private static final String[] DAFTAR_KOTA = {
            "Jakarta",
            "Bandung",
            "Surabaya",
            "Yogyakarta",
            "Semarang",
            "Medan",
            "Makassar",
            "Palembang",
            "Denpasar",
            "Balikpapan",
            "Malang",
            "Solo"
    };

    private Button btnPilihKota;
    private TextView tvKota, tvTanggal, tvStatus;
    private RecyclerView rvJadwal;

    private List<JadwalItem> listJadwal = new ArrayList<>();
    private JadwalAdapter jadwalAdapter;
    private SharedPreferences prefs;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_jadwal, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        btnPilihKota = view.findViewById(R.id.btnPilihKota);
        tvKota = view.findViewById(R.id.tvKota);
        tvTanggal = view.findViewById(R.id.tvTanggal);
        tvStatus = view.findViewById(R.id.tvStatus);
        rvJadwal = view.findViewById(R.id.rvJadwal);

        jadwalAdapter = new JadwalAdapter(listJadwal);
        rvJadwal.setLayoutManager(new LinearLayoutManager(getContext()));
        rvJadwal.setAdapter(jadwalAdapter);

        prefs = requireContext().getSharedPreferences("jeda_prefs", Context.MODE_PRIVATE);
        String kotaTerakhir = prefs.getString("kota", "Jakarta");
        tvKota.setText("Kota: " + kotaTerakhir);

        String jsonTerakhir = prefs.getString("jadwal_json", null);
        if (jsonTerakhir != null) {
            tampilkanJadwal(jsonTerakhir, "Data tersimpan");
        }

        ambilData(kotaTerakhir);

        btnPilihKota.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tampilkanDialogKota();
            }
        });
    }

    private void tampilkanDialogKota() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Pilih Kota")
                .setItems(DAFTAR_KOTA, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String kota = DAFTAR_KOTA[which];
                        prefs.edit().putString("kota", kota).apply();
                        tvKota.setText("Kota: " + kota);
                        ambilData(kota);
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void ambilData(String kota) {
        tvStatus.setText("Sedang mengambil data...");

        RequestQueue queue = Volley.newRequestQueue(requireContext());
        String url = "https://api.aladhan.com/v1/timingsByCity?city="
                + Uri.encode(kota)
                + "&country=Indonesia&method=20";

        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        if (!isAdded()) return;
                        prefs.edit().putString("jadwal_json", response).apply();
                        tampilkanJadwal(response, "Sumber: Aladhan API (Kemenag RI)");
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        if (!isAdded()) return;
                        tvStatus.setText("Gagal memuat. Periksa koneksi internet.");
                        Toast.makeText(getContext(), "Gagal mengambil jadwal sholat", Toast.LENGTH_SHORT).show();
                    }
                });

        queue.add(stringRequest);
    }

    private void tampilkanJadwal(String response, String statusText) {
        try {
            JSONObject root = new JSONObject(response);
            JSONObject data = root.getJSONObject("data");
            JSONObject timings = data.getJSONObject("timings");
            JSONObject date = data.getJSONObject("date");

            tvTanggal.setText(date.getString("readable"));
            tvStatus.setText(statusText);

            listJadwal.clear();
            listJadwal.add(new JadwalItem("Subuh", bersihkanJam(timings.getString("Fajr"))));
            listJadwal.add(new JadwalItem("Syuruq", bersihkanJam(timings.getString("Sunrise"))));
            listJadwal.add(new JadwalItem("Dzuhur", bersihkanJam(timings.getString("Dhuhr"))));
            listJadwal.add(new JadwalItem("Ashar", bersihkanJam(timings.getString("Asr"))));
            listJadwal.add(new JadwalItem("Maghrib", bersihkanJam(timings.getString("Maghrib"))));
            listJadwal.add(new JadwalItem("Isya", bersihkanJam(timings.getString("Isha"))));
            jadwalAdapter.notifyDataSetChanged();

        } catch (JSONException e) {
            tvStatus.setText("Gagal membaca data JSON");
        }
    }

    private String bersihkanJam(String raw) {
        int spasi = raw.indexOf(' ');
        if (spasi > 0) {
            return raw.substring(0, spasi);
        }
        return raw;
    }
}
