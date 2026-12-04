package com.tokobuah.model;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

@DatabaseTable(tableName = "buah_history")
public class BuahHistory {
    @DatabaseField(generatedId = true)
    private int id;

    @DatabaseField(canBeNull = false)
    private String namaBuah;

    @DatabaseField
    private String aksi;

    public BuahHistory() {} 
    
    public BuahHistory(String namaBuah, String aksi) {
        this.namaBuah = namaBuah;
        this.aksi = aksi;
    }
}