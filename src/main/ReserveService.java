package main;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import javafx.application.Application;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.TableView.TableViewSelectionModel;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class ReserveService extends Application{
	Scene scene;
	BorderPane bPane;
	GridPane gPane;
	HBox typeBox;
	VBox tableBox, reserveBox;
	
	TableView<Service> tblService;
	TableColumn<Service, String> tblColumnID;
	TableColumn<Service, String> tblColumnName;
	TableColumn<Service, Integer> tblColumnPrice;
	TableColumn<Service, Integer> tblColumnDuration;
	
	ListView<String> reserveLV;
	List<Reservation> reserveList;
	TableViewSelectionModel<Service> selectService;
	ObservableList<Service> serviceItems;
	
	private Connect connect = Connect.getConnection();
	
	MenuBar menuBar;
	Menu mainMenu;
	MenuItem menuItem1, menuItem2, menuItem3;
	
	Label reserveTitle, userLbl, typeLbl, listLbl, dateLbl, timeLbl;
	TextField timeTF;
	CheckBox hairCut, hairTreatment, hairPerming, hairColoring, hairTattoo;
	DatePicker reserveDP;
	
	Button addBtn, cancelBtn, reserveBtn;
	Alert alert1, alert2;
	
	String username;

	public ReserveService() {
		this.username = "null";
	}

	public ReserveService(String username) {
		this.username = (username == null || username.isEmpty()) ? "null" : username;
	}

	private void initialize() {
		bPane = new BorderPane();
		gPane = new GridPane();
		typeBox = new HBox();
		tableBox = new VBox();
		reserveBox = new VBox();
		
		tblService = new TableView<>();
		tblColumnID = new TableColumn<>("ID");
		tblColumnName = new TableColumn<>("Name");
		tblColumnPrice = new TableColumn<>("Price");
		tblColumnDuration = new TableColumn<>("Duration");
		reserveLV = new ListView<>();
		reserveList = new Vector<>();
		
		menuBar = new MenuBar();
		mainMenu = new Menu("Menu");
		menuItem1 = new MenuItem("Reserve Service");
		menuItem2 = new MenuItem("Customer Reservation");
		menuItem3 = new MenuItem("Log Out");
		
		reserveTitle = new Label("Reserve Service");
		userLbl = new Label("User: " + username);
		listLbl = new Label("Reserve List");
		dateLbl = new Label("Reservation Date");
		timeLbl = new Label("Reservation Time");
		timeTF = new TextField();
		timeTF.setPromptText("hh:mm");
		reserveDP = new DatePicker();
		reserveDP.setPromptText("dd/mm/yyyy");
		
		hairCut = new CheckBox("Hair Cut");
		hairTreatment = new CheckBox("Hair Treatment");
		hairPerming = new CheckBox("Hair Perming");
		hairColoring = new CheckBox("Hair Coloring");
		hairTattoo = new CheckBox("Hair Tatto");
		
		addBtn = new Button("Add");
		cancelBtn = new Button("Cancel");
		reserveBtn = new Button("Reserve");
		alert1 = new Alert(AlertType.ERROR);
		alert2 = new Alert(AlertType.INFORMATION);
	}
	
	private void service() {
		String query = "SELECT * FROM msservice";
		
		connect.rs = connect.executeQuery(query);
		
		try {
			while (connect.rs.next()) {
				String id = connect.rs.getString("ID");
				String name = connect.rs.getString("Name");
				Integer price = connect.rs.getInt("Price");
				Integer duration = connect.rs.getInt("Duration");
				
				tblService.getItems().add(new Service(id, name, price, duration));
			}
		} catch (Exception e) {
			
		}
	}
	
	private void table() {
		
		tblColumnID.setCellValueFactory(new PropertyValueFactory<>("id"));
		tblColumnName.setCellValueFactory(new PropertyValueFactory<>("name"));
		tblColumnPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
		tblColumnDuration.setCellValueFactory(new PropertyValueFactory<>("duration"));
		
		tblService.getColumns().addAll(tblColumnID, tblColumnName, tblColumnPrice, tblColumnDuration);
		tblService.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
		selectService = tblService.getSelectionModel();
		selectService.setSelectionMode(SelectionMode.SINGLE);
		serviceItems = selectService.getSelectedItems();
		
		
		
	}
	
	private void filter() {
		List<String> selected = new ArrayList<>();
		if (hairCut.isSelected())
			selected.add("ST001");
		if (hairTreatment.isSelected())
			selected.add("ST004");
		if (hairPerming.isSelected())
			selected.add("ST002");
		if (hairColoring.isSelected())
			selected.add("ST003");
		if (hairTattoo.isSelected())
			selected.add("ST005");

		tblService.getItems().clear();

		if (selected.isEmpty()) {
			loadDatabase();
			return;
		}

		String placeholders = String.join(",", selected.stream().map(type -> "?").toArray(String[]::new));
		String query = "SELECT * FROM msservice WHERE ServiceTypeID IN (" + placeholders + ")";

		try (PreparedStatement ps = Connect.getConnection().prepareStatement(query)) {
			for (int i = 0; i < selected.size(); i++) {
				ps.setString(i + 1, selected.get(i));
			}

			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				String id = rs.getString("ServiceID");
				String name = rs.getString("ServiceName");
				Integer price = rs.getInt("ServicePrice");
				Integer duration = rs.getInt("ServiceDuration");
				tblService.getItems().add(new Service(id, name, price, duration));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
	
	private void loadDatabase() {
		ResultSet rs = Connect.getConnection().executeQuery("SELECT * FROM msservice");
		try {
			while (rs.next()) {
				String id = rs.getString("ServiceID");
				String name = rs.getString("ServiceName");
				Integer price = rs.getInt("ServicePrice");
				Integer duration = rs.getInt("ServiceDuration");
				tblService.getItems().add(new Service(id, name, price, duration));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}

	private void layout() {
		menuBar.getMenus().addAll(mainMenu);
		mainMenu.getItems().addAll(menuItem1, menuItem2, menuItem3);
		
		typeBox.getChildren().addAll(hairCut, hairTreatment, hairPerming, hairColoring, hairTattoo);
		tableBox.getChildren().addAll(typeBox, tblService);
		reserveBox.getChildren().addAll(listLbl, reserveLV, dateLbl, reserveDP, timeLbl, timeTF, addBtn, cancelBtn, reserveBtn);
		
		
		gPane.add(reserveTitle, 0, 0);
		gPane.add(userLbl, 0, 1);
		gPane.add(tableBox, 0, 2);
		gPane.add(reserveBox, 1, 2);
		
		bPane.setTop(menuBar);
		bPane.setCenter(gPane);
	}
	
	private void style() {
		reserveTitle.setFont(new Font(20));
		listLbl.setFont(new Font(15));
		reserveLV.setPrefHeight(100);
		
		reserveTitle.setStyle("-fx-font-size: 25px; -fx-font-weight: bold;");
		listLbl.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
		dateLbl.setStyle("-fx-font-size: 12px;");
		timeLbl.setStyle("-fx-font-size: 12px;");
		
		gPane.setPadding(new Insets(20));
		typeBox.setPadding(new Insets(20, 0, 0, 0));
		
	}
	
	
	private void eventHandler(Stage primaryStage) {
		hairCut.setOnAction(e -> filter());
		hairTreatment.setOnAction(e -> filter());
		hairPerming.setOnAction(e -> filter());
		hairColoring.setOnAction(e -> filter());
		hairTattoo.setOnAction(e -> filter());
		
		menuItem2.setOnAction(event -> {
			CustomerReservation CR = new CustomerReservation(username);
			try {
				CR.start(primaryStage);
			} catch (Exception e) {
				e.printStackTrace();
			}
		});
		
		menuItem3.setOnAction(event -> {
			Login login = new Login();
			try {
				login.start(primaryStage);
			} catch (Exception e) {
				e.printStackTrace();
			}
		});
		
		addBtn.setOnAction(e -> {
			try {
				Date dates = Date.valueOf(reserveDP.getValue());
				String timeInput = timeTF.getText() + ":00";
				Time time = Time.valueOf(timeInput);

				if (dates == null) {
					alert1.setTitle("Error Reservation");
					alert1.setContentText("Reservation Date cannot be empty");
		            alert1.show();
		            return;
				}
				if (timeInput.isEmpty()) {
					alert1.setTitle("Error Reservation");
					alert1.setContentText("Reservation Time cannot be empty");
		            alert1.show();
		            return;
				}

				if (dates.before(new Date(System.currentTimeMillis()))) {
					alert1.setTitle("Error Reservation");
					alert1.setContentText("Reservation Date invalid");
		            alert1.show();
		            return;
				}

				Time openingTime = Time.valueOf("09:00:00");
				Time closingTime = Time.valueOf("21:00:00");
				
				if (time.before(openingTime) || time.after(closingTime)) {
					alert1.setTitle("Error Reservation");
					alert1.setContentText("Reservation Time must be between 09:00 - 21:00");
		            alert1.show();
		            return;
				}

				Service selected = tblService.getSelectionModel().getSelectedItem();
				if (selected == null) {
					alert1.setTitle("Error Reservation");
					alert1.setContentText("There is no service selected");
		            alert1.show();
		            return;
				}

				Time end = new Time(time.getTime() + selected.getDuration() * 60 * 1000);
				if (end.after(closingTime)) {
					alert1.setTitle("Error Reservation");
					alert1.setContentText("Reservation Time is over the Barber's open hours");
		            alert1.show();
		            return;
				}

				if (isOverlap(dates, time, end)) {
					alert1.setTitle("Error Reservation");
					alert1.setContentText("The selected time slot overlaps with an existing reservation");
		            alert1.show();
		            return;
				}
				reserveList.add(new Reservation(dates, time, selected));
				reserveLV.getItems().add(selected.getName());
				
				alert2.setTitle("Service added");
				alert2.setContentText("Service successfully added");
	            alert2.show();

			} catch (IllegalArgumentException ex) {
				alert1.setTitle("Error Reservation");
				alert1.setContentText("Reservation date cannot be empty");
	            alert1.show();
	            return;
			}
		});
		
		cancelBtn.setOnAction(e -> {
			if (reserveLV.getItems().isEmpty()) {
				alert1.setTitle("Error Cancellation");
				alert1.setContentText("There is nothing to be cancelled");
	            alert1.show();
	            return;
			}

			reserveLV.getItems().clear();
			reserveList.clear();
			
			alert2.setTitle("Cancellation Success");
			alert2.setContentText("Service successfully cancelled");
            alert2.show();
		});
		
		reserveBtn.setOnAction(e -> {
			if (reserveList.isEmpty()) {
				alert1.setTitle("Error Reservation");
				alert1.setContentText("No reservations to save");
	            alert1.show();
	            return;
			}
			
			Stage confirmation = new Stage();
			Scene scene;
			
			
			Label confirmLbl, reserveLbl;
			Button yesBtn, noBtn;
			
			confirmLbl = new Label("Reserve Confirmation");
			reserveLbl = new Label("Are you sure you want to reserve?");
			yesBtn = new Button("Yes");
			noBtn = new Button("No");
			
			HBox chooseBox = new HBox(yesBtn, noBtn);
			chooseBox.setAlignment(Pos.CENTER);

			VBox reserveBox = new VBox(reserveLbl, chooseBox);
			reserveBox.setAlignment(Pos.CENTER);
			
			BorderPane bp = new BorderPane();
			bp.setTop(confirmLbl);
			bp.setCenter(reserveBox);
			bp.setAlignment(confirmLbl, Pos.CENTER);
			
			confirmLbl.setStyle("-fx-background-color: #7a96ae; -fx-border-color: #c4c4c4;");
			reserveBox.setStyle("-fx-padding: 50; -fx-background-color: #7a96ae; -fx-border-color: #c4c4c4;");
			
			yesBtn.setOnAction(err -> {
				Service selected = tblService.getSelectionModel().getSelectedItem();

				if (selected == null) {
					alert1.setTitle("Error Reservation");
					alert1.setContentText("Please select a service");
		            alert1.show();
		            return;
				}

				Date selectedDate = null;
				Time start = null;

				try {
					selectedDate = Date.valueOf(reserveDP.getValue());
					start = Time.valueOf(timeTF.getText() + ":00");
				} catch (IllegalArgumentException ex) {
					alert1.setTitle("Error Reservation");
					alert1.setContentText("Invalid date or time format");
		            alert1.show();
		            return;
				}

				int duration = selected.getDuration();
				Time end = new Time(start.getTime() + duration * 60 * 1000);

				String reservationID = reservationID();
				String userID = userID(username);
				String status = "In progress";

				insertData(reservationID, userID, selectedDate, start, end, status);
				
				alert2.setTitle("Reservation");
				alert2.setContentText("Reservation successfully reserved");
	            alert2.show();

				reserveLV.getItems().clear();
				timeTF.clear();
				reserveDP.setValue(null);
				reserveList.clear();

				confirmation.close();
			});

			noBtn.setOnAction(err -> {
				reserveLV.getItems().clear();
				timeTF.clear();
				reserveDP.setValue(null);
				reserveList.clear();

				confirmation.close();
			});
			
			scene = new Scene(bp);
			confirmation.setTitle("Reserve Confirmation Pop-Up");
			confirmation.setScene(scene);
			confirmation.show();
		});
		
	}
	
	private boolean isOverlap(Date startDate, Time startTime, Time endTime) {
		String query = "SELECT COUNT(*) FROM reservationheader WHERE ReservationStatus = 'In Progress' "
				+ "AND (StartReservationTime < ? AND EndReservationTime > ?) "
				+ "OR (StartReservationTime < ? AND EndReservationTime > ?)";
		try (PreparedStatement ps = Connect.getConnection().prepareStatement(query)) {
			ps.setTimestamp(1, new Timestamp(startDate.getTime() + startTime.getTime()));
			ps.setTimestamp(2, new Timestamp(startDate.getTime() + endTime.getTime()));
			ps.setTimestamp(3, new Timestamp(startDate.getTime() + startTime.getTime()));
			ps.setTimestamp(4, new Timestamp(startDate.getTime() + endTime.getTime()));

			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				return rs.getInt(1) > 0;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return false;
	}
	
	private String reservationID() {
		String baseID = "RS001";

		try {
			ResultSet rs = Connect.getConnection().executeQuery(
					"SELECT MAX(CAST(SUBSTRING(ReservationID, 3) AS UNSIGNED)) AS NewID FROM reservationheader");
			if (rs.next()) {
				int newID = rs.getInt("NewID");
				baseID = String.format("RS%03d", newID + 1);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}

		return baseID;
	}
	
	private String userID(String use) {
		String query = "SELECT UserID FROM msuser WHERE Username = ?";

		try (PreparedStatement ps = Connect.getConnection().prepareStatement(query)) {
			ps.setString(1, use);
			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				return rs.getString("UserID");
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}
	
	private void insertData(String reservationID, String userID, Date date, Time start, Time end,
			String status) {
		String checkQuery = "SELECT COUNT(*) FROM reservationheader WHERE ReservationID = ?";
		try (PreparedStatement psCheck = Connect.getConnection().prepareStatement(checkQuery)) {
			psCheck.setString(1, reservationID);
			ResultSet rsCheck = psCheck.executeQuery();

			if (rsCheck.next() && rsCheck.getInt(1) > 0) {
				alert1.setTitle("Error Reservation");
				alert1.setContentText("Reservation ID already exists");
	            alert1.show();
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}

		String query = "INSERT INTO reservationheader "
				+ "(ReservationID, UserID, ReservationDate, StartReservationTime, EndReservationTime, ReservationStatus) "
				+ "VALUES (?, ?, ?, ?, ?, ?)";
		try (PreparedStatement ps = Connect.getConnection().prepareStatement(query)) {
			ps.setString(1, reservationID);
			ps.setString(2, userID);
			ps.setDate(3, date);
			ps.setTime(4, start);
			ps.setTime(5, end);
			ps.setString(6, status);
			ps.executeUpdate();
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
		service();
		style();
		eventHandler(primaryStage);
		loadDatabase();
		
		scene = new Scene(bPane, 800, 500);
		primaryStage.setScene(scene);
		primaryStage.setTitle("KingsHcut");
		primaryStage.show();
	}

	
	
}

