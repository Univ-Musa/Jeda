package id.musa.jeda.model;

public class RiwayatItem {
    private int id;
    private String nama;
    private int jumlah;
    private String tanggal;

    public RiwayatItem(int id, String nama, int jumlah, String tanggal) {
        this.id = id;
        this.nama = nama;
        this.jumlah = jumlah;
        this.tanggal = tanggal;
    }

    public int getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public int getJumlah() {
        return jumlah;
    }

    public String getTanggal() {
        return tanggal;
    }
}
