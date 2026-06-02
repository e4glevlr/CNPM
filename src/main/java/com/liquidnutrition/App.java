package com.liquidnutrition;

import com.formdev.flatlaf.FlatLightLaf;
import com.liquidnutrition.common.view.LoginFrm;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Font;

/** Diem khoi chay ung dung Liquid Nutrition. */
public class App {
    public static void main(String[] args) {
        // Look & Feel hien dai (FlatLaf) + vai tinh chinh cho dep hon
        UIManager.put("Button.arc", 12);
        UIManager.put("Component.arc", 12);
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("ScrollBar.thumbArc", 8);
        UIManager.put("TableHeader.height", 30);
        FlatLightLaf.setup();

        // Dung font he thong cua tung OS (Segoe UI tren Windows, SF tren macOS) de hien
        // thi tieng Viet co dau dung chuan. Font logic "SansSerif" tren Windows co the
        // thieu glyph -> chu bi loi (o vuong). Dat defaultFont SAU setup() theo huong
        // dan FlatLaf, giu co chu 14.
        Font uiFont = UIManager.getFont("Label.font");
        if (uiFont != null) {
            UIManager.put("defaultFont", uiFont.deriveFont(14f));
        }

        SwingUtilities.invokeLater(() -> new LoginFrm().setVisible(true));
    }
}
