import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class TV {
    public TV(JFrame mainFrame) {
        mainFrame.getContentPane().removeAll();
        mainFrame.repaint();

        // Main panel for TV section
        JPanel tvPanel = new JPanel();
        tvPanel.setLayout(new BorderLayout());
        tvPanel.setBackground(new Color(0xFE7F2D)); // Match the navBar color

        // Title
        JLabel titleLabel = new JLabel("TV Category", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD | Font.ITALIC, 30)); // Bold & Italic with larger size
        titleLabel.setForeground(new Color(0xFFFFFF)); // Change text color to white
        titleLabel.setOpaque(true); // Make background visible
        titleLabel.setBackground(new Color(0x2E4053)); // Set background color (dark blue/gray for contrast)
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0)); // Add padding around the title
        tvPanel.add(titleLabel, BorderLayout.NORTH);

        // Filters Panel (Left side) wrapped in a scroll pane
        JPanel filtersPanel = new JPanel();
        filtersPanel.setLayout(new BoxLayout(filtersPanel, BoxLayout.Y_AXIS));
        filtersPanel.setBackground(Color.WHITE); // Match the iconsPanel color

        JScrollPane scrollPane = new JScrollPane(filtersPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setPreferredSize(new Dimension(300, mainFrame.getHeight()));

        // Price Filter with drop-down menu for Min and Max price
        JPanel pricePanel = new JPanel();
        pricePanel.setLayout(new GridLayout(3, 2));
        pricePanel.setBorder(BorderFactory.createTitledBorder("Price"));
        pricePanel.setBackground(Color.WHITE);

        JLabel minPriceLabel = new JLabel("Min:");
        JLabel maxPriceLabel = new JLabel("Max:");

        // Options for price ranges
        Integer[] prices = {20000, 30000, 40000, 50000, 60000, 70000};

        // Combo boxes for selecting Min and Max prices
        JComboBox<Integer> minPriceComboBox = new JComboBox<>(prices);
        JComboBox<Integer> maxPriceComboBox = new JComboBox<>(prices);

        // Button to apply the selected price filter
        JButton applyPriceFilter = new JButton("Apply");
        applyPriceFilter.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Integer selectedMin = (Integer) minPriceComboBox.getSelectedItem();
                Integer selectedMax = (Integer) maxPriceComboBox.getSelectedItem();
                if (selectedMin != null && selectedMax != null && selectedMin >= selectedMax) {
                    JOptionPane.showMessageDialog(mainFrame, "Min price must be less than Max price.", "Invalid Price Range", JOptionPane.WARNING_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(mainFrame, "Price filter applied: " + selectedMin + " - " + selectedMax);
                }
            }
        });

        // Add components to price panel
        pricePanel.add(minPriceLabel);
        pricePanel.add(minPriceComboBox);
        pricePanel.add(maxPriceLabel);
        pricePanel.add(maxPriceComboBox);
        pricePanel.add(new JLabel()); // Empty cell
        pricePanel.add(applyPriceFilter);

        filtersPanel.add(pricePanel);

        // Brand Filter
        JPanel brandPanel = new JPanel();
        brandPanel.setLayout(new GridLayout(0, 1));
        brandPanel.setBorder(BorderFactory.createTitledBorder("Brands"));
        brandPanel.setBackground(Color.WHITE);

        String[] brands = {"Samsung", "LG", "Sony", "TCL", "Panasonic", "Xiaomi", "Vu", "Haier", "Hisense", "Realme"};
        JCheckBox[] brandCheckBoxes = new JCheckBox[brands.length];

        for (int i = 0; i < brands.length; i++) {
            brandCheckBoxes[i] = new JCheckBox(brands[i]);
            brandPanel.add(brandCheckBoxes[i]);
        }

        filtersPanel.add(brandPanel);

        // Type Filter
        JPanel typePanel = new JPanel();
        typePanel.setLayout(new GridLayout(0, 1));
        typePanel.setBorder(BorderFactory.createTitledBorder("Type"));
        typePanel.setBackground(Color.WHITE);

        String[] types = {"LCD", "LED", "Micro LED", "Mini LED", "OLED", "QLED"};
        JCheckBox[] typeCheckBoxes = new JCheckBox[types.length];

        for (int i = 0; i < types.length; i++) {
            typeCheckBoxes[i] = new JCheckBox(types[i]);
            typePanel.add(typeCheckBoxes[i]);
        }

        filtersPanel.add(typePanel);

        // Display Size Filter
        JPanel displaySizePanel = new JPanel();
        displaySizePanel.setLayout(new GridLayout(0, 1));
        displaySizePanel.setBorder(BorderFactory.createTitledBorder("Display Size"));
        displaySizePanel.setBackground(Color.WHITE);

        String[] displaySizes = {"24 inch & Below", "24 inch - 32 inch", "32 inch - 40 inch", "40 inch - 50 inch",
                "50 inch - 55 inch", "55 inch - 65 inch", "65 inch & Above"};
        JCheckBox[] displaySizeCheckBoxes = new JCheckBox[displaySizes.length];

        for (int i = 0; i < displaySizes.length; i++) {
            displaySizeCheckBoxes[i] = new JCheckBox(displaySizes[i]);
            displaySizePanel.add(displaySizeCheckBoxes[i]);
        }

        filtersPanel.add(displaySizePanel);

        // Screen Resolution Filter
        JPanel resolutionPanel = new JPanel();
        resolutionPanel.setLayout(new GridLayout(0, 1));
        resolutionPanel.setBorder(BorderFactory.createTitledBorder("Screen Resolution"));
        resolutionPanel.setBackground(Color.WHITE);

        String[] resolutions = {"8K", "4K", "Full HD", "HD Ready / HD"};
        JCheckBox[] resolutionCheckBoxes = new JCheckBox[resolutions.length];

        for (int i = 0; i < resolutions.length; i++) {
            resolutionCheckBoxes[i] = new JCheckBox(resolutions[i]);
            resolutionPanel.add(resolutionCheckBoxes[i]);
        }

        filtersPanel.add(resolutionPanel);

        // Back button to return to main interface
        JButton backButton = new JButton("Back to Main Menu");
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mainFrame.getContentPane().removeAll();
                Maininterface.initializeMainInterface(mainFrame);  // Return to main interface
                mainFrame.revalidate();
                mainFrame.repaint();
            }
        });

        // Add back button to the bottom of the panel
        tvPanel.add(backButton, BorderLayout.SOUTH);

        // Adding the tvPanel and scrollable filters panel to main frame
        tvPanel.add(scrollPane, BorderLayout.WEST);
        mainFrame.add(tvPanel);
        mainFrame.revalidate();
        mainFrame.repaint();
    }
}
