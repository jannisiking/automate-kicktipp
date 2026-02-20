package de.iking.jannis.automatekicktipp.entities;

public record Season(String season) {

    public Season {
        if(!season.matches("^\\d{2}/\\d{2}$")) throw new IllegalArgumentException("The Season name has no valid format");
    }
}
