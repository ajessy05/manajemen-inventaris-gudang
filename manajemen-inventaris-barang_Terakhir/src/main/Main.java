import view.AdminView;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Set Look and Feel agar aplikasi tampil lebih modern (opsional)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Tidak dapat mengatur Look and Feel: " + e.getMessage());
        }

        // Menjalankan tampilan utama aplikasi
        SwingUtilities.invokeLater(() -> {
            AdminView adminView = new AdminView();
            adminView.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Tambahkan ini untuk mengatur default close operation
            adminView.setVisible(true);
        });
    }
}