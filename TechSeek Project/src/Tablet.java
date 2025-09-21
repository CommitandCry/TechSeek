import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.io.ByteArrayInputStream;
import javax.imageio.ImageIO;

public class Tablet {
    private JPanel tabletGridPanel;

    public Tablet(JFrame mainFrame) {
        mainFrame.getContentPane().removeAll();
        mainFrame.repaint();

        // Main panel for Tablet section
        JPanel tabletPanel = new JPanel();
        tabletPanel.setLayout(new BorderLayout());
        tabletPanel.setBackground(new Color(0xFE7F2D));

        // Title
        JLabel titleLabel = new JLabel("Tablets", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD | Font.ITALIC, 36));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setOpaque(true);
        titleLabel.setBackground(new Color(0x2E4053));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        tabletPanel.add(titleLabel, BorderLayout.NORTH);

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
        String[] brands = {"LENOVO", "SAMSUNG", "HONOR", "REALME", "XIAOMI", "APPLE", "ONEPLUS"};
        JCheckBox[] brandCheckBoxes = createCheckBoxes(brands);
        for (JCheckBox checkBox : brandCheckBoxes) {
            brandPanel.add(checkBox);
        }
        filtersPanel.add(brandPanel);

        // Processor Filter
        JPanel processorPanel = createFilterPanel("PROCESSOR", new GridLayout(0, 1));
        String[] processors = {"Qualcomm Snapdragon 6803", "Qualcomm Snapdragon 695", "Mediatek Helio G99", "Mediatek Helio G88", "Qualcomm Snapdragon SM6375", "Qualcomm Snapdragon 870", "Mediatek Kompanio 1300T", "Mediatek Dimensity 9000", "Qualcomm Snapdragon 750G", "A14","Exynos 1380"};
        JCheckBox[] processorCheckBoxes = createCheckBoxes(processors);
        for (JCheckBox checkBox : processorCheckBoxes) {
            processorPanel.add(checkBox);
        }
        filtersPanel.add(processorPanel);

        // RAM Filter
        JPanel ramPanel = createFilterPanel("RAM", new GridLayout(0, 1));
        String[] ramOptions = {"4 GBLPDDR4", "8GB LPPDR4", "6 GBLPPDR4", "8 GB LPPDR4", "6 GB LPPDR4", "8 GB LPPDR6", "8 GB LPPDR5", "6 GB LPDDR5","6 GB LPDDR4"};
        JCheckBox[] ramCheckBoxes = createCheckBoxes(ramOptions);
        for (JCheckBox checkBox : ramCheckBoxes) {
            ramPanel.add(checkBox);
        }
        filtersPanel.add(ramPanel);

        // Storage Filter
        JPanel storagePanel = createFilterPanel("STORAGE", new GridLayout(0, 1));
        String[] storageOptions = {"128GB UFS 2 [EXPANDABLE UPTO 1TB]", "128GB UFS 2.1", "64GB UFS 2.2 [EXPANDABLE UPTO 1TB]", "256GB UFS 2.2 [EXPANDABLE UPTO 1TB]", "256GB UFS 3.1", "128GB UFS 3.1 [EXPANDABLE UPTO 1TB]", "64GB", "128GB UFS 3 [EXPANDABLE UPTO 1TB]"};
        JCheckBox[] storageCheckBoxes = createCheckBoxes(storageOptions);
        for (JCheckBox checkBox : storageCheckBoxes) {
            storagePanel.add(checkBox);
        }
        filtersPanel.add(storagePanel);

        // Add filters panel to the main layout
        tabletPanel.add(filterScrollPane, BorderLayout.WEST);

        // Panel to hold tablet images and details
        tabletGridPanel = new JPanel(new GridLayout(0, 4, 10, 10)); // 4 tablets per row
        tabletGridPanel.setBackground(Color.white);
        JScrollPane tabletScrollPane = new JScrollPane(tabletGridPanel);
        tabletScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

        // Fetch tablets from the database
        fetchTablets("");

        // Add the scrollable tablet grid panel to the main layout
        tabletPanel.add(tabletScrollPane, BorderLayout.CENTER);

        // Back button to return to the main interface
        JButton backButton = createStyledButton("Back to Main Menu");
        backButton.addActionListener(e -> {
            mainFrame.getContentPane().removeAll();
            Maininterface.initializeMainInterface(mainFrame);  // Return to main interface
            mainFrame.revalidate();
            mainFrame.repaint();
        });

        tabletPanel.add(backButton, BorderLayout.SOUTH);

        // Adding the tabletPanel to main frame
        mainFrame.add(tabletPanel);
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
        // Clear existing tablets from the grid
        tabletGridPanel.removeAll();

        // SQL query for filtering
        StringBuilder queryBuilder = new StringBuilder("SELECT brand, model, price, image FROM Tablet WHERE 1=1");

        // Add price filter
        if (minPrice != null && maxPrice != null) {
            queryBuilder.append(" AND price BETWEEN ").append(minPrice).append(" AND ").append(maxPrice);
        }

        // Add brand filter
        if (brands.length() > 0) {
            queryBuilder.append(" AND brand IN (").append(brands).append(")");
        }

        // Add processor filter
        if (processors.length() > 0) {
            queryBuilder.append(" AND processor IN (").append(processors).append(")");
        }

        // Add RAM filter
        if (ram.length() > 0) {
            queryBuilder.append(" AND ram IN (").append(ram).append(")");
        }

        // Add storage filter
        if (storage.length() > 0) {
            queryBuilder.append(" AND storage IN (").append(storage).append(")");
        }

        String finalQuery = queryBuilder.toString();

        // Fetch filtered tablets from the database
        fetchTablets(finalQuery);
    }

    // Fetch tablets method
    private void fetchTablets(String query) {
        // If no specific query is provided, use a default query to fetch all tablets
        if (query.isEmpty()) {
            query = "SELECT brand, model, price, image FROM Tablet";
        }

        try (Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/techseek", "root", "Anupras@1608");
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {

            while (resultSet.next()) {
                String brand = resultSet.getString("brand");
                String model = resultSet.getString("model");
                double price = resultSet.getDouble("price");
                byte[] imageBytes = resultSet.getBytes("image");

                // Create a panel for each tablet
                JPanel tabletPanel = createTabletPanel(brand, model, price, imageBytes);
                tabletGridPanel.add(tabletPanel);
            }

            // Repaint the grid to reflect changes
            tabletGridPanel.revalidate();
            tabletGridPanel.repaint();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Create a panel for individual tablet
    private JPanel createTabletPanel(String brand, String model, double price, byte[] imageBytes) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.BLACK, 2),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        // Center the components in the panel
        panel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Convert the image bytes to ImageIcon and add it to the panel
        if (imageBytes != null && imageBytes.length > 0) {
            try {
                ByteArrayInputStream bis = new ByteArrayInputStream(imageBytes);
                Image tabletImage = ImageIO.read(bis);
                if (tabletImage != null) {
                    ImageIcon imageIcon = new ImageIcon(tabletImage.getScaledInstance(150, 150, Image.SCALE_SMOOTH));
                    JLabel imageLabel = new JLabel(imageIcon);
                    imageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                    panel.add(imageLabel);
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
        priceLabel.setForeground(new Color(0xFF5733));
        priceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Add labels to the tablet panel below the image
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(brandLabel);
        panel.add(modelLabel);
        panel.add(priceLabel);

        return panel;
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("TechSeek");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1200, 800);
        frame.setLocationRelativeTo(null);
        new Tablet(frame);
        frame.setVisible(true);
    }
}