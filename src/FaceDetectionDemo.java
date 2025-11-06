import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import java.util.ArrayList;

public class FaceDetectionDemo {

    public static void main(String[] args) {
        try {
            System.out.println("🧠 Face Detection Demo (Java - Single File)");

            // Step 1: Choose image file
            File file = chooseImageFile();
            if (file == null) {
                System.out.println("❌ No image selected. Exiting...");
                return;
            }

            BufferedImage input = ImageIO.read(file);
            BufferedImage output = detectFaces(input);

            // Step 2: Save output
            String outputPath = file.getParent() + File.separator + "face_output.png";
            ImageIO.write(output, "png", new File(outputPath));
            System.out.println("✅ Output saved to: " + outputPath);

            // Step 3: Display before/after comparison
            showComparison(input, output);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
        }
    }

    private static File chooseImageFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select Image for Face Detection");
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Images", "png", "jpg", "jpeg"));
        return chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION ? chooser.getSelectedFile() : null;
    }

    // Simulated face detection (demo-style)
    private static BufferedImage detectFaces(BufferedImage img) {
        int w = img.getWidth(), h = img.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        g.drawImage(img, 0, 0, null);

        // Convert to grayscale for rough brightness detection
        int[][] gray = new int[h][w];
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++) {
                int rgb = img.getRGB(x, y);
                int r = (rgb >> 16) & 255, gcol = (rgb >> 8) & 255, b = rgb & 255;
                gray[y][x] = (int) (0.3 * r + 0.59 * gcol + 0.11 * b);
            }

        // Find bright rectangular regions (face-like)
        java.util.List<Rectangle> faces = new ArrayList<>();
        int step = 20;
        for (int y = 0; y < h - 60; y += step)
            for (int x = 0; x < w - 60; x += step) {
                int sum = 0;
                for (int dy = 0; dy < 60; dy++)
                    for (int dx = 0; dx < 60; dx++)
                        sum += gray[y + dy][x + dx];
                int avg = sum / (60 * 60);
                if (avg > 150) faces.add(new Rectangle(x, y, 60, 60));
            }

        // Draw rectangles for detected faces
        g.setStroke(new BasicStroke(2));
        g.setColor(new Color(255, 0, 0, 150));
        for (Rectangle rect : faces)
            g.drawRect(rect.x, rect.y, rect.width, rect.height);

        g.dispose();
        System.out.println("🧩 Faces detected (simulated): " + faces.size());
        return out;
    }

    private static void showComparison(BufferedImage input, BufferedImage output) {
        JFrame frame = new JFrame("Face Detection Comparison");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new GridLayout(1, 2));

        frame.add(new JLabel(new ImageIcon(input)));
        frame.add(new JLabel(new ImageIcon(output)));

        frame.pack();
        frame.setVisible(true);
    }
}
