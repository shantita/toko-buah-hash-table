package com.tokobuah.core;

public class AsciiHashStrategy implements HashStrategy {
    @Override
    public int hitungHash(String key, int kapasitas) {
        int hashVal = 0;
        for (char c : key.toCharArray()) {
            hashVal += c;
        }
        return hashVal % kapasitas;
    }

    @Override
    public String dapatkanDetailPerhitungan(String key, int kapasitas) {
        StringBuilder penjelasan = new StringBuilder();
        int hashVal = 0;
        
        for (int i = 0; i < key.length(); i++) {
            char c = key.charAt(i);
            int nilaiAscii = (int) c;
            hashVal += nilaiAscii;
            
            penjelasan.append("'").append(c).append("'(").append(nilaiAscii).append(")");
            
            if (i < key.length() - 1) {
                penjelasan.append(" + ");
            }
        }
        
        int indexFinal = hashVal % kapasitas;
        
        penjelasan.append(" = ").append(hashVal);
        penjelasan.append("\n   ➡️ Modulo: ").append(hashVal).append(" % ").append(kapasitas).append(" = ").append(indexFinal);
        
        return penjelasan.toString();
    }
}