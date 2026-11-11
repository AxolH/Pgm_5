import java.io.*;
import java.util.*;

public class Main{

    public static void main(String args[]) {

        System.out.println("Welcome to Media Library");

        //Creating variables for media library and file paths.
        ArrayList<Media> library = new ArrayList<>();
        String inputFile  = "mediaList.txt";
        String commandFile = "mediaCommands.txt";
        String errorFile  = "error.txt";
        String reportFile = "report.txt";
        
        //Adding all the media to the library ArrayList
        MediaManager.readDataFile(inputFile, errorFile, library);
        System.out.println("Starting");
        
        try (BufferedReader commands = new BufferedReader(new FileReader(commandFile));
                PrintWriter report = new PrintWriter(new FileWriter(reportFile));
                BufferedWriter errorWriter = new BufferedWriter(new FileWriter(errorFile, true))){
            
                String commandLine;
            
                //While loop to run through each line of commands
                while ((commandLine = commands.readLine()) != null) {
                    String[] tokens = commandLine.split(",", -1);
                    String command = tokens[0].trim();
                    String wantedTypes = "ABMSTNQ"; //keeping track of the acceptable letter commands.
                   
                    try{
                        if (!wantedTypes.contains(command)){ //catching the invalid commands.
                            throw new IllegalArgumentException("Invalid command: " + command);
                        }
                    } catch (Exception e){
                        errorWriter.write("\n" + e.getMessage() + "\n");
                        continue;
                    }

                    if (command.equals("Q")) //Finding end of file.
                        break;
                    else {
                        if (tokens.length == 1){ //Basic printing commands
                            if (command.equals("A") || command.equals("B") || command.equals("S") || command.equals("M"))
                                MediaManager.printMedia(report, library, command,"null", -1);
                            else if (command.equals("T"))
                                MediaManager.printTotals(report, library);
                            
                        } else if (tokens.length == 2){ //Command has rating or genre
                            //Initialize variables to later check if finding rate or genre.
                            boolean isInt; 
                            boolean isStr; 
                            int wantedRating;
                            String wantedGenre;   

                            try { //try block will run smoothly if the 2nd token is an integer.
                                Integer.parseInt(tokens[1]); //will give error if the 2nd token is a string.
                                isInt = true;
                                isStr = false;   
                            } catch (NumberFormatException e){ 
                                //catches the error and sets booleans to proper values for finding the genre instead of the rating.
                                isInt = false;
                                isStr = true;
                            }

                            if (isInt && !isStr){ //Rate Search
                                wantedRating = Integer.parseInt(tokens[1]);
                                try {
                                    //Checking for proper rating.
                                    if (wantedRating < 1 || wantedRating > 10) throw new IllegalArgumentException("\nError in the rating provided: " + wantedRating + "\n");
                                    //Will only run if no exception thrown.
                                    MediaManager.printMedia(report, library, command, "null", wantedRating);
                                } catch (Exception e) {
                                    //Writes the error to the error file.
                                    errorWriter.write(e.getMessage());
                                    errorWriter.flush();
                                }
                            }
                            else if (!isInt && isStr){ //Genre Search
                                wantedGenre = tokens[1];
                                MediaManager.printMedia(report, library, command, wantedGenre, -1);
                            }

                            continue;
                        } else if (tokens.length >= 8){ //Must be adding new content
                            String confirmed = MediaManager.addNewContent(tokens, errorFile, library);
                            
                            if (!confirmed.equals("null")){
                                //takes the returned string and checks adding the new content worked.
                                report.println(confirmed);
                                continue;
                            }
                        }
                    }
                }
        
                System.out.println("\nDone\nGoodbye!");

        
        } catch (IOException e) {
            System.err.println("Could not write report: " + e.getMessage());
        } catch (InputMismatchException e) {
            System.err.println("Could not write report: " + e.getMessage());
        } 

    }

}