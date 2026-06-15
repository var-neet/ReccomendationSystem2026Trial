import java.io.*;
import java.util.ArrayList;

public class Storage {

    public int numberOfBooks = 0; //public variable for all the methods to use (goes through the main first to change it)
    public Storage() throws IOException {
        ArrayList<String> books = new FilesReader().books; //variable for the arraylist of books

        numberOfBooks = books.size(); //changes the public variable to accurately show the total number of books
    }

    // method fpr adding new users to the ratings55 file. takes in a variable for the username the new user wants
    public void addNewUser(String user) throws IOException{
        String ratingsPath = "src" + File.separator + "ratings55V3 (2) (1)";
        //BufferedWriter variable to write into the "ratings55" file
        BufferedWriter wrt = new BufferedWriter(new FileWriter(ratingsPath, true));
        wrt.newLine(); //makes a new line in the file
        wrt.write(user); //adds the new username to the file
        //for loop that adds a 0 for each book rating for the new user
        for (int i = 0; i < numberOfBooks; i++ ){
            wrt.write(" 0");
        }//end of for loop
        wrt.close(); // closes the writer so it actually writes it in the file
    }//end of the addNewUser method

    //method for adding a new rating for any book for any user. it takes in the users name, the rating they gave, and the number of the book they rated
    public void addNewRating(String username, String rating, int bookNumber) throws IOException{
        String ratingsPath = "src" + File.separator + "ratings55V3 (2) (1)";
        
        // Read ALL lines from the file
        ArrayList<String> allLines = new ArrayList<>();
        BufferedReader reader = new BufferedReader(new FileReader(ratingsPath));
        String line;
        while ((line = reader.readLine()) != null) {
            allLines.add(line);
        }
        reader.close(); // Close reader before writing
        
        // Find and update the user's rating line
        boolean userFound = false;
        for (int i = 0; i < allLines.size(); i++) {
            String currentLine = allLines.get(i);
            
            // Skip empty lines
            if (currentLine == null || currentLine.trim().isEmpty()) {
                continue;
            }
            
            // Extract username from the line (first word before space)
            int spaceIndex = currentLine.indexOf(' ');
            if (spaceIndex == -1) {
                continue; // Skip lines without a space (malformed)
            }
            
            String lineUsername = currentLine.substring(0, spaceIndex).trim();
            
            // Check if this is the user we're looking for
            if (lineUsername.equals(username)) {
                // Extract ratings from the line
                String ratingsString = currentLine.substring(spaceIndex + 1);
                String[] ratingsArray = ratingsString.split(" ");
                
                // Update the specific book rating
                if (bookNumber >= 0 && bookNumber < ratingsArray.length) {
                    ratingsArray[bookNumber] = rating;
                    
                    // Rebuild the line with updated rating
                    StringBuilder updatedLine = new StringBuilder(username);
                    for (String rat : ratingsArray) {
                        updatedLine.append(" ").append(rat);
                    }
                    
                    allLines.set(i, updatedLine.toString());
                    userFound = true;
                    break;
                }
            }
        }
        
        // Only write if user was found and updated
        if (userFound) {
            BufferedWriter writer = new BufferedWriter(new FileWriter(ratingsPath));
            for (int i = 0; i < allLines.size(); i++) {
                writer.write(allLines.get(i));
                if (i < allLines.size() - 1) {
                    writer.newLine();
                }
            }
            writer.close();
        } else {
            System.err.println("Warning: User '" + username + "' not found in ratings file");
        }
    }//end of the addNewRating method
}//end of the Storage class