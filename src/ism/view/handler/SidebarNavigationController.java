package ism.view.handler;

import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.Color;

/**
 * Bertanggung jawab HANYA untuk navigasi sidebar kiri: memindahkan tab aktif
 * pada {@link JTabbedPane} sekaligus menyorot (highlight) panel sidebar yang
 * sedang aktif.
 *
 * Sebelumnya logic ini terduplikasi di lebih dari selusin method
 * (homepanelsideMouseClicked, addpanelsideMouseClicked, jButton2ActionPerformed,
 * jButton5ActionPerformed, dst.) di dalam class Mainpage - setiap method
 * mengulang blok kode yang PERSIS SAMA ("set background utk semua panel
 * sidebar"). Selain melanggar Single Responsibility Principle (Mainpage jadi
 * ikut mengatur detail styling sidebar), duplikasi ini juga melanggar
 * prinsip DRY sehingga rawan bug ketika sidebar bertambah/berubah.
 *
 * Dengan dipindah ke sini, Mainpage cukup memanggil {@link #select(int, JPanel)}
 * satu baris di setiap event handler.
 */
public class SidebarNavigationController {

    private final JTabbedPane tabbedPane;
    private final Color defaultColor;
    private final Color activeColor;
    private final JPanel[] sidebarPanels;

    public SidebarNavigationController(JTabbedPane tabbedPane, Color defaultColor, Color activeColor,
                                        JPanel... sidebarPanels) {
        this.tabbedPane = tabbedPane;
        this.defaultColor = defaultColor;
        this.activeColor = activeColor;
        this.sidebarPanels = sidebarPanels;
    }

    /**
     * Pindah ke tab {@code tabIndex} pada jTabbedPane2, lalu sorot
     * {@code activePanel} (warnai gelap) dan kembalikan semua panel sidebar
     * lain ke warna default.
     */
    public void select(int tabIndex, JPanel activePanel) {
        tabbedPane.setSelectedIndex(tabIndex);
        for (JPanel panel : sidebarPanels) {
            panel.setBackground(panel == activePanel ? activeColor : defaultColor);
        }
    }
}
