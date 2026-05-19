package com.example.sira;

public class SmsModel {
    private String address;
    private String body;

    public SmsModel(String address, String body) {
        this.address = address;
        this.body = body;
    }

    public String getAddress() { return address; }
    public String getBody() { return body; }
}
