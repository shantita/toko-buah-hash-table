package com.tokobuah.model;

public class Buah {
    private String nama;
    private int stok;

    public Buah(String nama, int stok) {
        this.nama = nama;
        this.stok = stok;
    }

    public String getNama() { return nama; }
    public int getStok() { return stok; }
    
    public void tambahStok(int jumlah) { this.stok += jumlah; }
    public void kurangiStok(int jumlah) { this.stok -= jumlah; }
}