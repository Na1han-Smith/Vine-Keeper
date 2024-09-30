package seng202.team4.gui;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.css.PseudoClass;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import seng202.team4.models.Wine;
import seng202.team4.services.WineService;
import seng202.team4.utils.History;
import seng202.team4.utils.Memento;
import seng202.team4.utils.Originator;
import seng202.team4.utils.StandardMemento;

import java.util.List;
import java.util.Optional;

public class TastingNotesController implements Originator {
    @FXML
    public TableView<Wine> notes;
    @FXML
    public TableColumn<Wine, String> NameCol;
    @FXML
    public TableColumn<Wine, String> WineryCol;
    @FXML
    public TableColumn<Wine, Integer> VintageCol;
    @FXML
    public Button removeNote;
    @FXML
    public Label titleLabel;
    @FXML
    public TextField noteMainText;
    @FXML
    public Button saveNoteButton;
    @FXML
    public Label wineName;
    @FXML
    public MainPageController mainPageController;
    @FXML
    public Label messageLabel;
    public Wine selected;
    public WineService wineService;


    /**
     * Performs operations to setup tasting notes page
     * @param mainPageController instance to control scene switching and navigation components
     * @param fromIndividual flag to show the page was launched from individual wine page
     */
    public void setupTastingNotesPage(MainPageController mainPageController, boolean fromIndividual) {
        this.mainPageController = mainPageController;
        this.wineService = new WineService();
        noteMainText.setAlignment(Pos.TOP_LEFT);
        if (fromIndividual) {
            selected = mainPageController.getWine();
            if (selected.getNote() == null) {
                selected.setNote("");
                wineService.update(selected.getId(), selected);
            }
            wineName.setText(selected.getName());
            noteMainText.setText(selected.getNote());
            setRows(true);
            setColumns();
            mainPageController.setFromIndividual(false);
        } else {
            setRows(false);
            setColumns();
        }


    }

    /**
     * Configures the row factory for the table view displaying wines with notes.
     * This method sets up the behavior for clicking on rows in the table view. A single-click on a row updates the
     * wine name and note details in the UI, while a double-click opens the detailed view of the selected wine. The method
     * also populates the table view with wines that have notes by retrieving them from the {@link WineService}.
     */
    public void setRows(Boolean select) {
        notes.setRowFactory(tv -> {
            TableRow<Wine> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 1 && (!row.isEmpty())) {
                    selected = row.getItem();
                    wineName.setText(selected.getName());
                    noteMainText.setText(selected.getNote());
                    messageLabel.setText("");
                }
                if (event.getClickCount() == 2 && (!row.isEmpty())) {
                    Wine rowData = row.getItem();
                    mainPageController.optionsBar.setVisible(false);
                    mainPageController.setWine(rowData);
                    saveState();
                    mainPageController.setMainDisplay("/fxml/individual_wine.fxml", IndividualWineController.class);
                }
            });
            return row;
        });
        List<Wine> wines = wineService.getNotedWines();
        ObservableList<Wine> goodWines = FXCollections.observableArrayList(wines);
        notes.setItems(goodWines);
        if (select) {
            int index = goodWines.indexOf(selected);
            if (index != -1) {
                notes.getSelectionModel().select(index);
                notes.getFocusModel().focus(index);

                Platform.runLater(() -> notes.requestFocus());
            }
        }
    }

    /**
     * Removes the note from the currently selected wine and updates the UI accordingly.
     * If a wine is currently selected, its note is removed by setting it to {@code null}. The UI is then updated to
     * reflect the removal, with the wine name and note fields cleared. The method also updates the wine record in
     * the {@link WineService} and resets the selected wine to {@code null}. Finally, the rows in the table view are
     * refreshed to reflect the changes.
     */
    @FXML
    public void onRemoveNote() {
        if (selected != null) {
            Alert backAlert = new Alert(Alert.AlertType.CONFIRMATION);
            backAlert.setContentText("Are you sure you want to delete this note?");
            Optional<ButtonType> result = backAlert.showAndWait();
            if (result.get() == ButtonType.OK) {
                selected.setNote(null);
                wineName.setText("Select a wine");
                noteMainText.setText("");
                wineService.update(selected.getId(), selected);
                selected = null;
                messageLabel.setText("Note has been deleted");
            }
        }
        setRows(false);
    }

    /**
     * Saves the current note to the selected wine and updates the UI accordingly.
     * If a wine is currently selected, the note entered in the {@code noteMainText} field is saved to the wine's note
     * attribute. The UI is then updated to reflect this change, with the wine name and note fields cleared. The method
     * updates the wine record in the {@link WineService} and resets the selected wine to {@code null}. Finally, the
     * rows in the table view are refreshed to reflect the updated information.
     */
    @FXML
    public void onSaveNote() {
        if (selected != null) {
            selected.setNote(noteMainText.getText());
            wineName.setText("Select a wine");
            noteMainText.setText("");
            wineService.update(selected.getId(), selected);
            selected = null;
            messageLabel.setText("Note has been saved");
            notes.getSelectionModel().select(null);
        } else {
            messageLabel.setText("No note selected");
        }
        setRows(false);
    }

    /**
     * Configures the columns for the table view.
     * This method sets up the columns of the table view by specifying the cell value factory for each column. It defines
     * how the data for each column is extracted from the {@link Wine} objects. Each column is set to be non-resizable and
     * non-reorder-able to ensure a consistent layout. The columns configured are:
     * NameCol: Displays the name of the wine.
     * WineryCol: Displays the winery where the wine was produced.
     * VintageCol: Displays the vintage year of the wine.
     */
    public void setColumns() {
        NameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        NameCol.setResizable(false);
        NameCol.setReorderable(false);
        WineryCol.setCellValueFactory(new PropertyValueFactory<>("winery"));
        WineryCol.setResizable(false);
        WineryCol.setReorderable(false);
        VintageCol.setCellValueFactory(new PropertyValueFactory<>("vintage"));
        VintageCol.setResizable(false);
        VintageCol.setReorderable(false);
    }

    @Override
    public void saveState() {
        History.addMemento(new StandardMemento<>("/fxml/tasting_notes.fxml", TastingNotesController.class));
    }

    @Override
    public void restoreState(Memento memento) {}
}
