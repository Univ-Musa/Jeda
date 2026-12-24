package id.musa.jeda;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import id.musa.jeda.fragment.DzikirFragment;
import id.musa.jeda.fragment.JadwalFragment;
import id.musa.jeda.fragment.RiwayatFragment;

public class MainActivity extends AppCompatActivity {

    Button btnSholat, btnDzikir, btnRiwayat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnSholat = findViewById(R.id.btnSholat);
        btnDzikir = findViewById(R.id.btnDzikir);
        btnRiwayat = findViewById(R.id.btnRiwayat);

        // Halaman awal: Jadwal Sholat
        loadFragment(new JadwalFragment());

        btnSholat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadFragment(new JadwalFragment());
            }
        });

        btnDzikir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadFragment(new DzikirFragment());
            }
        });

        btnRiwayat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadFragment(new RiwayatFragment());
            }
        });
    }

    // Sama persis seperti Praktikum8Fragment
    private void loadFragment(Fragment fragment) {
        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction ft = fm.beginTransaction();
        ft.replace(R.id.fragment_container, fragment);
        ft.commit();
    }
}
