package main;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.sql.Time;

import javafx.application.Application;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class CustomerReservation extends Application {

	BorderPane bPane;
	GridPane gPane;
	MenuBar menuBar;
	Menu fileMenu;
	MenuItem reserveService, customerReservation, logOut;

	Label userLabel, historyLabel, idLabel, dateLabel, startTimeLabel, endTimeLabel, statusLabel;

	Button cancelBtn;

	TableView<RH> tblView;
	ObservableList<RH> rh;

	VBox vBox1, vBox2;

	HBox hBox;

	String username;

	public CustomerReservation() {
		this.username = "null";
	}

	public CustomerReservation(String username) {
		this.username = (username == null || username.isEmpty()) ? "null" : username;
	}

	private void initialize() {
		bPane = new BorderPane();
		gPane = new GridPane();

		menuBar = new MenuBar();
		fileMenu = new Menu("Menu");
		reserveService = new MenuItem("Reserve Service");
		customerReservation = new MenuItem("Customer Reservation");
		logOut = new MenuItem("Log Out");

		userLabel = new Label(username + "'s Reservation");
		userLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

		historyLabel = new Label("Reservation History");
		historyLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

		tblView = new TableView<>();

		idLabel = new Label("ID: ");
		idLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold");

		dateLabel = new Label("Date: ");
		dateLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold");

		startTimeLabel = new Label("Start Time: ");
		startTimeLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold");

		endTimeLabel = new Label("End Time: ");
		endTimeLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold");

		statusLabel = new Label("Status: ");
		statusLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold");

		cancelBtn = new Button("Cancel");
		cancelBtn.setPrefWidth(100);

	}
	
	private void table() {
		rh = FXCollections.observableArrayList();
		
		TableColumn<RH, String> idColumn = new TableColumn<>("ID");
		idColumn.setCellValueFactory(new PropertyValueFactory<>("reservId"));
		
		TableColumn<RH, Date> dateColumn = new TableColumn<>("Date");
		dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
		
		TableColumn<RH, Time> startTimeColumn = new TableColumn<>("Start Time");
		startTimeColumn.setCellValueFactory(new PropertyValueFactory<>("startTime"));
		
		TableColumn<RH, Time> endTimeColumn = new TableColumn<>("End Time");
		endTimeColumn.setCellValueFactory(new PropertyValueFactory<>("endTime"));
		
		TableColumn<RH, String> statusColumn = new TableColumn<>("Status");
		statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
		
		tblView.getColumns().addAll(idColumn, dateColumn, startTimeColumn, endTimeColumn, statusColumn);
		tblView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
		tblView.setPrefHeight(350);
		
		
	}

	private void layout() {
		fileMenu.getItems().addAll(reserveService, customerReservation, logOut);
		menuBar.getMenus().add(fileMenu);
		bPane.setTop(menuBar);

		vBox1 = new VBox(20, userLabel, historyLabel, tblView);
		vBox1.setAlignment(Pos.TOP_LEFT);
		vBox1.setPrefWidth(500);
		
		vBox2 = new VBox(20, idLabel, dateLabel, startTimeLabel, endTimeLabel, statusLabel, cancelBtn);
		vBox2.setAlignment(Pos.CENTER_LEFT);
		vBox2.setPrefWidth(250);
		
		hBox = new HBox(20, vBox1, vBox2);
		hBox.setAlignment(Pos.CENTER);
		hBox.setPadding(new javafx.geometry.Insets(20));
		bPane.setCenter(hBox);
	}

	private void eventHandler(Stage primaryStage) {
		cancelBtn.setOnAction(e -> {
			RH selected = tblView.getSelectionModel().getSelectedItem();

			if (selected == null) {
				showAlert(AlertType.ERROR, "Error", "No reservation is selected");
				return;
			}

			String reservationStatus = selected.getStatus();

			if ("Cancelled".equalsIgnoreCase(reservationStatus)) {
				showAlert(AlertType.ERROR, "Error", "Reservation is already cancelled");
				return;
			}

			if ("Finished".equalsIgnoreCase(reservationStatus)) {
				showAlert(AlertType.ERROR, "Error", "Cannot cancel finished reservation");
				return;

			}

			String query = "UPDATE reservationheader SET ReservationStatus = 'Cancelled' " + "WHERE ReservationID = '"
					+ selected.getReservId() + "'";
			Connect.getConnection().executeUpdate(query);

			loadDatabase();
			showAlert(AlertType.INFORMATION, "Success", "Your reservation is successfully cancelled");
		});

		reserveService.setOnAction(e -> {
			ReserveService rsPage = new ReserveService(username);
			try {
				rsPage.start(primaryStage);
			} catch (Exception e2) {
				e2.printStackTrace();
			}
		});
		
		customerReservation.setOnAction(e -> {
			CustomerReservation crPage = new CustomerReservation(username);
			try {
				crPage.start(primaryStage);
			} catch (Exception e1) {
				e1.printStackTrace();
			}
		});
		
		logOut.setOnAction(e -> {
			Login loginPage = new Login();
			try {
				loginPage.start(primaryStage);
			} catch (Exception e1) {
				e1.printStackTrace();
			}
		});
	}

	private void showAlert(Alert.AlertType type, String title, String msg) {
		Alert alert = new Alert(type);
		alert.setTitle(title);
		alert.setContentText(msg);
		alert.showAndWait();
	}

	public void viewData() {
		loadDatabase();

		tblView.setItems(rh);

		tblView.getSelectionModel().selectedItemProperty().addListener(new ChangeListener<RH>() {
			@Override
			public void changed(ObservableValue<? extends RH> observable, RH data1,
					RH data2) {
				if (data2 != null) {
					idLabel.setText("ID: " + data2.getReservId());
					dateLabel.setText("Date: " + data2.getDate());
					startTimeLabel.setText("Start Time: " + data2.getStartTime());
					endTimeLabel.setText("End Time: " + data2.getEndTime());
					statusLabel.setText("Status: " + data2.getStatus());
				} else {
					idLabel.setText("ID: ");
					dateLabel.setText("Date: ");
					startTimeLabel.setText("Start Time: ");
					endTimeLabel.setText("End Time: ");
					statusLabel.setText("Status: ");
				}
			}
		});
	}


	
	private String getUserID(String use) {
		String query = "SELECT UserID FROM msuser WHERE Username = ?";
		
		try (PreparedStatement ps = Connect.getConnection().prepareStatement(query)){
			ps.setString(1, use);
			ResultSet rs = ps.executeQuery();
			
			if(rs.next()) {
				return rs.getString("UserID");
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}
	
	private void loadDatabase() {
		String query = "SELECT * FROM reservationheader WHERE UserID = '" + getUserID(username) + "'";
		
		ResultSet rs = Connect.getConnection().executeQuery(query);
		
		rh.clear();

		try {
			while (rs.next()) {
				String id = rs.getString("ReservationID");
				String uid = rs.getString("UserID");
				Date date = rs.getDate("ReservationDate");
				Time start = rs.getTime("StartReservationTime");
				Time end = rs.getTime("EndReservationTime");
				String status = rs.getString("ReservationStatus");
				tblView.getItems().add(new RH(id, uid, date, start, end, status));			       
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	public static void main(String[] args) {
		launch(args);
	}
	
	@Override
	public void start(Stage primaryStage) throws Exception {
		initialize();
		table();
		layout();
		viewData();
		eventHandler(primaryStage);
		
		Scene scene = new Scene(bPane, 800, 500);
		primaryStage.setScene(scene);
		primaryStage.setTitle("KingsHcut");
		primaryStage.show();
		
		loadDatabase();
	}

}
