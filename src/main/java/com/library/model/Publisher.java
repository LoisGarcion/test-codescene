package com.library.model;

public class Publisher {
    private String name;
    private Address address;

    public Publisher(String name) {
        this.name = name;
    }

    public String getName() { return name; }
    public Address getAddress() { return address; }
    public void setAddress(Address address) { this.address = address; }

    @Override
    public String toString() { return name; }
}
