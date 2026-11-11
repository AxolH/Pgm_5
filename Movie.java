import java.io.*;
import java.util.*;

class Movie extends Media{
    private ArrayList<String> stars;

    public Movie(char type, String title, String name, int rate, String genre, int len, int year, ArrayList<String> stars){
        super(type, title, name, rate, genre, len, year);
        this.stars = stars;
    }

    public ArrayList<String> getStars() { return stars; }
    public void setStars(ArrayList<String> stars) { this.stars = stars; }

    @Override
    public String printMedia() {
        String starsNames = String.join(", ", stars);
        String out = String.format("%-37s%10d%10d     %-23s%7s     %-30s\n",title, yearReleased, rating, genre, type, starsNames);
        return out;
    }
}