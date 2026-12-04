package com.tokobuah.pattern;

import com.tokobuah.model.Buah;

public class BuahFactory {
    public static Buah createBuah(String nama, int stok) {
        return new Buah(nama, stok);
    }
}