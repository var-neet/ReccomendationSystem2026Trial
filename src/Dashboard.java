import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.net.http.*;

public class Dashboard extends JPanel {

    public Gui mainPage;
    public CardLayout rightCardLayout;
    public JPanel rightSide;

    public JButton btnBrowse, btnRecommend, btnLogout, btnQuit;
    public JLabel lblWelcome;

    public JPanel bookShelfContainer;
    public JScrollPane scrollPane;
    public JButton btnLArrow, btnRArrow;

    public JLabel lblSelected;
    public JComboBox<Integer> ratingBox;
    public JButton btnSubmitRat;
    public int selectedIdx = -1;

    public Dashboard(Gui main) {
        this.mainPage = main;
        this.setLayout(new BorderLayout());

        //LEFT SIDE MENU BAR - Width increased to 260 for larger buttons
        JPanel sidePanel = new JPanel(new GridBagLayout());
        sidePanel.setBackground(new Color(255, 247, 159));
        sidePanel.setPreferredSize(new Dimension(260, 650));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15); // Increased spacing
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        lblWelcome = new JLabel("Welcome user", SwingConstants.CENTER);
        lblWelcome.setFont(new Font("SansSerif", Font.BOLD, 22)); // Increased font size (18 -> 22)
        lblWelcome.setForeground(new Color(143, 0, 85));
        gbc.gridy = 0;
        sidePanel.add(lblWelcome, gbc);

        btnBrowse = new JButton("Browse Books");
        btnBrowse.setFont(new Font("SansSerif", Font.BOLD, 16)); // Increased font size
        btnBrowse.setForeground(new Color(143, 0, 85));
        btnBrowse.setBackground(new Color(255, 255, 255));
        gbc.gridy = 1;
        sidePanel.add(btnBrowse, gbc);

        btnRecommend = new JButton("For You");
        btnRecommend.setFont(new Font("SansSerif", Font.BOLD, 16)); // Increased font size
        btnRecommend.setForeground(new Color(143, 0, 85));
        btnRecommend.setBackground(new Color(255, 255, 255));
        gbc.gridy = 2;
        sidePanel.add(btnRecommend, gbc);

        btnLogout = new JButton("Log Out");
        btnLogout.setFont(new Font("SansSerif", Font.BOLD, 16)); // Increased font size
        btnLogout.setBackground(new Color(126, 0, 0));
        btnLogout.setForeground(Color.WHITE);
        gbc.gridy = 3;
        sidePanel.add(btnLogout, gbc);

        btnQuit = new JButton("Quit");
        btnQuit.setFont(new Font("SansSerif", Font.BOLD, 16)); // Increased font size
        btnQuit.setBackground(new Color(126, 0, 0));
        btnQuit.setForeground(Color.WHITE);
        gbc.gridy = 4; gbc.weighty = 1.0; gbc.anchor = GridBagConstraints.SOUTH;
        sidePanel.add(btnQuit, gbc);

        this.add(sidePanel, BorderLayout.WEST);

        //MAIN AREA FOR BOOKS
        rightCardLayout = new CardLayout();
        rightSide = new JPanel(rightCardLayout);

        rightSide.add(createBrowse(), "BROWSE_VIEW");
        rightSide.add(createRecom(), "RECOMMEND_VIEW");

        this.add(rightSide, BorderLayout.CENTER);

