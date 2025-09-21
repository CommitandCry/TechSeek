import java.io.File; 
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

public class RetrieveImageFromDB {

    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/techseek";
        String user = "root";
        String password = "Anupras@1608";

        // Retrieve and display the image
        retrieveAndDisplayImage(url, user, password, "THIN 15 B12UCX-1695IN");
    }

    // Method to retrieve an image from the database and display it
    public static void retrieveAndDisplayImage(String url, String user, String password, String model) {
        try {
            // Establish connection
            Connection conn = DriverManager.getConnection(url, user, password);

            // Prepare SQL query to retrieve the image data
            String sql = "SELECT IMAGE FROM Laptops WHERE MODEL = ?";
            PreparedStatement statement = conn.prepareStatement(sql);
            statement.setString(1, model);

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
                File imageFile = new File("retrieved_image.jpg");
                FileOutputStream outputStream = new FileOutputStream(imageFile);
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }

                // Close streams
                inputStream.close();
                outputStream.close();

                // Load and display the image
                displayImage(imageFile);  // Directly pass the File object

                System.out.println("Image retrieved and saved successfully!");
            } else {
                System.out.println("No record found for the specified model.");
            }

            // Close resources
            statement.close();
            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Method to display the retrieved image in a JFrame
    public static void displayImage(File file) {
        try {
            // Read the image from the file
            BufferedImage img = ImageIO.read(file);

            // Check if the image was read successfully
            if (img == null) {
                System.out.println("Failed to load image from " + file.getAbsolutePath());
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
