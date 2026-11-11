class Song extends Media{
    boolean top40;

    public Song(char type, String title, String name, int rate, String genre, int len, int year, boolean top40){
        super(type, title, name, rate, genre, len, year);
        this.top40 = top40;
    }

    public boolean getTop40() { return top40; }
    public void setTop40(boolean top40) { this.top40 = top40; }

    @Override
    public String printMedia() {
        String top40str;
        if (top40)
            top40str = "Top 40 hit";
        else
            top40str = "Not top 40 hit";

        String out = String.format("%-37s%10d%10d     %-23s%7s     %-15s\n",title, yearReleased, rating, genre, type, top40str);
        return out;
    }
}