package ecommerce.servlet;

import ecommerce.dao.OrderDAO;
import ecommerce.model.Order;
import ecommerce.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/OrderHistoryServlet")
public class OrderHistoryServlet extends HttpServlet {
    private static final long serialVersionUID=1L;
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
        User user=(User)req.getSession().getAttribute("loggedUser");
        if(user==null){resp.sendRedirect("login.jsp");return;}
        try{List<Order> orders=OrderDAO.findByUser(user.getId());req.setAttribute("orders",orders);req.getRequestDispatcher("order-history.jsp").forward(req,resp);}catch(Exception e){e.printStackTrace();req.setAttribute("historyError","Unable to load your orders.");req.getRequestDispatcher("order-history.jsp").forward(req,resp);}
    }
}
