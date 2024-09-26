package seng202.team4.utils;

public interface Memento {
     String getFxmlPath();
     <T extends Originator> Class<T> getController();
}
