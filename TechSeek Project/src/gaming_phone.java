import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;
import java.util.ArrayList;
import java.io.ByteArrayInputStream;
import java.io.IOException;

import javax.imageio.ImageIO;

public class gaming_phone {
    private JPanel phoneGridPanel;

    public gaming_phone(JFrame mainFrame) {
        mainFrame.getContentPane().removeAll();
        mainFrame.repaint();

        // Main panel for Gaming Phone section
        JPanel gamingPhonePanel = new JPanel();
        gamingPhonePanel.setLayout(new BorderLayout());
        gamingPhonePanel.setBackground(new Color(0xFE7F2D));

        // Title
        JLabel titleLabel = new JLabel("Gaming Phones", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD | Font.ITALIC, 36));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setOpaque(true);
        titleLabel.setBackground(new Color(0x2E4053));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        gamingPhonePanel.add(titleLabel, BorderLayout.NORTH);

        // Filters Panel (Left side) wrapped in a scroll pane
        JPanel filtersPanel = new JPanel();
        filtersPanel.setLayout(new BoxLayout(filtersPanel, BoxLayout.Y_AXIS));
        filtersPanel.setBackground(Color.WHITE);

        JScrollPane filterScrollPane = new JScrollPane(filtersPanel);
        filterScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        filterScrollPane.setPreferredSize(new Dimension(300, mainFrame.getHeight()));
        filterScrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0)); // Thinner scrollbar

        // Price Filter
        JPanel pricePanel = createFilterPanel("Price", new GridLayout(3, 2));
        JLabel minPriceLabel = new JLabel("Min:");
        JLabel maxPriceLabel = new JLabel("Max:");

        Integer[] prices = {10000, 20000, 30000, 40000, 50000};
        JComboBox<Integer> minPriceComboBox = new JComboBox<>(prices);
        JComboBox<Integer> maxPriceComboBox = new JComboBox<>(prices);

        JButton applyPriceFilter = createStyledButton("Apply");

        pricePanel.add(minPriceLabel);
        pricePanel.add(minPriceComboBox);
        pricePanel.add(maxPriceLabel);
        pricePanel.add(maxPriceComboBox);
        pricePanel.add(new JLabel()); // Empty cell
        pricePanel.add(applyPriceFilter);

        filtersPanel.add(pricePanel);

        // Brand Filter
        JPanel brandPanel = createFilterPanel("BRANDS", new GridLayout(0, 1));
        String[] brands = {"REALME", "GOOGLE", "MOTOROLA", "NOTHING", "INFINIX", "IQOO", "ONEPLUS", "POCO", "SAMSUNG"};
        JCheckBox[] brandCheckBoxes = createCheckBoxes(brands);
        for (JCheckBox checkBox : brandCheckBoxes) {
            brandPanel.add(checkBox);
        }
        filtersPanel.add(brandPanel);

        // Processor Filter
        JPanel processorPanel = createFilterPanel("PROCESSOR", new GridLayout(0, 1));
        String[] processors = {"Qualcomm Snapdragon 8 Gen 2", "Exynos 2200", "Qualcomm Snapdragon 7 Gen 3", "Tensor G2", "Qualcomm Snapdragon 888", "Qualcomm Snapdragon 8 Gen 1", "Qualcomm Snapdragon 7s Gen 2", "Mediatek Dimensity 8300", "Mediatek Dimensity 8200", "Mediatek Dimensity 7200"};
        JCheckBox[] processorCheckBoxes = createCheckBoxes(processors);
        for (JCheckBox checkBox : processorCheckBoxes) {
            processorPanel.add(checkBox);
        }
        filtersPanel.add(processorPanel);

        // RAM Filter
        JPanel ramPanel = createFilterPanel("RAM", new GridLayout(0, 1));
        String[] ramOptions = {"8GB LPPDR5X", "8GB LPPDR4X", "12GB LPPDR5X", "8GB LPDDR4X"};
        JCheckBox[] ramCheckBoxes = createCheckBoxes(ramOptions);
        for (JCheckBox checkBox : ramCheckBoxes) {
            ramPanel.add(checkBox);
        }
        filtersPanel.add(ramPanel);

        // Storage Filter
        JPanel storagePanel = createFilterPanel("Storage", new GridLayout(0, 1));
        String[] storageOptions = {"128GB UFS 3.1", "256GB UFS 3.1", "256GB UFS 2.2", "256GB UFS 4.0"};
        JCheckBox[] storageCheckBoxes = createCheckBoxes(storageOptions);
        for (JCheckBox checkBox : storageCheckBoxes) {
            storagePanel.add(checkBox);
        }
        filtersPanel.add(storagePanel);

        gamingPhonePanel.add(filterScrollPane, BorderLayout.WEST);

        // Panel to hold phone images and details
        phoneGridPanel = new JPanel(new GridLayout(0, 4, 10, 10)); // 4 phones per row
        phoneGridPanel.setBackground(Color.WHITE);
        JScrollPane phoneScrollPane = new JScrollPane(phoneGridPanel);
        phoneScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

        // Fetch gaming phones from the database
        fetchPhones("");

        gamingPhonePanel.add(phoneScrollPane, BorderLayout.CENTER);

        // Back Button
        JButton backButton = createStyledButton("Back to Main Menu");
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mainFrame.getContentPane().removeAll();
                Maininterface.initializeMainInterface(mainFrame);  // Return to main interface
                mainFrame.revalidate();
                mainFrame.repaint();
            }
        });

        gamingPhonePanel.add(backButton, BorderLayout.SOUTH);

        mainFrame.add(gamingPhonePanel);
        mainFrame.revalidate();
        mainFrame.repaint();

        // Apply Filter logic
        applyPriceFilter.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Integer selectedMin = (Integer) minPriceComboBox.getSelectedItem();
                Integer selectedMax = (Integer) maxPriceComboBox.getSelectedItem();

                if (selectedMin != null && selectedMax != null && selectedMin >= selectedMax) {
                    JOptionPane.showMessageDialog(mainFrame, "Min price must be less than Max price.", "Invalid Price Range", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                StringBuilder selectedBrands = gatherSelectedItems(brandCheckBoxes);
                StringBuilder selectedProcessors = gatherSelectedItems(processorCheckBoxes);
                StringBuilder selectedRAM = gatherSelectedItems(ramCheckBoxes);
                StringBuilder selectedStorage = gatherSelectedItems(storageCheckBoxes);

                applyFilters(selectedMin, selectedMax, selectedBrands, selectedProcessors, selectedRAM, selectedStorage);
            }
        });
    }

    // Helper method to create filter panels with title
    private JPanel createFilterPanel(String title, LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.setBackground(Color.WHITE);
        return panel;
    }

    // Helper method to create styled buttons
    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(new Color(0x2E4053));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        return button;
    }

    // Helper method to create JCheckBoxes for filters
    private JCheckBox[] createCheckBoxes(String[] options) {
        JCheckBox[] checkBoxes = new JCheckBox[options.length];
        for (int i = 0; i < options.length; i++) {
            checkBoxes[i] = new JCheckBox(options[i]);
            checkBoxes[i].setBackground(Color.WHITE);
        }
        return checkBoxes;
    }

    // Helper method to gather selected checkboxes
    private StringBuilder gatherSelectedItems(JCheckBox[] checkBoxes) {
        StringBuilder selectedItems = new StringBuilder();
        for (JCheckBox checkBox : checkBoxes) {
            if (checkBox.isSelected()) {
                if (selectedItems.length() > 0) {
                    selectedItems.append(", ");
                }
                selectedItems.append("'").append(checkBox.getText()).append("'");
            }
        }
        return selectedItems;
    }

    // Helper method to apply filters and refresh the image section
    private void applyFilters(Integer minPrice, Integer maxPrice, StringBuilder brands, StringBuilder processors, StringBuilder ram, StringBuilder storage) {
        phoneGridPanel.removeAll();

        StringBuilder queryBuilder = new StringBuilder("SELECT BRAND, MODEL, PRICE, IMAGE FROM Phone WHERE CATEGORY = 'GAMING'");

        if (minPrice != null && maxPrice != null) {
            queryBuilder.append(" AND PRICE BETWEEN ").append(minPrice).append(" AND ").append(maxPrice);
        }

        if (brands.length() > 0) {
            queryBuilder.append(" AND BRAND IN (").append(brands).append(")");
        }

        if (processors.length() > 0) {
            queryBuilder.append(" AND PROCESSOR IN (").append(processors).append(")");
        }

        if (ram.length() > 0) {
            queryBuilder.append(" AND RAM IN (").append(ram).append(")");
        }

        if (storage.length() > 0) {
            queryBuilder.append(" AND ROM IN (").append(storage).append(")");
        }

        String finalQuery = queryBuilder.toString();

        try (Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/techseek", "root", "Anupras@1608");
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(finalQuery)) {

            while (resultSet.next()) {
                String brand = resultSet.getString("BRAND");
                String model = resultSet.getString("MODEL");
                int price = resultSet.getInt("PRICE");
                byte[] imageBytes = resultSet.getBytes("IMAGE");

                JPanel phonePanel = createPhonePanel(brand, model, price, imageBytes);
                phoneGridPanel.add(phonePanel);
            }

            phoneGridPanel.revalidate();
            phoneGridPanel.repaint();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Fetch phones method
    private void fetchPhones(String filter) {
        String sql = "SELECT BRAND, MODEL, PRICE, IMAGE FROM Phone WHERE CATEGORY = 'GAMING'";

        if (!filter.isEmpty()) {
            sql += " AND " + filter;
        }

        try (Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/techseek", "root", "Anupras@1608");
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            while (resultSet.next()) {
                String brand = resultSet.getString("BRAND");
                String model = resultSet.getString("MODEL");
                int price = resultSet.getInt("PRICE");
                byte[] imageBytes = resultSet.getBytes("IMAGE");

                JPanel phonePanel = createPhonePanel(brand, model, price, imageBytes);
                phoneGridPanel.add(phonePanel);
            }

            phoneGridPanel.revalidate();
            phoneGridPanel.repaint();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private JPanel createPhonePanel(String brand, String model, int price, byte[] imageBytes) {
        JPanel phonePanel = new JPanel();
        phonePanel.setLayout(new BoxLayout(phonePanel, BoxLayout.Y_AXIS));
        phonePanel.setBackground(Color.WHITE);
        phonePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.BLACK, 2),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        phonePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
    
        if (imageBytes != null && imageBytes.length > 0) {
            try {
                ByteArrayInputStream bis = new ByteArrayInputStream(imageBytes);
                Image phoneImage = ImageIO.read(bis);
                if (phoneImage != null) {
                    ImageIcon imageIcon = new ImageIcon(phoneImage.getScaledInstance(150, 150, Image.SCALE_SMOOTH));
                    JLabel imageLabel = new JLabel(imageIcon);
                    imageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                    phonePanel.add(imageLabel);
    
                    // Add MouseListener to the image
                    imageLabel.addMouseListener(new PhoneClickListener(brand, model, price, imageBytes));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    
        JLabel brandLabel = new JLabel("Brand: " + brand);
        JLabel modelLabel = new JLabel("Model: " + model);
        JLabel priceLabel = new JLabel("Price: ₹" + price);
    
        brandLabel.setFont(new Font("Arial", Font.BOLD, 14));
        brandLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
    
        modelLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        modelLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
    
        priceLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        priceLabel.setForeground(new Color(0xFF5733));
        priceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
    
        // Add MouseListeners to labels
        brandLabel.addMouseListener(new PhoneClickListener(brand, model, price, imageBytes));
        modelLabel.addMouseListener(new PhoneClickListener(brand, model, price, imageBytes));
        priceLabel.addMouseListener(new PhoneClickListener(brand, model, price, imageBytes));
    
        phonePanel.add(Box.createRigidArea(new Dimension(0, 10)));
        phonePanel.add(brandLabel);
        phonePanel.add(modelLabel);
        phonePanel.add(priceLabel);
    
        return phonePanel;
    }
    
    
}
class PhoneClickListener extends MouseAdapter {
    private String brand;
    private String model;
    private int price;

    public PhoneClickListener(String brand, String model, int price, byte[] imageBytes) {
        this.brand = brand;
        this.model = model;
        this.price = price;
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        // Open new window with phone details
        JFrame phoneDetailFrame = new JFrame(brand + " " + model);
        phoneDetailFrame.setSize(400, 400);
        phoneDetailFrame.setLayout(new BorderLayout());

        JPanel phoneDetailPanel = new JPanel();
        phoneDetailPanel.setLayout(new BoxLayout(phoneDetailPanel, BoxLayout.Y_AXIS));

        // Fetch all details from the database for this specific phone
        try (Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/techseek", "root", "Anupras@1608");
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT * FROM Phone WHERE BRAND = ? AND MODEL = ? AND PRICE = ?")) {
            statement.setString(1, brand);
            statement.setString(2, model);
            statement.setInt(3, price);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                String ram = resultSet.getString("RAM");
                String rom = resultSet.getString("ROM");
                String processor = resultSet.getString("PROCESSOR");
                String display = resultSet.getString("DISPLAY");
                String battery = resultSet.getString("BATTERY");
                String charger = resultSet.getString("CHARGER");
                String rearCamera = resultSet.getString("REAR_CAMERA");
                String selfieCamera = resultSet.getString("SELFIE_CAMERA");
                String androidVersion = resultSet.getString("ANDROID");
                String weight = resultSet.getString("WEIGHT");
                String irBlaster = resultSet.getString("IR_BLASTER");
                String ipRating = resultSet.getString("IP_RATING");
                String wifi = resultSet.getString("WIFI");
                String bluetooth = resultSet.getString("BLUETOOTH");
                String bgmi = resultSet.getString("BGMI");

                // Format phone details using HTML with bold tags
                byte[] imageBytes = resultSet.getBytes("IMAGE");
                if (imageBytes != null && imageBytes.length > 0) {
                    ByteArrayInputStream bis = new ByteArrayInputStream(imageBytes);
                    Image phoneImage = ImageIO.read(bis);
                    if (phoneImage != null) {
                        ImageIcon imageIcon = new ImageIcon(phoneImage.getScaledInstance(200, 200, Image.SCALE_SMOOTH));
                        JLabel imageLabel = new JLabel(imageIcon);
                        phoneDetailPanel.add(imageLabel);
                    }
                }
                StringBuilder phoneDetails = new StringBuilder("<html>");
                phoneDetails.append("<b>Brand:</b> ").append(brand).append("<br>")
                            .append("<b>Model:</b> ").append(model).append("<br>")
                            .append("<b>Price:</b> <span style='color: #FF5733;'>₹").append(price).append("</span><br>")
                            .append("<b>RAM:</b> ").append(ram).append("<br>")
                            .append("<b>Storage:</b> ").append(rom).append("<br>")
                            .append("<b>Processor:</b> ").append(processor).append("<br>")
                            .append("<b>Display:</b> ").append(display).append("<br>")
                            .append("<b>Battery:</b> ").append(battery).append("<br>")
                            .append("<b>Charger:</b> ").append(charger).append("<br>")
                            .append("<b>Rear Camera:</b> ").append(rearCamera).append("<br>")
                            .append("<b>Selfie Camera:</b> ").append(selfieCamera).append("<br>")
                            .append("<b>Android:</b> ").append(androidVersion).append("<br>")
                            .append("<b>Weight:</b> ").append(weight).append("<br>")
                            .append("<b>IR Blaster:</b> ").append(irBlaster).append("<br>")
                            .append("<b>IP Rating:</b> ").append(ipRating).append("<br>")
                            .append("<b>Wi-Fi:</b> ").append(wifi).append("<br>")
                            .append("<b>Bluetooth:</b> ").append(bluetooth).append("<br>")
                            .append("<b>BGMI Compatible:</b> ").append(bgmi).append("<br>")
                            .append("</html>");

                JLabel phoneDetailsLabel = new JLabel(phoneDetails.toString());
                phoneDetailsLabel.setFont(new Font("Arial", Font.PLAIN, 12));

                phoneDetailPanel.add(phoneDetailsLabel);

                // Add image if available
                
            }

        } catch (SQLException | IOException ex) {
            ex.printStackTrace();
        }

        phoneDetailFrame.add(new JScrollPane(phoneDetailPanel), BorderLayout.CENTER);
        
        // Center the new window on the screen
        phoneDetailFrame.setLocationRelativeTo(null);
        phoneDetailFrame.setVisible(true);
    }
}