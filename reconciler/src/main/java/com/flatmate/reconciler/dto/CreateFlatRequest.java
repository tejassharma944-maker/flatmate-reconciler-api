package com.flatmate.reconciler.dto;

public class CreateFlatRequest {
    private String name;
    private String pin;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPin() { return pin; }
    public void setPin(String pin) { this.pin = pin; }
}