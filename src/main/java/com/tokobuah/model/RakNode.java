package com.tokobuah.model;

public class RakNode {
    public Buah buah;
    public RakNode next;
    public boolean isDeleted;

    public RakNode(Buah buah) {
        this.buah = buah;
        this.next = null;
        this.isDeleted = false;
    }
}