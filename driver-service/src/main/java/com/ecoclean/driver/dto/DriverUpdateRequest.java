package com.ecoclean.driver.dto;

import jakarta.validation.constraints.NotBlank;

public class DriverUpdateRequest {

    @NotBlank(message = "Name is required")
    private String name;

    private String phone;
    private String vehicle;
    private String vehicleId;
    private String shift;
    private String address;

    public DriverUpdateRequest() {}

    public DriverUpdateRequest(String name, String phone, String vehicle, String vehicleId, String shift, String address) {
        this.name = name;
        this.phone = phone;
        this.vehicle = vehicle;
        this.vehicleId = vehicleId;
        this.shift = shift;
        this.address = address;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getVehicle() { return vehicle; }
    public void setVehicle(String vehicle) { this.vehicle = vehicle; }

    public String getVehicleId() { return vehicleId; }
    public void setVehicleId(String vehicleId) { this.vehicleId = vehicleId; }

    public String getShift() { return shift; }
    public void setShift(String shift) { this.shift = shift; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
}
