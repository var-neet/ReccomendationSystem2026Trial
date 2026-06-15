import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

public class FilesReader  {
    // ArrayLists to store the books and ratings (outside so it can be used with the BookSorter method)
    ArrayList<String> books = new ArrayList<>();
    ArrayList<String> ratings = new ArrayList<>();
    ArrayList<String> users = new ArrayList<>();

    public FilesReader() throws IOException { // Main method that has all the variables needed for sorting files
        // BufferedReaders to read the books55 and ratings55 files, 2 just to count the number of lines of each file
        String booksPath = "src" + File.separator + "books55 (1) (1) (1)";
        String ratingsPath = "src" + File.separator + "ratings55V3 (2) (1)";
        
        BufferedReader bookLinesReader = new BufferedReader(new FileReader(booksPath));
        BufferedReader ratingLinesReader = new BufferedReader(new FileReader(ratingsPath));
        BufferedReader bookReader = new BufferedReader(new FileReader(booksPath));
        BufferedReader ratingReader = new BufferedReader(new FileReader(ratingsPath));

        // variables to store the counted lines of each file
        long bookLines = bookLinesReader.lines().count();
        long ratingLines = ratingLinesReader.lines().count();

        // calling the sortFiles method to sort the information within books55 and ratings55 into both of the ArrayLists
        sortFiles(bookReader, ratingReader, bookLines, ratingLines, books, ratings);

    } // end of FilesReader method

    public void sortFiles(BufferedReader bookNames, BufferedReader ratingsNames, long bookLines, long ratingLines, ArrayList<String> books, ArrayList<String> ratings)
            throws IOException{ // method for sorting the information from the books55 and ratings55 files into ArrayLists

        for (int i = 0; i < bookLines; i++){ // for loop to put the names of each book into a ArrayList
            books.add(bookNames.readLine()); // adds the current name of the book to the ArrayList
        }// end of for loop

        for (int i = 0; i < ratingLines; i++){ // for loop to put the ratings into a ArrayList
            int nameSpace = 0; // variable to see where the name of the user ends
            String currentRatingLine = ratingsNames.readLine(); // variable for storing the current line of the ratings55 file
            
            if (currentRatingLine == null || currentRatingLine.trim().isEmpty()) {
                continue; // Skip empty lines
            }
            
            // Find where the first space is (end of username)
            for(int j = 0; j < currentRatingLine.length(); j++){ 
                if (currentRatingLine.charAt(j) == ' '){ 
                    nameSpace = j + 1;
                    j = currentRatingLine.length() + 1; // Exit the loop
                    break;
                }
            }
            
            // If no space found or invalid format, skip this line
            if (nameSpace == 0 || nameSpace >= currentRatingLine.length()) {
                continue;
            }
            
            String username = currentRatingLine.substring(0, nameSpace - 1);
            String ratingsPart = currentRatingLine.substring(nameSpace);
            
            // Validate that the ratings part doesn't contain usernames
            // by checking if it only contains digits, spaces, and minus signs
            String trimmedRatings = ratingsPart.trim();
            if (!trimmedRatings.matches("[\\d\\s\\-]*")) {
                // This line contains invalid characters (likely usernames mixed in)
                // Extract only the valid ratings portion
                StringBuilder validRatings = new StringBuilder();
                String[] parts = ratingsPart.split("\\s+");
                for (String part : parts) {
                    if (part.matches("-?\\d+")) {
                        if (validRatings.length() > 0) validRatings.append(" ");
                        validRatings.append(part);
                    } else {
                        // Stop when we hit non-numeric data (username)
                        break;
                    }
                }
                if (validRatings.length() > 0) {
                    users.add(username);
                    ratings.add(validRatings.toString());
                }
            } else {
                users.add(username);
                ratings.add(trimmedRatings);
            }
        }// end of for loop to put the ratings into an ArrayList
    }// end of sortFiles class
}// end of FilesReader class