import ui.MainFrame;

public class Main {
    public static void main(String[] args) {
        // Запускаем Swing-приложение
        javax.swing.SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}