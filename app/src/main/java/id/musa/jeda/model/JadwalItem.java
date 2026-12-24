package id.musa.jeda.model;

public class JadwalItem {
    private String nama;
    private String waktu;

    public JadwalItem(String nama, String waktu) {
        this.nama = nama;
        this.waktu = waktu;
    }

    public String getNama() {
        return nama;
    }

    public String getWaktu() {
        return waktu;
    }
}
