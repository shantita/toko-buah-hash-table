package com.tokobuah.core;

import com.tokobuah.model.Buah;
import com.tokobuah.model.RakNode;
import com.tokobuah.pattern.BuahFactory;
import java.util.ArrayList;
import java.util.List;

public class TokoBuahHash {
    private RakNode[] rak;
    private int kapasitas;
    private HashStrategy hashStrategy;
    private int jumlahElemenUnik;

    public TokoBuahHash(int kapasitas, HashStrategy strategy) {
        this.kapasitas = kapasitas;
        this.rak = new RakNode[kapasitas];
        this.hashStrategy = strategy;
        this.jumlahElemenUnik = 0;
    }

    public RakNode[] getRakState() { return this.rak; }
    public double getLoadFactor() { return (double) jumlahElemenUnik / kapasitas; }

    public List<String> tambahStok(String nama, int stokMasuk) {
        List<String> log = new ArrayList<>();
        
        eksekusiTambah(nama, stokMasuk, log);

        double lf = getLoadFactor();
        if (lf >= 0.9) {
            log.add("\n🚨 [SISTEM] Load Factor kritis: " + String.format("%.2f", lf));
            rehash(log);
        }

        return log;
    }

    private void eksekusiTambah(String nama, int stokMasuk, List<String> log) {
        int index = hashStrategy.hitungHash(nama, kapasitas);
        String detailRumus = hashStrategy.dapatkanDetailPerhitungan(nama, kapasitas);
        
        log.add("📦 [INPUT STOK] Buah: " + nama);
        log.add("🧮 Kalkulasi Alamat:\n   " + detailRumus);

        int[] indexCek = { index, (index + 1) % kapasitas, (index + 2) % kapasitas };
        boolean berhasil = false;

        for (int i = 0; i < indexCek.length; i++) {
            int target = indexCek[i];
            if (rak[target] == null || rak[target].isDeleted) {
                rak[target] = new RakNode(BuahFactory.createBuah(nama, stokMasuk));
                jumlahElemenUnik++;
                log.add("✅ Berhasil! Menempati Rak [" + target + "] (Probing N+" + i + ")");
                berhasil = true; break;
            } else if (rak[target].buah.getNama().equalsIgnoreCase(nama)) {
                rak[target].buah.tambahStok(stokMasuk);
                log.add("✨ Buah ditemukan di Rak [" + target + "]. Stok diperbarui.");
                berhasil = true; break;
            } else {
                log.add("   ❌ Rak [" + target + "] terisi " + rak[target].buah.getNama());
            }
        }

        if (!berhasil) {
            log.add("⚠️ Rak sekitar penuh. Menggunakan Chaining (Gantungan) di Rak [" + index + "]");
            RakNode current = rak[index];
            while (current.next != null) {
                if (current.buah.getNama().equalsIgnoreCase(nama) && !current.isDeleted) {
                    current.buah.tambahStok(stokMasuk);
                    log.add("✨ Buah ditemukan di gantungan. Stok ditambah.");
                    berhasil = true; break;
                }
                current = current.next;
            }
            if (!berhasil) {
                current.next = new RakNode(BuahFactory.createBuah(nama, stokMasuk));
                jumlahElemenUnik++;
                log.add("✅ Berhasil digantung di bawah Rak [" + index + "]");
            }
        }
    }

    private void rehash(List<String> log) {
        int kapasitasLama = kapasitas;
        RakNode[] rakLama = rak;

        kapasitas = kapasitas * 2;
        rak = new RakNode[kapasitas];
        jumlahElemenUnik = 0;

        log.add("🛠️ [RENOVASI] Kapasitas diperluas: " + kapasitasLama + " -> " + kapasitas);
        log.add("🔄 Menata ulang semua buah ke alamat baru...");

        for (int i = 0; i < kapasitasLama; i++) {
            RakNode current = rakLama[i];
            while (current != null) {
                if (!current.isDeleted) {
                    pindahkanDataInternal(current.buah.getNama(), current.buah.getStok());
                }
                current = current.next;
            }
        }
        log.add("✅ Renovasi Selesai! Semua buah telah dipindahkan.");
    }

    private void pindahkanDataInternal(String nama, int stok) {
        int index = hashStrategy.hitungHash(nama, kapasitas);
        if (rak[index] == null) {
            rak[index] = new RakNode(new Buah(nama, stok));
        } else {
            RakNode curr = rak[index];
            while (curr.next != null) curr = curr.next;
            curr.next = new RakNode(new Buah(nama, stok));
        }
        jumlahElemenUnik++;
    }

    public List<String> beliBuah(String nama, int jumlahBeli) {
        List<String> log = new ArrayList<>();
        int index = hashStrategy.hitungHash(nama, kapasitas);
        
        log.add("🛒 [BELI] Mencari: " + nama);
        log.add("🔍 Alamat dasar: Rak [" + index + "]");

        int[] indexCek = { index, (index + 1) % kapasitas, (index + 2) % kapasitas };
        
        for (int target : indexCek) {
            if (rak[target] != null && !rak[target].isDeleted && rak[target].buah.getNama().equalsIgnoreCase(nama)) {
                log.add("🎯 Ditemukan di Rak [" + target + "]!");
                prosesTransaksi(rak[target], jumlahBeli, log);
                return log;
            }
        }

        RakNode current = rak[index] != null ? rak[index].next : null;
        while (current != null) {
            if (!current.isDeleted && current.buah.getNama().equalsIgnoreCase(nama)) {
                log.add("🎯 Ditemukan di gantungan Rak [" + index + "]!");
                prosesTransaksi(current, jumlahBeli, log);
                return log;
            }
            current = current.next;
        }

        log.add("❌ Maaf, buah '" + nama + "' tidak ada di stok.");
        return log;
    }

    private void prosesTransaksi(RakNode node, int jumlahBeli, List<String> log) {
        if (node.buah.getStok() >= jumlahBeli) {
            node.buah.kurangiStok(jumlahBeli);
            log.add("💰 Sukses! Sisa stok: " + node.buah.getStok());
            if (node.buah.getStok() == 0) {
                node.isDeleted = true;
                jumlahElemenUnik--;
                log.add("🗑️ Stok habis! Rak ditandai 'Deleted' (Tombstone).");
            }
        } else {
            log.add("❌ Gagal! Stok tidak cukup (Tersedia: " + node.buah.getStok() + ")");
        }
    }
}