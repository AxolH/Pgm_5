import java.io.*;
import java.util.*;

public class MediaManager {

    /*
    PRE: Accepts error and input file paths and empty Media ArrayList from main.
    POST: Runs through the files to confirm each line has the correct information
          to be added to the media library. Uses try-catch to validate all fields.
    */
    public static void readDataFile(String inputPath, String errorPath, ArrayList<Media> library) {
        try (BufferedReader reader = new BufferedReader(new FileReader(inputPath));
             BufferedWriter errorWriter = new BufferedWriter(new FileWriter(errorPath))) {

            String line;

            while ((line = reader.readLine()) != null) {
                if (line.trim().equals("Q")) 
                    break;
                //set up the fields for the media
                String[] tokens = line.split(",");
                
                // Using try-catch to make sure all the fields are valid to be used
                try {
                    // catching if there's enough info provided
                    if (tokens.length < 7) throw new IllegalArgumentException();
                    else{
                        
                        char type = tokens[0].charAt(0);
                        // catching that the type is valid
                        if (type != 'M' && type != 'B' && type != 'S') throw new IllegalArgumentException();

                        String title = tokens[1];
                        String author = tokens[2];
                        int rating = Integer.parseInt(tokens[3]);
                        // catching if the rating is valid
                        if (rating < 1 || rating > 10) throw new IllegalArgumentException("error in the rating");

                        String genre = tokens[4];
                        int length = Integer.parseInt(tokens[5]);
                        // catching if the length is valid
                        if (length < 1) throw new IllegalArgumentException("error in the length");

                        int yearReleased = Integer.parseInt(tokens[6]);
                        // catching if the year is valid
                        if (yearReleased < 1920 || yearReleased > 2024) throw new IllegalArgumentException("error in year");
                        //All of the above are necessary components for all media types.


                        if (type == 'M'){
                            ArrayList<String> stars = new ArrayList<>();
                            //Adding the remaining tokens as stars for the movie
                            for (int i = 7; i < tokens.length; i++){
                                stars.add(tokens[i]);
                            }

                            Media i = new Movie(type, title, author, rating, genre, length, yearReleased, stars);
                            library.add(i);
                        } else if (type == 'S'){
                            //Automatically throws an error if token 7 is not a valid integer
                            int top40Num = Integer.parseInt(tokens[7]); 
                            boolean top40;

                            //Throwing if token 7 is not 0 or 1
                            if (top40Num != 1 && top40Num != 0) throw new IllegalArgumentException("error in top 40 T/F");
                            //Setting the top40 boolean based on the token 7 value
                            if (top40Num == 1)
                                top40 = true;
                            else
                                top40 = false;

                            Media i = new Song(type, title, author, rating, genre, length, yearReleased, top40);
                            library.add(i);
                        } else if (type == 'B'){
                            int NYTweeks = Integer.parseInt(tokens[7]); //Auto throws error if token 7 is not a valid integer
                            Media i = new Book(type, title, author, rating, genre, length, yearReleased, NYTweeks);
                            library.add(i);
                        }
                
                    }
                } catch (NumberFormatException e) {
                    errorWriter.write("\nERROR: " + line + "\nPrevious record has an " + e + " error\n");
                } catch (Exception e){
                    errorWriter.write("\nERROR: " + line + "\nPrevious record has an " + e.getMessage() + "\n");
                }
            }

        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
        }
    }

