package com.example.splashscreendemo;

public class MedicineInformation {

    private String medicineName;
    private String uses;
    private String suitableFor;
    private String whenToTake;
    private String generalInfo;
    private String precautions;

    public MedicineInformation() {
    }

    public MedicineInformation(
            String medicineName,
            String uses,
            String suitableFor,
            String whenToTake,
            String generalInfo,
            String precautions) {

        this.medicineName = medicineName;
        this.uses = uses;
        this.suitableFor = suitableFor;
        this.whenToTake = whenToTake;
        this.generalInfo = generalInfo;
        this.precautions = precautions;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public String getUses() {
        return uses;
    }

    public String getSuitableFor() {
        return suitableFor;
    }

    public String getWhenToTake() {
        return whenToTake;
    }

    public String getGeneralInfo() {
        return generalInfo;
    }

    public String getPrecautions() {
        return precautions;
    }
}