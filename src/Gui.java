import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.*;

public class Gui extends JFrame {

    public CardLayout cardLayout;
    public JPanel mainPanel;

    public ArrayList<Book> masterBookList = new ArrayList<>();
    public ArrayList<String> customerNames = new ArrayList<>();
    public ArrayList<ArrayList<Integer>> ratingsGrid = new ArrayList<>();
    public int loggedInUserIndex = -1; //

    LoginGui loginPanel;
    Dashboard dashPanel;

    public Gui() {

        this.setTitle("Indigo Book Engine");
        this.setSize(950, 680);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);

        // Load all data from backend
        loadDataFromFiles();

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        loginPanel = new LoginGui(this);
        dashPanel = new Dashboard(this);

        mainPanel.add(loginPanel, "LOGIN_SCREEN");
        mainPanel.add(dashPanel, "DASHBOARD_SCREEN");

        this.add(mainPanel);
        cardLayout.show(mainPanel, "LOGIN_SCREEN");
        this.setVisible(true);
    }

    // Load books, users, and ratings from backend files
    public void loadDataFromFiles() {
        try {
            FilesReader reader = new FilesReader();

            // First, calculate average ratings for all books using BookSorter
            java.util.HashMap<String, Double> bookAverageRatings = new java.util.HashMap<>();
            try {
                BookSorter sorter = new BookSorter(reader.books, reader.ratings);
                // Store average ratings in a map: bookTitle -> averageRating
                for (String[] bookRating : sorter.booksAndRatings) {
                    if (bookRating[0] != null && bookRating[1] != null) {
                        String rawBookKey = bookRating[0].trim();
                        // The reader.books entries are in the form "author,title" so extract the title portion
                        String titleKey = rawBookKey;
                        if (rawBookKey.contains(",")) {
                            String[] parts = rawBookKey.split(",", 2);
                            titleKey = parts[1].trim();
                        }
                        try {
                            double avgRating = Double.parseDouble(bookRating[1]);
                            bookAverageRatings.put(titleKey, avgRating);
                        } catch (NumberFormatException e) {
                            // If rating is invalid, use 0
                            bookAverageRatings.put(titleKey, 1.0);
                        }
                    }
                }
            } catch (Exception e) {
                System.err.println("Error calculating book ratings: " + e.getMessage());
            }

            // Load books with their calculated average ratings
            for (String bookLine : reader.books) {
                String[] data = bookLine.split(",");
                if (data.length >= 2) {
                    String author = data[0].trim();
                    String title = data[1].trim();
                    String url = (data.length >= 2) ? data[2].trim() : ""; // URL is optional
                    double avgRating = bookAverageRatings.getOrDefault(title, 0.0);
                    if (url.isEmpty()) {
                        masterBookList.add(new Book(author, title, avgRating, url));
                    } else {
                        masterBookList.add(new Book(author, title, avgRating, url));
                    }
                }
            }

            // Load users and ratings
            customerNames.addAll(reader.users);

            // Load ratings grid
            for (String ratingLine : reader.ratings) {
                ArrayList<Integer> userRatings = new ArrayList<>();
                String[] ratings = ratingLine.split(" ");
                for (String rating : ratings) {
                    try {
                        userRatings.add(Integer.parseInt(rating));
                    } catch (NumberFormatException e) {
                        userRatings.add(0);
                    }
                }
                ratingsGrid.add(userRatings);
            }


            System.out.println(masterBookList.size() + " books loaded");
            System.out.println(customerNames.size() + " users loaded");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error loading data from files: " + e.getMessage());
        }
    }

    public void changeScreen(String screenName) {
        if (screenName.equals("DASHBOARD_SCREEN") && loggedInUserIndex != -1) {
            dashPanel.updateName(customerNames.get(loggedInUserIndex));
            dashPanel.refreshBooksDisplay();
        }
        cardLayout.show(mainPanel, screenName);
    }

}