    /*
    PRE: Accepts report PrintWriter, full Media ArrayList, the given command,
         and the wanted genre/rate from main.
    POST: Checks if a wanted rate or genre is to be applied to the search.
          Prints the chosen media list based off of the given commands.
    */
    public static void printMedia(PrintWriter report, ArrayList<Media> library, String command, String genre, int rate){
        char wantedType = command.charAt(0);
        String wantedGenre = genre;
        int wantedRating = rate;
        boolean genreSearch = true;
        boolean ratingSearch = true;
        boolean criteriaFound = false;
        String typeStr;

        //Used to check if the genre or rating given was an actual value or not
        if (wantedGenre.equals("null"))
            genreSearch = false;
        if (wantedRating == -1)
            ratingSearch = false;


        //Basic printing for each media list type
        report.println("\n\n\n+++++++++++++++++++++++++++++++++++++++++++++++++++++++++");
        if (command.equals("M")){
            typeStr = "movie";
            report.println("    YOUR MOVIE LIST");
            report.println(String.format("        %-29s%10s%10s      %-23s%7s     %-15s", "TITLE", "YEAR", "RATING", "GENRE", "TYPE", "STARS"));
        }
        else if (command.equals("B")){
            typeStr = "book";
            report.println("    YOUR BOOK LIST");
            report.println(String.format("        %-29s%10s%10s      %-23s%7s     %-15s", "TITLE", "YEAR", "RATING", "GENRE", "TYPE", "NYT LIST"));
        }
        else if (command.equals("S")) {
            typeStr = "song";
            report.println("    YOUR SONG LIST");
            report.println(String.format("        %-29s%10s%10s      %-23s%7s     %-15s", "TITLE", "YEAR", "RATING", "GENRE", "TYPE", "TOP 40"));
        }
        else{ 
            typeStr = "media";
            report.println("    YOUR MEDIA LIST");
            report.println(String.format("        %-29s%10s%10s      %-23s%7s", "TITLE", "YEAR", "RATING", "GENRE", "TYPE"));
        }

        if (!genreSearch && !ratingSearch){ 
        // if block for if the search doesn't look for genre or rating
            switch (wantedType){
                case 'M':
                    for (Media m : library){
                        if (m instanceof Movie)
                            report.print(m.printMedia());                        
                    }
                    break;

                case 'B':
                    for (Media m : library){
                        if (m instanceof Book)
                            report.print(m.printMedia());
                    }
                    break;

                case 'S':
                    for (Media m : library){
                        if (m instanceof Song)
                            report.print(m.printMedia());                        
                    }
                    break;

                case 'A':
                    for (Media m : library){
                        report.print(m.printMedia());
                    }
                    break;

            }

        } else if (ratingSearch){
        // else-if block for if the search wants a specific rating or higher
            switch (wantedType){
                case 'M':
                    for (Media m : library){
                        if (m instanceof Movie && m.getRating() >= wantedRating){
                            criteriaFound = true; //Variable for future use to indicate if any media met the criteria
                            report.print(m.printMedia());
                        }
                    }
                    break;

                case 'B':
                    for (Media m : library){
                        if (m instanceof Book && m.getRating() >= wantedRating){
                            criteriaFound = true; //Same as before, indicates if any media met the criteria
                            report.print(m.printMedia());
                        }
                    }
                    break;

                case 'S':
                    for (Media m : library){
                        if (m instanceof Song && m.getRating() >= wantedRating){
                            criteriaFound = true; //Same as before
                            report.print(m.printMedia());
                        }
                    }
                    break;

                case 'A':
                    for (Media m : library){
                        if (m.getRating() >= wantedRating){
                            criteriaFound = true;
                            report.print(m.printMedia());
                        }
                    }
                    break;

            }

        } else if (genreSearch){
        // else-if block for if the search wants a specific genre

            switch (wantedType){
                case 'M':
                    for (Media m : library){
                        if (m instanceof Movie && m.getGenre().equals(wantedGenre)){
                            criteriaFound = true;
                            report.print(m.printMedia());
                        }
                    }
                    break;

                case 'B':
                    for (Media m : library){
                        if (m instanceof Book && m.getGenre().equals(wantedGenre)){
                            criteriaFound = true;
                            report.print(m.printMedia());
                        }
                    }
                    break;

                case 'S':
                    for (Media m : library){
                        if (m instanceof Song && m.getGenre().equals(wantedGenre)){
                            criteriaFound = true;
                            report.print(m.printMedia());
                        }
                    }
                    break;

                case 'A':
                    for (Media m : library){
                        if (m.getGenre().equals(wantedGenre)){
                            criteriaFound = true;
                            report.print(m.printMedia());
                        }
                    }
                    break;

            }
        }

        // Used to check if any of the searches found what was being looked for.
        // If not, this runs and prints what given search criteria couldn't be found to the report file
        if (!criteriaFound){
            if (genreSearch)
                report.print("No " + typeStr + " meets this criteria: " + genre);
            else if (ratingSearch)
                report.print("No " + typeStr + " has this rating: " + rate);
        }
    }
    
