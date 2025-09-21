import javax.swing.*;
import java.awt.*;
import java.io.ByteArrayInputStream;
import javax.imageio.ImageIO;
public class LaptopDetailsWindow {
    public LaptopDetailsWindow(String brand, String model, int price, String cpu, String ram, String storage, String gpu, byte[] imageBytes) {
        JFrame detailsFrame = new JFrame("Laptop Details");
        detailsFrame.setSize(400, 600);
        detailsFrame.setLocationRelativeTo(null);
        detailsFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        detailsFrame.setLayout(new BorderLayout());

        // Panel to display laptop details
        JPanel detailsPanel = new JPanel();
        detailsPanel.setLayout(new BoxLayout(detailsPanel, BoxLayout.Y_AXIS));
        detailsPanel.setBackground(Color.WHITE);

        // Add image
        if (imageBytes != null && imageBytes.length > 0) {
            try {
                ByteArrayInputStream bis = new ByteArrayInputStream(imageBytes);
                Image laptopImage = ImageIO.read(bis);
                if (laptopImage != null) {
                    ImageIcon imageIcon = new ImageIcon(laptopImage.getScaledInstance(200, 200, Image.SCALE_SMOOTH));
                    JLabel imageLabel = new JLabel(imageIcon);
                    imageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                    detailsPanel.add(imageLabel);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // Add details labels
        detailsPanel.add(new JLabel("Brand: " + brand));
        detailsPanel.add(new JLabel("Model: " + model));
        detailsPanel.add(new JLabel("Price: ₹" + price));
        detailsPanel.add(new JLabel("CPU: " + cpu));
        detailsPanel.add(new JLabel("RAM: " + ram));
        detailsPanel.add(new JLabel("Storage: " + storage));
        detailsPanel.add(new JLabel("GPU: " + gpu));

        // Add the details panel to the frame
        detailsFrame.add(detailsPanel, BorderLayout.CENTER);
        detailsFrame.setVisible(true);
    }

    public LaptopDetailsWindow(String brand, String model, double price) {
        //TODO Auto-generated constructor stub
    }
}