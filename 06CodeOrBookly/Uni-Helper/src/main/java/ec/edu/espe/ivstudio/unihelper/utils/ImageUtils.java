/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ivstudio.unihelper.utils;

/**
 *
 * @author Andy Tiban, IV Studio, @ESPE
 */
import java.awt.Image;
import java.net.URL;
import javax.swing.ImageIcon;
import javax.swing.JLabel;

public class ImageUtils {

    private ImageUtils() {
    }

    public static void setScaledIcon(JLabel label, String resourcePath) {
        URL imageUrl = ImageUtils.class.getResource(resourcePath);

        if (imageUrl == null) {
            System.err.println("Error: No se encontró la imagen en " + resourcePath);
            return;
        }

        int width = label.getWidth() > 0 ? label.getWidth() : label.getPreferredSize().width;
        int height = label.getHeight() > 0 ? label.getHeight() : label.getPreferredSize().height;

        if (width <= 0 || height <= 0) {
            System.err.println("Error: El JLabel debe tener un tamaño mayor a 0.");
            return;
        }

        ImageIcon originalIcon = new ImageIcon(imageUrl);
        Image scaledImage = originalIcon.getImage().getScaledInstance(
                width,
                height,
                Image.SCALE_SMOOTH
        );
        label.setIcon(new ImageIcon(scaledImage));
    }
}