package ecommerce.servlet;

import ecommerce.dao.UserDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/RegisterServlet")
public class RegisterServlet extends HttpServlet {
    private static final long serialVersionUID=1L;
    protected void doPost(HttpServletRequest req,HttpServletResponse resp) throws ServletException,IOException {
        req.setCharacterEncoding("UTF-8");
        String name=trim(req.getParameter("name")); String email=trim(req.getParameter("email")); String phone=trim(req.getParameter("phone")); String password=req.getParameter("password"); String confirm=req.getParameter("confirmPassword");
        if(name.isEmpty()||email.isEmpty()||password==null||password.length()<6||confirm==null||!password.equals(confirm)){ req.getSession().setAttribute("registerError","Please enter valid details. Password must be at least 6 characters and both passwords must match."); resp.sendRedirect("register.jsp"); return; }
        try{ if(UserDAO.register(name,email,phone,password)){ req.getSession().setAttribute("registerSuccess","Account created successfully. Please log in."); resp.sendRedirect("login.jsp"); } else { req.getSession().setAttribute("registerError","An account with this email already exists."); resp.sendRedirect("register.jsp"); } }
        catch(Exception e){ e.printStackTrace(); req.getSession().setAttribute("registerError","Unable to connect to the database. Check MySQL and the database settings, then try again."); resp.sendRedirect("register.jsp"); }
    }
    private String trim(String s){return s==null?"":s.trim();}
}
