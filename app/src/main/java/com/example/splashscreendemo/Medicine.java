package com.example.splashscreendemo;

public class Medicine {

    String medicineName;
    String medicineType;
    String reminderTime;
    String startDate;
    String courseDuration;
    String endDate;
    int requestCode;

    public Medicine() {
    }

    public Medicine(String medicineName, String medicineType, String reminderTime, String startDate, String courseDuration, String endDate, int requestCode) {
        this.medicineName = medicineName;
        this.medicineType = medicineType;
        this.reminderTime = reminderTime;
        this.startDate = startDate;
        this.courseDuration = courseDuration;
        this.endDate = endDate;
        this.requestCode = requestCode;
    }
    public String getMedicineName() {
        return medicineName;
    }
    public String getMedicineType() {
        return medicineType;
    }
    public String getReminderTime() {
        return reminderTime;
    }
    public String getStartDate() {
        return startDate;
    }
    public String getCourseDuration() {
        return courseDuration;
    }
    public String getEndDate() {
        return endDate;
    }
    public int getRequestCode() {
        return requestCode;
    }
}