package seng202.team4.models;

import java.util.List;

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
     * Constructs a new Wine object with the specified parameters.
     * @param id Unique identifier of the wine
     * @param name Name of the wine blend
     * @param variety Grape variety of the wine (e.g. Pinot Noir)
     * @param vintage Year the grapes used for the wine were harvested
     * @param price Price of the wine per bottle
     * @param country Country where the wine was produced
     * @param region Region within the country of origin
     * @param winery Name of the winery which produced the wine
     * @param description Description of the wine which may include a short review or tasting note
     * @param awards List of awards the wine has received
     * @param scores List of scores, each corresponding to a particular taster
     * @param tasters List of taster names, each of whom provided a score for the wine
     * @param note Extra remarks about the wine
     * @param wishlisted Whether the wine is in the user's wishlist
     * @param favourited Whether the wine is in the user's favourites list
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
     * Includes all essential information (e.g. name, variety, winery).
     * Does not include whether the entry is wishlisted or favourited.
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

    @Override
    public boolean equals(Object o) {
        Wine other;
        if (o instanceof Wine) {
            other = (Wine) o;
        } else {
            return false;
        }
        if (!other.name.equals(this.name) || !other.variety.equals(this.variety) || !(other.vintage == this.vintage) || !other.winery.equals(this.winery) || !other.country.equals(this.country)) {
            return false;
        }
        return true;
    }
}