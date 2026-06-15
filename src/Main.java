public class Main{
    public static void main(String[] args){
        new Gui();
        //TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
        try{
            //   new SuggestionGui();
            for (int i = 0; i < 55; i++){
                System.out.println(new BookSorter(new FilesReader().books, new FilesReader().ratings).topBooksAndRatings[i][1] + " " );

            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    } // end of the main method
}// end of the main class
