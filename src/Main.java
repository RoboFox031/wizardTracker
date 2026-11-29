import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.io.FileReader;
import java.io.IOException;

public class Main {

    

    private void startGame() {
        IO.println("play game");
    }

    private void viewStats() {
        IO.println("view stats");
    }


    public void main() {

        IO.println("Welcome to Wizard Tracker! Would you like to:\n1 - Start a game\n2 - View Player Stats\n3 - Exit");
        
        int choice = 0;
        while (choice == 0) {
            try {
                choice = Integer.parseInt(IO.readln());
            } catch (NumberFormatException e) {
                IO.println("Enter a valid number");
            }
            switch (choice) {
                case 1 -> startGame();
                case 2 -> viewStats();
                case 3 -> IO.println("Thanks for using Wizard Tracker!");
                default -> {
                    IO.println("Enter a valid choice");
                    choice = 0;
                }
            }
        }
    }
}
