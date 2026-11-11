class Book extends Media{
    int weeksNYT;

    public Book(char type, String title, String name, int rate, String genre, int len, int year, int weeks){
        super(type, title, name, rate, genre, len, year);
        this.weeksNYT = weeks;
    }

    public int getWeeks() { return weeksNYT; }
    public void setWeeks(int weeks) { this.weeksNYT = weeks; }

    @Override
    public String printMedia() {
        String out = String.format("%-37s%10d%10d     %-23s%7s        %-15s\n",title, yearReleased, rating, genre, type, weeksNYT);
        return out;
    }
}