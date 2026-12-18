package ecommerce.model;

import java.io.Serializable;
import java.sql.Timestamp;

public class TrackingEvent implements Serializable {
    private static final long serialVersionUID = 1L;
    private String status, location, note;
    private Timestamp eventTime;
    public TrackingEvent() {}
    public TrackingEvent(String status,String location,String note,Timestamp eventTime){this.status=status;this.location=location;this.note=note;this.eventTime=eventTime;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public String getLocation(){return location;} public void setLocation(String v){location=v;}
    public String getNote(){return note;} public void setNote(String v){note=v;}
    public Timestamp getEventTime(){return eventTime;} public void setEventTime(Timestamp v){eventTime=v;}
}
