import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class compare_phone {
    private JComboBox<String> dropdown1;
    private JComboBox<String> dropdown2;
    private JTextArea infoArea1;
    private JTextArea infoArea2;
    private JLabel imageLabel1;
    private JLabel imageLabel2;
    private Map<String, PhoneData> phoneDataMap; // Map stores model as key

    public compare_phone(JFrame mainFrame) {
        phoneDataMap = new HashMap<>();
        preloadPhoneData();

        mainFrame.getContentPane().removeAll();
        mainFrame.repaint();

        JPanel comparePhonePanel = new JPanel();
        comparePhonePanel.setLayout(new BorderLayout());
        comparePhonePanel.setBackground(new Color(0xFE7F2D));

        JLabel titleLabel = new JLabel("Compare Phones", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD | Font.ITALIC, 30));
        titleLabel.setForeground(new Color(0xFFFFFF));
        titleLabel.setOpaque(true);
        titleLabel.setBackground(new Color(0x2E4053));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        comparePhonePanel.add(titleLabel, BorderLayout.NORTH);

        // Add "Select Phone" as the default option
        String[] phoneOptions = new String[phoneDataMap.size() + 1];
        phoneOptions[0] = "Select Phone"; // Default option
        int i = 1;
        for (String model : phoneDataMap.keySet()) {
            PhoneData phone = phoneDataMap.get(model);
            phoneOptions[i++] = phone.brand + " - " + model; // Include brand and model in the dropdown
        }

        // Left panel setup
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(Color.white);
        leftPanel.setBorder(BorderFactory.createLineBorder(new Color(0x2E4053), 2)); // Add border

        dropdown1 = new JComboBox<>(phoneOptions);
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
        scrollPane1.setBorder(BorderFactory.createTitledBorder("Phone Information")); // Add title to scroll pane
        leftPanel.add(scrollPane1, BorderLayout.SOUTH);

        // Right panel setup
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(Color.white);
        rightPanel.setBorder(BorderFactory.createLineBorder(new Color(0x2E4053), 2)); // Add border

        dropdown2 = new JComboBox<>(phoneOptions);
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
        scrollPane2.setBorder(BorderFactory.createTitledBorder("Phone Information")); // Add title to scroll pane
        rightPanel.add(scrollPane2, BorderLayout.SOUTH);

        // Split pane setup
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setDividerLocation(mainFrame.getWidth() / 2);
        splitPane.setResizeWeight(0.5);
        comparePhonePanel.add(splitPane, BorderLayout.CENTER);

        // Update the action listeners for both dropdowns
        dropdown1.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String selectedPhone1 = (String) dropdown1.getSelectedItem();
                String selectedPhone2 = (String) dropdown2.getSelectedItem();

                if ("Select Phone".equals(selectedPhone1)) {
                    clearPhoneInfo(infoArea1, imageLabel1); // Clear info area and image for the first dropdown
                    if (!"Select Phone".equals(selectedPhone2)) {
                        clearPhoneInfo(infoArea2, imageLabel2); // Clear the second panel's info
                    }
                } else if (selectedPhone1 != null) {
                    String model1 = extractModelFromSelection(selectedPhone1); // Extract model from "Brand - Model"
                    if (model1.equals(extractModelFromSelection(selectedPhone2)) && !"Select Phone".equals(selectedPhone2)) {
                        showError("Please select two different phones.");
                        dropdown1.setSelectedIndex(0); // Reset to "Select Phone"
                        dropdown2.setSelectedIndex(0); // Reset the second dropdown as well
                        clearPhoneInfo(infoArea1, imageLabel1); // Clear info area and image when resetting
                        clearPhoneInfo(infoArea2, imageLabel2); // Clear info for the second dropdown
                    } else {
                        SwingUtilities.invokeLater(() -> displayPhoneInfo(model1, infoArea1, imageLabel1));
                    }
                }
            }
        });

        dropdown2.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String selectedPhone1 = (String) dropdown1.getSelectedItem();
                String selectedPhone2 = (String) dropdown2.getSelectedItem();

                if ("Select Phone".equals(selectedPhone2)) {
                    clearPhoneInfo(infoArea2, imageLabel2); // Clear info area and image for the second dropdown
                    if (!"Select Phone".equals(selectedPhone1)) {
                        clearPhoneInfo(infoArea1, imageLabel1); // Clear the first panel's info
                    }
                } else if (selectedPhone2 != null) {
                    String model2 = extractModelFromSelection(selectedPhone2); // Extract model from "Brand - Model"
                    if (model2.equals(extractModelFromSelection(selectedPhone1)) && !"Select Phone".equals(selectedPhone1)) {
                        showError("Please select two different phones.");
                        dropdown2.setSelectedIndex(0); // Reset to "Select Phone"
                        dropdown1.setSelectedIndex(0); // Reset the first dropdown as well
                        clearPhoneInfo(infoArea2, imageLabel2); // Clear info area and image when resetting
                        clearPhoneInfo(infoArea1, imageLabel1); // Clear info for the first dropdown
                    } else {
                        SwingUtilities.invokeLater(() -> displayPhoneInfo(model2, infoArea2, imageLabel2));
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

        comparePhonePanel.add(backButton, BorderLayout.SOUTH);
        mainFrame.add(comparePhonePanel);
        mainFrame.revalidate();
        mainFrame.repaint();
    }

    private void preloadPhoneData() {
        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/techseek", "root", "Anupras@1608");
            String query = "SELECT * FROM Phone";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                String model = rs.getString("MODEL");
                PhoneData phoneData = new PhoneData(
                    rs.getString("BRAND"),
                    rs.getString("MODEL"),
                    rs.getInt("PRICE"),
                    rs.getString("RAM"),
                    rs.getString("ROM"),
                    rs.getString("PROCESSOR"),
                    rs.getString("DISPLAY"),
                    rs.getString("BATTERY"),
                    rs.getString("CHARGER"),
                    rs.getString("REAR_CAMERA"),
                    rs.getString("SELFIE_CAMERA"),
                    rs.getString("ANDROID"),
                    rs.getString("WEIGHT"),
                    rs.getString("IR_BLASTER"),
                    rs.getString("IP_RATING"),
                    rs.getString("WIFI"),
                    rs.getString("BLUETOOTH"),
                    rs.getString("BGMI"),
                    rs.getBytes("IMAGE")
                );
                phoneDataMap.put(model, phoneData); // Store using model as key
            }
            rs.close();
            stmt.close();
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void displayPhoneInfo(String model, JTextArea infoArea, JLabel imageLabel) {
        PhoneData phone = phoneDataMap.get(model);
        if (phone != null) {
            StringBuilder infoText = new StringBuilder();
            infoText.append("Brand: ").append(phone.brand).append("\n");
            infoText.append("Model: ").append(phone.model).append("\n");
            infoText.append("Price: ").append(phone.price).append("\n");
            infoText.append("RAM: ").append(phone.ram).append("\n");
            infoText.append("ROM: ").append(phone.rom).append("\n");
            infoText.append("Processor: ").append(phone.processor).append("\n");
            infoText.append("Display: ").append(phone.display).append("\n");
            infoText.append("Battery: ").append(phone.battery).append("\n");
            infoText.append("Charger: ").append(phone.charger).append("\n");
            infoText.append("Rear Camera: ").append(phone.rearCamera).append("\n");
            infoText.append("Selfie Camera: ").append(phone.selfieCamera).append("\n");
            infoText.append("Android: ").append(phone.android).append("\n");
            infoText.append("Weight: ").append(phone.weight).append("\n");
            infoText.append("IR Blaster: ").append(phone.irBlaster).append("\n");
            infoText.append("IP Rating: ").append(phone.ipRating).append("\n");
            infoText.append("Wi-Fi: ").append(phone.wifi).append("\n");
            infoText.append("Bluetooth: ").append(phone.bluetooth).append("\n");
            infoText.append("BGMI: ").append(phone.bgmi).append("\n");

            infoArea.setText(infoText.toString());

            // Display the image
            if (phone.image != null) {
                ImageIcon imageIcon = new ImageIcon(phone.image);
                imageLabel.setIcon(imageIcon);
            } else {
                imageLabel.setIcon(null); // Clear the image if none is available
            }
        }
    }

    private void clearPhoneInfo(JTextArea infoArea, JLabel imageLabel) {
        infoArea.setText(""); // Clear the text area
        imageLabel.setIcon(null); // Clear the image
    }

    private String extractModelFromSelection(String selection) {
        return selection != null && selection.contains(" - ") ? selection.split(" - ")[1] : null;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(null, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private static class PhoneData {
        String brand;
        String model;
        int price;
        String ram;
        String rom;
        String processor;
        String display;
        String battery;
        String charger;
        String rearCamera;
        String selfieCamera;
        String android;
        String weight;
        String irBlaster;
        String ipRating;
        String wifi;
        String bluetooth;
        String bgmi;
        byte[] image;

        public PhoneData(String brand,String model,int price, String ram, String rom, String processor, String display, String battery,
                         String charger, String rearCamera, String selfieCamera, String android, String weight,
                         String irBlaster, String ipRating, String wifi, String bluetooth, String bgmi, byte[] image) {
            this.brand = brand;
            this.model=model;
            this.price = price;
            this.ram = ram;
            this.rom = rom;
            this.processor = processor;
            this.display = display;
            this.battery = battery;
            this.charger = charger;
            this.rearCamera = rearCamera;
            this.selfieCamera = selfieCamera;
            this.android = android;
            this.weight = weight;
            this.irBlaster = irBlaster;
            this.ipRating = ipRating;
            this.wifi = wifi;
            this.bluetooth = bluetooth;
            this.bgmi = bgmi;
            this.image = image;
        }
    }
}

