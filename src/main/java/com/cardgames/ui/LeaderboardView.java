package com.cardgames.ui;

import com.cardgames.db.LeaderboardDAO;
import com.cardgames.db.LeaderboardEntry;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

import java.util.List;

/** Ranks every player profile in the local database by their all-time peak balance. */
public class LeaderboardView {

    /** Simple row wrapper so PropertyValueFactory can read plain getters off LeaderboardEntry. */
    public static class Row {
        private final int rank;
        private final String name;
        private final long peakBalance;
        private final long currentBalance;
        private final int gamesPlayed;

        Row(int rank, LeaderboardEntry entry) {
            this.rank = rank;
            this.name = entry.name();
            this.peakBalance = entry.peakBalance();
            this.currentBalance = entry.currentBalance();
            this.gamesPlayed = entry.gamesPlayed();
        }

        public int getRank() {
            return rank;
        }

        public String getName() {
            return name;
        }

        public long getPeakBalance() {
            return peakBalance;
        }

        public long getCurrentBalance() {
            return currentBalance;
        }

        public int getGamesPlayed() {
            return gamesPlayed;
        }
    }

    public static void show() {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-root");
        root.setTop(new TopBar(PlayerSession.getCurrentPlayer(), MainMenuView::show));

        Label title = new Label("Leaderboard");
        title.getStyleClass().add("title-label");

        List<LeaderboardEntry> entries = new LeaderboardDAO().getLeaderboard();
        TableView<Row> table = new TableView<>();
        int[] rank = {1};
        entries.forEach(e -> table.getItems().add(new Row(rank[0]++, e)));
        table.setItems(FXCollections.observableArrayList(table.getItems()));

        TableColumn<Row, Number> rankCol = new TableColumn<>("#");
        rankCol.setCellValueFactory(new PropertyValueFactory<>("rank"));

        TableColumn<Row, String> nameCol = new TableColumn<>("Player");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setPrefWidth(160);

        TableColumn<Row, Number> peakCol = new TableColumn<>("Peak Balance");
        peakCol.setCellValueFactory(new PropertyValueFactory<>("peakBalance"));
        peakCol.setPrefWidth(140);

        TableColumn<Row, Number> currentCol = new TableColumn<>("Current Balance");
        currentCol.setCellValueFactory(new PropertyValueFactory<>("currentBalance"));
        currentCol.setPrefWidth(140);

        TableColumn<Row, Number> gamesCol = new TableColumn<>("Games Played");
        gamesCol.setCellValueFactory(new PropertyValueFactory<>("gamesPlayed"));
        gamesCol.setPrefWidth(120);

        table.getColumns().addAll(rankCol, nameCol, peakCol, currentCol, gamesCol);
        table.setPrefHeight(400);

        VBox content = new VBox(16, title, table);
        content.setPadding(new Insets(30));
        root.setCenter(content);

        SceneManager.setRoot(root);
    }
}
