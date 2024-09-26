package seng202.team4.gui;

import seng202.team4.utils.History;
import seng202.team4.utils.Memento;
import seng202.team4.utils.Originator;
import seng202.team4.utils.StandardMemento;

public class DataVisualisationController implements Originator {
    @Override
    public void saveState() {
        History.addMemento(new StandardMemento<>("/fxml/data_visulisation.fxml", DataVisualisationController.class));
    }

    @Override
    public void restoreState(Memento memento) {

    }
    // Class not implemented for deliverable 2.
}