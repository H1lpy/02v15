package ru.demo.sessia15.model;

import jakarta.persistence.*;

import java.io.Serializable;

@Entity
@Table(name = "metro_lines")
public class MetroLine implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int numberpp;

    @Column(name = "line_code")
    private int lineCode;

    @Column(name = "line_name", length = 100)
    private String lineName;

    @Column(name = "stations_count")
    private int stationsCount;

    @Column(name = "length")
    private double length;

    public MetroLine() {}

    public MetroLine(int lineCode, String lineName, int stationsCount, double length) {
        this.lineCode = lineCode;
        this.lineName = lineName;
        this.stationsCount = stationsCount;
        this.length = length;
    }

    public String getId() { return String.valueOf(numberpp); }
    public void setId(int id) { this.numberpp = id; }

    public int getLineCode() { return lineCode; }
    public void setLineCode(int lineCode) { this.lineCode = lineCode; }

    public String getLineName() { return lineName; }
    public void setLineName(String lineName) { this.lineName = lineName; }

    public int getStationsCount() { return stationsCount; }
    public void setStationsCount(int stationsCount) { this.stationsCount = stationsCount; }

    public double getLength() { return length; }
    public void setLength(double length) { this.length = length; }
}