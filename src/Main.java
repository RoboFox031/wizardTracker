import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.io.FileReader;
import java.io.IOException;

public class Main {

    //prompts the user for a numerical choice and returns it
    private int getChoice(String message, int max) {
        int choice = 0;
            while (choice == 0) {
                try {
                    choice = Integer.parseInt(IO.readln(message+"\n"));
                } catch (NumberFormatException e) {
                    IO.println("Enter a valid number");
                }
            }
            if (choice > max || choice < 1) {
                IO.println("Enter a valid option");
                choice = 0;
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

    //the main game loop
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
            int choice = getChoice("Would you like to:\n1 - Create a new player\n2 - Load an exsisting player", 2);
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
        //play rounds and track score
        //determine winner and update player stats
        IO.println("play game");
    }

    private void viewStats() {
        IO.println("view stats");
    }


    public void main() {

        IO.print("Welcome to Wizard Tracker!");
        
        int choice = 0;
        while (choice == 0) {
            choice = getChoice("Would you like to:\n1 - Start a game\n2 - View Player Stats\n3 - Exit", 3);
            switch (choice) {
                case 1 -> playGame();
                case 2 -> viewStats();
                case 3 -> IO.println("Thanks for using Wizard Tracker!");
            }
        }
    }
}
