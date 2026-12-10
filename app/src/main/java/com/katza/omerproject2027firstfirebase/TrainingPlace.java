package com.katza.omerproject2027firstfirebase;

public class TrainingPlace {

    private long id;
    private String type;
    private Double lat;
    private Double lon;
    private PlaceCenter center;
    private PlaceTags tags;

    public long getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public Double getLat() {
        if (center != null) {
            return center.getLat();
        }

        return lat;
    }

    public Double getLon() {
        if (center != null) {
            return center.getLon();
        }

        return lon;
    }

    public PlaceTags getTags() {
        return tags;
    }
}