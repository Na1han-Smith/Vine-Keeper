package seng202.team4;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import seng202.team4.gui.MainPageController;

/**
 * The main application window for the JavaFX application.
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */
public class MainWindow extends Application {
    private static final Logger log = LogManager.getLogger(MainWindow.class);

    /**
     * Loads mainPage.fxml and sets the primary stage with the root AnchorPane
     * @param primaryStage The primary stage for the application.
     * @throws Exception If loading the FXML file or initializing the scene fails.
     */
    @Override
    public void start(Stage primaryStage) throws Exception {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main_page.fxml"));
            AnchorPane root = new AnchorPane();
            loader.setRoot(root);
            loader.load();

            MainPageController mainPageController = loader.getController();
            mainPageController.init(primaryStage);
            Scene scene = new Scene(root);
            primaryStage.setScene(scene);
            primaryStage.setResizable(false);
            primaryStage.setTitle("VineKeeper - Home");
            Image icon = new Image(getClass().getResourceAsStream("/images/vk-icon.png"));
            primaryStage.getIcons().add(icon);
            primaryStage.show();

        } catch (Exception e) {
            log.error("Failed to load the main window.", e);
            throw e;
        }
    }
}