package com.lms.masterdata.api;

/** Metode perhitungan bunga. Perhitungan sebenarnya dibangun di Bagian 6. */
public enum InterestMethod {
    /** Bunga dihitung dari plafon awal selama seluruh tenor. */
    FLAT,
    /** Angsuran tetap setiap bulan (pokok dan bunga). */
    ANNUITY,
    /** Bunga dihitung dari sisa pokok (efektif/menurun). */
    DECLINING_BALANCE
}