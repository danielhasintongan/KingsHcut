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
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class Login extends Application{
	Scene scene;
	GridPane gPane;
	
	Label loginLbl, emailLbl, passwordLbl;
	TextField emailTF;
	PasswordField passwordPF;
	Button loginBtn;
	Hyperlink registLink;
	Alert alert;
	
	private Connect connect = Connect.getConnection();
	
	private void initialize() {
		gPane = new GridPane();
		
		loginLbl = new Label("Login");
		emailLbl = new Label("Email");
		passwordLbl = new Label("Password");
		
		emailTF = new TextField();
		passwordPF = new PasswordField();
		
		loginBtn = new Button("Login");
		
		registLink = new Hyperlink("Don't have an account yet? Register Here!");

		alert = new Alert(AlertType.ERROR);
	}
	
	private void layout() {
		gPane.add(loginLbl, 0, 0, 2, 1);
	    gPane.setHalignment(loginLbl, HPos.CENTER);

	    gPane.add(emailLbl, 0, 1);
	    gPane.add(emailTF, 0, 2, 2, 1);

	    gPane.add(passwordLbl, 0, 3);
	    gPane.add(passwordPF, 0, 4, 2, 1);

	    gPane.add(loginBtn, 0, 5, 2, 1);
	    gPane.setHalignment(loginBtn, HPos.CENTER);

	    gPane.add(registLink, 0, 6, 2, 1);
	    gPane.setHalignment(registLink, HPos.CENTER);
		
		gPane.setAlignment(Pos.CENTER);
	}
	
	private void style() {
		loginLbl.setFont(new Font(20));
		
		registLink.setStyle("-fx-text-fill: #1E90FF; -fx-underline: true;");
		loginLbl.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
		
	}
	
	private void eventHandler(Stage primaryStage) {
		loginBtn.setOnAction(event -> {
	        String email = emailTF.getText();
	        String password = passwordPF.getText();
	        boolean role = checkRole(email);
	        
	        if (email.isEmpty() && password.isEmpty()) {
	            alert.setContentText("Email and Password cannot be empty");
	            alert.show();
	        } else if (email.isEmpty()) {
	            alert.setContentText("Email cannot be empty");
	            alert.show();
	        } else if (password.isEmpty()) {
	        	alert.setContentText("Password cannot be empty");
	            alert.show();
	        } else if (!checkEmail(email)) {
	        	alert.setContentText("Email must match");
	            alert.show();
	        } else if (!checkPassword(password)) {
	        	alert.setContentText("Password must match");
	            alert.show();
			} else {
				String username = getUser(email);
				if (!role) {
					ServiceManagement sm = new ServiceManagement(username);
					try {
						sm.start(primaryStage);
					} catch (Exception e1) {
						e1.printStackTrace();
					}
				} else {
					ReserveService rs = new ReserveService(username);
					try {
						rs.start(primaryStage);
					} catch (Exception e1) {
						e1.printStackTrace();
					}
				}
			}
		});
		
		registLink.setOnAction(event -> {
			Register register = new Register();
			try {
				register.start(primaryStage);
			} catch (Exception e) {
				e.printStackTrace();
			}
		});
	}
	
	private String getUser(String email) {
		String query = "SELECT Username FROM msuser WHERE UserEmail = ?";
		
		try (PreparedStatement ps = Connect.getConnection().prepareStatement(query)){
			ps.setString(1, email);
			ResultSet rs = ps.executeQuery();
			
			if(rs.next()) {
				return rs.getString("Username");
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}
	
	private boolean checkRole(String emailRole) {
		String query = "SELECT UserRole FROM msuser WHERE UserEmail = ? LIMIT 1";
		
		try (PreparedStatement ps = Connect.getConnection().prepareStatement(query)) {
		    ps.setString(1, emailRole);
		    ResultSet rs = ps.executeQuery();
		    if (rs.next() && "Admin".equals(rs.getString("UserRole"))) {
		        return false;
		    }
		} catch (Exception e) {
		    e.printStackTrace();
		}
		return true;
	}

	private boolean checkEmail(String email) {
		String queryEmail = "SELECT COUNT(*) FROM msuser WHERE UserEmail = ?";
        
        PreparedStatement ps = connect.prepareStatement(queryEmail);
        
        try {
        	ps.setString(1, email);

            ResultSet resultSet = ps.executeQuery();
            if (resultSet.next() && resultSet.getInt(1) > 0) {
                return true;
            }
		} catch (Exception e) {
			e.printStackTrace();
		}
		return false;
	}
	
	private boolean checkPassword(String password) {
		String queryPassword = "SELECT COUNT(*) FROM msuser WHERE UserPassword = ?";
        
        PreparedStatement ps = connect.prepareStatement(queryPassword);
        
        try {
        	ps.setString(1, password);

            ResultSet resultSet = ps.executeQuery();
            if (resultSet.next() && resultSet.getInt(1) > 0) {
                return true;
            }
		} catch (Exception e) {
			e.printStackTrace();
		}
		return false;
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
			
		scene = new Scene(gPane, 800, 500);
		primaryStage.setScene(scene);
		primaryStage.setTitle("KingsHcut");
		primaryStage.show();
	}

}

