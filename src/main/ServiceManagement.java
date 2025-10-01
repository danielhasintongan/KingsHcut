package main;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class ServiceManagement extends Application{
	Scene scene;
	BorderPane bPane;
	GridPane gPane;
	VBox serviceBox;
	
	MenuBar menuBar;
	Menu mainMenu;
	MenuItem menuItem1, menuItem2, menuItem3;
	
	TableView<ServiceType> tblService;
	TableColumn<ServiceType, String> tblColumnID;
	TableColumn<ServiceType, String> tblColumnType;
	TableColumn<ServiceType, String> tblColumnName;
	TableColumn<ServiceType, Integer> tblColumnPrice;
	TableColumn<ServiceType, Integer> tblColumnDuration;
	
	Label serviceTitle, listLbl, nameLbl, typeLbl, priceLbl, durationLbl;
	TextField nameTF, priceTF, durationTF;
	ComboBox<String> typeCB;
	
	Button addBtn, updateBtn, deleteBtn;
	Alert alert;
	
	private Connect connect = Connect.getConnection();
	
	String username;
	List<SM> sm;
	List<ServiceType> serviceType;

	public ServiceManagement() {
		this.username = "null";
	}

	public ServiceManagement(String username) {
		this.username = (username == null || username.isEmpty()) ? "null" : username;
	}

	private void initialize() {
		bPane = new BorderPane();
		gPane = new GridPane();
		serviceBox = new VBox();
		
		menuBar = new MenuBar();
		mainMenu = new Menu("Menu");
		menuItem1 = new MenuItem("Service Management");
		menuItem2 = new MenuItem("Reservation Management");
		menuItem3 = new MenuItem("Log Out");
		
		tblService = new TableView<>();
		tblColumnID = new TableColumn<>("Service ID");
		tblColumnType = new TableColumn<>("Service Type ID");
		tblColumnName = new TableColumn<>("Service Name");
		tblColumnPrice = new TableColumn<>("Service Price");
		tblColumnDuration = new TableColumn<>("Service Duration");
		
		serviceTitle = new Label("Service Management");
		listLbl = new Label("Service List");
		nameLbl = new Label("Service Name");
		typeLbl = new Label("Service Type");
		priceLbl = new Label("Service Price");
		durationLbl = new Label("Service Duration");
		
		nameTF = new TextField();
		priceTF = new TextField();
		durationTF = new TextField();
		typeCB = new ComboBox<>();
		
		addBtn = new Button("Add");
		updateBtn = new Button("Update");
		deleteBtn = new Button("Delete");
		alert = new Alert(AlertType.ERROR);
		
	}
	
	private void table() {
		tblService.getColumns().addAll(tblColumnID, tblColumnType, tblColumnName, tblColumnPrice, tblColumnDuration);
		tblService.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
		
		tblColumnID.setCellValueFactory(new PropertyValueFactory<>("id"));
		tblColumnType.setCellValueFactory(new PropertyValueFactory<>("typeID"));
		tblColumnName.setCellValueFactory(new PropertyValueFactory<>("name"));
		tblColumnPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
		tblColumnDuration.setCellValueFactory(new PropertyValueFactory<>("duration"));
		
		
	}
	
	
	private void layout() {
		menuBar.getMenus().addAll(mainMenu);
		mainMenu.getItems().addAll(menuItem1, menuItem2, menuItem3);
		
		typeCB.getItems().addAll("Hair Cut", "Hair Treatment", "Hair Perming", "Hair Coloring", "Hair Tattoo");
		typeCB.setValue("Haircut");
		
		
		serviceBox.getChildren().addAll(nameLbl, nameTF, typeLbl, typeCB, priceLbl, priceTF, 
				durationLbl, durationTF, addBtn, updateBtn, deleteBtn);
		
		gPane.add(serviceTitle, 0, 0);
		gPane.add(listLbl, 0, 1);
		gPane.add(tblService, 0, 2);
		gPane.add(serviceBox, 1, 2);
		
		bPane.setTop(menuBar);
		bPane.setCenter(gPane);
	}
	
	private void style() {
		serviceTitle.setFont(new Font(20));
		listLbl.setFont(new Font(15));
		
		tblService.setPrefWidth(500);
		tblService.setPrefHeight(400);
		
		gPane.setPadding(new Insets(20));
	}
	
	private void loadDatabase() {
		ResultSet rs = Connect.getConnection().executeQuery("SELECT * FROM msservice");
		try {
			while (rs.next()) {
				String id = rs.getString("ServiceID");
				String type = rs.getString("ServiceTypeID");
				String name = rs.getString("ServiceName");
				Integer price = rs.getInt("ServicePrice");
				Integer duration = rs.getInt("ServiceDuration");
				tblService.getItems().add(new ServiceType(id, type, name, price, duration));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}
	
	private void eventHandler(Stage primaryStage) {
		menuItem2.setOnAction(event -> {
			ReservationManagement rm = new ReservationManagement(username);
			try {
				rm.start(primaryStage);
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
			String name = nameTF.getText();
			String type = typeCB.getValue() != null ? typeCB.getValue() : "";
			String typeid = serviceType(type);
			String price = priceTF.getText();
			String duration = durationTF.getText();
			if (name.isEmpty()) {
				showAlert(AlertType.ERROR, "Error", "Service name cannot be empty");
				return;
			}

			if (!checkUniqueService(name)) {
				showAlert(AlertType.ERROR, "Error", "Service already exists");
				return;
			}
			String id = generateID();
			
			insertService(id, typeid, name, price, duration);
			showAlert(AlertType.INFORMATION, "Success", "Service is successfully added");
			tblService.getItems().clear();
			loadDatabase();
		});

		updateBtn.setOnAction(e -> {
			ServiceType selected = tblService.getSelectionModel().getSelectedItem();
			String name = nameTF.getText();
			String type = typeCB.getValue() != null ? typeCB.getValue() : "";
			String typeid = serviceType(type);
			String price = priceTF.getText();
			String duration = durationTF.getText();

			if (selected == null) {
				showAlert(AlertType.ERROR, "Error", "There is no service selected");
				return;
			}

			if (name.isEmpty()) {
				showAlert(AlertType.ERROR, "Error", "Service name cannot be empty");
				return;
			}

			if (!checkUniqueService(name)) {
				showAlert(AlertType.ERROR, "Error", "Service already exists");
				return;
			}
			String id = selected.getId();

			updateService(id, typeid, name, price, duration);
			showAlert(AlertType.INFORMATION, "Success", "Service is successfully updated");
			tblService.getItems().clear();
			loadDatabase();
		});

		deleteBtn.setOnAction(e -> {
			ServiceType selected = tblService.getSelectionModel().getSelectedItem();
			if (selected == null) {
				showAlert(AlertType.ERROR, "Error", "There is no service selected");
				return;
			}

			String id = selected.getId();

			deleteService(id);
			showAlert(AlertType.INFORMATION, "Success", "Service is successfully deleted");
			tblService.getItems().clear();
			loadDatabase();
		});
	}
	
	private String serviceType(String type) {
		switch (type) {
		case "Haircut":
			return "ST001";
		case "Hair Perming":
			return "ST002";
		case "Hair Coloring":
			return "ST003";
		case "Hair Treatment":
			return "ST004";
		case "Hair Tattoo":
			return "ST005";
		default:
			return "Unknown";
		}
	}

	private String generateID() {
		String baseID = "SV001";

		try {
			ResultSet rs = Connect.getConnection()
					.executeQuery("SELECT MAX(CAST(SUBSTRING(ServiceID, 3) AS UNSIGNED)) AS NewID FROM msservice");
			if (rs.next()) {
				int newID = rs.getInt("NewID");
				baseID = String.format("SV%03d", newID + 1);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}

		return baseID;
	}

	private void deleteService(String id) {
		String query = "DELETE FROM msservice WHERE ServiceID = ?";

		try {
			PreparedStatement ps = Connect.getConnection().prepareStatement(query);
			ps.setString(1, id);
			ps.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	private void updateService(String id, String typeid, String name, String price, String duration) {
		String query = "UPDATE msservice "
				+ "SET ServiceTypeID = ?, ServiceName = ?, ServicePrice = ?, ServiceDuration = ? "
				+ "WHERE ServiceID = ?";

		try {
			PreparedStatement ps = Connect.getConnection().prepareStatement(query);
			ps.setString(1, typeid);
			ps.setString(2, name);
			ps.setString(3, price);
			ps.setString(4, duration);
			ps.setString(5, id);
			ps.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	private void insertService(String id, String typeid, String name, String price, String duration) {
		String query = "INSERT INTO msservice (ServiceID, ServiceTypeID, ServiceName, ServicePrice, ServiceDuration) "
				+ "VALUES (?, ?, ?, ?, ?)";

		try {
			PreparedStatement ps = Connect.getConnection().prepareStatement(query);
			ps.setString(1, id);
			ps.setString(2, typeid);
			ps.setString(3, name);
			ps.setString(4, price);
			ps.setString(5, duration);
			ps.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	private boolean checkUniqueService(String nama) {
		String query = "SELECT ServiceName FROM msservice WHERE ServiceName = ?";

		try (PreparedStatement ps = Connect.getConnection().prepareStatement(query)) {
			ps.setString(1, nama);
			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				return false;
			}

		} catch (SQLException e) {
			e.printStackTrace();
		}
		return true;
	}

	private void showAlert(Alert.AlertType type, String title, String msg) {
		Alert alert = new Alert(type);
		alert.setTitle(title);
		alert.setContentText(msg);
		alert.showAndWait();
	}
	
	public static void main(String[] args) {
		launch(args);

	}

	@Override
	public void start(Stage primaryStage) throws Exception {
		initialize();
		table();
		layout();
		style();
		eventHandler(primaryStage);
		
		Scene scene = new Scene(bPane, 800, 500);
		primaryStage.setScene(scene);
		primaryStage.setTitle("KingsHcut");
		primaryStage.show();
		loadDatabase();
	}


}
