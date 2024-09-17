package seng202.team4.gui;

import javafx.beans.Observable;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.ImageView;
import javafx.scene.text.Text;
import seng202.team4.models.Wine;
import seng202.team4.services.WineService;

import java.util.List;

public class TastingNotesController {
    @FXML
    public TableView notes;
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
    public Wine selected;
    public WineService wineService;

    /**
     *
     * @param mainPageController instance to control scene switching and navigation components
     * @param fromIndividual
     */
    public void setMainPageController(MainPageController mainPageController, boolean fromIndividual) {
        this.mainPageController = mainPageController;
        this.wineService = new WineService();
        if (fromIndividual) {
            selected = mainPageController.getWine();
            wineName.setText(selected.getName());
            noteMainText.setText(selected.getNote());
            mainPageController.setFromIndividual(false);
        }
        setRows();
        setColumns();

    }

    public void setRows() {
        notes.setRowFactory(tv -> {
            TableRow<Wine> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 1 && (!row.isEmpty())) {
                    Wine rowData = row.getItem();
                    selected = rowData;
                    wineName.setText(selected.getName());
                    noteMainText.setText(selected.getNote());
                }

                if (event.getClickCount() == 2 && (!row.isEmpty())) {
                    Wine rowData = row.getItem();
                    mainPageController.optionsBar.setVisible(false);
                    mainPageController.setWine(rowData);
                    mainPageController.setMainDisplay("/fxml/individual_wine.fxml", IndividualWineController.class);
                }
            });
            return row;
        });

        List<Wine> wines = wineService.getNotedWines();

        ObservableList<Wine> goodWines = FXCollections.observableArrayList(wines);

        notes.setItems(goodWines);
    }

    public void removeNote(ActionEvent actionEvent) {
        if (selected != null) {
            selected.setNote(null);
            wineName.setText("Select a wine");
            noteMainText.setText("");
            wineService.update(selected.getId(), selected);
            selected = null;
        }
        setRows();
    }

    public void saveNote(ActionEvent actionEvent) {
        if (selected != null) {
            selected.setNote(noteMainText.getText());
            wineName.setText("Select a wine");
            noteMainText.setText("");
            wineService.update(selected.getId(), selected);
            selected = null;
        }
        setRows();
    }

    public void setColumns() {
        NameCol.setCellValueFactory(new PropertyValueFactory<Wine, String>("name"));
        NameCol.setResizable(false);
        NameCol.setReorderable(false);

        WineryCol.setCellValueFactory(new PropertyValueFactory<Wine, String>("winery"));
        WineryCol.setResizable(false);
        WineryCol.setReorderable(false);

        VintageCol.setCellValueFactory(new PropertyValueFactory<Wine, Integer>("vintage"));
        VintageCol.setResizable(false);
        VintageCol.setReorderable(false);
    }
}
