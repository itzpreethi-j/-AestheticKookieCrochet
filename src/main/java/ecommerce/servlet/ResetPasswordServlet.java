package ecommerce.servlet;

import ecommerce.dao.UserDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebServlet("/ResetPasswordServlet")
public class ResetPasswordServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(
            HttpServletRequest req,
            HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String token = req.getParameter("token");
        String password = req.getParameter("password");
        String confirm = req.getParameter("confirmPassword");

        token = token == null ? "" : token.trim();

        HttpSession session = req.getSession();

        if (token.isEmpty()) {
            session.setAttribute(
                    "resetError",
                    "This reset link is missing. Please request a new password reset email."
            );
            resp.sendRedirect("forgot-password.jsp");
            return;
        }

        if (password == null || password.length() < 6) {
            session.setAttribute(
                    "resetError",
                    "Password must contain at least 6 characters."
            );
            redirectBack(resp, token);
            return;
        }

        if (confirm == null || !password.equals(confirm)) {
            session.setAttribute(
                    "resetError",
                    "The two passwords do not match."
            );
            redirectBack(resp, token);
            return;
        }

        try {
            boolean changed =
                    UserDAO.resetPassword(UserDAO.hash(token), password);

            if (changed) {
                session.setAttribute(
                        "loginSuccess",
                        "Password changed successfully. Please log in with your new password."
                );

                resp.sendRedirect("login.jsp");

            } else {
                session.setAttribute(
                        "resetError",
                        "This reset link is invalid, expired, or has already been used. Please request a new link."
                );

                resp.sendRedirect("forgot-password.jsp");
            }

        } catch (Exception e) {

            e.printStackTrace();

            session.setAttribute(
                    "resetError",
                    "Unable to change your password right now. Please try again."
            );

            redirectBack(resp, token);
        }
    }

    private void redirectBack(
            HttpServletResponse resp,
            String token) throws IOException {

        resp.sendRedirect(
                "reset-password.jsp?token=" +
                URLEncoder.encode(token, StandardCharsets.UTF_8)
        );
    }
}
