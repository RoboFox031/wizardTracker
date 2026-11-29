public class Player {
    private String name;
    private int wins;
    private int losses;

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

    public String getName() {
        return this.name;
    }

}