package de.iking.jannis.automatekicktipp.entities;

public class Season {
    private final int startYear;

    private Season(Integer startYear) {
        if(startYear== null) throw new IllegalArgumentException("Start year cannot be null");
        this.startYear = startYear;
    }

    public static Season fromStartYear(Integer startYear){
        return new Season(startYear);
    }

    public int getStartOfSeason(){
        return this.startYear;
    }
}
