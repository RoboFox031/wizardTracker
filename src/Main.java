import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.io.FileReader;
import java.io.IOException;

public class Main {

    //prompts the user for a numerical choice and returns it
    private int getChoice(String message, int min, int max) {
        int choice = -1;
            while (choice == -1) {
                try {
                    choice = Integer.parseInt(IO.readln(message+"\n"));
                } catch (NumberFormatException e) {
                    IO.println("Enter a valid number");
                }
                if (choice > max || choice < min) {
                IO.println("Enter a valid option");
                choice = -1;
                }
            }
        return choice;
    }


    //converts the playerInfo file into an array list
    private ArrayList<Player> loadPlayers() {
        ArrayList<Player> loadedPlayers = new ArrayList<Player>();
        try (BufferedReader br = new BufferedReader(new FileReader("../playerInfo.txt"))) {
            String line = br.readLine();
            while (line != null) {
                String[] info = line.split(",");
                int wins = Integer.parseInt(info[1]);
                int losses = Integer.parseInt(info[2]);
                loadedPlayers.add(new Player(info[0], wins, losses));
                line = br.readLine();
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return loadedPlayers;
    }

    //checks if a player with the same name is in the playerInfo file and returns their index in the array list
    private int playerInFile(String name) {
        ArrayList<Player> players = loadPlayers();
        for(int i = 0; i < players.size(); i += 1) {
            if (players.get(i).getName().equals(name)) {
                return i;
            }
        }
        return -1;
    }

    //checks if a player in the array shares a name with the input name
    private boolean playerAlreadyAdded(Player[] addedPlayers, String name) {
        for (Player player : addedPlayers) {
            if (player != null && player.getName().equals(name)) {
                return true;
            }
        }
        return false;
    }

    //add 1 to the input and if it exeeds the max, loop it back to 0. Returns the new value
    private int addAndLoop(int input, int max) {
        input += 1;
        if (input >= max) {
            return 0;
        }
        return input;
    }

    //returns a sorted array with players sorted by their score. Index 0 is first place
    private Player[] sortPlayers(Player[] players) {
        Player[] playersRanked = players.clone();
        boolean sorted = false;
        while (sorted == false) {
            sorted = true;
            for (int i = 0; i < players.length - 1; i += 1) {
                if(playersRanked[i].compareTo(playersRanked[i+1]) < 0) {
                    Player tmp = playersRanked[i+1];
                    playersRanked[i + 1] = playersRanked[i];
                    playersRanked[i] = tmp;
                    sorted = false;
                }
            }
        }
        return playersRanked;
    }

    //plays one full game of wizard
    private void playGame() {
        //get player count
        int playerCount = 0;
        while (playerCount == 0) {
            try {
                playerCount = Integer.parseInt(IO.readln("Enter number of players\n"));
            } catch (NumberFormatException e) {
                IO.println("Enter a valid number");
            }
            if (playerCount < 3) {
                IO.println("You need at least 3 players to start");
                    playerCount = 0;
            }
        }
        //add players, either from file or completly new
        Player[] players = new Player[playerCount];
        for (int i = 0; i < playerCount; i += 1) {        
            int choice = getChoice("Would you like to:\n1 - Create a new player\n2 - Load an exsisting player",1, 2);
            switch (choice) {
                //create a player
                case 1 -> {
                    String name = "";                        
                    while (name.equals("")) {
                        name = IO.readln("Enter the player's name or BACK to go back\n");
                        if (name.equals("") || name == null || name.equals("null")) {
                            IO.println("Enter a valid name");
                            name = "";
                        } else if (playerInFile(name) != -1) {
                            IO.println("A player with that name is present in the playerInfo file");
                            name = "";
                        } else if (playerAlreadyAdded(players, name)) {
                            IO.println("A player with that name has already been added to the game");
                            name = "";
                        }
                    }
                    if (name.equals("BACK")) {
                        //effectivly nullfies this run of the for loop
                        i -= 1;
                        continue;
                    }
                    players[i] = new Player(name);
                    IO.println("Player" + (i + 1) + " has be added sucessfully as " + name);
                }
                //load player from file
                case 2 -> {
                    ArrayList<Player> playerChoices = loadPlayers();
                    boolean playerChosen = false;
                    while (playerChosen == false) {
                        String searchName = IO.readln("Enter the player's name\nor leave the field blank to view choices\nor enter BACK to go back\n");
                        if (searchName.equals("BACK")) {
                            playerChosen = true;
                        } else if (searchName.equals("")) {
                            IO.println("Player choices are:");
                            for (Player player : playerChoices) {
                                IO.println(player.getName());
                            }
                        } else {
                            int spotInList = playerInFile(searchName);
                            if (playerAlreadyAdded(players, searchName)) {
                                IO.println("A player with that name has already been added to the game");
                                searchName = "";
                            } else if (spotInList != -1) {
                                players[i] = playerChoices.get(spotInList);
                                IO.println("Player" + (i + 1) + " has be added sucessfully as " + searchName);
                                playerChosen = true;
                            } else {
                                IO.println("Name: " + searchName + " not found in playerInfo file");
                            }
                        }
                    }
                    //this only runs if the user goes back
                    if (players[i] == null) {
                        //effectivly nullfies this run of the for loop
                        i -= 1;
                        continue;
                    }
                }

            }
        }


        //figure out number of rounds
        final int roundCount = 60 / playerCount;
        //play rounds and track score
        int dealerIndex = 0;
        String[] playerNames = new String[playerCount];
        for (int i = 0; i < playerCount; i += 1) {
            playerNames[i] = players[i].getName();
        }
        for (int i = 1; i <= roundCount; i += 1) {
            int[] currentBids = new int[playerCount];
            IO.println("----- Round " + i + " Start! -----\n" + playerNames[dealerIndex] + " is the dealer.");
            int turnIndex = addAndLoop(dealerIndex, playerCount);
            //bidding phase
            int totalBid = 0;
            for (int j = 0; j < playerCount; j += 1) {
                IO.println(playerNames[turnIndex]+ " is bidding!");
                currentBids[turnIndex] = -1;
                while (currentBids[turnIndex] == -1){
                    currentBids[turnIndex] = getChoice("How many tricks do you think you'll win, " + playerNames[turnIndex] + "?",0, i);
                }
                totalBid += currentBids[turnIndex];
                turnIndex = addAndLoop(turnIndex, playerCount);
            }
            //give the players a message based on how much they bid compared to the maximum amount they could have bid
            if (i == totalBid) {
                IO.println("You bid the exact ammount");
            } else if (totalBid < i) {
                IO.println("You are playing " + (i - totalBid) + " bid(s) under. Play carefully!");
            } else if (totalBid > i) {
                IO.println("You are playing " + (totalBid - i) + " bid(s) over. That's a lot of confidence!");
            }
            //scoring phase
            for (int j = 0; j < playerCount; j += 1) {
                int amountBid = currentBids[turnIndex];
                IO.println(playerNames[turnIndex]+ " is scoring!");
                int tricksWon = -1;
                while (tricksWon == -1){
                    tricksWon = getChoice("How many tricks did you win, " + playerNames[turnIndex] + "?",0, i);
                }
                int points = 0;
                if (tricksWon == amountBid) {
                    points = 20 + (10 * tricksWon);
                } else {
                    points = -10 * Math.abs(tricksWon - amountBid);
                }
                players[turnIndex].addScore(points);
                turnIndex = addAndLoop(turnIndex, playerCount);
            }
            //report current score
            IO.println("The scores after Round " + i + ":");
            for(int j = 0; j < playerCount; j += 1) {
                IO.println(playerNames[j] + " has " + players[j].getScore() + " points.");
            }
            dealerIndex = addAndLoop(dealerIndex, playerCount);
        }


        //determine winner
        IO.println("----- Final Rankings -----");
        Player[] playersRanked = sortPlayers(players);
        for (int i = 0; i < playersRanked.length; i += 1) {
            IO.println(String.format("%d.  %s - %d points",i+1,playersRanked[i].getName(), playersRanked[i].getScore()));
        }


        //update player stats
        playersRanked[0].addWin();
        for (int i = 1; i < playersRanked.length; i += 1) {
            playersRanked[i].addLoss();
        }
        //read current and store current player info file
        ArrayList<String> playerInfo = new ArrayList<String>();
        try (BufferedReader br = new BufferedReader(new FileReader("../playerInfo.txt"))) {
            String line = br.readLine();
            while (line != null) {
                playerInfo.add(line);
                line = br.readLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        //update player info
        for (int i = 0; i < playerCount; i += 1) {
            Player currentPlayer = players[i];
            String infoString = String.format("%s,%d,%d",currentPlayer.getName(),currentPlayer.getWins(),currentPlayer.getLosses());
            int playerIndex = playerInFile(currentPlayer.getName());
            if (playerIndex != -1) {
                playerInfo.set(playerIndex, infoString);
            } else {
                playerInfo.add(infoString);
            }
        }
        
        
        //update player info file
        try (PrintWriter pw = new PrintWriter(new FileOutputStream("../playerInfo.txt"))) {
            for (int i = 0; i < playerInfo.size(); i += 1) {
                pw.print(playerInfo.get(i));
                if (i + 1 != playerInfo.size()) {
                    pw.println();
                }
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
    }

    //allows users to search for diffrent players and display's their stats
    private void viewStats() {
        ArrayList<Player> playerChoices = loadPlayers();
        while (true) {
            String searchName = IO.readln("Enter the player's name you'd like to see the stats for\nor leave the field blank to view choices\nor enter BACK to go back\n");
            if (searchName.equals("BACK")) {
                return;
            } else if (searchName.equals("")) {
                IO.println("Player choices are:");
                for (Player player : playerChoices) {
                    IO.println(player.getName());
                }
            } else {
                int spotInList = playerInFile(searchName);
                if (spotInList != -1) {
                    Player chosenPlayer = playerChoices.get(spotInList);
                    IO.println(String.format("%s - Wins: %d - Losses: %d", chosenPlayer.getName(), chosenPlayer.getWins(),chosenPlayer.getLosses()));
                } else {
                    IO.println("Name: " + searchName + " not found in playerInfo file");
                }
            }
        }

    }


    public void main() {

        IO.print("Welcome to Wizard Tracker!");
        while (true) {
            int choice = getChoice("Would you like to:\n1 - Start a new game\n2 - View Player Stats\n3 - Exit",1, 3);
            switch (choice) {
                case 1 -> playGame();
                case 2 -> viewStats();
                case 3 -> {
                    IO.println("Thanks for using Wizard Tracker!");
                    return;
                }
            }
        }
    }
}
