package controller;

import model.TransaksiStok;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import javax.swing.table.DefaultTableModel;

public class TransaksiController {

    public Statement stm;
    public ResultSet res;
    public String sql;

    DefaultTableModel dtm = new DefaultTableModel();

    public TransaksiController() {
        KoneksiController Kn = new KoneksiController();
        Kn.config();
        this.stm = Kn.stm;
    }

    public DefaultTableModel buatTabel() {
        dtm.addColumn("ID Transaksi");
        dtm.addColumn("ID Barang");
        dtm.addColumn("Jenis Transaksi");
        dtm.addColumn("Jumlah");
        dtm.addColumn("Tanggal Transaksi");
        dtm.addColumn("Keterangan");
        return dtm;
    }

    public void tampilkanData() {
        try {
            dtm.getDataVector().removeAllElements();
            dtm.fireTableDataChanged();

            this.sql = "SELECT * FROM tb_transaksi_stok";
            res = stm.executeQuery(sql);

            while (res.next()) {
                Object[] obj = new Object[6];
                obj[0] = res.getString("id_transaksi");
                obj[1] = res.getString("id_barang");
                obj[2] = res.getString("jenis_transaksi");
                obj[3] = res.getString("jumlah");
                obj[4] = res.getString("tanggal_transaksi");
                obj[5] = res.getString("keterangan");

                dtm.addRow(obj);
            }
        } catch (Exception e) {
            System.out.println("Gagal Query: " + e);
        }
    }

    public Timestamp parseTanggal(String dateString) throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        sdf.setLenient(false);
        java.util.Date utilDate = sdf.parse(dateString);
        return new Timestamp(utilDate.getTime());
    }

    public String validateInput(int id, String jenis, int jumlah, String keterangan) {
        if (jumlah <= 0) {
            return "Jumlah harus lebih dari 0.";
        }
        if (keterangan.isEmpty()) {
            return "Keterangan tidak boleh kosong.";
        }
        if ("keluar".equalsIgnoreCase(jenis)) {
            try {
                String checkStockQuery = "SELECT stok FROM tb_barang WHERE id_barang = " + id;
                ResultSet rs = this.stm.executeQuery(checkStockQuery);
                if (rs.next()) {
                    int currentStock = rs.getInt("stok");
                    if (currentStock < jumlah) {
                        return "Stok tidak mencukupi untuk transaksi keluar.";
                    }
                } else {
                    return "Barang dengan ID tersebut tidak ditemukan.";
                }
            } catch (Exception e) {
                return "Terjadi kesalahan saat memeriksa stok: " + e.getMessage();
            }
        }
        return null; // No validation errors
    }

    public boolean tambahData(int id, String jenis, int jumlah, Timestamp tanggal, String keterangan) {
        try {
            TransaksiStok ts = new TransaksiStok();
            ts.setIdBarang(id);
            ts.setJenisTransaksi(jenis);
            ts.setJumlah(jumlah);
            ts.setTanggalTransaksi(tanggal);
            ts.setKeterangan(keterangan);

            if ("keluar".equalsIgnoreCase(ts.getJenisTransaksi())) {
                String checkStockQuery = "SELECT stok FROM tb_barang WHERE id_barang = " + ts.getIdBarang();
                ResultSet rs = this.stm.executeQuery(checkStockQuery);
                if (rs.next()) {
                    int currentStock = rs.getInt("stok");
                    if (currentStock < ts.getJumlah()) {
                        System.out.println("Stok tidak mencukupi untuk transaksi keluar.");
                        return false;
                    }
                }
            }

            // Insert data into tb_transaksi_stok
            this.sql = "INSERT INTO tb_transaksi_stok (id_barang, jenis_transaksi, jumlah, tanggal_transaksi, keterangan) "
                    + "VALUES (" + ts.getIdBarang() + ", '" + ts.getJenisTransaksi() + "', " + ts.getJumlah() + ", '" + ts.getTanggalTransaksi() + "', '" + ts.getKeterangan() + "')";
            this.stm.executeUpdate(sql);

            // Update stock in tb_barang
            String updateStokQuery = ("masuk".equalsIgnoreCase(ts.getJenisTransaksi()))
                    ? "UPDATE tb_barang SET stok = stok + " + ts.getJumlah() + " WHERE id_barang = " + ts.getIdBarang()
                    : "UPDATE tb_barang SET stok = stok - " + ts.getJumlah() + " WHERE id_barang = " + ts.getIdBarang();

            int rowsAffected = this.stm.executeUpdate(updateStokQuery);
            return rowsAffected > 0;
        } catch (Exception e) {
            System.out.println("Error in tambahData: " + e.getMessage());
            return false;
        }
    }

    public String prosesTambahData(int id, String jenis, int jumlah, String tanggal, String keterangan) {
        try {
            Timestamp parsedTanggal = parseTanggal(tanggal);
            String validationError = validateInput(id, jenis, jumlah, keterangan);
            if (validationError != null) {
                return validationError;
            }
            boolean success = tambahData(id, jenis, jumlah, parsedTanggal, keterangan);
            return success ? "Transaksi berhasil ditambahkan." : "Gagal menambahkan transaksi.";
        } catch (ParseException e) {
            return "Tanggal tidak valid. Format yang benar: yyyy-MM-dd HH:mm:ss.";
        }
    }
}
