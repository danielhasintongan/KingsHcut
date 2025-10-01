package main;

import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javafx.application.Application;
import javafx.geometry.HPos;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class Register extends Application{
	
	Scene scene;
	GridPane gPane;
	VBox registBox;
	HBox genderBox;
	Label registLbl, usnLbl, emailLbl, passLbl, confPassLbl, phoneLbl;
	TextField usnTF, emailTF, phoneTF;
	PasswordField passPF, confPassPF;
	RadioButton maleRB, femaleRB;
	ToggleGroup genderTG;
	Button registButton;
	Alert alert;
	Hyperlink loginLink;
	
	private Connect connect = Connect.getConnection();

	private void initialize() {
		gPane = new GridPane();
		
		registLbl = new Label("Register");
		usnLbl = new Label("Username");
		emailLbl = new Label("Email");
		passLbl = new Label("Password");
		confPassLbl = new Label("Confirm Password");
		phoneLbl = new Label("Phone Number");
		
		usnTF = new TextField();
		emailTF = new TextField();
		phoneTF = new TextField();
		
		passPF = new PasswordField();
		confPassPF = new PasswordField();
		
		maleRB = new RadioButton("Male");
		femaleRB = new RadioButton("Female");
		genderTG = new ToggleGroup();
		maleRB.setToggleGroup(genderTG);
		femaleRB.setToggleGroup(genderTG);
		
		registButton = new Button("Register");
		registBox = new VBox();
		genderBox = new HBox();
		
		alert = new Alert(AlertType.ERROR);
		loginLink = new Hyperlink("Already have an account? Click here to login!");
	}
	
	private void layout() {
		genderBox.getChildren().addAll(maleRB, femaleRB);
		
		gPane.add(registLbl, 0, 0, 2, 1);
	    gPane.add(usnLbl, 0, 1);
	    gPane.add(usnTF, 0, 2, 2, 1);
	    gPane.add(emailLbl, 0, 3);
	    gPane.add(emailTF, 0, 4, 2, 1);
	    gPane.add(passLbl, 0, 5);
	    gPane.add(passPF, 0, 6, 2, 1);
	    gPane.add(confPassLbl, 0, 7);
	    gPane.add(confPassPF, 0, 8, 2, 1);
	    gPane.add(phoneLbl, 0, 9);
	    gPane.add(phoneTF, 0, 10, 2, 1);
	    gPane.add(genderBox, 0, 12, 2, 1);
	    gPane.add(registButton, 0, 13, 2, 1);
	    gPane.add(loginLink, 0, 14, 2, 1);

	    gPane.setAlignment(Pos.CENTER);
	    
	    gPane.setHalignment(registLbl, HPos.CENTER);
	    gPane.setHalignment(registButton, HPos.CENTER);
	    gPane.setHalignment(loginLink, HPos.CENTER);
		
		scene = new Scene(gPane, 800, 500);
	}
	
	private void style() {
		registLbl.setFont(new Font(20));
		registLbl.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
		
	}
	
	private void eventHandler(Stage primaryStage) {
		registButton.setOnAction(e -> {
			String username = usnTF.getText();
			String email = emailTF.getText();
			String password = passPF.getText();
			String confPass = confPassPF.getText();
			String phone = phoneTF.getText();
			String phoneNumber = randomPhone(phone);
			Toggle selectedToggle = genderTG.getSelectedToggle();;
			String gender = null;
			String role = null;
			String id = generateID();
			
			
			if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confPass.isEmpty() || phone.isEmpty() || selectedToggle == null) {
				alert.setContentText("All fields cannot be empty");
	            alert.show();
	            return;
			} else if (username.length() < 5 || username.length() > 30) {
				alert.setContentText("Username must be 5 - 30 characters");
	            alert.show();
	            return;
			} else if (!emailUnique(email)) {
				alert.setContentText("Email has already been used");
	            alert.show();
	            return;
			} else if (!email.endsWith("@gmail.com")) {
				alert.setContentText("Email must ends with @gmail.com");
	            alert.show();
	            return;
			} else if (password.length() < 8 || password.length() > 15) {
				alert.setContentText("Password must be 8 - 15 characters");
	            alert.show();
	            return;
			} else if (!checkAlphanumeric(password)) {
				alert.setContentText("Password must be alphanumeric");
	            alert.show();
	            return;
			} else if (!confPass.equals(password)) {
                alert.setContentText("Passwords do not match.");
                alert.show();
                return;
            } else if (!phoneUnique(phone)) {
                alert.setContentText("Phone Number must not exist");
                alert.show();
                return;
            } else if (phone.length() < 9 || phone.length() > 13) {
                alert.setContentText("Phone number must be 9-13 characters");
                alert.show();
                return;
            } else if (!phone.startsWith("62")) {
                alert.setContentText("Phone number must start with 62.");
                alert.show();
                return;
            } else {
            	if (username.toLowerCase().contains("admin")) {
					role = "Admin";
				} else {
					role = "User";
				}
            	
            	RadioButton selected = (RadioButton) selectedToggle;
				gender = selected.getText();
				
				insertData(id, username, password, email, role, gender, phoneNumber);

				usnTF.clear();
				emailTF.clear();
				passPF.clear();
				confPassPF.clear();
				phoneTF.clear();
				genderTG.selectToggle(null);
				
            	Login login = new Login();
    			try {
    				login.start(primaryStage);
    			} catch (Exception e1) {
    				e1.printStackTrace();
    			}
			}
			
			
			
		});
		
		
		loginLink.setOnAction(e -> {
			Login login = new Login();
			try {
				login.start(primaryStage);
			} catch (Exception e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
		});
	}
	
	private boolean emailUnique(String email) {
		String query = "SELECT * FROM msuser WHERE UserEmail = ? LIMIT 1";

		try (PreparedStatement ps = Connect.getConnection().prepareStatement(query)) {
			ps.setString(1, email);
			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				return false;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return true;
	}
	
	private boolean phoneUnique(String phone) {
		String query = "SELECT * FROM msuser WHERE UserPhoneNumber = ? LIMIT 1";

		try (PreparedStatement ps = Connect.getConnection().prepareStatement(query)) {
			ps.setString(1, phone);
			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				return false;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return true;
	}
	
	private boolean checkAlphanumeric(String no) {
		boolean angka = false;
		boolean huruf = false;
		for (int i = 0; i < no.length(); i++) {
			char c = no.charAt(i);
			if (((c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z'))) {
				huruf = true;
			} else if (c >= '0' && c <= '9') {
				angka = true;
			} else {
				return false;
			}
		}
		return huruf && angka;
	}
	
	private void insertData(String id, String username, String pass, String email, String role, String gender,
			String phoneNumber) {
		String query = "INSERT INTO msuser (UserID, Username, UserPassword, UserEmail, UserRole , UserGender, UserPhoneNumber) VALUES (?, ?, ?, ?, ?, ?, ?)";

		try {
			PreparedStatement ps = Connect.getConnection().prepareStatement(query);
			ps.setString(1, id);
			ps.setString(2, username);
			ps.setString(3, pass);
			ps.setString(4, email);
			ps.setString(5, role);
			ps.setString(6, gender);
			ps.setString(7, phoneNumber);
			ps.executeUpdate();

		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	private String generateID() {
		String baseID = "US001";

		try {
			ResultSet rs = Connect.getConnection()
					.executeQuery("SELECT MAX(CAST(SUBSTRING(UserID, 3) AS UNSIGNED)) AS NewID FROM msuser");
			if (rs.next()) {
				int newID = rs.getInt("NewID");
				baseID = String.format("US%03d", newID + 1);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return baseID;
	}
	
	private String randomPhone(String phone) {
		if (phone.startsWith("62")) {
			return "0" + phone.substring(2);
		}
		return phone;
	}
		
	public static void main(String[] args) {
		launch(args);

	}

	@Override
	public void start(Stage primaryStage) throws Exception {
		initialize();
		layout();
		style();
		eventHandler(primaryStage);
		
		primaryStage.setScene(scene);
		primaryStage.setTitle("KingsHcut");
		primaryStage.show();
	}

}
