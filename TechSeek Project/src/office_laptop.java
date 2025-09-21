import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.io.ByteArrayInputStream;
import javax.imageio.ImageIO;

public class office_laptop {
    private JPanel laptopGridPanel;

    public office_laptop(JFrame mainFrame) {
        mainFrame.getContentPane().removeAll();
        mainFrame.repaint();

        // Main panel for Office/Student Laptop section
        JPanel officeLaptopPanel = new JPanel();
        officeLaptopPanel.setLayout(new BorderLayout());
        officeLaptopPanel.setBackground(new Color(0xFE7F2D));

        // Title
        JLabel titleLabel = new JLabel("Office/Student Laptops", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD | Font.ITALIC, 36));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setOpaque(true);
        titleLabel.setBackground(new Color(0x2E4053));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        officeLaptopPanel.add(titleLabel, BorderLayout.NORTH);

        // Filters Panel (Left side) wrapped in a scroll pane
        JPanel filtersPanel = new JPanel();
        filtersPanel.setLayout(new BoxLayout(filtersPanel, BoxLayout.Y_AXIS));
        filtersPanel.setBackground(Color.WHITE);

        JScrollPane filterScrollPane = new JScrollPane(filtersPanel);
        filterScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        filterScrollPane.setPreferredSize(new Dimension(300, mainFrame.getHeight()));
        filterScrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0)); // Thinner scrollbar

        // Price Filter with drop-down menu for Min and Max price
        JPanel pricePanel = createFilterPanel("Price", new GridLayout(3, 2));
        JLabel minPriceLabel = new JLabel("Min:");
        JLabel maxPriceLabel = new JLabel("Max:");

        Integer[] prices = {30000, 40000, 50000, 60000, 70000, 80000};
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
        String[] brands = {"ASUS", "MSI", "DELL", "HP", "ACER", "LENOVO"};
        JCheckBox[] brandCheckBoxes = createCheckBoxes(brands);
        for (JCheckBox checkBox : brandCheckBoxes) {
            brandPanel.add(checkBox);
        }
        filtersPanel.add(brandPanel);

        // Processor Filter
        JPanel processorPanel = createFilterPanel("CPU", new GridLayout(0, 1));
        String[] processors = {"Intel i5 12450H", "Intel i7 12650H", "Intel i5 13500H", "Intel i5 1240P", "Intel i5 12500H", "Intel i9 13900H", "Intel i5 1334U", "AMD Ryzen 5 5500U", "Intel i5 1235U"};
        JCheckBox[] processorCheckBoxes = createCheckBoxes(processors);
        for (JCheckBox checkBox : processorCheckBoxes) {
            processorPanel.add(checkBox);
        }
        filtersPanel.add(processorPanel);

        // RAM Filter
        JPanel ramPanel = createFilterPanel("RAM", new GridLayout(0, 1));
        String[] ramOptions = {"8GB DDR4", "12GB DDR5", "16GB LPDDR4", "16GB LPPDR5", "16GB DDR4", "16GB DDR5"};
        JCheckBox[] ramCheckBoxes = createCheckBoxes(ramOptions);
        for (JCheckBox checkBox : ramCheckBoxes) {
            ramPanel.add(checkBox);
        }
        filtersPanel.add(ramPanel);

        // Storage Filter
        JPanel storagePanel = createFilterPanel("Storage", new GridLayout(0, 1));
        String[] storageOptions = {"512GB GEN 3", "512GB GEN 4", "1TB GEN 4"};
        JCheckBox[] storageCheckBoxes = createCheckBoxes(storageOptions);
        for (JCheckBox checkBox : storageCheckBoxes) {
            storagePanel.add(checkBox);
        }
        filtersPanel.add(storagePanel);

        // Add filters panel to the main layout
        officeLaptopPanel.add(filterScrollPane, BorderLayout.WEST);

        // Panel to hold laptop images and details
        laptopGridPanel = new JPanel(new GridLayout(0, 4, 10, 10)); // 4 laptops per row
        laptopGridPanel.setBackground(Color.white);
        JScrollPane laptopScrollPane = new JScrollPane(laptopGridPanel);
        laptopScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

        // Fetch office/student laptops from the database
        fetchLaptops("");

        // Add the scrollable laptop grid panel to the main layout
        officeLaptopPanel.add(laptopScrollPane, BorderLayout.CENTER);

        // Back button to return to the main interface
        JButton backButton = createStyledButton("Back to Main Menu");
        backButton.addActionListener(e -> {
            mainFrame.getContentPane().removeAll();
            Maininterface.initializeMainInterface(mainFrame);  // Return to main interface
            mainFrame.revalidate();
            mainFrame.repaint();
        });

        officeLaptopPanel.add(backButton, BorderLayout.SOUTH);

        // Adding the officeLaptopPanel to main frame
        mainFrame.add(officeLaptopPanel);
        mainFrame.revalidate();
        mainFrame.repaint();

        // Price filter logic
        applyPriceFilter.addActionListener(e -> {
            Integer selectedMin = (Integer) minPriceComboBox.getSelectedItem();
            Integer selectedMax = (Integer) maxPriceComboBox.getSelectedItem();

            if (selectedMin != null && selectedMax != null && selectedMin >= selectedMax) {
                JOptionPane.showMessageDialog(mainFrame, "Min price must be less than Max price.", "Invalid Price Range", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Gather selected brands, processors, RAM, and storage
            StringBuilder selectedBrands = gatherSelectedItems(brandCheckBoxes);
            StringBuilder selectedProcessors = gatherSelectedItems(processorCheckBoxes);
            StringBuilder selectedRAM = gatherSelectedItems(ramCheckBoxes);
            StringBuilder selectedStorage = gatherSelectedItems(storageCheckBoxes);

            // Execute SQL query with all selected filters and price range
            applyFilters(selectedMin, selectedMax, selectedBrands, selectedProcessors, selectedRAM, selectedStorage);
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
        // Clear existing laptops from the grid
        laptopGridPanel.removeAll();

        // SQL query for filtering
        StringBuilder queryBuilder = new StringBuilder("SELECT BRAND, MODEL, PRICE, IMAGE FROM Laptops WHERE CATEGORY = 'OFFICE/STUDENT'");

        // Add price filter
        if (minPrice != null && maxPrice != null) {
            queryBuilder.append(" AND PRICE BETWEEN ").append(minPrice).append(" AND ").append(maxPrice);
        }

        // Add brand filter
        if (brands.length() > 0) {
            queryBuilder.append(" AND BRAND IN (").append(brands).append(")");
        }

        // Add processor filter
        if (processors.length() > 0) {
            queryBuilder.append(" AND CPU IN (").append(processors).append(")");
        }

        // Add RAM filter
        if (ram.length() > 0) {
            queryBuilder.append(" AND RAM IN (").append(ram).append(")");
        }

        // Add storage filter
        if (storage.length() > 0) {
            queryBuilder.append(" AND ROM IN (").append(storage).append(")");
        }

        String finalQuery = queryBuilder.toString();

        // Fetch filtered office/student laptops from the database
        try (Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/techseek", "root", "Anupras@1608");
             Statement statement = connection.createStatement()) {

            ResultSet resultSet = statement.executeQuery(finalQuery);

            while (resultSet.next()) {
                // Get brand, model, price, and image from the result set
                String brand = resultSet.getString("BRAND");
                String model = resultSet.getString("MODEL");
                int price = resultSet.getInt("PRICE");
                byte[] imageBytes = resultSet.getBytes("IMAGE");

                // Create a panel to hold each laptop's details
                JPanel laptopPanel = new JPanel();
                laptopPanel.setLayout(new BoxLayout(laptopPanel, BoxLayout.Y_AXIS));
                laptopPanel.setBackground(Color.WHITE);
                laptopPanel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Color.BLACK, 2), // Border color and thickness
                        BorderFactory.createEmptyBorder(10, 10, 10, 10))); // Padding

                // Center the components in the panel
                laptopPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

                // Convert the image bytes to ImageIcon and add it to the panel
                ImageIcon imageIcon = null;
                if (imageBytes != null && imageBytes.length > 0) {
                    try {
                        ByteArrayInputStream bis = new ByteArrayInputStream(imageBytes);
                        Image laptopImage = ImageIO.read(bis);
                        if (laptopImage != null) {
                            imageIcon = new ImageIcon(laptopImage.getScaledInstance(150, 150, Image.SCALE_SMOOTH));
                            JLabel imageLabel = new JLabel(imageIcon);
                            imageLabel.setAlignmentX(Component.CENTER_ALIGNMENT); // Center the image
                            laptopPanel.add(imageLabel);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                // Add brand, model, and price labels
                JLabel brandLabel = new JLabel("Brand: " + brand);
                JLabel modelLabel = new JLabel("Model: " + model);
                JLabel priceLabel = new JLabel("Price: ₹" + price);

                // Style the labels and set alignment to center
                brandLabel.setFont(new Font("Arial", Font.BOLD, 14));
                brandLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

                modelLabel.setFont(new Font("Arial", Font.PLAIN, 12));
                modelLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

                priceLabel.setFont(new Font("Arial", Font.PLAIN, 12));
                priceLabel.setForeground(new Color(0xFF5733)); // Orange color for price
                priceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

                // Add labels to the laptop panel below the image
                laptopPanel.add(Box.createRigidArea(new Dimension(0, 10))); // Add some vertical space between the image and labels
                laptopPanel.add(brandLabel);
                laptopPanel.add(modelLabel);
                laptopPanel.add(priceLabel);

                // Create final variables for use in lambda expressions
                final String finalBrand = brand;
                final String finalModel = model;
                final int finalPrice = price;
                final ImageIcon finalImageIcon = imageIcon;

                // Add mouse listener to the entire laptop panel
                laptopPanel.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                       showLaptopDetails(finalModel);
                    }
                });

                // Make the panel and its components focusable
                laptopPanel.setFocusable(true);

                // Add key listener to handle Enter key press
                laptopPanel.addKeyListener(new KeyAdapter() {
                    @Override
                    public void keyPressed(KeyEvent e) {
                        if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                            showLaptopDetails(finalModel);
                        }
                    }
                });

                // Add the laptop panel to the grid
                laptopGridPanel.add(laptopPanel);
            }

            // Repaint the grid to reflect changes
            laptopGridPanel.revalidate();
            laptopGridPanel.repaint();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Fetch laptops method
    private void fetchLaptops(String filter) {
        // SQL query to fetch laptops
        String sql = "SELECT BRAND, MODEL, PRICE, IMAGE FROM Laptops WHERE CATEGORY = 'OFFICE/STUDENT'";

        // Add filter to the SQL query if needed
        if (!filter.isEmpty()) {
            sql += " AND " + filter;
        }

        try (Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/techseek", "root", "Anupras@1608");
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            while (resultSet.next()) {
                // Get brand, model, price, and image from the result set
                String brand = resultSet.getString("BRAND");
                String model = resultSet.getString("MODEL");
                int price = resultSet.getInt("PRICE");
                byte[] imageBytes = resultSet.getBytes("IMAGE");

                // Create a panel to hold each laptop's details
                JPanel laptopPanel = new JPanel();
                laptopPanel.setLayout(new BoxLayout(laptopPanel, BoxLayout.Y_AXIS));
                laptopPanel.setBackground(Color.WHITE);
                laptopPanel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Color.BLACK, 2),
                        BorderFactory.createEmptyBorder(10, 10, 10, 10)));

                // Center the components in the panel
                laptopPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

                // Convert the image bytes to ImageIcon and add it to the panel
                if (imageBytes != null && imageBytes.length > 0) {
                    try {
                        ByteArrayInputStream bis = new ByteArrayInputStream(imageBytes);
                        Image laptopImage = ImageIO.read(bis);
                        if (laptopImage != null) {
                            final ImageIcon currentImageIcon = new ImageIcon(laptopImage.getScaledInstance(150, 150, Image.SCALE_SMOOTH));
                            JLabel imageLabel = new JLabel(currentImageIcon);
                            imageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                            laptopPanel.add(imageLabel);
                            
                            // Add mouse listener for image click
                            imageLabel.addMouseListener(new java.awt.event.MouseAdapter() {
                                public void mouseClicked(java.awt.event.MouseEvent evt) {
                                   showLaptopDetails(model);
                                }
                            });
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                // Add brand and model labels
                JLabel brandLabel = new JLabel("Brand: " + brand);
                JLabel modelLabel = new JLabel("Model: " + model);
                JLabel priceLabel = new JLabel("Price: ₹" + price);

                // Create final ImageIcon for model label click
                try {
                    final ImageIcon finalImageIcon = new ImageIcon(ImageIO.read(new ByteArrayInputStream(imageBytes))
                            .getScaledInstance(150, 150, Image.SCALE_SMOOTH));
                    
                    // Add mouse listener for model label click
                    modelLabel.addMouseListener(new java.awt.event.MouseAdapter() {
                        public void mouseClicked(java.awt.event.MouseEvent evt) {
                            showLaptopDetails(model);
                        }
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                }

                // Style the labels and set alignment to center
                brandLabel.setFont(new Font("Arial", Font.BOLD, 14));
                brandLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                modelLabel.setFont(new Font("Arial", Font.PLAIN, 12));
                modelLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                priceLabel.setFont(new Font("Arial", Font.PLAIN, 12));
                priceLabel.setForeground(new Color(0xFF5733));
                priceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

                // Add labels to the laptop panel below the image
                laptopPanel.add(Box.createRigidArea(new Dimension(0, 10))); // Space between image and labels
                laptopPanel.add(brandLabel);
                laptopPanel.add(modelLabel);
                laptopPanel.add(priceLabel);

                // Add the laptop panel to the grid
                laptopGridPanel.add(laptopPanel);
            }
            // Repaint the grid to reflect changes
            laptopGridPanel.revalidate();
            laptopGridPanel.repaint();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
        
        public void showLaptopDetails(String model) {
            JFrame detailFrame = new JFrame("Laptop Details");
                detailFrame.setSize(800, 600);
                detailFrame.setLocationRelativeTo(null);
            
                JPanel detailPanel = new JPanel();
                detailPanel.setLayout(new BoxLayout(detailPanel, BoxLayout.Y_AXIS));
                detailPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
                detailPanel.setBackground(Color.WHITE);
            
                try (Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/techseek", "root", "Anupras@1608");
                     PreparedStatement statement = connection.prepareStatement("SELECT * FROM Laptops WHERE MODEL = ?")) {
            
                    statement.setString(1, model);
                    ResultSet resultSet = statement.executeQuery();
            
                    if (resultSet.next()) {
                        byte[] imageBytes = resultSet.getBytes("IMAGE");
                        if (imageBytes != null && imageBytes.length > 0) {
                            try {
                                ByteArrayInputStream bis = new ByteArrayInputStream(imageBytes);
                                Image laptopImage = ImageIO.read(bis);
                                if (laptopImage != null) {
                                    ImageIcon imageIcon = new ImageIcon(laptopImage.getScaledInstance(300, 300, Image.SCALE_SMOOTH));
                                    JLabel imageLabel = new JLabel(imageIcon);
                                    imageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                                    detailPanel.add(imageLabel);
                                    detailPanel.add(Box.createRigidArea(new Dimension(0, 20)));
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
            
                        ResultSetMetaData metaData = resultSet.getMetaData();
                        int columnCount = metaData.getColumnCount();
            
                        for (int i = 1; i <= columnCount; i++) {
                            String columnName = metaData.getColumnName(i);
                            if (!columnName.equals("IMAGE")) {
                                String value = resultSet.getString(i);
                                JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
                                rowPanel.setBackground(Color.WHITE);
            
                                JLabel nameLabel = new JLabel(columnName + ":");
                                nameLabel.setFont(new Font("Arial", Font.BOLD, 14));
                                rowPanel.add(nameLabel);
            
                                JLabel valueLabel;
                                if (columnName.equals("PRICE")) {
                                    valueLabel = new JLabel(value != null ? "₹" + value : "N/A");
                                    valueLabel.setForeground(new Color(0xFF5733));
                                } else {
                                    valueLabel = new JLabel(value != null ? value : "N/A");
                                }
                                valueLabel.setFont(new Font("Arial", Font.PLAIN, 14));
                                rowPanel.add(valueLabel);
            
                                detailPanel.add(rowPanel);
                            }
                        }
                    }
            
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            
                JScrollPane scrollPane = new JScrollPane(detailPanel);
                scrollPane.getVerticalScrollBar().setUnitIncrement(16);
                detailFrame.add(scrollPane);
                detailFrame.setVisible(true);
        }
    
    public static void main(String[] args) {
        JFrame frame = new JFrame("TechSeek");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1200, 800);
        frame.setLocationRelativeTo(null);
        new office_laptop(frame);
        frame.setVisible(true);
    }
}