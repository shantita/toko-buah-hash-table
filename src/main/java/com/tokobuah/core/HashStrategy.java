package com.tokobuah.core;

public interface HashStrategy {
    int hitungHash(String key, int kapasitas);
    
    String dapatkanDetailPerhitungan(String key, int kapasitas);
}