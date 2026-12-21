package com.lms.masterdata.api;

import java.util.Optional;
import java.util.UUID;

/** Antarmuka untuk modul lain (misalnya Origination) yang perlu membaca produk. */
public interface ProductCatalog {

    /** Mengembalikan produk bila ada dan aktif. */
    Optional<ProductView> findActiveById(UUID id);
}