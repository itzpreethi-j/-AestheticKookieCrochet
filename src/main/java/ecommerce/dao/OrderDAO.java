package ecommerce.dao;

import ecommerce.model.Order;
import ecommerce.model.Product;
import ecommerce.model.TrackingEvent;
import ecommerce.util.DBConnection;
import ecommerce.util.DatabaseInitializer;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class OrderDAO {
    private OrderDAO() {}
    private static void ready() throws SQLException { DatabaseInitializer.initialize(); }

    public static int createOrder(int userId, String orderNumber, String name, String email, String phone,
                                  String address, String city, String pincode, String payment, double total,
                                  String trackingNumber, LocalDate estimatedDelivery, List<Product> cart) throws SQLException {
        ready();
        String orderSql = "INSERT INTO orders(order_number,user_id,customer_name,email,phone,shipping_address,city,pincode,payment_method,total_amount,status) VALUES(?,?,?,?,?,?,?,?,?,?,?)";
        String itemSql = "INSERT INTO order_items(order_id,product_id,product_name,quantity,price) VALUES(?,?,?,?,?)";
        String shipSql = "INSERT INTO shipments(order_id,tracking_number,carrier,status,current_location,progress,estimated_delivery) VALUES(?,?,?,?,?,?,?)";
        String eventSql = "INSERT INTO tracking_events(shipment_id,status,location,event_note) VALUES(?,?,?,?)";
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                int orderId;
                try (PreparedStatement ps = c.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, orderNumber); ps.setInt(2, userId); ps.setString(3,name); ps.setString(4,email); ps.setString(5,phone);
                    ps.setString(6,address); ps.setString(7,city); ps.setString(8,pincode); ps.setString(9,payment); ps.setDouble(10,total); ps.setString(11,"Order Confirmed");
                    ps.executeUpdate();
                    try(ResultSet rs=ps.getGeneratedKeys()){ if(!rs.next()) throw new SQLException("Order ID was not generated."); orderId=rs.getInt(1); }
                }
                try (PreparedStatement ps=c.prepareStatement(itemSql)) {
                    java.util.Map<String,Integer> qty=new java.util.LinkedHashMap<>();
                    java.util.Map<String,Product> byId=new java.util.LinkedHashMap<>();
                    for(Product p:cart){qty.put(p.getId(),qty.getOrDefault(p.getId(),0)+1);byId.put(p.getId(),p);}
                    for(Product p:byId.values()){ps.setInt(1,orderId);ps.setString(2,p.getId());ps.setString(3,p.getName());ps.setInt(4,qty.get(p.getId()));ps.setDouble(5,p.getPrice());ps.addBatch();}
                    ps.executeBatch();
                }
                int shipmentId;
                try(PreparedStatement ps=c.prepareStatement(shipSql,Statement.RETURN_GENERATED_KEYS)){
                    ps.setInt(1,orderId); ps.setString(2,trackingNumber); ps.setString(3,"Kookie Express"); ps.setString(4,"Order Confirmed"); ps.setString(5,"Aesthetic Kookie Crochet Studio"); ps.setInt(6,10); ps.setDate(7,Date.valueOf(estimatedDelivery)); ps.executeUpdate();
                    try(ResultSet rs=ps.getGeneratedKeys()){if(!rs.next())throw new SQLException("Shipment ID was not generated.");shipmentId=rs.getInt(1);}
                }
                try(PreparedStatement ps=c.prepareStatement(eventSql)){
                    ps.setInt(1,shipmentId);ps.setString(2,"Order Confirmed");ps.setString(3,"Aesthetic Kookie Crochet Studio");ps.setString(4,"Your order has been received and is waiting for handmade preparation.");ps.executeUpdate();
                }
                c.commit(); return orderId;
            } catch(Exception e){c.rollback(); if(e instanceof SQLException)throw(SQLException)e; throw new SQLException(e);} finally{c.setAutoCommit(true);}
        }
    }

    public static List<Order> findByUser(int userId) throws SQLException {
        ready();
        List<Order> out=new ArrayList<>();
        String sql="SELECT o.*,s.tracking_number,s.carrier,s.status AS shipment_status,s.current_location,s.progress,s.estimated_delivery FROM orders o LEFT JOIN shipments s ON s.order_id=o.id WHERE o.user_id=? ORDER BY o.created_at DESC";
        try(Connection c=DBConnection.getConnection();PreparedStatement ps=c.prepareStatement(sql)){ps.setInt(1,userId);try(ResultSet rs=ps.executeQuery()){while(rs.next())out.add(map(rs));}}
        return out;
    }

    public static Order findByTracking(String tracking) throws SQLException {
        ready();
        String sql="SELECT o.*,s.tracking_number,s.carrier,s.status AS shipment_status,s.current_location,s.progress,s.estimated_delivery,s.id AS shipment_id FROM orders o JOIN shipments s ON s.order_id=o.id WHERE s.tracking_number=? OR o.order_number=?";
        try(Connection c=DBConnection.getConnection();PreparedStatement ps=c.prepareStatement(sql)){ps.setString(1,tracking);ps.setString(2,tracking);try(ResultSet rs=ps.executeQuery()){if(rs.next()){Order o=map(rs);o.setTrackingEvents(events(c,rs.getInt("shipment_id")));return o;}}}
        return null;
    }

    private static List<TrackingEvent> events(Connection c,int shipmentId)throws SQLException{
        List<TrackingEvent> list=new ArrayList<>();
        try(PreparedStatement ps=c.prepareStatement("SELECT status,location,event_note,event_time FROM tracking_events WHERE shipment_id=? ORDER BY event_time DESC")){ps.setInt(1,shipmentId);try(ResultSet rs=ps.executeQuery()){while(rs.next())list.add(new TrackingEvent(rs.getString(1),rs.getString(2),rs.getString(3),rs.getTimestamp(4)));}}
        return list;
    }

    private static Order map(ResultSet rs)throws SQLException{
        Order o=new Order();o.setId(rs.getInt("id"));o.setOrderNumber(rs.getString("order_number"));o.setUserId(rs.getInt("user_id"));o.setCustomerName(rs.getString("customer_name"));o.setEmail(rs.getString("email"));o.setPhone(rs.getString("phone"));o.setShippingAddress(rs.getString("shipping_address"));o.setCity(rs.getString("city"));o.setPincode(rs.getString("pincode"));o.setPaymentMethod(rs.getString("payment_method"));o.setTotalAmount(rs.getDouble("total_amount"));o.setStatus(rs.getString("status"));o.setCreatedAt(rs.getTimestamp("created_at"));o.setTrackingNumber(rs.getString("tracking_number"));o.setCarrier(rs.getString("carrier"));o.setShipmentStatus(rs.getString("shipment_status"));o.setCurrentLocation(rs.getString("current_location"));o.setProgress(rs.getInt("progress"));Date d=rs.getDate("estimated_delivery");if(d!=null)o.setEstimatedDelivery(d.toLocalDate());return o;
    }
}