        btnBrowse.addActionListener(e ->
                rightCardLayout.show(rightSide, "BROWSE_VIEW")
        );
        btnRecommend.addActionListener(e ->
                rightCardLayout.show(rightSide, "RECOMMEND_VIEW")
        );
        btnLogout.addActionListener(e -> {
            mainPage.loggedInUserIndex = -1;
            mainPage.changeScreen("LOGIN_SCREEN");
        });
        btnQuit.addActionListener(e -> System.exit(0));
    }

    public void updateName(String name) {
        lblWelcome.setText("Welcome, " + name + "!");
    }

    private void submitRating() {
        if (selectedIdx == -1) {
            JOptionPane.showMessageDialog(this, "Please select a book first.");
            return;
        }

        int ratingChosen = (Integer) ratingBox.getSelectedItem();
        String loggedInUser = mainPage.customerNames.get(mainPage.loggedInUserIndex);

        try {
            Storage storage = new Storage();
            storage.addNewRating(loggedInUser, String.valueOf(ratingChosen), selectedIdx);

            if (mainPage.loggedInUserIndex < mainPage.ratingsGrid.size()) {
                ArrayList<Integer> userRatings = mainPage.ratingsGrid.get(mainPage.loggedInUserIndex);
                if (selectedIdx < userRatings.size()) {
                    userRatings.set(selectedIdx, ratingChosen);
                }
            }

            double sum = 0.0;
            int count = 0;
            for (ArrayList<Integer> userR : mainPage.ratingsGrid) {
                if (selectedIdx < userR.size()) {
                    int r = userR.get(selectedIdx);
                    if (r != 0) {
                        sum += r;
                        count++;
                    }
                }
            }
            double newAvg = 0.0;
            if (count > 0) {
                newAvg = sum / count;
            }
            if (selectedIdx >= 0 && selectedIdx < mainPage.masterBookList.size()) {
                mainPage.masterBookList.get(selectedIdx).setAverageRating(newAvg);
            }

            refreshBooksDisplay();
            try {
                rightSide.remove(1);
                rightSide.add(createRecom(), "RECOMMEND_VIEW");
                rightSide.revalidate();
                rightSide.repaint();
            } catch (Exception ex) {
                // ignore
            }
            selectedIdx = -1;
            ratingBox.setSelectedItem(0);
            ratingBox.setEnabled(false);
            btnSubmitRat.setEnabled(false);
            lblSelected.setText("Rating submitted! Click on another book to rate it.");

            javax.swing.Timer timer = new javax.swing.Timer(2000, e ->
                    lblSelected.setText("Click on any book above to select and rate it.")
            );
            timer.setRepeats(false);
            timer.start();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving rating: " + e.getMessage());
        }
    }

    public void refreshBooksDisplay() {
        bookShelfContainer.removeAll();
        ArrayList<Book> books = mainPage.masterBookList;

        for (int bookIdx = 0; bookIdx < books.size(); bookIdx++) {
            double sum = 0.0;
            int count = 0;
            for (ArrayList<Integer> userRatings : mainPage.ratingsGrid) {
                if (bookIdx < userRatings.size()) {
                    int rating = userRatings.get(bookIdx);
                    if (rating != 0) {
                        sum += rating;
                        count++;
                    }
                }
            }
            double actualAvg = (count > 0) ? (sum / count) : 0.0;
            books.get(bookIdx).setAverageRating(actualAvg);
        }

        for (int i = 0; i < books.size(); i++) {
            Book currentBook = books.get(i);
            JPanel bookCard = createBookCard(
                    currentBook.getTitle(),
                    String.format("%.1f", currentBook.getAverageRating()),
                    currentBook.getUrl(),
                    i
            );
            bookShelfContainer.add(bookCard);
            if (i < books.size() - 1) {
                bookShelfContainer.add(Box.createHorizontalStrut(20)); // Increased card spacing (15 -> 20)
            }
        }
        bookShelfContainer.revalidate();
        bookShelfContainer.repaint();
    }

    public JPanel createBrowse() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(255, 247, 159));

        JPanel shelfPanel = new JPanel(new BorderLayout());
        shelfPanel.setBackground(new Color(255, 200, 231));
        shelfPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY), null, 0, 0, null, Color.WHITE));

        btnLArrow = new JButton("<");
        btnRArrow = new JButton(">");

        // Scaled arrow fonts up cleanly without changing layout bounds
        btnLArrow.setFont(new Font("SansSerif", Font.BOLD, 18));
        btnRArrow.setFont(new Font("SansSerif", Font.BOLD, 18));

        bookShelfContainer = new JPanel();
        bookShelfContainer.setLayout(new BoxLayout(bookShelfContainer, BoxLayout.X_AXIS));
        bookShelfContainer.setBackground(new Color(255, 248, 198));

        scrollPane = new JScrollPane(bookShelfContainer);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(null);

        shelfPanel.add(btnLArrow, BorderLayout.WEST);
        shelfPanel.add(scrollPane, BorderLayout.CENTER);
        shelfPanel.add(btnRArrow, BorderLayout.EAST);

        panel.add(shelfPanel, BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new GridBagLayout());
        actionPanel.setBackground(new Color(143, 0, 85));
        actionPanel.setPreferredSize(new Dimension(680, 220)); // Increased container height (180 -> 220)

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        lblSelected = new JLabel("Click on any book above to select and rate it.", SwingConstants.CENTER);
        lblSelected.setFont(new Font("SansSerif", Font.ITALIC, 18)); // Increased font size (15 -> 18)
        lblSelected.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        actionPanel.add(lblSelected, gbc);

        Integer[] ratingsRange = {-5, -4, -3, -2, -1, 0, 1, 2, 3, 4, 5};
        ratingBox = new JComboBox<>(ratingsRange);
        ratingBox.setFont(new Font("SansSerif", Font.PLAIN, 16)); // Scaled font selection box
        ratingBox.setSelectedItem(0);
        ratingBox.setEnabled(false);
        gbc.gridy = 1; gbc.gridwidth = 1; gbc.gridx = 0;
        actionPanel.add(ratingBox, gbc);

        btnSubmitRat = new JButton("Submit Rating");
        btnSubmitRat.setFont(new Font("SansSerif", Font.BOLD, 16)); // Scaled input button text
        btnSubmitRat.setBackground(new Color(255, 255, 255));
        btnSubmitRat.setForeground(new Color(143, 0, 85));
        btnSubmitRat.setEnabled(false);
        gbc.gridx = 1;
        actionPanel.add(btnSubmitRat, gbc);

        panel.add(actionPanel, BorderLayout.SOUTH);

        // Updated scrolling ticks from 160 to 210 to match the new wider card dimension mappings
        btnRArrow.addActionListener(e -> {
            JScrollBar bar = scrollPane.getHorizontalScrollBar();
            bar.setValue(bar.getValue() + 210);
        });
        btnLArrow.addActionListener(e -> {
            JScrollBar bar = scrollPane.getHorizontalScrollBar();
            bar.setValue(bar.getValue() - 210);
        });

        btnSubmitRat.addActionListener(e -> submitRating());

        return panel;
    }

    private JPanel createBookCard(String title, String averageRating, String url, final int bookIndex) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(new Color(143, 0, 85));
        card.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        card.setPreferredSize(new Dimension(190, 280)); // Scaled up card size (140x210 -> 190x280)

        JLabel lblImg = new JLabel("Loading..", SwingConstants.CENTER);
        lblImg.setPreferredSize(new Dimension(160, 180)); // Scaled up wrapper template dimensions (120x130 -> 160x180)
        lblImg.setMaximumSize(new Dimension(160, 180));
        lblImg.setBorder(BorderFactory.createLineBorder(Color.WHITE));
        lblImg.setForeground(new Color(255, 240, 240));
        lblImg.setAlignmentX(Component.CENTER_ALIGNMENT);

        new Thread(() -> {
            // Updated image scaler query to request the clean 160x180 scaled footprint dimensions
            ImageIcon cover = getImage(url, 172, 180);

            if(cover != null) {
                lblImg.setIcon(cover);
            } else{
                lblImg.setText("No image");
                lblImg.setFont(new Font("SansSerif", Font.ITALIC, 14));
                lblImg.setForeground(Color.WHITE);
            }
        }).start();

        card.add(lblImg);
        card.add(Box.createVerticalStrut(8));

        // Adjusted short title calculation rule threshold to support wider text spacing
        String shortTitle = title.length() > 20 ? title.substring(0, 17) + "..." : title;
        JLabel titleLabel = new JLabel(shortTitle, SwingConstants.CENTER);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 14)); // Increased font size (11 -> 14)
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setToolTipText(title);
        card.add(titleLabel);

        JLabel lblRating = new JLabel("⭐ Avg: " + averageRating, SwingConstants.CENTER);
        lblRating.setForeground(new Color(250, 204, 21));
        lblRating.setFont(new Font("SansSerif", Font.BOLD, 14)); // Increased font size (11 -> 14)
        lblRating.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(lblRating);

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                selectedIdx = bookIndex;
                lblSelected.setText("Selected Book: " + title);
                lblSelected.setFont(new Font("SansSerif", Font.BOLD, 18)); // Increased display text scale
                lblSelected.setForeground(Color.WHITE);
                ratingBox.setEnabled(true);
                btnSubmitRat.setEnabled(true);
            }
        });

        return card;
    }

    private JPanel createRecom() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(223, 241, 255));

        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(143, 0, 85));
        JLabel title = new JLabel("Top Rated Books Recommendations", SwingConstants.CENTER);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 22)); // Increased font size (18 -> 22)
        titlePanel.add(title);
        panel.add(titlePanel, BorderLayout.NORTH);

        JPanel booksPanel = new JPanel(new GridLayout(5, 1, 15, 15)); // Increased vertical element spacing
        booksPanel.setBackground(new Color(255, 248, 198));
        booksPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        try {
            FilesReader reader = new FilesReader();
            BookSorter sorter = new BookSorter(reader.books, reader.ratings);

            for (int i = 0; i < Math.min(5, sorter.topBooksAndRatings.length); i++) {
                String bookKey = sorter.topBooksAndRatings[i][0];
                String rating = sorter.topBooksAndRatings[i][1];

                String displayTitle = bookKey;
                String url = "";

                if(bookKey != null && bookKey.contains(",")){
                    String[] parts = bookKey.split(",");
                    if(parts.length >= 2){
                        displayTitle = parts[1].trim();
                    }
                }

                for (Book book : mainPage.masterBookList) {
                    if (book.getTitle().equals(displayTitle)) {
                        url = book.getUrl();
                        break;
                    }
                }

                JPanel bookItem = createRecommendedBookItem(displayTitle, rating, url);
                booksPanel.add(bookItem);
            }
        } catch (IOException e) {
            JLabel errorLabel = new JLabel("Error loading recommendations: " + e.getMessage());
            errorLabel.setForeground(Color.RED);
            booksPanel.add(errorLabel);
        }

        JScrollPane recommendationsScroll = new JScrollPane(booksPanel);
        recommendationsScroll.setBackground(new Color(223, 241, 255));
        recommendationsScroll.setBorder(null);
        panel.add(recommendationsScroll, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createRecommendedBookItem(String title, String rating, String url) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(new Color(143, 0, 85));
        item.setBorder(BorderFactory.createLineBorder(new Color(255, 255, 255), 1));
        item.setPreferredSize(new Dimension(600, 110)); // Increased recommendation row item thickness (80 -> 110)

        // Add image on the left
        JLabel imgLabel = new JLabel("Loading...", SwingConstants.CENTER);
        imgLabel.setPreferredSize(new Dimension(80, 110)); // Scaled up thumbnail view window bounds (60x80 -> 80x110)
        imgLabel.setMaximumSize(new Dimension(80, 110));
        imgLabel.setOpaque(true);
        imgLabel.setBackground(new Color(143, 0, 85));

        new Thread(() -> {
            // Requested larger 80x110 pixel layout constraints inside image streaming parser thread
            ImageIcon cover = getImage(url, 80, 110);
            if (cover != null) {
                imgLabel.setIcon(cover);
                imgLabel.setText("");
            } else {
                imgLabel.setText("No Image");
                imgLabel.setFont(new Font("SansSerif", Font.ITALIC, 12));
                imgLabel.setForeground(Color.GRAY);
            }
        }).start();

        item.add(imgLabel, BorderLayout.WEST);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18)); // Increased font size (14 -> 18)
        lblTitle.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        item.add(lblTitle, BorderLayout.CENTER);

        try {
            double ratingValue = Double.parseDouble(rating);
            JLabel lblRating = new JLabel(String.format("⭐ %.1f", ratingValue), SwingConstants.CENTER);
            lblRating.setForeground(new Color(250, 204, 21));
            lblRating.setFont(new Font("SansSerif", Font.BOLD, 18)); // Increased font size (14 -> 18)
            lblRating.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
            item.add(lblRating, BorderLayout.EAST);
        } catch (NumberFormatException e) {
            JLabel lblRating = new JLabel("No rating", SwingConstants.CENTER);
            lblRating.setForeground(Color.GRAY);
            lblRating.setFont(new Font("SansSerif", Font.PLAIN, 14));
            item.add(lblRating, BorderLayout.EAST);
        }

        return item;
    }

    private ImageIcon getImage(String path, int width, int height) {
        if (path == null || path.isEmpty()) {
            return null;
        }
        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(java.net.URI.create(path))
                    .build();
            InputStream in = client.send(request, HttpResponse.BodyHandlers.ofInputStream()).body();
            BufferedImage img = ImageIO.read(in);

            if (img != null) {
                Image scaledImg = img.getScaledInstance(width, height, Image.SCALE_SMOOTH);
                return new ImageIcon(scaledImg);
            }
        } catch (Exception e) {
            System.err.println("Error downloading cover from: " + path + " -> " + e.getMessage());
        }
        return null;
    }
}