package com.indra.catatin.ui.navigation

sealed class Screen(val route: String) {
    data object Onboarding : Screen("onboarding")
    data object Home : Screen("home")
    data object Riwayat : Screen("riwayat")
    data object KelolaKategori : Screen("kelola_kategori")
    data object Pengaturan : Screen("pengaturan")

    data object TambahEditTransaksi : Screen("tambah_edit_transaksi?transaksiId={transaksiId}") {
        fun createRoute(transaksiId: Long = -1L): String {
            return "tambah_edit_transaksi?transaksiId=$transaksiId"
        }
    }

    data object DetailTransaksi : Screen("detail_transaksi/{transaksiId}") {
        fun createRoute(transaksiId: Long): String {
            return "detail_transaksi/$transaksiId"
        }
    }
}