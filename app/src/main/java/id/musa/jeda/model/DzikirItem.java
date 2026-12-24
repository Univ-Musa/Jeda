package id.musa.jeda.model;

public class DzikirItem {
    private String nama;
    private String arab;
    private String arti;
    private int target;

    public DzikirItem(String nama, String arab, String arti, int target) {
        this.nama = nama;
        this.arab = arab;
        this.arti = arti;
        this.target = target;
    }

    public String getNama() {
        return nama;
    }

    public String getArab() {
        return arab;
    }

    public String getArti() {
        return arti;
    }

    public int getTarget() {
        return target;
    }
}
