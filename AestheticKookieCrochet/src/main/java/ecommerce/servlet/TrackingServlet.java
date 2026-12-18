package ecommerce.servlet;

import ecommerce.dao.OrderDAO;
import ecommerce.model.Order;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/TrackingServlet")
public class TrackingServlet extends HttpServlet {
    private static final long serialVersionUID=1L;
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
        String ref=req.getParameter("ref");
        if(ref==null||ref.trim().isEmpty()){resp.sendRedirect("tracking.jsp");return;}
        try{
            Order order=OrderDAO.findByTracking(ref.trim());
            req.setAttribute("trackingOrder",order);
            req.getRequestDispatcher("tracking.jsp").forward(req,resp);
        }catch(Exception e){e.printStackTrace();req.setAttribute("trackingError","Unable to load shipment tracking. Check your database connection.");req.getRequestDispatcher("tracking.jsp").forward(req,resp);}
    }
}
