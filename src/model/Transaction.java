package model;

import java.util.List;

public class Transaction {

    private String noPemesanan;
    private String tanggal;
    private List<CartItem> items;
    private double totalHarga;

    public Transaction(String noPemesanan, String tanggal, List<CartItem> items, double totalHarga) {
        this.noPemesanan = noPemesanan;
        this.tanggal = tanggal;
        this.items = items;
        this.totalHarga = totalHarga;
    }

    public String getNoPemesanan() {
        return noPemesanan;
    }

    public String getTanggal() {
        return tanggal;
    }

    public List<CartItem> getItems() {
        return items;
    }

    public double getTotalHarga() {
        return totalHarga;
    }
}
