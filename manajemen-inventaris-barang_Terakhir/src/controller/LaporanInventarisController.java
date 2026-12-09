package controller;

import model.LaporanInventaris;
import java.sql.ResultSet;
import java.sql.Statement;
import javax.swing.table.DefaultTableModel;

public class LaporanInventarisController {

    public Statement stm;
    public ResultSet res;
    public String sql;

    DefaultTableModel dtm = new DefaultTableModel();

    public LaporanInventarisController() {
        KoneksiController Kn = new KoneksiController();
        Kn.config();
        this.stm = Kn.stm;
    }

    public DefaultTableModel buatTabel() {
        dtm.addColumn("ID Laporan");
        dtm.addColumn("ID Barang");
        dtm.addColumn("Stok Saat Ini");
        dtm.addColumn("Tanggal Laporan");
        return dtm;
    }

    public void tampilkanData() {
        try {
            dtm.getDataVector().removeAllElements();
            dtm.fireTableDataChanged();

            this.sql = "SELECT "
                    + "tb_laporan_inventaris.id_laporan, "
                    + "tb_laporan_inventaris.id_barang, "
                    + "tb_barang.stok, "
                    + "COALESCE(MAX(tb_transaksi_stok.tanggal_transaksi), tb_laporan_inventaris.tanggal_laporan) AS tanggal_laporan "
                    + "FROM tb_laporan_inventaris "
                    + "JOIN tb_barang ON tb_laporan_inventaris.id_barang = tb_barang.id_barang "
                    + "LEFT JOIN tb_transaksi_stok ON tb_laporan_inventaris.id_barang = tb_transaksi_stok.id_barang "
                    + "GROUP BY "
                    + "tb_laporan_inventaris.id_laporan, "
                    + "tb_laporan_inventaris.id_barang, "
                    + "tb_barang.stok, "
                    + "tb_laporan_inventaris.tanggal_laporan";
            res = stm.executeQuery(sql);

            while (res.next()) {
                Object[] obj = new Object[4];
                obj[0] = res.getString("id_laporan");
                obj[1] = res.getString("id_barang");
                obj[2] = res.getString("stok");
                obj[3] = res.getString("tanggal_laporan");

                dtm.addRow(obj);
            }
        } catch (Exception e) {
            System.out.println("Gagal Query" + e);
        }
    }

}
