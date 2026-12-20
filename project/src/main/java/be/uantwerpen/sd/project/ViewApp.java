package be.uantwerpen.sd.project;

import be.uantwerpen.sd.project.view.MainView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ViewApp extends Application {
    private TripController controller; // keep a reference for the lifetime of the app

    @Override
    public void start(Stage stage) {
        TripManager model = TripManager.getInstance();

        MainView view = new MainView();
        controller = new TripController(model, view);

        stage.setTitle("Travel Planner");
        stage.setScene(new Scene(view, 1150, 680));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}