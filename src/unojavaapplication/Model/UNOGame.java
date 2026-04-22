/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package unojavaapplication.Model;

import java.util.*;

import unojavaapplication.Model.*;
import java.util.Random;
import unojavaapplication.utility.utility;
/**
 *
 * @author tan
 */
public class UNOGame {

    private String gameID;
    private List<Player> playerList;
    private GameStatus gameStatus;
    private Deck gameDeck;
    private DiscardPile discardPile;
    private int currentPlayerIndex;
    private int direction = 1;

    public DiscardPile getDiscardPile() {
        return discardPile;
    }

    public void setDiscardPile(DiscardPile discardPile) {
        this.discardPile = discardPile;
    }

    public enum GameStatus {
        waiting,
        started,
        ended;
    }
//game is created when at least 1 player wants to play

    public UNOGame(List<Player> playerList) {
        this.gameID = UUID.randomUUID().toString().substring(0, 8);
        this.gameStatus = gameStatus.waiting;
        this.gameDeck = new Deck();
        this.discardPile = new DiscardPile();
        this.playerList = playerList;
    }

    public String getGameID() {
        return gameID;
    }

    public List<Player> getPlayerList() {
        return playerList;
    }

    public GameStatus getGameStatus() {
        return gameStatus;
    }

    public Deck getGameDeck() {
        return gameDeck;
    }

    public boolean playerDrawCardFromDeck(Player p) {
        if (this.gameDeck.remainingCards() == 0) {
            reshuffleDiscardPileIntoDeck();
        }
        if (this.gameDeck.remainingCards() > 0) {
            p.drawCardFrom(this.gameDeck);
            return true;
        } else {
            System.out.println("No more cards to draw!");
            return false;
        }
    }

    private void reshuffleDiscardPileIntoDeck() {
        System.out.println("Deck is empty. Reshuffling discard pile into deck...");
        if (this.discardPile.remainingCards() <= 1) {
            System.out.println("Not enough cards in discard pile to reshuffle.");
            return;
        }
        Card topDiscard = this.discardPile.removeCard();

        while (this.discardPile.remainingCards() > 0) {
            this.gameDeck.cardList.add(this.discardPile.removeCard());
        }

        this.gameDeck.Shuffle();
        this.discardPile.cardList.add(topDiscard);
    }

    public Card discardCard(Player p, Card c) {
        return p.removeCardTo(c.getId(), this.discardPile);
    }

    //assume draw first card from discardpile
    public void takeFromDiscardPile(pileOfCards DeckOrPlayerHand) {
        DeckOrPlayerHand.drawCardFrom(this.discardPile);
    }

    public void addPlayer(Player p) {
        this.playerList.add(p);
    }

    public void setupGame() {
        String startingPlayer = "";
        this.gameDeck.Shuffle();
//7 cards for ea players
        for (int i = 0; i < 7; i++) {
            for (Player c : this.playerList) {
                c.drawCardFrom(this.gameDeck);
            }
        }
        //form discardpile
        this.discardPile.cardList.add(this.gameDeck.removeCard());
        System.out.println("Game ID:" + this.getGameID());
        //assume random player start first,get starting player:
        this.currentPlayerIndex = unojavaapplication.utility.utility.randInt(0, this.playerList.size() - 1);
        startingPlayer = this.playerList.get(this.currentPlayerIndex).getName();
        System.out.println("The starting player is: " + startingPlayer);
    }

    public int countCardScoreOnBoard()
    {
        int cardScoreOnBoard=0;
        for(Player p:this.getPlayerList())
        {
            cardScoreOnBoard+=p.getPlayerHand().getHandValue();
        }
        return cardScoreOnBoard;
    }

    public void displayGameSituation() {
        System.out.println("Cards in deck:" + this.getGameDeck().remainingCards());
        System.out.println("Discard: " + this.discardPile.showTopCard().toString());
        System.out.println("Total card score on board: "+countCardScoreOnBoard());
        System.out.println();
        for (Player p : this.getPlayerList()) {

            p.showPlayerHand();
            System.out.println();
        }
    }
    //change game status
    public void changeToStarted()
    {
    this.gameStatus=GameStatus.started;
    }
    public void changeToEnded()
    {
    this.gameStatus=GameStatus.ended;
    }
    public void changeToWaiting()
    {
    this.gameStatus=GameStatus.waiting;
    }

