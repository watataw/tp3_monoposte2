
import controller.ApplicationController;
import javafx.application.Application;
import javafx.stage.Stage;
import model.Game;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        Game game = new Game();

        ApplicationController controller = new ApplicationController();
        controller.openWindow();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
