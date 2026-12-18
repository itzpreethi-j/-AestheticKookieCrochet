package ecommerce.servlet;

import ecommerce.dao.UserDAO;
import ecommerce.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID=1L;
    protected void doPost(HttpServletRequest req,HttpServletResponse resp) throws ServletException,IOException {
        req.setCharacterEncoding("UTF-8");
        String email=req.getParameter("email")==null?"":req.getParameter("email").trim(); String password=req.getParameter("password");
        if(email.isEmpty()||password==null||password.isEmpty()){ req.getSession().setAttribute("loginError","Please enter your email and password."); resp.sendRedirect("login.jsp"); return; }
        try{ User user=UserDAO.login(email,password); if(user!=null){ HttpSession old=req.getSession(false); if(old!=null) old.invalidate(); HttpSession session=req.getSession(true); session.setAttribute("loggedUser",user); session.setAttribute("loginSuccess","Welcome back, "+user.getName()+"!"); resp.sendRedirect("home.jsp"); } else { req.getSession().setAttribute("loginError","Incorrect email or password."); resp.sendRedirect("login.jsp"); } }
        catch(Exception e){ e.printStackTrace(); req.getSession().setAttribute("loginError","Unable to connect to the database. Check MySQL and try again."); resp.sendRedirect("login.jsp"); }
    }
}
