package com.tokobuah.pattern;

import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.jdbc.JdbcConnectionSource;
import com.j256.ormlite.support.ConnectionSource;
import com.j256.ormlite.table.TableUtils;
import com.tokobuah.core.AsciiHashStrategy;
import com.tokobuah.core.TokoBuahHash;
import com.tokobuah.model.BuahHistory;
import java.util.List;

public class SistemTokoFacade {
    private TokoBuahHash hashSystem;
    private Dao<BuahHistory, Integer> historyDao;

    public SistemTokoFacade(int kapasitas) throws Exception {
        hashSystem = new TokoBuahHash(kapasitas, new AsciiHashStrategy()); 
        
        String databaseUrl = "jdbc:sqlite:tokobuah.db";
        ConnectionSource connectionSource = new JdbcConnectionSource(databaseUrl);
        TableUtils.createTableIfNotExists(connectionSource, BuahHistory.class);
        historyDao = DaoManager.createDao(connectionSource, BuahHistory.class);
    }

    public com.tokobuah.model.RakNode[] getStateRak() { 
        return hashSystem.getRakState(); 
    }
    
    public double getLoadFactor() { 
        return hashSystem.getLoadFactor(); 
    }

    public List<String> prosesTambah(String nama, int stok) throws Exception {
        List<String> log = hashSystem.tambahStok(nama, stok);
        historyDao.create(new BuahHistory(nama, "INSERT"));
        return log;
    }

    public List<String> prosesBeli(String nama, int jumlah) throws Exception {
        List<String> log = hashSystem.beliBuah(nama, jumlah);
        historyDao.create(new BuahHistory(nama, "DELETE / BELI"));
        return log;
    }
}