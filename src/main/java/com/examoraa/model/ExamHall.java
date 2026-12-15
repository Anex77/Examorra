package com.examoraa.model;

public class ExamHall {

    private int hallId;
    private String hallName;
    private String roomNumber;
    private int capacity;

    public ExamHall(
            int hallId,
            String hallName,
            String roomNumber,
            int capacity
    ) {
        this.hallId = hallId;
        this.hallName = hallName;
        this.roomNumber = roomNumber;
        this.capacity = capacity;
    }

    public int getHallId() {
        return hallId;
    }

    public String getHallName() {
        return hallName;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public int getCapacity() {
        return capacity;
    }
}