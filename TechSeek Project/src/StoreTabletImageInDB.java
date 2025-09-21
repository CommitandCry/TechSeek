import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;

public class StoreTabletImageInDB {

    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/techseek";
        String user = "root";
        String password = "Anupras@1608";

        String filePath = "C:\\Users\\Anupras\\Desktop\\TABLET\\GALAXY TAB S7FE.jpg";
        String model = "GALAXY TAB S7FE";

        // Insert image into the database
        insertImage(url, user, password, filePath, model);

        // Update image of a specific model
        String newFilePath = "C:\\Users\\Anupras\\Desktop\\TABLET\\GALAXY TAB S7FE.jpg";
        updateImage(url, user, password, newFilePath, model);

        // Retrieve and display the image
        retrieveImage(url, user, password, model);
    }

    // Method to insert an image into the database
    public static void insertImage(String url, String user, String password, String filePath, String model) {
        try {
            // Establish connection
            Connection conn = DriverManager.getConnection(url, user, password);

            // Prepare SQL query to insert the image
            String sql = "INSERT INTO Tablet (MODEL, IMAGE) VALUES (?, ?)"; 
            PreparedStatement statement = conn.prepareStatement(sql);
            statement.setString(1, model.trim());  // Trim any extra spaces

            // Read the image file
            File image = new File(filePath);
            FileInputStream inputStream = new FileInputStream(image);

            // Set the binary stream for the image
            statement.setBlob(2, inputStream);

            // Execute the query
            int rowsInserted = statement.executeUpdate();
            if (rowsInserted > 0) {
                System.out.println("Image inserted successfully for model: " + model);
            }

            // Close resources
            inputStream.close();
            statement.close();
            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Method to update an image in the database
    public static void updateImage(String url, String user, String password, String filePath, String model) {
        try {
            // Establish connection
            Connection conn = DriverManager.getConnection(url, user, password);

            // Prepare SQL query to update the image column for the specified model
            String sql = "UPDATE Tablet SET IMAGE = ? WHERE MODEL = ?";
            PreparedStatement statement = conn.prepareStatement(sql);

            // Read the new image file
            File image = new File(filePath);
            FileInputStream inputStream = new FileInputStream(image);

            // Set the binary stream for the image
            statement.setBlob(1, inputStream);
            statement.setString(2, model.trim());  // Trim any extra spaces

            // Execute the query
            int rowsUpdated = statement.executeUpdate();
            if (rowsUpdated > 0) {
                System.out.println("Image updated successfully for model: " + model);
            }

            // Close resources
            inputStream.close();
            statement.close();
            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Method to retrieve an image from the database
    public static void retrieveImage(String url, String user, String password, String model) {
        try {
            // Establish connection
            Connection conn = DriverManager.getConnection(url, user, password);

            // Prepare SQL query to retrieve the image data with case-insensitive comparison
            String sql = "SELECT IMAGE FROM Tablet WHERE LOWER(MODEL) = LOWER(?)";
            PreparedStatement statement = conn.prepareStatement(sql);
            statement.setString(1, model.trim());  // Trim any extra spaces

            // Execute the query
            ResultSet resultSet = statement.executeQuery();

            // Process the result
            if (resultSet.next()) {
                InputStream inputStream = resultSet.getBinaryStream("IMAGE");

                // Check if inputStream is null
                if (inputStream == null) {
                    System.out.println("No image found in the database for the specified model.");
                    return; // Handle the null case appropriately
                }

                // Save the image to a file
                File outputFile = new File("retrieved_tablet_image.jpg");
                FileOutputStream outputStream = new FileOutputStream(outputFile);
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }

                // Close streams
                inputStream.close();
                outputStream.close();

                // Check if the image file was created successfully
                if (outputFile.exists()) {
                    System.out.println("Image saved successfully as " + outputFile.getAbsolutePath());

                    // Load and display the image immediately after saving
                    displayImage(outputFile.getAbsolutePath());
                } else {
                    System.out.println("Failed to save the image.");
                }
            } else {
                System.out.println("No image found in the database for the specified model.");
            }

            // Close resources
            statement.close();
            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Method to display the retrieved image in a JFrame
    public static void displayImage(String filePath) {
        try {
            // Read the image from the file
            BufferedImage img = ImageIO.read(new File(filePath));
            
            // Check if the image was read successfully
            if (img == null) {
                System.out.println("Failed to load image from " + filePath);
                return; // Exit the method if the image could not be loaded
            }

            // Create an ImageIcon
            ImageIcon icon = new ImageIcon(img);

            // Create a JLabel to display the image
            JLabel label = new JLabel(icon);

            // Create a JFrame to hold the label
            JFrame frame = new JFrame();
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.getContentPane().add(label);
            frame.pack();
            frame.setVisible(true);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
