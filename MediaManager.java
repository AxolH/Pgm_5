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

                        // If everything is good, add it to the library ArrayList
                        Media i = new Media(type, title, author, rating, genre, length, yearReleased);
                        library.add(i);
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


        //Begin of base information for printing
        //This if-else block is purely to decide which list is being printed
        report.println("\n\n\n++++++++++++++++++++++++++++++++++++++++++++++++++++");
        if (command.equals("M")){
            typeStr = "movie";
            report.println("    YOUR MOVIE LIST");
        }
        else if (command.equals("B")){
            typeStr = "book";
            report.println("    YOUR BOOK LIST");
        }
        else if (command.equals("S")) {
            typeStr = "song";
            report.println("    YOUR SONG LIST");
        }
        else{ 
            typeStr = "media";
            report.println("    YOUR MEDIA LIST");
        }
        report.println(String.format("%-37s%10s%10s      %-23s%7s%n", "TITLE", "YEAR", "RATING", "GENRE", "TYPE"));
        //End of base information for printing

        if (!genreSearch && !ratingSearch){ 
        // if block for if the search doesn't look for genre or rating
            for (Media i : library){
                if (command.equals("A") || i.getType() == wantedType)
                    report.print(i.printMedia());
            }
        } else if (ratingSearch){
        // else-if block for if the search wants a specific rating or higher
            for (Media i : library){
                if ((command.equals("A") || i.getType() == wantedType) && i.getRating() >= wantedRating){
                    criteriaFound = true;
                    report.print(i.printMedia());
                }
            }
        } else if (genreSearch){
        // else-if block for if the search wants a specific genre
            for (Media i : library){
                if ((command.equals("A") || i.getType() == wantedType) && i.getGenre().equals(wantedGenre)){
                    criteriaFound = true;
                    report.print(i.printMedia());
                }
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

                Media i = new Media(type, title, author, rating, genre, length, yearReleased);
                library.add(i);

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
        for (Media i : library){
            if (i.getType() == 'M')      //Movies
                Media.mediaCounts[0]++;
            else if (i.getType() == 'B') //Books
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