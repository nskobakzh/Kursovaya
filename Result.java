public class Result {
    public String userName;
    public String subject;
    public int score;
    public int total;
    public String date; // простой штамп времени

    public Result() {}

    public Result(String userName, String subject, int score, int total, String date) {
        this.userName = userName;
        this.subject = subject;
        this.score = score;
        this.total = total;
        this.date = date;
    }
}
