
package ecommerce.util;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/emailConfigTest")
public class EmailConfigTestServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/plain");
        response.setCharacterEncoding("UTF-8");

        EmailConfig.debugEmailConfig();

        if (EmailConfig.isConfigured()) {

            response.getWriter().println(
                    "SUCCESS: Email configuration is loaded."
            );

        } else {

            response.setStatus(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR
            );

            response.getWriter().println(
                    "ERROR: Email is not configured."
            );

            response.getWriter().println(
                    "Check SMTP_USERNAME and SMTP_PASSWORD."
            );
        }
    }
}
