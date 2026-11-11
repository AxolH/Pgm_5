public class Media{

    protected char type;
    protected String title;
    protected String author;
    protected int rating;
    protected String genre;
    protected int length;
    protected int yearReleased;
    public static int[] mediaCounts = {0,0,0};

    //default constructor
    public Media(){
    this.type = ' ';
    this.title = " ";
    this.author = " ";
    this.rating = -1;
    this.genre = " ";
    this.length = -1;
    this.yearReleased = -1;
    }

    //overloaded constructor
    public Media(char type, String title, String name, int rate, String genre, int len, int year){
        this.type = type;
        this.title = title;
        this.author = name;
        this.rating = rate;
        this.genre = genre;
        this.length = len;
        this.yearReleased = year;
    }
 
    //getters (accessors)
    public char getType() { return type; }
    public String getTitle() { return title; }
    public String Author() { return author; }
    public int getRating() { return rating; }
    public String getGenre() { return genre; }
    public int getLength() { return length; }
    public int getYearReleased() { return yearReleased; }

    //setters (mutators)
    public void setType(char type) { this.type = type; }
    public void setTitle(String title) { this.title = title; }
    public void setAuthor(String name) { this.author = name; }
    public void setRating(int rate) { this.rating = rate; }
    public void setGenre(String genre) { this.genre = genre; }
    public void setLength(int len) { this.length = len; }
    public void setYearReleased(int year) { this.yearReleased = year; }

    public String printMedia() {
        String out = String.format("%-37s%10d%10d     %-23s%7s\n",title, yearReleased, rating, genre, type);
        return out;
    }
}