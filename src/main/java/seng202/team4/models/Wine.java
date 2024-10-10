package seng202.team4.models;

import java.util.List;

/**
 * The {@code Wine} class represents a wine object containing various attributes such as name, variety,
 * vintage, price, country, region, winery, and more. It is used to store and manage wine-related data
 * for database manipulation and display in a GUI table.
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */
public class Wine {
    private String name;
    private String variety;
    private int vintage;
    private double price;
    private String country;
    private String region;
    private String winery;
    private String description;
    private List<String> awards;
    private List<Integer> scores;
    private List<String> tasters;
    private String note;
    private final int id;
    private int wishlisted;
    private int favourited;

    /**
     * Constructor for creating a wine object to use in WineDAO database manipulation
     * and for displaying wine in our GUI table
     * @param id Primary key of the wine, represents WineID in the database
     * @param name The name of a wine
     * @param variety The variety of a wine
     * @param vintage The year of a wine
     * @param price Wines price
     * @param country Country for a wine
     * @param region Region for a wine
     * @param winery Winery for a wine
     * @param description Description for a wine
     * @param awards List of awards for a wine
     * @param scores List of scores for a wine, parallel list with tasters
     * @param tasters List of tasterID
     * @param note Tasting notes for wines, string will be empty upon creation, users add manually
     * @param wishlisted 1 for wishlisted, 0 for not wishlisted
     * @param favourited 1 for favourited, 0 for not favourited
     */
    public Wine(int id, String name, String variety, int vintage, double price, String country,
                String region, String winery, String description,
                List<String> awards, List<Integer> scores, List<String> tasters, String note, int wishlisted, int favourited) {
        this.id = id;
        this.name = name;
        this.variety = variety;
        this.vintage = vintage;
        this.price = price;
        this.country = country;
        this.region = region;
        this.winery = winery;
        this.description = description;
        this.awards = awards;
        this.scores = scores;
        this.tasters = tasters;
        this.note = note;
        this.wishlisted = wishlisted;
        this.favourited = favourited;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getVariety() {
        return variety;
    }

    public void setVariety(String variety) {
        this.variety = variety;
    }

    public int getVintage() {
        return vintage;
    }

    public void setVintage(int vintage) {
        this.vintage = vintage;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(float price) {
        this.price = price;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getWinery() {
        return winery;
    }

    public void setWinery(String winery) {
        this.winery = winery;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getAwards() {
        return awards;
    }

    public void setAwards(List<String> awards) {
        this.awards = awards;
    }

    public List<Integer> getScores() {
        return scores;
    }

    /**
     * Calculates and returns the average score of the wine.
     * @return the average score or 0 if no scores are present.
     */
    public Integer getAverageScores() {
        if (!scores.isEmpty()) {
            int sum = 0;
            for (int score : scores) {
                sum += score;
            }
            return sum / scores.size();
        } else {
            return 0;
        }
    }

    public void setScores(List<Integer> score) {
        this.scores = score;
    }

    public List<String> getTasters() {
        return tasters;
    }

    public void setTasters(List<String> taster) {
        this.tasters = taster;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public int getWishlisted() {
        return wishlisted;
    }

    public void setWishlisted(int wishlisted) {
        this.wishlisted = wishlisted;
    }

    public int getFavourited() {
        return favourited;
    }

    public void setFavourited(int favourited) {
        this.favourited = favourited;
    }

    /**
     * Returns a string representation of Wine object.
     * Includes only all essential information (e.g. name, variety, winery).
     * @return string representation of Wine object
     */
    @Override
    public String toString() {
        return "Wine {" +
                "Name='" + name + '\'' +
                ", Variety='" + variety + '\'' +
                ", Vintage=" + vintage +
                ", Price=" + price +
                ", Country='" + country + '\'' +
                ", Region='" + region + '\'' +
                ", Winery='" + winery + '\'' +
                ", Description='" + description + '\'' +
                ", Awards=" + awards +
                ", Score=" + scores +
                ", Taster=" + tasters +
                '}';
    }

    /**
     * Compares this wine object with another object for equality.
     * The objects are considered equal if they have the same name, variety, vintage, winery, and country.
     * @param o the object to be compared for equality with this wine.
     * @return true if the objects are equal, false otherwise.
     */
    @Override
    public boolean equals(Object o) {
        Wine other;
        if (o instanceof Wine) {
            other = (Wine) o;
        } else {
            return false;
        }
        return other.name.equals(this.name) && other.variety.equals(this.variety) && other.vintage == this.vintage && other.winery.equals(this.winery) && other.country.equals(this.country);
    }
}