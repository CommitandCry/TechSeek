import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class compare_tablet {
    private JComboBox<String> dropdown1;
    private JComboBox<String> dropdown2;
    private JTextArea infoArea1;
    private JTextArea infoArea2;
    private JLabel imageLabel1;
    private JLabel imageLabel2;
    private Map<String, TabletData> tabletDataMap; // Map stores model as key

    public compare_tablet(JFrame mainFrame) {
        tabletDataMap = new HashMap<>();
        preloadTabletData();

        mainFrame.getContentPane().removeAll();
        mainFrame.repaint();

        JPanel compareTabletPanel = new JPanel();
        compareTabletPanel.setLayout(new BorderLayout());
        compareTabletPanel.setBackground(new Color(0xFE7F2D));

        JLabel titleLabel = new JLabel("Compare Tablets", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD | Font.ITALIC, 30));
        titleLabel.setForeground(new Color(0xFFFFFF));
        titleLabel.setOpaque(true);
        titleLabel.setBackground(new Color(0x2E4053));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        compareTabletPanel.add(titleLabel, BorderLayout.NORTH);

        // Add "Select Tablet" as the default option
        String[] tabletOptions = new String[tabletDataMap.size() + 1];
        tabletOptions[0] = "Select Tablet"; // Default option
        int i = 1;
        for (String model : tabletDataMap.keySet()) {
            TabletData tablet = tabletDataMap.get(model);
            tabletOptions[i++] = tablet.brand + " - " + model; // Include brand and model in the dropdown
        }

        // Left panel setup
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(Color.white);
        leftPanel.setBorder(BorderFactory.createLineBorder(new Color(0x2E4053), 2)); // Add border

        dropdown1 = new JComboBox<>(tabletOptions);
        dropdown1.setPreferredSize(new Dimension(200, 30));
        leftPanel.add(dropdown1, BorderLayout.NORTH);

        imageLabel1 = new JLabel();
        imageLabel1.setHorizontalAlignment(SwingConstants.CENTER);
        imageLabel1.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); // Add padding around the image
        leftPanel.add(imageLabel1, BorderLayout.CENTER);

        infoArea1 = new JTextArea();
        infoArea1.setEditable(false);
        infoArea1.setBackground(Color.white);
        infoArea1.setFont(new Font("Arial", Font.PLAIN, 12));
        JScrollPane scrollPane1 = new JScrollPane(infoArea1);
        scrollPane1.setBorder(BorderFactory.createTitledBorder("Tablet Information")); // Add title to scroll pane
        leftPanel.add(scrollPane1, BorderLayout.SOUTH);

        // Right panel setup
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(Color.white);
        rightPanel.setBorder(BorderFactory.createLineBorder(new Color(0x2E4053), 2)); // Add border

        dropdown2 = new JComboBox<>(tabletOptions);
        dropdown2.setPreferredSize(new Dimension(200, 30));
        rightPanel.add(dropdown2, BorderLayout.NORTH);

        imageLabel2 = new JLabel();
        imageLabel2.setHorizontalAlignment(SwingConstants.CENTER);
        imageLabel2.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); // Add padding around the image
        rightPanel.add(imageLabel2, BorderLayout.CENTER);

        infoArea2 = new JTextArea();
        infoArea2.setEditable(false);
        infoArea2.setBackground(Color.white);
        infoArea2.setFont(new Font("Arial", Font.PLAIN, 12));
        JScrollPane scrollPane2 = new JScrollPane(infoArea2);
        scrollPane2.setBorder(BorderFactory.createTitledBorder("Tablet Information")); // Add title to scroll pane
        rightPanel.add(scrollPane2, BorderLayout.SOUTH);

        // Split pane setup
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setDividerLocation(mainFrame.getWidth() / 2);
        splitPane.setResizeWeight(0.5);
        compareTabletPanel.add(splitPane, BorderLayout.CENTER);

        // Update the action listeners for both dropdowns
        dropdown1.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String selectedTablet1 = (String) dropdown1.getSelectedItem();
                String selectedTablet2 = (String) dropdown2.getSelectedItem();

                if ("Select Tablet".equals(selectedTablet1)) {
                    clearTabletInfo(infoArea1, imageLabel1); // Clear info area and image for the first dropdown
                    if (!"Select Tablet".equals(selectedTablet2)) {
                        clearTabletInfo(infoArea2, imageLabel2); // Clear the second panel's info
                    }
                } else if (selectedTablet1 != null) {
                    String model1 = extractModelFromSelection(selectedTablet1); // Extract model from "Brand - Model"
                    if (model1.equals(extractModelFromSelection(selectedTablet2)) && !"Select Tablet".equals(selectedTablet2)) {
                        showError("Please select two different tablets.");
                        dropdown1.setSelectedIndex(0); // Reset to "Select Tablet"
                        dropdown2.setSelectedIndex(0); // Reset the second dropdown as well
                        clearTabletInfo(infoArea1, imageLabel1); // Clear info area and image when resetting
                        clearTabletInfo(infoArea2, imageLabel2); // Clear info for the second dropdown
                    } else {
                        SwingUtilities.invokeLater(() -> displayTabletInfo(model1, infoArea1, imageLabel1));
                    }
                }
            }
        });

        dropdown2.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String selectedTablet1 = (String) dropdown1.getSelectedItem();
                String selectedTablet2 = (String) dropdown2.getSelectedItem();

                if ("Select Tablet".equals(selectedTablet2)) {
                    clearTabletInfo(infoArea2, imageLabel2); // Clear info area and image for the second dropdown
                    if (!"Select Tablet".equals(selectedTablet1)) {
                        clearTabletInfo(infoArea1, imageLabel1); // Clear the first panel's info
                    }
                } else if (selectedTablet2 != null) {
                    String model2 = extractModelFromSelection(selectedTablet2); // Extract model from "Brand - Model"
                    if (model2.equals(extractModelFromSelection(selectedTablet1)) && !"Select Tablet".equals(selectedTablet1)) {
                        showError("Please select two different tablets.");
                        dropdown2.setSelectedIndex(0); // Reset to "Select Tablet"
                        dropdown1.setSelectedIndex(0); // Reset the first dropdown as well
                        clearTabletInfo(infoArea2, imageLabel2); // Clear info area and image when resetting
                        clearTabletInfo(infoArea1, imageLabel1); // Clear info for the first dropdown
                    } else {
                        SwingUtilities.invokeLater(() -> displayTabletInfo(model2, infoArea2, imageLabel2));
                    }
                }
            }
        });

        JButton backButton = new JButton("Back to Main Menu");
        backButton.setBackground(new Color(0x2E4053)); // Button background color
        backButton.setForeground(Color.WHITE); // Button text color
        backButton.setFont(new Font("Arial", Font.BOLD, 14));
        backButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20)); // Padding around button
        backButton.addActionListener(e -> {
            mainFrame.getContentPane().removeAll();
            Maininterface.initializeMainInterface(mainFrame);
            mainFrame.revalidate();
            mainFrame.repaint();
        });

        compareTabletPanel.add(backButton, BorderLayout.SOUTH);
        mainFrame.add(compareTabletPanel);
        mainFrame.revalidate();
        mainFrame.repaint();
    }

    private void preloadTabletData() {
        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/techseek", "root", "Anupras@1608");
            String query = "SELECT * FROM Tablet";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                String model = rs.getString("MODEL");
                TabletData tabletData = new TabletData(
                    rs.getString("BRAND"),
                    rs.getInt("PRICE"),
                    rs.getString("RAM"),
                    rs.getString("STORAGE"),
                    rs.getString("DISPLAY"),
                    rs.getString("BATTERY"),
                    rs.getString("CHARGER"),
                    rs.getString("PROCESSOR"),
                    rs.getString("WEIGHT"),
                    rs.getString("STYLUS_SUPPORT"),
                    rs.getString("LTE_SUPPORT"),
                    rs.getString("ANDROID"),
                    rs.getString("BLUETOOTH"),
                    rs.getString("WIFI"),
                    rs.getString("REAR_CAMERA"),
                    rs.getString("SELFIE_CAMERA"),
                    rs.getString("SPEAKER"),
                    rs.getBytes("IMAGE")
                );
                tabletDataMap.put(model, tabletData); // Store using model as key
            }
            rs.close();
            stmt.close();
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private String extractModelFromSelection(String selection) {
        // Splitting "Brand - Model" to extract the model
        if (selection != null && selection.contains(" - ")) {
            return selection.split(" - ")[1]; // Extract the model part
        }
        return null;
    }

    private void displayTabletInfo(String model, JTextArea infoArea, JLabel imageLabel) {
        TabletData tabletData = tabletDataMap.get(model);
        if (tabletData != null) {
            StringBuilder info = new StringBuilder();
            info.append("Brand: ").append(tabletData.brand).append("\n")
                .append("Model: ").append(model).append("\n")
                .append("Price: ").append(tabletData.price).append("\n")
                .append("RAM: ").append(tabletData.ram).append("\n")
                .append("Storage: ").append(tabletData.storage).append("\n")
                .append("Display: ").append(tabletData.display).append("\n")
                .append("Battery: ").append(tabletData.battery).append("\n")
                .append("Charger: ").append(tabletData.charger).append("\n")
                .append("Processor: ").append(tabletData.processor).append("\n")
                .append("Weight: ").append(tabletData.weight).append("\n")
                .append("Stylus Support: ").append(tabletData.stylusSupport).append("\n")
                .append("LTE Support: ").append(tabletData.lteSupport).append("\n")
                .append("Operating System: ").append(tabletData.android).append("\n")
                .append("Bluetooth: ").append(tabletData.bluetooth).append("\n")
                .append("Wi-Fi: ").append(tabletData.wifi).append("\n")
                .append("Rear Camera: ").append(tabletData.rearCamera).append("\n")
                .append("Selfie Camera: ").append(tabletData.selfieCamera).append("\n")
                .append("Speaker: ").append(tabletData.speaker).append("\n");

            infoArea.setText(info.toString());

            if (tabletData.image != null) {
                ImageIcon imageIcon = new ImageIcon(tabletData.image);
                Image scaledImage = imageIcon.getImage().getScaledInstance(150, 150, Image.SCALE_SMOOTH);
                imageLabel.setIcon(new ImageIcon(scaledImage));
            } else {
                imageLabel.setIcon(null);
            }
        }
    }

    private void clearTabletInfo(JTextArea infoArea, JLabel imageLabel) {
        infoArea.setText("");
        imageLabel.setIcon(null);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(null, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    class TabletData {
        String brand;
        int price;
        String ram;
        String storage;
        String display;
        String battery;
        String charger;
        String processor;
        String weight;
        String stylusSupport;
        String lteSupport;
        String android;
        String bluetooth;
        String wifi;
        String rearCamera;
        String selfieCamera;
        String speaker;
        byte[] image;

        TabletData(String brand, int price, String ram, String storage, String display, String battery, String charger,
                   String processor, String weight, String stylusSupport, String lteSupport, String android,
                   String bluetooth, String wifi, String rearCamera, String selfieCamera, String speaker, byte[] image) {
            this.brand = brand;
            this.price = price;
            this.ram = ram;
            this.storage = storage;
            this.display = display;
            this.battery = battery;
            this.charger = charger;
            this.processor = processor;
            this.weight = weight;
            this.stylusSupport = stylusSupport;
            this.lteSupport = lteSupport;
            this.android = android;
            this.bluetooth = bluetooth;
            this.wifi = wifi;
            this.rearCamera = rearCamera;
            this.selfieCamera = selfieCamera;
            this.speaker = speaker;
            this.image = image;
        }
    }
}
