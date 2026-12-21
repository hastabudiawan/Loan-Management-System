package com.lms.masterdata.api;

/** Antarmuka untuk modul lain yang perlu memeriksa cabang. */
public interface BranchCatalog {

    /** Benar bila cabang dengan kode itu ada dan aktif. Kode diharapkan sudah berhuruf besar. */
    boolean isActive(String branchCode);
}