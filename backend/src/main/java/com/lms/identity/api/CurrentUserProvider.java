package com.lms.identity.api;

public interface CurrentUserProvider {

    /**
     * Mengembalikan pengguna yang sedang masuk. Membuat data pengguna otomatis saat pertama kali masuk.
     *
     * @throws com.lms.common.error.BusinessException bila belum masuk atau akun dinonaktifkan
     */
    CurrentUser current();
}