    public void playRandomCard(Player p)
    {
    p.removeRandomCardTo(this.discardPile);
    }

    private void advanceToNextPlayer() {
        currentPlayerIndex = (currentPlayerIndex + direction + playerList.size()) % playerList.size();
    }

    private boolean canPlay(Card handCard, Card topCard) {
        if (topCard.getColor() == Card.cardColor.WILDCARD) return true;
        if (handCard.getColor() == Card.cardColor.WILDCARD) return true;
        if (handCard.getColor() == topCard.getColor()) return true;
        if (handCard.getType() == topCard.getType()) return true;
        return false;
    }

    public void playGame() {
        changeToStarted();
        System.out.println("--- GAME STARTED ---");

        int consecutivePasses = 0;

        while (gameStatus == GameStatus.started) {
            Player currentPlayer = playerList.get(currentPlayerIndex);
            System.out.println("Turn: " + currentPlayer.getName());

            Card topCard = discardPile.showTopCard();
            System.out.println("Top card on discard pile: " + topCard);

            Card cardToPlay = null;
            for (Card c : currentPlayer.getPlayerHand().getCardList()) {
                if (canPlay(c, topCard)) {
                    cardToPlay = c;
                    break;
                }
            }

            if (cardToPlay != null) {
                consecutivePasses = 0;
                System.out.println(currentPlayer.getName() + " plays " + cardToPlay);
                discardCard(currentPlayer, cardToPlay);

                if (currentPlayer.getPlayerHand().getCardList().isEmpty()) {
                    System.out.println(currentPlayer.getName() + " has won the game!");
                    changeToEnded();
                    break;
                }

                // Handle special cards
                if (cardToPlay.getType() == Card.cardType.REVERSE) {
                    if (playerList.size() == 2) {
                        System.out.println("Reverse card played in 2-player game! Acts as Skip. Next player is skipped.");
                        advanceToNextPlayer();
                    } else {
                        System.out.println("Reverse card played! Direction reversed.");
                        direction *= -1;
                    }
                } else if (cardToPlay.getType() == Card.cardType.SKIP) {
                    System.out.println("Skip card played! Next player is skipped.");
                    advanceToNextPlayer();
                } else if (cardToPlay.getType() == Card.cardType.DRAWTWO) {
                    System.out.println("Draw Two card played!");
                    advanceToNextPlayer();
                    Player nextPlayer = playerList.get(currentPlayerIndex);
                    playerDrawCardFromDeck(nextPlayer);
                    playerDrawCardFromDeck(nextPlayer);
                    System.out.println(nextPlayer.getName() + " draws 2 cards and skips turn.");
                } else if (cardToPlay.getType() == Card.cardType.DRAWFOUR) {
                    System.out.println("Wild Draw Four card played!");
                    advanceToNextPlayer();
                    Player nextPlayer = playerList.get(currentPlayerIndex);
                    playerDrawCardFromDeck(nextPlayer);
                    playerDrawCardFromDeck(nextPlayer);
                    playerDrawCardFromDeck(nextPlayer);
                    playerDrawCardFromDeck(nextPlayer);
                    System.out.println(nextPlayer.getName() + " draws 4 cards and skips turn.");
                }

                // If it is a wildcard (AnyColor or DrawFour), we normally set a new color
                // For simplicity in this bot simulation, we'll assume the color of the discard pile
                // becomes random or we can just leave it as WILDCARD, and next player plays any color.
                // canPlay already handles it returning true if top card is WILDCARD color, or next player has a WILDCARD.

            } else {
                System.out.println(currentPlayer.getName() + " cannot play. Drawing a card.");
                if (!playerDrawCardFromDeck(currentPlayer)) {
                    consecutivePasses++;
                    if (consecutivePasses >= playerList.size()) {
                        System.out.println("No player can play or draw. Ending game.");
                        changeToEnded();
                        break;
                    }
                } else {
                    consecutivePasses = 0;
                }
            }

            advanceToNextPlayer();
        }
        changeToEnded();
    }
}
