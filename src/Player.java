public class Player implements Comparable<Player> {
    private String name;
    private int wins;
    private int losses;
    private int score = 0;

    public Player(String name, int wins, int losses) {
        this.name = name;
        this.wins = wins;
        this.losses = losses;
    }

    public Player(String name) {
        this.name = name;
        this.wins = 0;
        this.losses = 0;
    }

    public void addWin() {
        this.wins += 1;
    }

    public void addLoss() {
        this.losses += 1;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public void addScore(int points) {
        this.score += points;
    }


    public String getName() {
        return this.name;
    }

    public int getWins() {
        return this.wins;
    }

    public int getLosses() {
        return this.losses;
    }

    public int getScore() {
        return this.score;
    }

    @Override
    public int compareTo(Player p) {
        //return <0 when this is less than p
        return this.score - p.getScore();
    }

}