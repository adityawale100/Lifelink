package com.example.splashscreendemo;

public class Donor {

    private String documentId;
    private String uid;
    private String name;
    private String bloodGroup;
    private String age;
    private String weight;
    private String phone;
    private String city;
    private String address;
    private String lastDonation;

    // Required empty constructor for Firestore
    public Donor() {
    }

    // Constructor used while registering a donor
    public Donor(String documentId, String uid, String name,
                 String bloodGroup, String age, String weight,
                 String phone, String city,
                 String address, String lastDonation) {

        this.documentId = documentId;
        this.uid = uid;
        this.name = name;
        this.bloodGroup = bloodGroup;
        this.age = age;
        this.weight = weight;
        this.phone = phone;
        this.city = city;
        this.address = address;
        this.lastDonation = lastDonation;
    }

    public String getDocumentId() {
        return documentId;
    }

    public String getUid() {
        return uid;
    }

    public String getName() {
        return name;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public String getAge() {
        return age;
    }

    public String getWeight() {
        return weight;
    }

    public String getPhone() {
        return phone;
    }

    public String getCity() {
        return city;
    }

    public String getAddress() {
        return address;
    }

    public String getLastDonation() {
        return lastDonation;
    }

    public void setDocumentId(String documentId) {
        this.documentId = documentId;
    }
}