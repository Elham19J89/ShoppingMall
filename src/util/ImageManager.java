package util;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class ImageManager {
    private static final String IMAGE_DIR = "images/products/";

    public static String saveImage(File imageFile , int productId) {
        try {
            File dir = new File(IMAGE_DIR);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            String fileName = imageFile.getName();
            String extension = "";
            int dotIndex = fileName.lastIndexOf('.');
            if (dotIndex > 0) {
                extension = fileName.substring(dotIndex);
            }

            String newFileName = "product_" + productId + extension;
            File destination = new File(IMAGE_DIR + newFileName);

            System.out.println("Image would be saved as: " + newFileName);

            return newFileName;

        }
        catch (Exception e) {
            System.err.println("Error in ImageManager.saveImage: " + e.getMessage());
            return null;
        }

    }

    public static ImageIcon loadImage(String fileName , int width , int height) {
        if (fileName == null || fileName.isEmpty()) {
            return null;
        }

        try {
            String fullPath = IMAGE_DIR + fileName;
            File imageFile = new File(fullPath);

            System.out.println("Trying to load image from: " + imageFile.getAbsolutePath());
            System.out.println("File exists: " + imageFile.exists());

            if (imageFile.exists()) {
                ImageIcon originalIcon = new ImageIcon(fullPath);

                if (originalIcon.getIconWidth() > 0) {
                    Image scaledImage = originalIcon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
                    return new ImageIcon(scaledImage);
                }
                else {
                    System.err.println("Image loaded but width = 0");
                }
            }
            else {
                System.err.println("Image file not found: " + fullPath);
            }

            return null;

        }
        catch (Exception e) {
            System.err.println("Error loading image '" + fileName + "': " + e.getMessage());
            return null;
        }
    }

    public static boolean imageExists(String fileName) {
        if (fileName == null || fileName.isEmpty()) return false;
        return new File(IMAGE_DIR + fileName).exists();
    }

}