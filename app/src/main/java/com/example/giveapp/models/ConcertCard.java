package com.example.giveapp.models;

import java.io.Serializable;

public class ConcertCard implements Serializable {

    private String id;
    private String artist;
    private String country;
    private String status;
    private int participantsCount;
    private int goal;
    private String image;

    public ConcertCard() {
    }

    public ConcertCard(String id, String artist, String country, String status,
                       int participantsCount, int goal, String image) {
        this.id = id;
        this.artist = artist;
        this.country = country;
        this.status = status;
        this.participantsCount = participantsCount;
        this.goal = goal;
        this.image = image;
    }

    public String getId() {
        return id;
    }

    public String getArtist() {
        return artist;
    }

    public String getCountry() {
        return country;
    }

    public String getStatus() {
        return status;
    }

    public int getParticipantsCount() {
        return participantsCount;
    }

    public int getGoal() {
        return goal;
    }

    public String getImage() {
        return image;
    }
}