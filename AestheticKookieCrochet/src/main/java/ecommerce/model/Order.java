package ecommerce.model;

import java.io.Serializable;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Order implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private String orderNumber;
    private int userId;
    private String customerName, email, phone, shippingAddress, city, pincode, paymentMethod, status;
    private double totalAmount;
    private Timestamp createdAt;
    private String trackingNumber, carrier, shipmentStatus, currentLocation;
    private int progress;
    private LocalDate estimatedDelivery;
    private List<TrackingEvent> trackingEvents = new ArrayList<>();

    public int getId(){return id;} public void setId(int v){id=v;}
    public String getOrderNumber(){return orderNumber;} public void setOrderNumber(String v){orderNumber=v;}
    public int getUserId(){return userId;} public void setUserId(int v){userId=v;}
    public String getCustomerName(){return customerName;} public void setCustomerName(String v){customerName=v;}
    public String getEmail(){return email;} public void setEmail(String v){email=v;}
    public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
    public String getShippingAddress(){return shippingAddress;} public void setShippingAddress(String v){shippingAddress=v;}
    public String getCity(){return city;} public void setCity(String v){city=v;}
    public String getPincode(){return pincode;} public void setPincode(String v){pincode=v;}
    public String getPaymentMethod(){return paymentMethod;} public void setPaymentMethod(String v){paymentMethod=v;}
    public double getTotalAmount(){return totalAmount;} public void setTotalAmount(double v){totalAmount=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public Timestamp getCreatedAt(){return createdAt;} public void setCreatedAt(Timestamp v){createdAt=v;}
    public String getTrackingNumber(){return trackingNumber;} public void setTrackingNumber(String v){trackingNumber=v;}
    public String getCarrier(){return carrier;} public void setCarrier(String v){carrier=v;}
    public String getShipmentStatus(){return shipmentStatus;} public void setShipmentStatus(String v){shipmentStatus=v;}
    public String getCurrentLocation(){return currentLocation;} public void setCurrentLocation(String v){currentLocation=v;}
    public int getProgress(){return progress;} public void setProgress(int v){progress=v;}
    public LocalDate getEstimatedDelivery(){return estimatedDelivery;} public void setEstimatedDelivery(LocalDate v){estimatedDelivery=v;}
    public List<TrackingEvent> getTrackingEvents(){return trackingEvents;} public void setTrackingEvents(List<TrackingEvent> v){trackingEvents=v;}
}
