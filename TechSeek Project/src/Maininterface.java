import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.swing.border.TitledBorder;
import java.io.InputStream;
import java.sql.Blob;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import javax.imageio.ImageIO;

public class Maininterface {
    private static JFrame frame; // Make frame a static field

    public Maininterface(JFrame mainFrame) {
        //TODO Auto-generated constructor stub
    }

    public static void main(String[] args) {
        frame = new JFrame("TechSeek"); // Assign the frame to the static fiel
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1024, 768);
        frame.setLayout(new BorderLayout());
      

        initializeMainInterface(frame);

        frame.setVisible(true);
    }
    private static final Color o= new Color(236, 131, 5);
    private static final Color ooo=new Color(180, 63, 63);

    public static void initializeMainInterface(JFrame frame) {
        frame.getContentPane().removeAll();
        
        JPanel navBar = new JPanel();
        navBar.setLayout(new GridBagLayout()); 
        navBar.setBackground(o);
        JLabel label = new JLabel("TECHSEEK");
        label.setFont(new Font("Serif", Font.BOLD, 55));
        label.setForeground(Color.BLACK);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; 
        gbc.gridy = 0; 
        gbc.anchor = GridBagConstraints.CENTER; 
        gbc.fill = GridBagConstraints.NONE; 
        gbc.weightx = 1.0; 
        gbc.insets = new Insets(0, 10, 0, 10); 
        navBar.add(label, gbc);
        frame.add(navBar, BorderLayout.NORTH); 
        frame.revalidate(); 
        frame.repaint(); 
        // Logo Panel
        JPanel logoPanel = new JPanel();
        logoPanel.setBackground(new Color(0xFE7F2D));
        logoPanel.setPreferredSize(new Dimension(150, 100));

        ImageIcon logoIcon = new ImageIcon("C:\\Users\\Anupras\\Desktop\\TECH SEEK\\PRODUCTS\\LOGO.jpg");
        Image logoImage = logoIcon.getImage();
        Image scaledLogoImage = logoImage.getScaledInstance(logoPanel.getPreferredSize().width, logoPanel.getPreferredSize().height, Image.SCALE_SMOOTH);
        logoIcon = new ImageIcon(scaledLogoImage);

        JLabel logoLabel = new JLabel(logoIcon);
        logoPanel.add(logoLabel);

        // Exit Button
        JButton exitButton = new JButton("Exit");
        exitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0); // Close the application
            }
        });

        // Add exit button to the navbar
        gbc.gridx = 1; // Position the exit button on the right side
        gbc.weightx= 1;
        gbc.anchor = GridBagConstraints.EAST;
        navBar.add(exitButton, gbc);

        // Navigation Buttons Panel
        JPanel iconsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        iconsPanel.setBackground(Color.WHITE);

        String[] iconLabels = {"Compare", "Phones", "Laptops", "Tablets"};

        for (String iconLabel : iconLabels) {
            JButton iconButton = new JButton(iconLabel);
            iconButton.setPreferredSize(new Dimension(120, 40)); // Same size for all buttons
            iconButton.setHorizontalTextPosition(SwingConstants.CENTER);
            iconButton.setVerticalTextPosition(SwingConstants.BOTTOM);

            if (iconLabel.equals("Laptops")) {
                JPopupMenu laptopMenu = createMenu(new String[]{"Gaming", "Office/Student", "Professional"}, iconButton);
                JMenuItem gamingMenuItem = (JMenuItem) laptopMenu.getComponent(0);
                gamingMenuItem.addActionListener(e -> new gaming_laptop(frame));

                JMenuItem officeStudentMenuItem = (JMenuItem) laptopMenu.getComponent(1);
                officeStudentMenuItem.addActionListener(e -> new office_laptop(frame));

                JMenuItem professionalMenuItem = (JMenuItem) laptopMenu.getComponent(2);
                professionalMenuItem.addActionListener(e -> new professional_laptop(frame));

                iconButton.addActionListener(e -> laptopMenu.show(iconButton, 0, iconButton.getHeight()));
            } else if (iconLabel.equals("Phones")) {
                JPopupMenu phoneMenu = createMenu(new String[]{"Gaming", "Camera", "Balanced"}, iconButton);
                JMenuItem gamingMenuItem = (JMenuItem) phoneMenu.getComponent(0);
                gamingMenuItem.addActionListener(e -> new gaming_phone(frame));

                JMenuItem cameraMenuItem = (JMenuItem) phoneMenu.getComponent(1);
                cameraMenuItem.addActionListener(e -> new camera_phone(frame));

                JMenuItem balancedMenuItem = (JMenuItem) phoneMenu.getComponent(2);
                balancedMenuItem.addActionListener(e -> new balanced_phone(frame));

                iconButton.addActionListener(e -> phoneMenu.show(iconButton, 0, iconButton.getHeight()));
            } else if (iconLabel.equals("Tablets")) {
                iconButton.addActionListener(e -> new Tablet(frame)); // Open the Tablet interface
            } else if (iconLabel.equals("Compare")) {
                JPopupMenu compareMenu = createMenu(new String[]{"Phone", "Laptop", "Tablet"}, iconButton);

                JMenuItem phoneMenuItem = (JMenuItem) compareMenu.getComponent(0);
                phoneMenuItem.addActionListener(e -> new compare_phone(frame));

                JMenuItem laptopMenuItem = (JMenuItem) compareMenu.getComponent(1);
                laptopMenuItem.addActionListener(e -> new compare_laptop(frame));

                JMenuItem tabletMenuItem = (JMenuItem) compareMenu.getComponent(2);
                tabletMenuItem.addActionListener(e -> new compare_tablet(frame));

                iconButton.addActionListener(e -> compareMenu.show(iconButton, 0, iconButton.getHeight()));
            }

            iconsPanel.add(iconButton);
        }

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        navBar.add(logoPanel, gbc);

        frame.add(navBar, BorderLayout.NORTH);
        frame.add(iconsPanel, BorderLayout.CENTER);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Color.WHITE);

        String[] categories = {"Popular Phones", "Popular Laptops", "Popular Tablets"};

        for (String category : categories) {
            JPanel categoryPanel = new JPanel();
            categoryPanel.setLayout(new BorderLayout());
            TitledBorder border = BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.GRAY), category);
            border.setTitleFont(new Font("Arial", Font.BOLD, 16));
            categoryPanel.setBorder(border);
            categoryPanel.setPreferredSize(new Dimension(frame.getWidth(), 300));

            if (category.equals("Popular Laptops")) {
                categoryPanel.add(createLaptopPanel(), BorderLayout.CENTER);
            } else if (category.equals("Popular Tablets")) {
                categoryPanel.add(createTabletPanel(), BorderLayout.CENTER);
            } else if (category.equals("Popular Phones")) {
                categoryPanel.add(createPhonePanel(), BorderLayout.CENTER);
            }

            contentPanel.add(categoryPanel);
        }

        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.add(iconsPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        frame.add(mainPanel, BorderLayout.CENTER);
        frame.revalidate();
        frame.repaint();
    }

    // Helper method to create popup menus for categories
    private static JPopupMenu createMenu(String[] items, JButton button) {
        JPopupMenu menu = new JPopupMenu();

        // Set the preferred size of each menu item to match the button's width
        Dimension buttonSize = button.getPreferredSize();

        for (String item : items) {
            JMenuItem menuItem = new JMenuItem(item);

            // Set the width of the menu items to match the button, let Java manage the height
            menuItem.setPreferredSize(new Dimension(buttonSize.width, menuItem.getPreferredSize().height));

            // Optional: Align text to center if needed
            menuItem.setHorizontalAlignment(SwingConstants.CENTER);

            // Add each menu item to the popup menu
            menu.add(menuItem);
        }

        return menu;
    }

    // Create laptop panel with clickable brand/model names
    private static JPanel createLaptopPanel() {
        JPanel laptopsPanel = new JPanel(new GridLayout(1, 4)); // 1 row, 4 columns
        laptopsPanel.setBackground(Color.WHITE);

        try (Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/techseek", "root", "Anupras@1608")) {
            Statement statement = connection.createStatement();
            String query = "SELECT image, brand, model FROM Laptops LIMIT 4"; // Fetch image, brand, and model
            ResultSet resultSet = statement.executeQuery(query);

            while (resultSet.next()) {
                Blob imageBlob = resultSet.getBlob("image");
                String brand = resultSet.getString("brand");
                String model = resultSet.getString("model");
                InputStream inputStream = imageBlob.getBinaryStream();
                BufferedImage laptopImage = ImageIO.read(inputStream);

                if (laptopImage != null) {
                    JPanel laptopItemPanel = new JPanel();
                    laptopItemPanel.setLayout(new BorderLayout());
                    laptopItemPanel.setBackground(Color.WHITE);

                    ImageIcon icon = new ImageIcon(laptopImage.getScaledInstance(250, 200, Image.SCALE_SMOOTH));
                    JLabel imageLabel = new JLabel(icon, JLabel.CENTER);
                    laptopItemPanel.add(imageLabel, BorderLayout.CENTER);

                    // Add clickable brand and model label below the image
                    JLabel nameLabel = new JLabel(brand + " " + model, JLabel.CENTER);
                    nameLabel.setFont(new Font("Arial", Font.BOLD, 14));
                    laptopItemPanel.add(nameLabel, BorderLayout.SOUTH);

                    // Add action listener to show laptop details when clicked
                    laptopItemPanel.addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseClicked(MouseEvent e) {
                            showLaptopDetails(frame, brand, model); // Call the modified method
                        }
                    });

                    laptopsPanel.add(laptopItemPanel);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return laptopsPanel;
    }

    // Create tablet panel with clickable brand/model names
    private static JPanel createTabletPanel() {
        JPanel tabletsPanel = new JPanel(new GridLayout(1, 4)); // 1 row, 4 columns
        tabletsPanel.setBackground(Color.WHITE);

        try (Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/techseek", "root", "Anupras@1608")) {
            Statement statement = connection.createStatement();
            String query = "SELECT image, brand, model FROM Tablet LIMIT 4"; // Fetch image, brand, and model
            ResultSet resultSet = statement.executeQuery(query);

            while (resultSet.next()) {
                Blob imageBlob = resultSet.getBlob("image");
                String brand = resultSet.getString("brand");
                String model = resultSet.getString("model");
                InputStream inputStream = imageBlob.getBinaryStream();
                BufferedImage tabletImage = ImageIO.read(inputStream);

                if (tabletImage != null) {
                    JPanel tabletItemPanel = new JPanel();
                    tabletItemPanel.setLayout(new BorderLayout());
                    tabletItemPanel.setBackground(Color.WHITE);

                    ImageIcon icon = new ImageIcon(tabletImage.getScaledInstance(250, 200, Image.SCALE_SMOOTH));
                    JLabel imageLabel = new JLabel(icon, JLabel.CENTER);
                    tabletItemPanel.add(imageLabel, BorderLayout.CENTER);

                    // Add clickable brand and model label below the image
                    JLabel nameLabel = new JLabel(brand + " " + model, JLabel.CENTER);
                    nameLabel.setFont(new Font("Arial", Font.BOLD, 14));
                    tabletItemPanel.add(nameLabel, BorderLayout.SOUTH);

                    // Add action listener to show tablet details when clicked
                    tabletItemPanel.addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseClicked(MouseEvent e) {
                            showTabletDetails(frame, brand, model);
                        }
                    });

                    tabletsPanel.add(tabletItemPanel);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return tabletsPanel;
    }
    private static void showTabletDetails(JFrame parent, String brand, String model) {
        JFrame detailsFrame = new JFrame("Tablet Details");
        detailsFrame.setSize(400, 500); // Adjust height for image
        detailsFrame.setLocationRelativeTo(parent);
        detailsFrame.setLayout(new BorderLayout());
    
        // Create a panel for details and add it to a JScrollPane
        JPanel detailsPanel = new JPanel();
        detailsPanel.setLayout(new BoxLayout(detailsPanel, BoxLayout.Y_AXIS)); // Vertical layout
    
        // Query to get full details of the selected tablet
        try (Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/techseek", "root", "Anupras@1608")) {
            String query = "SELECT * FROM Tablet WHERE brand = ? AND model = ?";
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, brand);
            preparedStatement.setString(2, model);
            ResultSet resultSet = preparedStatement.executeQuery();
    
            if (resultSet.next()) {
                // Fetch the image
                Blob imageBlob = resultSet.getBlob("IMAGE");
                InputStream inputStream = imageBlob.getBinaryStream();
                BufferedImage tabletImage = ImageIO.read(inputStream);
    
                // Create an image label
                ImageIcon imageIcon = new ImageIcon(tabletImage.getScaledInstance(150, 200, Image.SCALE_SMOOTH));
                JLabel imageLabel = new JLabel(imageIcon, JLabel.CENTER);
    
                // Create the details string
                String details = "<html>Brand: " + resultSet.getString("BRAND") + "<br>"
                        + "MODEL: " + resultSet.getString("MODEL") + "<br>"
                        + "PRICE: " + resultSet.getString("PRICE") + "<br>"
                        + "RAM: " + resultSet.getString("RAM") + "<br>"
                        + "STORAGE: " + resultSet.getString("STORAGE") + "<br>"
                        + "DISPLAY: " + resultSet.getString("DISPLAY") + "<br>"
                        + "BATTERY: " + resultSet.getString("BATTERY") + "<br>"
                        + "CHARGER: " + resultSet.getString("CHARGER") + "<br>"
                        + "PROCESSOR: " + resultSet.getString("PROCESSOR") + "<br>"
                        + "WEIGHT: " + resultSet.getString("WEIGHT") + "<br>"
                        + "STYLUS SUPPORT: " + resultSet.getString("STYLUS_SUPPORT") + "<br>"
                        + "LTE SUPPORT: " + resultSet.getString("LTE_SUPPORT") + "<br>"
                        + "ANDROID: " + resultSet.getString("ANDROID") + "<br>"
                        + "BLUETOOTH: " + resultSet.getString("BLUETOOTH") + "<br>"
                        + "WIFI: " + resultSet.getString("WIFI") + "<br>"
                        + "REAR CAMERA: " + resultSet.getString("REAR_CAMERA") + "<br>"
                        + "SELFIE CAMERA: " + resultSet.getString("SELFIE_CAMERA") + "<br>"
                        + "SPEAKER: " + resultSet.getString("SPEAKER") + "</html>";
    
                JLabel detailsLabel = new JLabel(details);
                detailsLabel.setVerticalAlignment(SwingConstants.TOP);
                detailsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
    
                // Add image and details to the panel
                detailsPanel.add(imageLabel);
                detailsPanel.add(detailsLabel);
            } else {
                JLabel errorLabel = new JLabel("Tablet details not found.", JLabel.CENTER);
                detailsPanel.add(errorLabel);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JLabel errorLabel = new JLabel("Error retrieving tablet details.", JLabel.CENTER);
            detailsPanel.add(errorLabel);
        }
    
        // Add the detailsPanel to a JScrollPane
        JScrollPane scrollPane = new JScrollPane(detailsPanel);
        detailsFrame.add(scrollPane, BorderLayout.CENTER);
        
        detailsFrame.setVisible(true);
    }
    
    // Create phone panel with clickable brand/model names
    private static JPanel createPhonePanel() {
        JPanel phonesPanel = new JPanel(new GridLayout(1, 4)); // 1 row, 4 columns
        phonesPanel.setBackground(Color.WHITE);

        try (Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/techseek", "root", "Anupras@1608")) {
            Statement statement = connection.createStatement();
            String query = "SELECT image, brand, model FROM Phone LIMIT 4"; // Fetch image, brand, and model
            ResultSet resultSet = statement.executeQuery(query);

            while (resultSet.next()) {
                Blob imageBlob = resultSet.getBlob("image");
                String brand = resultSet.getString("brand");
                String model = resultSet.getString("model");
                InputStream inputStream = imageBlob.getBinaryStream();
                BufferedImage phoneImage = ImageIO.read(inputStream);

                if (phoneImage != null) {
                    JPanel phoneItemPanel = new JPanel();
                    phoneItemPanel.setLayout(new BorderLayout());
                    phoneItemPanel.setBackground(Color.WHITE);

                    ImageIcon icon = new ImageIcon(phoneImage.getScaledInstance(250, 200, Image.SCALE_SMOOTH));
                    JLabel imageLabel = new JLabel(icon, JLabel.CENTER);
                    phoneItemPanel.add(imageLabel, BorderLayout.CENTER);

                    // Add clickable brand and model label below the image
                    JLabel nameLabel = new JLabel(brand + " " + model, JLabel.CENTER);
                    nameLabel.setFont(new Font("Arial", Font.BOLD, 14));
                    phoneItemPanel.add(nameLabel, BorderLayout.SOUTH);

                    // Add action listener to show phone details when clicked
                    phoneItemPanel.addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseClicked(MouseEvent e) {
                            showProductDetails(frame, brand, model); // Call the modified method
                        }
                    });

                    phonesPanel.add(phoneItemPanel);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return phonesPanel;
    }

    // Display product details in a new window
    private static void showProductDetails(JFrame parent, String brand, String model) {
        JFrame detailsFrame = new JFrame("Product Details");
        detailsFrame.setSize(400, 500); // Adjust height for image
        detailsFrame.setLocationRelativeTo(parent);
        detailsFrame.setLayout(new BorderLayout());
    
        // Query to get full details of the selected product
        try (Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/techseek", "root", "Anupras@1608")) {
            String query = "SELECT * FROM Phone WHERE brand = ? AND model = ?";
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, brand);
            preparedStatement.setString(2, model);
            ResultSet resultSet = preparedStatement.executeQuery();
    
            if (resultSet.next()) {
                // Create a panel to hold image and details
                JPanel detailsPanel = new JPanel();
                detailsPanel.setLayout(new BoxLayout(detailsPanel, BoxLayout.Y_AXIS)); // Vertical layout
    
                // Fetch the image
                Blob imageBlob = resultSet.getBlob("IMAGE");
                InputStream inputStream = imageBlob.getBinaryStream();
                BufferedImage phoneImage = ImageIO.read(inputStream);
    
                // Create an image label
                ImageIcon imageIcon = new ImageIcon(phoneImage.getScaledInstance(150, 200, Image.SCALE_SMOOTH));
                JLabel imageLabel = new JLabel(imageIcon, JLabel.CENTER);
    
                // Create the details string
                String details = "<html>Brand: " + resultSet.getString("BRAND") + "<br>"
                        + "MODEL: " + resultSet.getString("MODEL") + "<br>"
                        + "PRICE: " + resultSet.getString("PRICE") + "<br>"
                        + "RAM: " + resultSet.getString("RAM") + "<br>"
                        + "ROM: " + resultSet.getString("ROM") + "<br>"
                        + "PROCESSOR: " + resultSet.getString("PROCESSOR") + "<br>"
                        + "DISPLAY: " + resultSet.getString("DISPLAY") + "<br>"
                        + "BATTERY: " + resultSet.getString("BATTERY") + "<br>"
                        + "CHARGER: " + resultSet.getString("CHARGER") + "<br>"
                        + "REAR CAMERA: " + resultSet.getString("REAR_CAMERA") + "<br>"
                        + "SELFIE CAMERA: " + resultSet.getString("SELFIE_CAMERA") + "<br>"
                        + "ANDROID: " + resultSet.getString("ANDROID") + "<br>"
                        + "WEIGHT: " + resultSet.getString("WEIGHT") + "<br>"
                        + "IR BLASTER: " + resultSet.getString("IR_BLASTER") + "<br>"
                        + "IP RATING: " + resultSet.getString("IP_RATING") + "<br>"
                        + "WIFI: " + resultSet.getString("WIFI") + "<br>"
                        + "BLUETOOTH: " + resultSet.getString("BLUETOOTH") + "<br>"
                        + "BGMI: " + resultSet.getString("BGMI") + "<br>"
                        + "CATEGORY: " + resultSet.getString("CATEGORY") + "</html>";
    
                JLabel detailsLabel = new JLabel(details);
                detailsLabel.setVerticalAlignment(SwingConstants.TOP);
    
                // Add image and details to the panel
                detailsPanel.add(imageLabel);
                detailsPanel.add(detailsLabel);
    
                // Wrap the detailsPanel in a JScrollPane
                JScrollPane scrollPane = new JScrollPane(detailsPanel);
                detailsFrame.add(scrollPane, BorderLayout.CENTER);
            } else {
                JLabel errorLabel = new JLabel("Product details not found.", JLabel.CENTER);
                detailsFrame.add(errorLabel, BorderLayout.CENTER);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JLabel errorLabel = new JLabel("Error retrieving product details.", JLabel.CENTER);
            detailsFrame.add(errorLabel, BorderLayout.CENTER);
        }
    
        detailsFrame.setVisible(true);
    }
    

    // Display laptop details in a new window
    private static void showLaptopDetails(JFrame parent, String brand, String model) {
        JFrame detailsFrame = new JFrame("Laptop Details");
        detailsFrame.setSize(400, 600); // Adjust height for image
        detailsFrame.setLocationRelativeTo(parent);
        detailsFrame.setLayout(new BorderLayout());
    
        // Query to get full details of the selected laptop
        try (Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/techseek", "root", "Anupras@1608")) {
            String query = "SELECT * FROM Laptops WHERE brand = ? AND model = ?";
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, brand);
            preparedStatement.setString(2, model);
            ResultSet resultSet = preparedStatement.executeQuery();
    
            if (resultSet.next()) {
                // Create a panel to hold image and details
                JPanel detailsPanel = new JPanel();
                detailsPanel.setLayout(new BoxLayout(detailsPanel, BoxLayout.Y_AXIS)); // Vertical layout
    
                // Fetch the image
                Blob imageBlob = resultSet.getBlob("IMAGE");
                InputStream inputStream = imageBlob.getBinaryStream();
                BufferedImage laptopImage = ImageIO.read(inputStream);
    
                // Create an image label
                ImageIcon imageIcon = new ImageIcon(laptopImage.getScaledInstance(150, 200, Image.SCALE_SMOOTH));
                JLabel imageLabel = new JLabel(imageIcon, JLabel.CENTER);
    
                // Create the details string
                String details = "<html>Brand: " + resultSet.getString("BRAND") + "<br>"
                        + "MODEL: " + resultSet.getString("MODEL") + "<br>"
                        + "PRICE: " + resultSet.getString("PRICE") + "<br>"
                        + "CPU: " + resultSet.getString("CPU") + "<br>"
                        + "GPU: " + resultSet.getString("GPU") + "<br>"
                        + "VRAM: " + resultSet.getString("VRAM") + "<br>"
                        + "TGP: " + resultSet.getString("TGP") + "<br>"
                        + "WEIGHT: " + resultSet.getString("WEIGHT") + "<br>"
                        + "RAM: " + resultSet.getString("RAM") + "<br>"
                        + "RAM UPGRADABLE: " + resultSet.getString("RAM_UPGRADABLE_UPTO") + "<br>"
                        + "ROM: " + resultSet.getString("ROM") + "<br>"
                        + "ROM UPGRADABLE: " + resultSet.getString("ROM_UPGRADABLE_UPTO") + "<br>"
                        + "DISPLAY: " + resultSet.getString("DISPLAY") + "<br>"
                        + "WIFI: " + resultSet.getString("WIFI") + "<br>"
                        + "BLUETOOTH: " + resultSet.getString("BT") + "<br>"
                        + "MICROSOFT OFFICE: " + resultSet.getString("MICROSOFT_OFFICE") + "<br>"
                        + "BATTERY: " + resultSet.getString("BATTERY") + "<br>"
                        + "CHARGER: " + resultSet.getString("CHARGER") + "<br>"
                        + "WEBCAM: " + resultSet.getString("WEBCAM") + "<br>"
                        + "TYPE C CHARGING: " + resultSet.getString("TYPE_C_CHARGING") + "<br>"
                        + "THERMALS: " + resultSet.getString("THERMALS") + "<br>"
                        + "CODING: " + resultSet.getString("CODING") + "<br>"
                        + "GAMING: " + resultSet.getString("GAMING") + "<br>"
                        + "PHOTO EDITING: " + resultSet.getString("PHOTO_EDITING") + "<br>"
                        + "VIDEO EDITING: " + resultSet.getString("VIDEO_EDITING") + "<br>"
                        + "MODELLING 3D: " + resultSet.getString("MODELLING_3D") + "<br>"
                        + "COLOUR ACCURATE DISPLAY: " + resultSet.getString("COLOUR_ACCURATE_DISPLAY") + "<br>"
                        + "CATEGORY: " + resultSet.getString("CATEGORY") + "</html>";
    
                JLabel detailsLabel = new JLabel(details);
                detailsLabel.setVerticalAlignment(SwingConstants.TOP);
    
                // Add image and details to the panel
                detailsPanel.add(imageLabel);
                detailsPanel.add(detailsLabel);
    
                // Wrap the detailsPanel in a JScrollPane
                JScrollPane scrollPane = new JScrollPane(detailsPanel);
                detailsFrame.add(scrollPane, BorderLayout.CENTER);
            } else {
                JLabel errorLabel = new JLabel("Laptop details not found.", JLabel.CENTER);
                detailsFrame.add(errorLabel, BorderLayout.CENTER);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JLabel errorLabel = new JLabel("Error retrieving laptop details.", JLabel.CENTER);
            detailsFrame.add(errorLabel, BorderLayout.CENTER);
        }
    
        detailsFrame.setVisible(true);
    }
    
}