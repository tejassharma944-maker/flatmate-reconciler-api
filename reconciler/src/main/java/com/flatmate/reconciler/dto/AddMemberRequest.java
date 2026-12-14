package com.flatmate.reconciler.dto;

import com.flatmate.reconciler.entity.DietType;

public class AddMemberRequest {
    private String name;
    private String upiId;
    private DietType dietType;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getUpiId() { return upiId; }
    public void setUpiId(String upiId) { this.upiId = upiId; }

    public DietType getDietType() { return dietType; }
    public void setDietType(DietType dietType) { this.dietType = dietType; }
}