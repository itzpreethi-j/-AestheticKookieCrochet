package ecommerce.servlet;

import ecommerce.dao.UserDAO;
import ecommerce.util.EmailConfig;
import ecommerce.util.EmailService;
import ecommerce.util.ResetTokenUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.Timestamp;
import java.time.Instant;

@WebServlet("/ForgotPasswordServlet")
public class ForgotPasswordServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(
            HttpServletRequest req,
            HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String email = req.getParameter("email");
        email = email == null ? "" : email.trim().toLowerCase();

        HttpSession session = req.getSession();

        if (email.isEmpty()) {
            session.setAttribute("forgotError", "Please enter your email address.");
            resp.sendRedirect("forgot-password.jsp");
            return;
        }

        if (!EmailConfig.isConfigured()) {
            session.setAttribute(
                    "forgotError",
                    "Email is not configured. Set SMTP_USERNAME and SMTP_PASSWORD in your Tomcat server Environment settings, then restart Tomcat. See EMAIL_SETUP_AND_TEST.md."
            );
            resp.sendRedirect("forgot-password.jsp");
            return;
        }

        try {
            Integer userId = UserDAO.findUserIdByEmail(email);

            if (userId != null) {

                String token = ResetTokenUtil.generate();
                String tokenHash = UserDAO.hash(token);

                Timestamp expiresAt =
                        Timestamp.from(Instant.now().plusSeconds(30 * 60));

                UserDAO.saveResetToken(userId, tokenHash, expiresAt);

                String base =
                        req.getScheme() + "://" +
                        req.getServerName() +
                        ((req.getServerPort() == 80 || req.getServerPort() == 443)
                                ? ""
                                : ":" + req.getServerPort()) +
                        req.getContextPath();

                String link = base + "/reset-password.jsp?token=" + token;

                try {
                    EmailService.sendPasswordResetEmail(
                            email,
                            email,
                            link
                    );
                } catch (Exception mailError) {
                    UserDAO.invalidateActiveResetTokens(userId);
                    throw mailError;
                }
            }

            session.setAttribute(
                    "forgotSuccess",
                    "If an account exists for that email, a password reset link has been sent. Please check your inbox and spam folder."
            );

            resp.sendRedirect("forgot-password.jsp");

        } catch (Exception e) {

            e.printStackTrace();

            session.setAttribute(
                    "forgotError",
                    "Unable to send the reset email. Check the Eclipse console for the SMTP error, verify your Gmail App Password, and try again."
            );

            resp.sendRedirect("forgot-password.jsp");
        }
    }
}
