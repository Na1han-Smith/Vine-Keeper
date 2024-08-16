package seng202.team4.repository;

public class databaseManager {
    private static final databaseManager instance = new databaseManager();
    private databaseManager(){}

    public static databaseManager getInstance(){
        return instance;
    }

    public void connect(String url){
        // sets up a connection to the database with the specified url
    }


}
