package com.lms.identity.api;

/** Pencatatan jejak audit. Dipakai semua modul untuk aksi bisnis yang penting. */
public interface AuditTrail {

    /**
     * Mencatat dalam transaksi yang sedang berjalan. Bila transaksi bisnis dibatalkan,
     * catatan ini ikut dibatalkan. Dipakai untuk aksi yang berhasil.
     */
    void record(String action, String entityType, String entityId, String details);

    /**
     * Mencatat dalam transaksi tersendiri, sehingga tetap tersimpan walau transaksi bisnis dibatalkan.
     * Dipakai untuk peristiwa yang gagal atau ditolak.
     */
    void recordIndependently(String action, String entityType, String entityId, String details);
}