    /*
    PRE: Accepts string array, error path, and Media ArrayList from main.
    POST: Adds new entries to Media ArrayList library. Throws and catches
          invalid information and writes them to the error file. Formatted
          basically identically to readDataFile. Returns either a
          confirmation string if everything worked or a null string if it failed.
    */
    public static String addNewContent(String[] tokens, String errorPath, ArrayList<Media> library){
        try (BufferedWriter errorWriter = new BufferedWriter(new FileWriter(errorPath, true))){
            try{
                char type = tokens[1].charAt(0);
                if (type != 'M' && type != 'B' && type != 'S') throw new IllegalArgumentException();
        
                String title = tokens[2];
                String author = tokens[3];                    
                int rating = Integer.parseInt(tokens[4]);
                if (rating < 1 || rating > 10) throw new IllegalArgumentException("rating: " + rating);

                String genre = tokens[5];
                int length = Integer.parseInt(tokens[6]);
                if (length < 1) throw new IllegalArgumentException("the length: " + length);

                int yearReleased = Integer.parseInt(tokens[7]);
                if (yearReleased < 1920 || yearReleased > 2024) throw new IllegalArgumentException("the year: " + yearReleased);

                //Does the same thing as readDataFile for determining the type of media and handling its specific fields
                if (type == 'M'){
                    ArrayList<String> stars = new ArrayList<>();
                    for (int i = 8; i < tokens.length; i++){
                        stars.add(tokens[i]);
                    }

                    Media i = new Movie(type, title, author, rating, genre, length, yearReleased, stars);
                    library.add(i);
                } else if (type == 'S'){
                    int top40Num = Integer.parseInt(tokens[8]);
                    boolean top40;

                    if (top40Num != 1 && top40Num != 0) throw new NumberFormatException(); //Same error handling as in readDataFile
                    if (top40Num == 1)
                        top40 = true;
                    else
                        top40 = false;
                    Media i = new Song(type, title, author, rating, genre, length, yearReleased, top40);
                    library.add(i);
                } else if (type == 'B'){
                    int NYTweeks = Integer.parseInt(tokens[8]);
                    Media i = new Book(type, title, author, rating, genre, length, yearReleased, NYTweeks);
                    library.add(i);
                }

                // Will return confirmation that everything worked if no exception thrown.
                String confirmed = "\n" + title + " was added to your list\n";

                return confirmed;
            } catch (NumberFormatException e) {
                errorWriter.write("\n" + tokens[2] + " contains an error in a numeric field\n");
            } catch (Exception e){
                errorWriter.write("\n" + tokens[2] + " contains an error in " + e.getMessage() + "\n");
            }

        } catch (IOException e){
            System.err.println("Error reading file: " + e.getMessage());
        }
        //Will return null as a way to say an exception was found and adding the new media content failed.
        return "null";
    }

    /* 
    PRE: Accepts report file path, Media ArrayList from main, a command character, and a search term.
    POST: Finds media based on the command and search term, and prints the results to the report file.
    */
    public static void findMedia(PrintWriter report, ArrayList<Media> library, String command, String search){
        char com = command.charAt(0);

        report.println("\n\n\n+++++++++++++++++++++++++++++++++++++++++++++++++++++++++");
        switch (com){
            case 'K': //Keyword/Author search
                report.println("MEDIA WITH KEYNAME: " + search);
                report.println(String.format("    %-33s%10s%10s      %-23s%7s", "TITLE", "YEAR", "RATING", "GENRE", "TYPE"));
                for (Media m : library){
                    if (m.getAuthor().equals(search)){
                        report.print(m.printMedia());
                    }
                }
                break;
            case 'L': //List stars in a movie
                report.println("STARS IN THE MOVIE: " + search);
                for (Media m : library){
                    if (m instanceof Movie){
                        if (m.getTitle().equals(search)){
                            ArrayList<String> starsList = ((Movie) m).getStars();
                            String stars = String.join(", ", starsList);
                            report.println(stars);
                        }
                    }
                }
                break;
            case 'F': //Find movies starring a specific actor
                report.println("MOVIES STARRING: " + search);
                report.println(String.format("    %-33s%10s%10s      %-23s%7s", "TITLE", "YEAR", "RATING", "GENRE", "TYPE"));
                for (Media m : library){
                    if (m instanceof Movie){
                        ArrayList<String> starsList = ((Movie) m).getStars();
                        if (starsList.contains(search)){
                            report.print(m.printMedia());
                        }
                    }
                }
                break;
        }

    }

    /*
    PRE: Accepts report file path and Media ArrayList from main.
    POST: Counts the totals of each media type and then prints it to the
          report file.
    */
    public static void printTotals(PrintWriter report, ArrayList<Media> library){
        // Resetting numbers to avoid adding entries previously accounted for.
        Media.mediaCounts[0] = 0;
        Media.mediaCounts[1] = 0;
        Media.mediaCounts[2] = 0;

        // For loop to track the total number of each type.
        for (Media m : library){
            if (m instanceof Movie)      //Movies
                Media.mediaCounts[0]++;
            else if (m instanceof Book) //Books
                Media.mediaCounts[1]++;
            else                         //Songs
                Media.mediaCounts[2]++;
        }

        int movies = Media.mediaCounts[0];
        int books = Media.mediaCounts[1];
        int songs = Media.mediaCounts[2];
        int total = movies + books + songs;

        report.println("\n\nYOUR MEDIA LIBRARY");
        report.println("Movies: " + movies);
        report.println("Books: " + books);
        report.println("Songs: " + songs); 
        report.println("TOTAL: " + total);      
    }
}