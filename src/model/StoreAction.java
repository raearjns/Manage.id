package model;

import java.util.List;

public interface StoreAction {
    boolean tambahBarang(Product product);
    String generateKodeBarang();
    List<Product> getSemuaBarang();
    List<Product> cariBarang(String keyword);
    boolean ubahBarang(Product product);
    boolean hapusBarang(String kodeBarang);
    String generateNoPemesanan();
    boolean simpanTransaksi(Transaction transaction);
    List<Object[]> getSemuaRiwayat();
    List<Object[]> cariRiwayat(String keyword);
    List<Object[]> getDetailTransaksi(String noPemesanan);

    // Method baru untuk Laporan Penjualan
    List<Object[]> getLaporanPenjualan();
    List<Object[]> cariLaporanPenjualan(String keyword);
    List<Object[]> getLaporanByTanggal(String tglMulai, String tglSampai);
    boolean hapusLaporanByTanggal(String tglMulai, String tglSampai);
}