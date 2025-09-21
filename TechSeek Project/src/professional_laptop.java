import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.io.ByteArrayInputStream;
import javax.imageio.ImageIO;

public class professional_laptop {
    private JPanel laptopGridPanel;

    public professional_laptop(JFrame mainFrame) {
        mainFrame.getContentPane().removeAll();
        mainFrame.repaint();

        // Main panel for Professional Laptop section
        JPanel professionalLaptopPanel = new JPanel();
        professionalLaptopPanel.setLayout(new BorderLayout());
        professionalLaptopPanel.setBackground(new Color(0xFE7F2D));

        // Title
        JLabel titleLabel = new JLabel("Professional Laptops", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD | Font.ITALIC, 36));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setOpaque(true);
        titleLabel.setBackground(new Color(0x2E4053));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        professionalLaptopPanel.add(titleLabel, BorderLayout.NORTH);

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
        Integer[] prices = {50000, 60000, 70000, 80000, 90000, 100000, 110000, 120000, 130000, 140000, 150000};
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
        String[] processors = {"Intel i5 12500H", "Intel i5 13500H", "Amd 5 5600H", "Intel i5 12450HX", "Intel i5 12450H"};
        JCheckBox[] processorCheckBoxes = createCheckBoxes(processors);
        for (JCheckBox checkBox : processorCheckBoxes) {
            processorPanel.add(checkBox);
        }
        filtersPanel.add(processorPanel);

        // GPU Filter
        JPanel gpuPanel = createFilterPanel("GPU", new GridLayout(0, 1));
        String[] gpus = {"2050", "3050", "4050", "4060", "ARC A530M"};
        JCheckBox[] gpuCheckBoxes = createCheckBoxes(gpus);
        for (JCheckBox checkBox : gpuCheckBoxes) {
            gpuPanel.add(checkBox);
        }
        filtersPanel.add(gpuPanel);

        // RAM Filter
        JPanel ramPanel = createFilterPanel("RAM", new GridLayout(0, 1));
        String[] ramOptions = {"8GB DDR4", "12GB DDR5", "16GB DDR4", "16GB DDR5"};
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

        professionalLaptopPanel.add(filterScrollPane, BorderLayout.WEST);

        // Panel to hold laptop images and details
        laptopGridPanel = new JPanel(new GridLayout(0, 4, 10, 10)); // 4 laptops per row
        laptopGridPanel.setBackground(Color.WHITE);
        JScrollPane laptopScrollPane = new JScrollPane(laptopGridPanel);
        laptopScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

        // Fetch professional laptops from the database
        fetchLaptops("");

        professionalLaptopPanel.add(laptopScrollPane, BorderLayout.CENTER);

        // Back button to return to the main interface
        JButton backButton = createStyledButton("Back to Main Menu");
        backButton.addActionListener(e -> {
            mainFrame.getContentPane().removeAll();
            Maininterface.initializeMainInterface(mainFrame);  // Return to main interface
            mainFrame.revalidate();
            mainFrame.repaint();
        });
        professionalLaptopPanel.add(backButton, BorderLayout.SOUTH);

