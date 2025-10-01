package main;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class AdminNavBar extends Application{
	
	MenuBar menuBar;
	Menu mainMenu;
	MenuItem menuItem1, menuItem2, menuItem3;
	BorderPane bPane;
	Scene scene;
	
	private void initialize() {
		menuBar = new MenuBar();
		mainMenu = new Menu("Menu");
		menuItem1 = new MenuItem("Service Management");
		menuItem2 = new MenuItem("Reservation Management");
		menuItem3 = new MenuItem("Log Out");
		bPane = new BorderPane();
		
	}
	
	private void layout() {
		menuBar.getMenus().addAll(mainMenu);
		mainMenu.getItems().addAll(menuItem1, menuItem2, menuItem3);
		
		bPane.setTop(menuBar);
		scene = new Scene(bPane, 800,500);
	}

	public static void main(String[] args) {
		launch(args);

	}

	@Override
	public void start(Stage primaryStage) throws Exception {
		initialize();
		layout();
		
		primaryStage.setScene(scene);
		primaryStage.setTitle("KingsHcut");
		primaryStage.show();
	}

}
