package seng202.team4.unittests.utils;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import seng202.team4.gui.TastingNotesController;
import seng202.team4.utils.History;
import seng202.team4.utils.StandardMemento;

import static org.junit.jupiter.api.Assertions.*;

public class HistoryTest {
    @BeforeEach
    public void resetHistory(){
        History.eraseHistory();
    }
    @Test
    public void addHistoryTest(){
        History.addMemento(new StandardMemento<>("/fxml/tasting_notes.fxml", TastingNotesController.class));
        assertEquals(1, History.getLength());
    }
    @Test
    public void addMaxHistoryTest(){
        for (int i = 0; i < 10; i++) {
            History.addMemento(new StandardMemento<>("/fxml/tasting_notes.fxml", TastingNotesController.class));
        }
        assertEquals(8, History.getLength());
    }

    @Test
    public void testGetLast(){
        History.addMemento(new StandardMemento<>("/fxml/tasting_notes.fxml", TastingNotesController.class));
        assertNotNull(History.getLastMemento());
    }
    @Test
    public void testEmptyHistoryGetLast(){
        assertNull(History.getLastMemento());
    }
}
