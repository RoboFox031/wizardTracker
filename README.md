# Wizard Tracker
A eaiser, autmoated way to track your score while playing the card game, Wizard.

## The Problem:
While playing the card game Wizard, calculating and keeping score is a complicated task that slows down play and unnecessarily burdens the players.

## How it Works:
- The user starts a game, with players being either loaded from the playerInfo file, or being created.
- The program keeps track of each player's bids for that round and their overall score.
- Once the game has conculded, the program anounces a winner, and updates the playerInfo file with player statistics.

![System flowchart](CS193FinalSysDiagram.drawio.png)

## Tech Stack: 
- Language : Java
- Libraries / Commands:
    - Print Writer
    - Buffered Reader
    - Array List
- Data Storage : .txt file

## Instalation Instructions:
Java 25 or newer is needed to run this project. Java can be downloaded [here](https://www.oracle.com/java/technologies/downloads/).

The only other thing you need to do it install the project is to clone the GitHub reposoitory.

## Running Instructions:
1. Using terminal to navigate to project folder
2. Navigate to the src folder
3. Run java Main.java

## Roadmap:
- [x] Keeps track of player bids
- [x] Keeps track of player score
- [x] Stores player data in a file
- [x] Determines who won the game
- [x] Allows for player stats to be viewed
- [x] Supports players leaving/joining mid game
- [ ] Has a GUI

## Demo:
[Demo video link](https://www.youtube.com/watch?v=iokcUIaj02w)

