package ecommerce.servlet;

import ecommerce.dao.OrderDAO;
import ecommerce.model.Product;
import ecommerce.model.User;
import ecommerce.util.EmailService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@WebServlet("/OrderServlet")
public class OrderServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    @SuppressWarnings("unchecked")
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session=request.getSession();
        User user=(User)session.getAttribute("loggedUser");
        if(user==null){session.setAttribute("orderError","Please login before placing an order. Your order will then be saved to your account.");response.sendRedirect("login.jsp");return;}

        String name=clean(request.getParameter("name"));
        String email=clean(request.getParameter("email")).toLowerCase();
        String phone=clean(request.getParameter("phone"));
        String address=clean(request.getParameter("address"));
        String city=clean(request.getParameter("city"));
        String pincode=clean(request.getParameter("pincode"));
        String payment=clean(request.getParameter("payment"));
        List<Product> cart=(List<Product>)session.getAttribute("cart");

        if(cart==null||cart.isEmpty()){response.sendRedirect("cart.jsp");return;}
        if(name.isEmpty()||email.isEmpty()||phone.isEmpty()||address.isEmpty()||city.isEmpty()||!pincode.matches("\\d{6}")){
            session.setAttribute("orderError","Please complete all delivery details. PIN code must contain 6 digits.");response.sendRedirect("checkout.jsp");return;
        }

        double total=0;for(Product p:cart)total+=p.getPrice();
        String orderNumber="AKC-"+UUID.randomUUID().toString().substring(0,8).toUpperCase();
        String trackingNumber="AKC-TRK-"+UUID.randomUUID().toString().replace("-","").substring(0,12).toUpperCase();
        LocalDateTime now=LocalDateTime.now();
        LocalDate estimated=LocalDate.now().plusDays(5);
        String orderDateDisplay=now.format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));
        String estimatedDisplay=estimated.format(DateTimeFormatter.ofPattern("dd MMM yyyy"));

        try {
            OrderDAO.createOrder(user.getId(),orderNumber,name,email,phone,address,city,pincode,payment,total,trackingNumber,estimated,cart);
        } catch(Exception e){
            e.printStackTrace();
            session.setAttribute("orderError","The order could not be saved to MySQL. Please check the database tables and try again.");
            response.sendRedirect("checkout.jsp");return;
        }

        boolean emailSent=false;String emailMessage;
        try{
            EmailService.sendOrderConfirmationEmail(email,name,orderNumber,phone,address,city,pincode,payment,total,orderDateDisplay,trackingNumber,estimatedDisplay,cart);
            emailSent=true;emailMessage="Order confirmation and shipment details were sent to "+email+".";
        }catch(Exception e){e.printStackTrace();emailMessage="Order saved successfully, but the confirmation email could not be sent. Configure SMTP_USERNAME and SMTP_PASSWORD in the Tomcat Environment settings.";}

        session.setAttribute("orderId",orderNumber);session.setAttribute("customerName",name);session.setAttribute("email",email);session.setAttribute("phone",phone);session.setAttribute("address",address);session.setAttribute("city",city);session.setAttribute("pincode",pincode);session.setAttribute("payment",payment);session.setAttribute("orderTotal",total);session.setAttribute("orderDateDisplay",orderDateDisplay);session.setAttribute("shipmentReference",trackingNumber);session.setAttribute("estimatedDelivery",estimatedDisplay);session.setAttribute("lastOrderItems",cart);session.setAttribute("orderEmailSent",emailSent);session.setAttribute("orderEmailMessage",emailMessage);
        session.removeAttribute("cart");
        response.sendRedirect("orderSuccess.jsp?tracking="+java.net.URLEncoder.encode(trackingNumber,java.nio.charset.StandardCharsets.UTF_8));
    }

    @Override protected void doGet(HttpServletRequest request,HttpServletResponse response)throws ServletException,IOException{response.sendRedirect("checkout.jsp");}
    private static String clean(String value){return value==null?"":value.trim();}
}
