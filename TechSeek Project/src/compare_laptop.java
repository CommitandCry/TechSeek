import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class compare_laptop {
    private JComboBox<String> dropdown1;
    private JComboBox<String> dropdown2;
    private JTextArea infoArea1;
    private JTextArea infoArea2;
    private JLabel imageLabel1;
    private JLabel imageLabel2;
    private Map<String, LaptopData> laptopDataMap; // Map stores model as key

    public compare_laptop(JFrame mainFrame) {
        laptopDataMap = new HashMap<>();
        preloadLaptopData();

        mainFrame.getContentPane().removeAll();
        mainFrame.repaint();

        JPanel compareLaptopPanel = new JPanel();
        compareLaptopPanel.setLayout(new BorderLayout());
        compareLaptopPanel.setBackground(new Color(0xFE7F2D));

        JLabel titleLabel = new JLabel("Compare Laptops", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD | Font.ITALIC, 30));
        titleLabel.setForeground(new Color(0xFFFFFF));
        titleLabel.setOpaque(true);
        titleLabel.setBackground(new Color(0x2E4053));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        compareLaptopPanel.add(titleLabel, BorderLayout.NORTH);

        // Add "Select Laptop" as the default option
        String[] laptopOptions = new String[laptopDataMap.size() + 1];
        laptopOptions[0] = "Select Laptop"; // Default option
        int i = 1;
        for (String model : laptopDataMap.keySet()) {
            LaptopData laptop = laptopDataMap.get(model);
            laptopOptions[i++] = laptop.brand + " - " + model; // Include brand and model in the dropdown
        }

        // Left panel setup
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(Color.white);
        leftPanel.setBorder(BorderFactory.createLineBorder(new Color(0x2E4053), 2)); // Add border

        dropdown1 = new JComboBox<>(laptopOptions);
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
        scrollPane1.setBorder(BorderFactory.createTitledBorder("Laptop Information")); // Add title to scroll pane
        leftPanel.add(scrollPane1, BorderLayout.SOUTH);

        // Right panel setup
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(Color.white);
        rightPanel.setBorder(BorderFactory.createLineBorder(new Color(0x2E4053), 2)); // Add border

        dropdown2 = new JComboBox<>(laptopOptions);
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
        scrollPane2.setBorder(BorderFactory.createTitledBorder("Laptop Information")); // Add title to scroll pane
        rightPanel.add(scrollPane2, BorderLayout.SOUTH);

        // Split pane setup
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setDividerLocation(mainFrame.getWidth() / 2);
        splitPane.setResizeWeight(0.5);
        compareLaptopPanel.add(splitPane, BorderLayout.CENTER);

        // Update the action listeners for both dropdowns
        dropdown1.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String selectedLaptop1 = (String) dropdown1.getSelectedItem();
                String selectedLaptop2 = (String) dropdown2.getSelectedItem();

                if ("Select Laptop".equals(selectedLaptop1)) {
                    clearLaptopInfo(infoArea1, imageLabel1);
                    if (!"Select Laptop".equals(selectedLaptop2)) {
                        clearLaptopInfo(infoArea2, imageLabel2);
                    }
                } else if (selectedLaptop1 != null) {
                    String model1 = extractModelFromSelection(selectedLaptop1);
                    if (model1.equals(extractModelFromSelection(selectedLaptop2)) && !"Select Laptop".equals(selectedLaptop2)) {
                        showError("Please select two different laptops.");
                        dropdown1.setSelectedIndex(0);
                        dropdown2.setSelectedIndex(0);
                        clearLaptopInfo(infoArea1, imageLabel1);
                        clearLaptopInfo(infoArea2, imageLabel2);
                    } else {
                        SwingUtilities.invokeLater(() -> displayLaptopInfo(model1, infoArea1, imageLabel1));
                    }
                }
            }
        });

        dropdown2.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String selectedLaptop1 = (String) dropdown1.getSelectedItem();
                String selectedLaptop2 = (String) dropdown2.getSelectedItem();

                if ("Select Laptop".equals(selectedLaptop2)) {
                    clearLaptopInfo(infoArea2, imageLabel2);
                    if (!"Select Laptop".equals(selectedLaptop1)) {
                        clearLaptopInfo(infoArea1, imageLabel1);
                    }
                } else if (selectedLaptop2 != null) {
                    String model2 = extractModelFromSelection(selectedLaptop2);
                    if (model2.equals(extractModelFromSelection(selectedLaptop1)) && !"Select Laptop".equals(selectedLaptop1)) {
                        showError("Please select two different laptops.");
                        dropdown2.setSelectedIndex(0);
                        dropdown1.setSelectedIndex(0);
                        clearLaptopInfo(infoArea2, imageLabel2);
                        clearLaptopInfo(infoArea1, imageLabel1);
                    } else {
                        SwingUtilities.invokeLater(() -> displayLaptopInfo(model2, infoArea2, imageLabel2));
                    }
                }
            }
        });

        JButton backButton = new JButton("Back to Main Menu");
        backButton.setBackground(new Color(0x2E4053));
        backButton.setForeground(Color.WHITE);
        backButton.setFont(new Font("Arial", Font.BOLD, 14));
        backButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        backButton.addActionListener(e -> {
            mainFrame.getContentPane().removeAll();
            Maininterface.initializeMainInterface(mainFrame);
            mainFrame.revalidate();
            mainFrame.repaint();
        });

        compareLaptopPanel.add(backButton, BorderLayout.SOUTH);
        mainFrame.add(compareLaptopPanel);
        mainFrame.revalidate();
        mainFrame.repaint();
    }

    private void preloadLaptopData() {
        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/techseek", "root", "Anupras@1608");
            String query = "SELECT * FROM Laptops";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                String model = rs.getString("MODEL");
                LaptopData laptopData = new LaptopData(
                    rs.getString("BRAND"),
                    rs.getInt("PRICE"),
                    rs.getString("CPU"),
                    rs.getString("GPU"),
                    rs.getString("VRAM"),
                    rs.getString("TGP"),
                    rs.getString("WEIGHT"),
                    rs.getString("KEYBOARD"),
                    rs.getString("RAM"),
                    rs.getString("RAM_UPGRADABLE_UPTO"),
                    rs.getString("ROM"),
                    rs.getString("ROM_UPGRADABLE_UPTO"),
                    rs.getString("DISPLAY"),
                    rs.getString("WIFI"),
                    rs.getString("BT"),
                    rs.getString("MICROSOFT_OFFICE"),
                    rs.getString("BATTERY"),
                    rs.getString("CHARGER"),
                    rs.getString("WEBCAM"),
                    rs.getString("TYPE_C_CHARGING"),
                    rs.getString("THERMALS"),
                    rs.getString("CODING"),
                    rs.getString("GAMING"),
                    rs.getString("PHOTO_EDITING"),
                    rs.getString("VIDEO_EDITING"),
                    rs.getString("MODELLING_3D"),
                    rs.getString("COLOUR_ACCURATE_DISPLAY"),
                    rs.getBytes("IMAGE")
                );
                laptopDataMap.put(model, laptopData);
            }
            rs.close();
            stmt.close();
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private String extractModelFromSelection(String selection) {
        if (selection != null && selection.contains(" - ")) {
            return selection.split(" - ")[1];
        }
        return null;
    }

    private void displayLaptopInfo(String model, JTextArea infoArea, JLabel imageLabel) {
        LaptopData laptop = laptopDataMap.get(model);
        if (laptop != null) {
            StringBuilder sb = new StringBuilder();
            sb.append("Brand: ").append(laptop.brand).append("\n");
            sb.append("Price: ").append(laptop.price).append("\n");
            sb.append("CPU: ").append(laptop.cpu).append("\n");
            sb.append("GPU: ").append(laptop.gpu).append("\n");
            sb.append("VRAM: ").append(laptop.vram).append("\n");
            sb.append("TGP: ").append(laptop.tgp).append("\n");
            sb.append("Weight: ").append(laptop.weight).append("\n");
            sb.append("Keyboard: ").append(laptop.keyboard).append("\n");
            sb.append("RAM: ").append(laptop.ram).append("\n");
            sb.append("RAM Upgradeable Upto: ").append(laptop.ramUpgradableUpto).append("\n");
            sb.append("ROM: ").append(laptop.rom).append("\n");
            sb.append("ROM Upgradeable Upto: ").append(laptop.romUpgradableUpto).append("\n");
            sb.append("Display: ").append(laptop.display).append("\n");
            sb.append("Wi-Fi: ").append(laptop.wifi).append("\n");
            sb.append("Bluetooth: ").append(laptop.bt).append("\n");
            sb.append("Microsoft Office: ").append(laptop.microsoftOffice).append("\n");
            sb.append("Battery: ").append(laptop.battery).append("\n");
            sb.append("Charger: ").append(laptop.charger).append("\n");
            sb.append("Webcam: ").append(laptop.webcam).append("\n");
            sb.append("Type C Charging: ").append(laptop.typeCCharging).append("\n");
            sb.append("Thermals: ").append(laptop.thermals).append("\n");
            sb.append("Coding: ").append(laptop.coding).append("\n");
            sb.append("Gaming: ").append(laptop.gaming).append("\n");
            sb.append("Photo Editing: ").append(laptop.photoEditing).append("\n");
            sb.append("Video Editing: ").append(laptop.videoEditing).append("\n");
            sb.append("3D Modelling: ").append(laptop.modeling3D).append("\n");
            sb.append("Color Accurate Display: ").append(laptop.colourAccurateDisplay).append("\n");

            infoArea.setText(sb.toString());

            if (laptop.image != null) {
                ImageIcon icon = new ImageIcon(laptop.image);
                Image scaledImage = icon.getImage().getScaledInstance(200, 200, Image.SCALE_SMOOTH);
                imageLabel.setIcon(new ImageIcon(scaledImage));
            } else {
                imageLabel.setIcon(null);
            }
        }
    }

    private void clearLaptopInfo(JTextArea infoArea, JLabel imageLabel) {
        infoArea.setText("");
        imageLabel.setIcon(null);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(null, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // LaptopData class to store laptop details
    private static class LaptopData {
        private String brand, cpu, gpu, vram, tgp, weight, keyboard, ram, ramUpgradableUpto, rom, romUpgradableUpto, display, wifi, bt, microsoftOffice, battery, charger, webcam, typeCCharging, thermals, coding, gaming, photoEditing, videoEditing, modeling3D, colourAccurateDisplay;
        private int price;
        private byte[] image;

        public LaptopData(String brand, int price, String cpu, String gpu, String vram, String tgp, String weight, String keyboard, String ram, String ramUpgradableUpto, String rom, String romUpgradableUpto, String display, String wifi, String bt, String microsoftOffice, String battery, String charger, String webcam, String typeCCharging, String thermals, String coding, String gaming, String photoEditing, String videoEditing, String modeling3D, String colourAccurateDisplay, byte[] image) {
            this.brand = brand;
            this.price = price;
            this.cpu = cpu;
            this.gpu = gpu;
            this.vram = vram;
            this.tgp = tgp;
            this.weight = weight;
            this.keyboard = keyboard;
            this.ram = ram;
            this.ramUpgradableUpto = ramUpgradableUpto;
            this.rom = rom;
            this.romUpgradableUpto = romUpgradableUpto;
            this.display = display;
            this.wifi = wifi;
            this.bt = bt;
            this.microsoftOffice = microsoftOffice;
            this.battery = battery;
            this.charger = charger;
            this.webcam = webcam;
            this.typeCCharging = typeCCharging;
            this.thermals = thermals;
            this.coding = coding;
            this.gaming = gaming;
            this.photoEditing = photoEditing;
            this.videoEditing = videoEditing;
            this.modeling3D = modeling3D;
            this.colourAccurateDisplay = colourAccurateDisplay;
            this.image = image;
        }
    }
}
