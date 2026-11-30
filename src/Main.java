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
    private boolean playerAlreadyAdded(ArrayList<Player> addedPlayers, String name) {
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
    private Player[] sortPlayers(ArrayList<Player> players) {
        Player[] playersRanked = new Player[players.size()];
        for (int i = 0; i < players.size(); i += 1) {
            playersRanked[i] = players.get(i);
        }
        boolean sorted = false;
        while (sorted == false) {
            sorted = true;
            for (int i = 0; i < players.size() - 1; i += 1) {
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

    //prompts the player everything needed to add one player to the game, returns the player to be added
    private Player addPlayers(ArrayList<Player> currentPlayers) {
        while (true) {       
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
                        } else if (playerAlreadyAdded(currentPlayers, name)) {
                            IO.println("A player with that name has already been added to the game");
                            name = "";
                        }
                    }
                    if (name.equals("BACK")) {
                        break;
                    }
                    return new Player(name);
                }
                //load player from file
                case 2 -> {
                    ArrayList<Player> playerChoices = loadPlayers();
                    while (true) {
                        String searchName = IO.readln("Enter the player's name\nor leave the field blank to view choices\nor enter BACK to go back\n");
                        if (searchName.equals("BACK")) {
                            break;
                        } else if (searchName.equals("")) {
                            IO.println("Player choices are:");
                            for (Player player : playerChoices) {
                                IO.println(player.getName());
                            }
                        } else {
                            int spotInList = playerInFile(searchName);
                            if (playerAlreadyAdded(currentPlayers, searchName)) {
                                IO.println("A player with that name has already been added to the game");
                                searchName = "";
                            } else if (spotInList != -1) {
                                return playerChoices.get(spotInList);
                            } else {
                                IO.println("Name: " + searchName + " not found in playerInfo file");
                            }
                        }
                    }
                }

            }
        }
        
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
        ArrayList<Player> players = new ArrayList<Player>();
        for (int i = 0; i < playerCount; i += 1) { 
            players.add(addPlayers(players));
            IO.println("Player" + (i + 1) + " has be added sucessfully as " + players.get(i).getName());
        }


        //figure out number of rounds
        int roundCount = 60 / playerCount;
        //play rounds and track score
        int dealerIndex = 0;
        ArrayList<String> playerNames = new ArrayList<String>();
        for (int i = 0; i < playerCount; i += 1) {
            playerNames.add(players.get(i).getName());
        }
        for (int i = 1; i <= roundCount; i += 1) {
            int[] currentBids = new int[playerCount];
            IO.println("----- Round " + i + " Start! -----\n" + playerNames.get(dealerIndex) + " is the dealer.");
            int turnIndex = addAndLoop(dealerIndex, playerCount);
            //bidding phase
            int totalBid = 0;
            for (int j = 0; j < playerCount; j += 1) {
                IO.println(playerNames.get(turnIndex) + " is bidding!");
                currentBids[turnIndex] = -1;
                while (currentBids[turnIndex] == -1){
                    currentBids[turnIndex] = getChoice("How many tricks do you think you'll win, " + playerNames.get(turnIndex) + "?",0, i);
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
                IO.println(playerNames.get(turnIndex) + " is scoring!");
                int tricksWon = -1;
                while (tricksWon == -1){
                    tricksWon = getChoice("How many tricks did you win, " + playerNames.get(turnIndex) + "?",0, i);
                }
                int points = 0;
                if (tricksWon == amountBid) {
                    points = 20 + (10 * tricksWon);
                } else {
                    points = -10 * Math.abs(tricksWon - amountBid);
                }
                players.get(turnIndex).addScore(points);
                turnIndex = addAndLoop(turnIndex, playerCount);
            }
            //report current score
            IO.println("The scores after Round " + i + ":");
            for(int j = 0; j < playerCount; j += 1) {
                IO.println("- " + playerNames.get(j) + " has " + players.get(j).getScore() + " points.");
            }
            dealerIndex = addAndLoop(dealerIndex, playerCount);
            if (i + 1 <= roundCount){
                boolean validChoice = false;
                while (validChoice == false) {
                    int choice = getChoice("Would you like to:\n1 - Start next round\n2 - Add player\n3 - Remove player", 1, 3);
                    switch (choice) {
                        case 1 -> {
                            validChoice = true;
                            break;
                        }
                        //add player
                        case 2 -> {
                            //make sure there's enough cards to add a new player
                            if ((i + 1) * (playerCount + 1) > 60) {
                                IO.println("There's not enough cards to add a new player");
                                break;
                            }
                            //add the player
                            int newPlayerIndex = -1;
                            while (newPlayerIndex == -1){
                                String nextPlayer = IO.readln("Who will go after the new player?\n");
                                newPlayerIndex = playerNames.indexOf(nextPlayer);
                                if (newPlayerIndex == -1) {
                                    IO.println("Enter a valid player name");
                                }
                            }
                            players.add(newPlayerIndex,addPlayers(players));
                            playerNames.add(newPlayerIndex,players.get(newPlayerIndex).getName());
                            playerCount += 1;
                            roundCount = 60 / playerCount;
                            IO.println("Player" + (newPlayerIndex + 1) + " has be added sucessfully as " + players.get(newPlayerIndex).getName());
                            //set starting points
                            int startPts;
                            while (true) {
                                String startingPtsString = IO.readln("How many points should " + playerNames.get(newPlayerIndex) + " start with? Leave blank for " + playerNames.get(newPlayerIndex) + " to start with the average\n");
                                if (startingPtsString.equals("")) {
                                    int totalPts = 0;
                                    for (Player player : players) {
                                        totalPts += player.getScore();
                                    }
                                    //rounds to the down to multiple of 10
                                    startPts = 10 * (totalPts/((playerCount - 1) * 10));
                                    break;
                                } else {
                                    try {
                                        startPts = Integer.parseInt(startingPtsString);
                                        if (startPts < 0) {
                                            IO.println("Enter a postive number");
                                        } else {
                                            break;
                                        }
                                    } catch (NumberFormatException e) {
                                        IO.println("Enter a number");
                                    }
                                }
                            }
                            players.get(newPlayerIndex).setScore(startPts);
                            IO.println(String.format("%s will start with %d points", players.get(newPlayerIndex).getName(), startPts));
                        }
                        //remove player
                        case 3 -> {
                            String nameToRemove = IO.readln("Who do you want to remove? Leave blank to cancel\n");
                            if (nameToRemove.equals("")) {
                                break;
                            }
                            int removePlayerIndex = playerNames.indexOf(nameToRemove);
                            if (removePlayerIndex == -1) {
                                IO.println("Enter a valid player name");
                            } else {
                                String removedName = playerNames.get(removePlayerIndex);
                                players.remove(removePlayerIndex);
                                playerNames.remove(removePlayerIndex);
                                playerCount -= 1;
                                roundCount = 60 / playerCount;
                                IO.println(removedName + " has been removed from the game");
                            }

                            
                        }
                    }
                }
            }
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
            Player currentPlayer = players.get(i);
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
