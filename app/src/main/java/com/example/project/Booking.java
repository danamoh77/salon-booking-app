
package com.example.project;
public class Booking {
    public String name;
    public String phone;
    public String service;
    public String date;
    public String time;
    public int price;
    public String bookingCode;

    public Booking() { }

    public Booking(String name, String phone, String service,
                   String date, String time, int price, String bookingCode) {
        this.name = name;
        this.phone = phone;
        this.service = service;
        this.date = date;
        this.time = time;
        this.price = price;
        this.bookingCode = bookingCode;
    }
}
