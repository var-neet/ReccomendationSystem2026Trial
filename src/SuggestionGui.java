import java.io.IOException;
import java.util.*;

public class SuggestionGui  {

    public SuggestionGui() throws IOException {
        Scanner scn = new Scanner(System.in);

        ArrayList<String> users = new FilesReader().users;

        System.out.println("Do you have an account with us? ( Answer with Y/N)");
        String logAns = scn.next();

        if (logAns.equals("Y")){
            login(scn, users);
        } else if (logAns.equals("N")) {
            newUser(scn, users);
        } else {
            System.out.println("Answer is not valid, try again later.");
        }

    }

    public void login(Scanner scn, ArrayList<String> users){
        System.out.println("What is your username? ");
        String inputName = scn.next();
        int userIsIn = 0;
        for (int i = 0; i < users.size(); i++){
            if (inputName.equals(users.get(i)) ){
                System.out.println("Welcome back, " + inputName);
                userIsIn = 1;
                showTop5Books(0, inputName, scn);
            } else if (i == users.size() - 1) {
                if (userIsIn == 0){
                    System.out.println("Sorry, " + inputName + " is not a user in our database. Please input an actual user.");
                    login(scn, users);
                }
            }
        }
    }

    public void newUser(Scanner scn, ArrayList<String> users) throws IOException{
        System.out.println("What do you want your username to be? ");
        String inputName = scn.next();
        int userIsIn = 0;
        for (int i = 0; i < users.size(); i++){
            if (inputName.equals(users.get(i)) ){
                System.out.println("Sorry, " + inputName + " is already a username, try something else.");
                newUser(scn, users);

                userIsIn = 1;
            } else if (i == users.size() - 1) {
                if (userIsIn == 0){
                    System.out.println("Welcome to our website, " + inputName + ".");
                    new Storage().addNewUser(inputName);
                    showTop5Books(0, inputName, scn);
                }
            }
        }

    }

    public void showTop5Books(int page, String url, Scanner scn) {

        try{
            ArrayList<String> books = new FilesReader().books;
            System.out.println("Top rated books! enter '>' to see more books or '<' to see the previous books!");
            System.out.println("Enter the books number to rate it!");
            for (int i = page; i < page +5; i++){
                System.out.println((i + 1) + ". " + books.get(i) + "'s rating is " + new BookSorter(new FilesReader().books, new FilesReader().ratings).booksAndRatings[i][1]);
            }

            String answer = scn.next();
            if (answer.equals(">")){
                showTop5Books(page + 5, url, scn);
            } else if (answer.equals("<") && page != 0) {
                showTop5Books(page - 5, url, scn);
            }else if (answer.equals(String.valueOf(page + 1)) ) {
                System.out.println("What rating do you want? (-5 to 5)");
                String rating = scn.next();
                if (Integer.parseInt(rating) > 5 || Integer.parseInt(rating) < -5){
                    System.out.println("INVALID RATING");
                    showTop5Books(page , url, scn);
                }else {
                    new Storage().addNewRating(url, rating, page);
                    System.out.println("Thank you for rating! ");
                    showTop5Books(page , url, scn);
                }
            }else if (answer.equals(String.valueOf(page + 2)) ) {
                System.out.println("What rating do you want? (-5 to 5)");
                String rating = scn.next();
                if (Integer.parseInt(rating) > 5 || Integer.parseInt(rating) < -5){
                    System.out.println("INVALID RATING");
                    showTop5Books(page , url, scn);
                }else {
                    new Storage().addNewRating(url, rating, page + 1);
                    System.out.println("Thank you for rating! ");
                    showTop5Books(page , url, scn);
                }
            }else if (answer.equals(String.valueOf(page + 3)) ) {
                System.out.println("What rating do you want? (-5 to 5)");
                String rating = scn.next();
                if (Integer.parseInt(rating) > 5 || Integer.parseInt(rating) < -5){
                    System.out.println("INVALID RATING");
                    showTop5Books(page , url, scn);
                }else {
                    new Storage().addNewRating(url, rating, page + 2);
                    System.out.println("Thank you for rating! ");
                    showTop5Books(page , url, scn);
                }
            }else if (answer.equals(String.valueOf(page + 4)) ) {
                System.out.println("What rating do you want? (-5 to 5)");
                String rating = scn.next();
                if (Integer.parseInt(rating) > 5 || Integer.parseInt(rating) < -5){
                    System.out.println("INVALID RATING");
                    showTop5Books(page , url, scn);
                }else {
                    new Storage().addNewRating(url, rating, page + 3);
                    System.out.println("Thank you for rating! ");
                    showTop5Books(page , url, scn);
                }
            }else if (answer.equals(String.valueOf(page + 5)) ) {
                System.out.println("What rating do you want? (-5 to 5)");
                String rating = scn.next();
                if (Integer.parseInt(rating) > 5 || Integer.parseInt(rating) < -5){
                    System.out.println("INVALID RATING");
                    showTop5Books(page , url, scn);
                }else {
                    new Storage().addNewRating(url, rating, page + 4);
                    System.out.println("Thank you for rating! ");
                    showTop5Books(page , url, scn);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}// end of the SuggestionGui class