        mainFrame.add(professionalLaptopPanel);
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
            StringBuilder selectedBrands = gatherSelectedItems(brandCheckBoxes);
            StringBuilder selectedProcessors = gatherSelectedItems(processorCheckBoxes);
            StringBuilder selectedRAM = gatherSelectedItems(ramCheckBoxes);
            StringBuilder selectedStorage = gatherSelectedItems(storageCheckBoxes);
            StringBuilder selectedGPU = gatherSelectedItems(gpuCheckBoxes);
            applyFilters(selectedMin, selectedMax, selectedBrands, selectedProcessors, selectedRAM, selectedStorage, selectedGPU);
        });
    }

    private JPanel createFilterPanel(String title, LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.setBackground(Color.WHITE);
        return panel;
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(new Color(0x2E4053));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        return button;
    }

    private JCheckBox[] createCheckBoxes(String[] options) {
        JCheckBox[] checkBoxes = new JCheckBox[options.length];
        for (int i = 0; i < options.length; i++) {
            checkBoxes[i] = new JCheckBox(options[i]);
            checkBoxes[i].setBackground(Color.WHITE);
        }
        return checkBoxes;
    }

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

    private void applyFilters(Integer minPrice, Integer maxPrice, StringBuilder brands, StringBuilder processors, StringBuilder ram, StringBuilder storage, StringBuilder gpu) {
        laptopGridPanel.removeAll();
        StringBuilder queryBuilder = new StringBuilder("SELECT * FROM Laptops WHERE CATEGORY = 'PROFESSIONAL'");
        if (minPrice != null && maxPrice != null) {
            queryBuilder.append(" AND PRICE BETWEEN ").append(minPrice).append(" AND ").append(maxPrice);
        }
        if (brands.length() > 0) {
            queryBuilder.append(" AND BRAND IN (").append(brands).append(")");
        }
        if (processors.length() > 0) {
            queryBuilder.append(" AND CPU IN (").append(processors).append(")");
        }
        if (ram.length() > 0) {
            queryBuilder.append(" AND RAM IN (").append(ram).append(")");
        }
        if (storage.length() > 0) {
            queryBuilder.append(" AND ROM IN (").append(storage).append(")");
        }
        if (gpu.length() > 0) {
            queryBuilder.append(" AND GPU IN (").append(gpu).append(")");
        }
        String finalQuery = queryBuilder.toString();
        fetchLaptops(finalQuery);
    }

    private void fetchLaptops(String query) {
        if (query.isEmpty()) {
            query = "SELECT * FROM Laptops WHERE CATEGORY = 'PROFESSIONAL'";
        }
        try (Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/techseek", "root", "Anupras@1608");
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {

            while (resultSet.next()) {
                String brand = resultSet.getString("BRAND");
                String model = resultSet.getString("MODEL");
                int price = resultSet.getInt("PRICE");
                byte[] imageBytes = resultSet.getBytes("IMAGE");

                JPanel laptopPanel = createLaptopPanel(brand, model, price, imageBytes);

                laptopPanel.addMouseListener(new java.awt.event.MouseAdapter() {
                    public void mouseClicked(java.awt.event.MouseEvent evt) {
                        showLaptopDetails(model);
                    }
                });

                laptopGridPanel.add(laptopPanel);
            }

            laptopGridPanel.revalidate();
            laptopGridPanel.repaint();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private JPanel createLaptopPanel(String brand, String model, int price, byte[] imageBytes) {
        JPanel laptopPanel = new JPanel();
        laptopPanel.setLayout(new BoxLayout(laptopPanel, BoxLayout.Y_AXIS));
        laptopPanel.setBackground(Color.WHITE);
        laptopPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.BLACK, 2),
                BorderFactory.createEmptyBorder(0, 0, 0, 0)));
        laptopPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        if (imageBytes != null && imageBytes.length > 0) {
            try {
                ByteArrayInputStream bis = new ByteArrayInputStream(imageBytes);
                Image laptopImage = ImageIO.read(bis);
                if (laptopImage != null) {
                    ImageIcon imageIcon = new ImageIcon(laptopImage.getScaledInstance(150, 150, Image.SCALE_SMOOTH));
                    JLabel imageLabel = new JLabel(imageIcon);
                    imageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                    laptopPanel.add(imageLabel);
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

        laptopPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        laptopPanel.add(brandLabel);
        laptopPanel.add(modelLabel);
        laptopPanel.add(priceLabel);

        return laptopPanel;
    }

    private void showLaptopDetails(String model) {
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
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("TechSeek");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1200, 800);
            frame.setLocationRelativeTo(null);
            new professional_laptop(frame);
            frame.setVisible(true);
        });
    }
}