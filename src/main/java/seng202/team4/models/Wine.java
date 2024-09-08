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
    private List<Integer> score;
    private List<String> taster;
    private String note;

    public Wine(String name, String variety, int vintage, double price, String country,
                String region, String winery, String description,
                List<String> awards, List<Integer> score, List<String> taster, String note) {
        this.name = name;
        this.variety = variety;
        this.vintage = vintage;
        this.price = price;
        this.country = country;
        this.region = region;
        this.winery = winery;
        this.description = description;
        this.awards = awards;
        this.score = score;
        this.taster = taster;
        this.note = note;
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
        return score;
    }

    public void setScores(List<Integer> score) {
        this.score = score;
    }

    public List<String> getTasters() {
        return taster;
    }

    public void setTasters(List<String> taster) {
        this.taster = taster;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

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
                ", Score=" + score +
                ", Taster=" + taster +
                '}';
    }
}
