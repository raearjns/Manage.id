package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import koneksi.Koneksi; // Sesuaikan dengan nama class di package koneksi milikmu


public class Store implements StoreAction {

    @Override
    public boolean tambahBarang(Product product) {
        String sql = "INSERT INTO barang (kode_barang, nama_barang, kategori, stok, harga, satuan) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = Koneksi.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, product.getKodeBarang());
            pst.setString(2, product.getNamaBarang());
            pst.setString(3, product.getKategori());
            pst.setInt(4, product.getStok());
            pst.setDouble(5, product.getHarga());
            pst.setString(6, product.getSatuan());

            pst.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Gagal tambah barang: " + e.getMessage());
            return false;
        }
    }

    @Override
    public String generateKodeBarang() {
        String kodeBaru = "BRG001";
        String sql = "SELECT kode_barang FROM barang ORDER BY kode_barang DESC LIMIT 1";
        try (Connection conn = Koneksi.getConnection(); Statement stm = conn.createStatement(); ResultSet res = stm.executeQuery(sql)) {

            if (res.next()) {
                String kodeTerakhir = res.getString("kode_barang"); // Contoh: BRG005
                int urutan = Integer.parseInt(kodeTerakhir.substring(3)) + 1;
                kodeBaru = String.format("BRG%03d", urutan); // Hasil: BRG006
            }
        } catch (SQLException e) {
            System.err.println("Gagal generate kode: " + e.getMessage());
        }
        return kodeBaru;
    }
    
    @Override
    public List<Product> getSemuaBarang() {
        List<Product> daftar = new ArrayList<>();
        String sql = "SELECT * FROM barang ORDER BY kode_barang ASC";
        try (Connection conn = Koneksi.getConnection(); Statement stm = conn.createStatement(); ResultSet res = stm.executeQuery(sql)) {

            while (res.next()) {
                Product p = new Product(
                        res.getString("kode_barang"),
                        res.getString("nama_barang"),
                        res.getString("kategori"),
                        res.getInt("stok"),
                        res.getDouble("harga"),
                        res.getString("satuan")
                );
                daftar.add(p);
            }
        } catch (SQLException e) {
            System.err.println("Gagal mengambil data barang: " + e.getMessage());
        }
        return daftar;
    }

    @Override
    public List<Product> cariBarang(String keyword) {
        List<Product> daftar = new ArrayList<>();
        String sql = "SELECT * FROM barang WHERE kode_barang LIKE ? OR nama_barang LIKE ? OR kategori LIKE ? ORDER BY kode_barang ASC";
        try (Connection conn = Koneksi.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {

            String kataKunci = "%" + keyword + "%";
            pst.setString(1, kataKunci);
            pst.setString(2, kataKunci);
            pst.setString(3, kataKunci);

            try (ResultSet res = pst.executeQuery()) {
                while (res.next()) {
                    Product p = new Product(
                            res.getString("kode_barang"),
                            res.getString("nama_barang"),
                            res.getString("kategori"),
                            res.getInt("stok"),
                            res.getDouble("harga"),
                            res.getString("satuan")
                    );
                    daftar.add(p);
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal mencari barang: " + e.getMessage());
        }
        return daftar;
    }

    @Override
    public boolean ubahBarang(Product product) {
        String sql = "UPDATE barang SET nama_barang=?, kategori=?, stok=?, harga=?, satuan=? WHERE kode_barang=?";
        try (Connection conn = Koneksi.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, product.getNamaBarang());
            pst.setString(2, product.getKategori());
            pst.setInt(3, product.getStok());
            pst.setDouble(4, product.getHarga());
            pst.setString(5, product.getSatuan());
            pst.setString(6, product.getKodeBarang());

            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Gagal ubah barang: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean hapusBarang(String kodeBarang) {
        String sql = "DELETE FROM barang WHERE kode_barang=?";
        try (Connection conn = Koneksi.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, kodeBarang);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Gagal hapus barang: " + e.getMessage());
            return false;
        }
    }

    @Override
    public String generateNoPemesanan() {
        String noBaru = "TRX001";
        String sql = "SELECT no_pemesanan FROM transaksi ORDER BY no_pemesanan DESC LIMIT 1";
        try (Connection conn = Koneksi.getConnection(); Statement stm = conn.createStatement(); ResultSet res = stm.executeQuery(sql)) {

            if (res.next()) {
                String noTerakhir = res.getString("no_pemesanan");
                int urutan = Integer.parseInt(noTerakhir.substring(3)) + 1;
                noBaru = String.format("TRX%03d", urutan);
            }
        } catch (SQLException e) {
            System.err.println("Gagal generate no pemesanan: " + e.getMessage());
        }
        return noBaru;
    }

    @Override
    public boolean simpanTransaksi(Transaction transaction) {
        String sqlTransaksi = "INSERT INTO transaksi (no_pemesanan, tanggal, total_harga) VALUES (?, ?, ?)";
        String sqlDetail = "INSERT INTO detail_transaksi (no_pemesanan, kode_barang, harga, jumlah, subtotal) VALUES (?, ?, ?, ?, ?)";
        String sqlStok = "UPDATE barang SET stok = stok - ? WHERE kode_barang = ?";

        Connection conn = null;
        try {
            conn = Koneksi.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement pstTrx = conn.prepareStatement(sqlTransaksi)) {
                pstTrx.setString(1, transaction.getNoPemesanan());
                pstTrx.setString(2, transaction.getTanggal());
                pstTrx.setDouble(3, transaction.getTotalHarga());
                pstTrx.executeUpdate();
            }

            try (PreparedStatement pstDet = conn.prepareStatement(sqlDetail); PreparedStatement pstStok = conn.prepareStatement(sqlStok)) {

                for (CartItem item : transaction.getItems()) {
                    pstDet.setString(1, transaction.getNoPemesanan());
                    pstDet.setString(2, item.getProduct().getKodeBarang());
                    pstDet.setDouble(3, item.getProduct().getHarga());
                    pstDet.setInt(4, item.getJumlah());
                    pstDet.setDouble(5, item.getSubtotal());
                    pstDet.addBatch();

                    pstStok.setInt(1, item.getJumlah());
                    pstStok.setString(2, item.getProduct().getKodeBarang());
                    pstStok.addBatch();
                }
                pstDet.executeBatch();
                pstStok.executeBatch();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("Rollback gagal: " + ex.getMessage());
                }
            }
            System.err.println("Gagal menyimpan transaksi: " + e.getMessage());
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException e) {
                    System.err.println(e.getMessage());
                }
            }
        }
    }

    @Override
    public List<Object[]> getSemuaRiwayat() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT t.no_pemesanan, t.tanggal, COUNT(d.id_detail) AS jumlah_item, t.total_harga "
                + "FROM transaksi t "
                + "LEFT JOIN detail_transaksi d ON t.no_pemesanan = d.no_pemesanan "
                + "GROUP BY t.no_pemesanan, t.tanggal, t.total_harga "
                + "ORDER BY t.tanggal DESC";
        try (Connection conn = Koneksi.getConnection(); Statement stm = conn.createStatement(); ResultSet res = stm.executeQuery(sql)) {

            while (res.next()) {
                list.add(new Object[]{
                    res.getString("no_pemesanan"),
                    res.getString("tanggal"),
                    res.getInt("jumlah_item") + " Jenis Barang",
                    res.getDouble("total_harga")
                });
            }
        } catch (SQLException e) {
            System.err.println("Gagal mengambil riwayat transaksi: " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<Object[]> cariRiwayat(String keyword) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT t.no_pemesanan, t.tanggal, COUNT(d.id_detail) AS jumlah_item, t.total_harga "
                + "FROM transaksi t "
                + "LEFT JOIN detail_transaksi d ON t.no_pemesanan = d.no_pemesanan "
                + "WHERE t.no_pemesanan LIKE ? OR t.tanggal LIKE ? "
                + "GROUP BY t.no_pemesanan, t.tanggal, t.total_harga "
                + "ORDER BY t.tanggal DESC";
        try (Connection conn = Koneksi.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {

            String kataKunci = "%" + keyword + "%";
            pst.setString(1, kataKunci);
            pst.setString(2, kataKunci);

            try (ResultSet res = pst.executeQuery()) {
                while (res.next()) {
                    list.add(new Object[]{
                        res.getString("no_pemesanan"),
                        res.getString("tanggal"),
                        res.getInt("jumlah_item") + " Jenis Barang",
                        res.getDouble("total_harga")
                    });
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal mencari riwayat transaksi: " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<Object[]> getDetailTransaksi(String noPemesanan) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT b.nama_barang, d.harga, d.jumlah, d.subtotal "
                + "FROM detail_transaksi d "
                + "JOIN barang b ON d.kode_barang = b.kode_barang "
                + "WHERE d.no_pemesanan = ?";
        try (Connection conn = Koneksi.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, noPemesanan);
            try (ResultSet res = pst.executeQuery()) {
                while (res.next()) {
                    list.add(new Object[]{
                        res.getString("nama_barang"),
                        res.getDouble("harga"),
                        res.getInt("jumlah"),
                        res.getDouble("subtotal")
                    });
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal mengambil detail transaksi: " + e.getMessage());
        }
        return list;
    }
    @Override
    public List<Object[]> getLaporanPenjualan() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT t.no_pemesanan, DATE(t.tanggal) AS tanggal, b.kode_barang, b.nama_barang, "
                + "d.harga, d.jumlah, d.subtotal "
                + "FROM detail_transaksi d "
                + "JOIN transaksi t ON d.no_pemesanan = t.no_pemesanan "
                + "JOIN barang b ON d.kode_barang = b.kode_barang "
                + "ORDER BY t.tanggal DESC, t.no_pemesanan DESC";
        try (Connection conn = Koneksi.getConnection(); Statement stm = conn.createStatement(); ResultSet res = stm.executeQuery(sql)) {

            while (res.next()) {
                list.add(new Object[]{
                    res.getString("no_pemesanan"),
                    res.getString("tanggal"),
                    res.getString("kode_barang"),
                    res.getString("nama_barang"),
                    res.getDouble("harga"),
                    res.getInt("jumlah"),
                    res.getDouble("subtotal")
                });
            }
        } catch (SQLException e) {
            System.err.println("Gagal mengambil laporan penjualan: " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<Object[]> cariLaporanPenjualan(String keyword) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT t.no_pemesanan, DATE(t.tanggal) AS tanggal, b.kode_barang, b.nama_barang, "
                + "d.harga, d.jumlah, d.subtotal "
                + "FROM detail_transaksi d "
                + "JOIN transaksi t ON d.no_pemesanan = t.no_pemesanan "
                + "JOIN barang b ON d.kode_barang = b.kode_barang "
                + "WHERE t.no_pemesanan LIKE ? OR t.tanggal LIKE ? OR b.nama_barang LIKE ? "
                + "ORDER BY t.tanggal DESC, t.no_pemesanan DESC";
        try (Connection conn = Koneksi.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {

            String kataKunci = "%" + keyword + "%";
            pst.setString(1, kataKunci);
            pst.setString(2, kataKunci);
            pst.setString(3, kataKunci);

            try (ResultSet res = pst.executeQuery()) {
                while (res.next()) {
                    list.add(new Object[]{
                        res.getString("no_pemesanan"),
                        res.getString("tanggal"),
                        res.getString("kode_barang"),
                        res.getString("nama_barang"),
                        res.getDouble("harga"),
                        res.getInt("jumlah"),
                        res.getDouble("subtotal")
                    });
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal mencari laporan penjualan: " + e.getMessage());
        }
        return list;
    }
    
    @Override
    public List<Object[]> getLaporanByTanggal(String tglMulai, String tglSampai) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT t.no_pemesanan, DATE(t.tanggal) AS tanggal, b.kode_barang, b.nama_barang, "
                + "d.harga, d.jumlah, d.subtotal "
                + "FROM detail_transaksi d "
                + "JOIN transaksi t ON d.no_pemesanan = t.no_pemesanan "
                + "JOIN barang b ON d.kode_barang = b.kode_barang "
                + "WHERE DATE(t.tanggal) BETWEEN ? AND ? "
                + "ORDER BY t.tanggal DESC, t.no_pemesanan DESC";
        try (Connection conn = Koneksi.getConnection(); PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, tglMulai);
            pst.setString(2, tglSampai);

            try (ResultSet res = pst.executeQuery()) {
                while (res.next()) {
                    list.add(new Object[]{
                        res.getString("no_pemesanan"),
                        res.getString("tanggal"),
                        res.getString("kode_barang"),
                        res.getString("nama_barang"),
                        res.getDouble("harga"),
                        res.getInt("jumlah"),
                        res.getDouble("subtotal")
                    });
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal filter laporan penjualan: " + e.getMessage());
        }
        return list;
    }
    
    @Override
    public boolean hapusLaporanByTanggal(String tglMulai, String tglSampai) {
        String sqlDetail = "DELETE d FROM detail_transaksi d "
                + "JOIN transaksi t ON d.no_pemesanan = t.no_pemesanan "
                + "WHERE DATE(t.tanggal) BETWEEN ? AND ?";
        String sqlTransaksi = "DELETE FROM transaksi WHERE DATE(tanggal) BETWEEN ? AND ?";

        Connection conn = null;
        try {
            conn = Koneksi.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement pstDetail = conn.prepareStatement(sqlDetail)) {
                pstDetail.setString(1, tglMulai);
                pstDetail.setString(2, tglSampai);
                pstDetail.executeUpdate();
            }

            int terhapus;
            try (PreparedStatement pstTrx = conn.prepareStatement(sqlTransaksi)) {
                pstTrx.setString(1, tglMulai);
                pstTrx.setString(2, tglSampai);
                terhapus = pstTrx.executeUpdate();
            }

            conn.commit();
            return terhapus > 0;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("Rollback gagal: " + ex.getMessage());
                }
            }
            System.err.println("Gagal hapus laporan: " + e.getMessage());
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException e) {
                    System.err.println(e.getMessage());
                }
            }
        }
    }
}

