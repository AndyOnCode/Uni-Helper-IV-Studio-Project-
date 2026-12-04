/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ivstudio.unihelper.utils;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
/**
 *
 * @author Andy Tiban, IV Studio, @ESPE
 */
public class UIUtils {

    private UIUtils() {
    }

    public static void applyTheme(JFrame frame) {
        frame.getContentPane().setBackground(AppColors.BACKGROUND);
        styleContainer(frame.getContentPane());
    }

    private static void styleContainer(Container container) {
        for (Component comp : container.getComponents()) {
            if (comp instanceof JPanel panel) {
                panel.setBackground(AppColors.BACKGROUND);
                styleContainer(panel); // Estiliza lo que haya dentro del panel
            } else if (comp instanceof JLabel label) {
                label.setForeground(AppColors.TEXT_PRIMARY);
            } else if (comp instanceof JTextField field) {
                field.setBackground(AppColors.WHITE);
                field.setForeground(AppColors.TEXT_PRIMARY);
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(AppColors.BORDER, 1),
                        BorderFactory.createEmptyBorder(5, 10, 5, 10)
                ));
            } else if (comp instanceof JButton button) {
                styleButton(button, AppColors.BTN_PRIMARY, AppColors.WHITE);
            }
        }
    }

    public static void styleButton(JButton button, Color bg, Color fg) {
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
    }
}
