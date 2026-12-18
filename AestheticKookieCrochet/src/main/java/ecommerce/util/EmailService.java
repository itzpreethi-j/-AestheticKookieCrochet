package ecommerce.util;

import ecommerce.model.Product;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Locale;

/**
 * Sends application emails through Gmail SMTP using only the Java 21 runtime.
 * This avoids an additional mail-library dependency in the Tomcat 11 project.
 */
public final class EmailService {

    private static final int CONNECT_TIMEOUT_MS = 15000;
    private static final int READ_TIMEOUT_MS = 20000;

    private EmailService() { }

    public static void sendPasswordResetEmail(String to, String customerName, String resetLink)
            throws IOException {
        String safeName = escapeHtml(blankTo(customerName, "there"));
        String safeLink = escapeHtml(resetLink);

        String html = """
                <!doctype html>
                <html><body style="margin:0;padding:24px;background:#fff7fa;font-family:Arial,sans-serif;color:#40333a">
                  <div style="max-width:600px;margin:0 auto;background:#ffffff;border:1px solid #f3dce5;border-radius:16px;overflow:hidden">
                    <div style="padding:26px 30px;background:#ef6a9a;color:#ffffff;font-size:22px;font-weight:bold">Aesthetic Kookie Crochet</div>
                    <div style="padding:30px">
                      <p>Hello %s,</p>
                      <h1 style="font-size:26px">Reset your password</h1>
                      <p>We received a request to reset the password for your account. Use the button below to choose a new password.</p>
                      <p style="margin:28px 0"><a href="%s" style="display:inline-block;padding:14px 24px;background:#e95791;color:#ffffff;text-decoration:none;border-radius:30px;font-weight:bold">Reset password</a></p>
                      <p>This link expires in <strong>30 minutes</strong> and can only be used once.</p>
                      <p>If you did not request this, you can ignore this email. Your password will not change.</p>
                      <p style="font-size:12px;color:#857780;word-break:break-all">If the button does not work, copy this link into your browser:<br>%s</p>
                    </div>
                  </div>
                </body></html>
                """.formatted(safeName, safeLink, safeLink);

        sendHtml(to, "Reset your Aesthetic Kookie Crochet password", html);
    }

    public static void sendOrderConfirmationEmail(
            String to,
            String customerName,
            String orderNumber,
            String phone,
            String address,
            String city,
            String pincode,
            String payment,
            double total,
            String orderDate,
            String trackingNumber,
            String estimatedDelivery,
            List<Product> products) throws IOException {

        StringBuilder rows = new StringBuilder();
        if (products != null) {
            for (Product product : products) {
                if (product == null) continue;
                rows.append("<tr>")
                    .append("<td style='padding:10px;border-bottom:1px solid #f1e5ea'>")
                    .append(escapeHtml(product.getName())).append("</td>")
                    .append("<td style='padding:10px;border-bottom:1px solid #f1e5ea;text-align:right'>₹")
                    .append(String.format(Locale.US, "%.2f", product.getPrice()))
                    .append("</td></tr>");
            }
        }

        String html = """
                <!doctype html>
                <html><body style="margin:0;padding:24px;background:#fff7fa;font-family:Arial,sans-serif;color:#40333a">
                  <div style="max-width:650px;margin:0 auto;background:#ffffff;border:1px solid #f3dce5;border-radius:16px;overflow:hidden">
                    <div style="padding:26px 30px;background:#ef6a9a;color:#ffffff;font-size:22px;font-weight:bold">Aesthetic Kookie Crochet</div>
                    <div style="padding:30px">
                      <h1 style="font-size:26px">Thank you for your order, %s!</h1>
                      <p>Your order has been received. Here are your order and delivery details.</p>
                      <p><strong>Order number:</strong> %s<br><strong>Order date:</strong> %s<br><strong>Payment method:</strong> %s</p>
                      <table style="width:100%%;border-collapse:collapse"><thead><tr><th style="padding:10px;text-align:left;border-bottom:2px solid #ef6a9a">Item</th><th style="padding:10px;text-align:right;border-bottom:2px solid #ef6a9a">Price</th></tr></thead><tbody>%s</tbody></table>
                      <p style="font-size:18px;text-align:right"><strong>Total: ₹%s</strong></p>
                      <div style="padding:18px;background:#fff3f7;border-radius:12px">
                        <strong>Shipment details</strong><br>
                        Tracking reference: %s<br>
                        Estimated delivery: %s<br>
                        Delivery address: %s, %s - %s<br>
                        Contact number: %s
                      </div>
                      <p>We will keep you updated as your handmade order moves through preparation and delivery.</p>
                    </div>
                  </div>
                </body></html>
                """.formatted(
                    escapeHtml(blankTo(customerName, "Customer")),
                    escapeHtml(orderNumber), escapeHtml(orderDate), escapeHtml(payment), rows,
                    String.format(Locale.US, "%.2f", total), escapeHtml(trackingNumber),
                    escapeHtml(estimatedDelivery), escapeHtml(address), escapeHtml(city),
                    escapeHtml(pincode), escapeHtml(phone));

        sendHtml(to, "Order confirmed - " + orderNumber, html);
    }

    private static void sendHtml(String recipient, String subject, String html) throws IOException {
        if (!EmailConfig.isConfigured()) {
            throw new IllegalStateException("Email is not configured. Set SMTP_USERNAME and SMTP_PASSWORD in the Tomcat environment or JVM properties.");
        }
        if (recipient == null || !recipient.matches("(?i)^[A-Z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$")) {
            throw new IllegalArgumentException("A valid recipient email address is required.");
        }

        String from = EmailConfig.SMTP_USERNAME;
        String fromName = encodeHeader(EmailConfig.FROM_NAME);
        String encodedSubject = encodeHeader(subject);
        String encodedBody = Base64.getMimeEncoder(76, "\r\n".getBytes(StandardCharsets.US_ASCII))
                .encodeToString(html.getBytes(StandardCharsets.UTF_8));

        try (Socket plain = new Socket()) {
            plain.connect(new java.net.InetSocketAddress(EmailConfig.SMTP_HOST, EmailConfig.SMTP_PORT), CONNECT_TIMEOUT_MS);
            plain.setSoTimeout(READ_TIMEOUT_MS);
            BufferedReader reader = new BufferedReader(new InputStreamReader(plain.getInputStream(), StandardCharsets.US_ASCII));
            BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(plain.getOutputStream(), StandardCharsets.US_ASCII));

            expect(readResponse(reader), 220, "SMTP greeting");
            command(writer, reader, "EHLO localhost", 250);
            command(writer, reader, "STARTTLS", 220);

            SSLSocket tls = (SSLSocket) ((SSLSocketFactory) SSLSocketFactory.getDefault()).createSocket(
                    plain, EmailConfig.SMTP_HOST, EmailConfig.SMTP_PORT, true);
            tls.setSoTimeout(READ_TIMEOUT_MS);
            tls.startHandshake();

            try (tls) {
                reader = new BufferedReader(new InputStreamReader(tls.getInputStream(), StandardCharsets.US_ASCII));
                writer = new BufferedWriter(new OutputStreamWriter(tls.getOutputStream(), StandardCharsets.US_ASCII));

                command(writer, reader, "EHLO localhost", 250);
                command(writer, reader, "AUTH LOGIN", 334);
                command(writer, reader, Base64.getEncoder().encodeToString(from.getBytes(StandardCharsets.UTF_8)), 334);
                command(writer, reader, Base64.getEncoder().encodeToString(EmailConfig.SMTP_PASSWORD.getBytes(StandardCharsets.UTF_8)), 235);
                command(writer, reader, "MAIL FROM:<" + from + ">", 250);
                command(writer, reader, "RCPT TO:<" + recipient + ">", 250, 251);
                command(writer, reader, "DATA", 354);

                String message = "From: " + fromName + " <" + from + ">\r\n"
                        + "To: <" + recipient + ">\r\n"
                        + "Subject: " + encodedSubject + "\r\n"
                        + "MIME-Version: 1.0\r\n"
                        + "Content-Type: text/html; charset=UTF-8\r\n"
                        + "Content-Transfer-Encoding: base64\r\n"
                        + "\r\n" + encodedBody + "\r\n";
                // SMTP DATA requires lines beginning with a period to be dot-stuffed.
                message = message.replace("\r\n.", "\r\n..");
                writer.write(message);
                writer.write(".\r\n");
                writer.flush();
                expect(readResponse(reader), 250, "message delivery");
                command(writer, reader, "QUIT", 221);
            }
        }
    }

    private static void command(BufferedWriter writer, BufferedReader reader, String command, int expected)
            throws IOException {
        command(writer, reader, command, expected, -1);
    }

    private static void command(BufferedWriter writer, BufferedReader reader, String command, int expected, int alternate)
            throws IOException {
        writer.write(command);
        writer.write("\r\n");
        writer.flush();
        expect(readResponse(reader), expected, command.startsWith("AUTH") ? "SMTP authentication" : command, alternate);
    }

    private static String readResponse(BufferedReader reader) throws IOException {
        StringBuilder response = new StringBuilder();
        String line;
        do {
            line = reader.readLine();
            if (line == null) throw new IOException("SMTP server closed the connection unexpectedly.");
            response.append(line).append('\n');
        } while (line.length() >= 4 && line.charAt(3) == '-');
        return response.toString();
    }

    private static void expect(String response, int expected, String step) throws IOException {
        expect(response, expected, step, -1);
    }

    private static void expect(String response, int expected, String step, int alternate) throws IOException {
        int actual;
        try { actual = Integer.parseInt(response.substring(0, 3)); }
        catch (RuntimeException e) { throw new IOException("Invalid SMTP response during " + step + ": " + response.trim(), e); }
        if (actual != expected && actual != alternate) {
            throw new IOException("SMTP error during " + step + " (" + actual + "): " + response.trim());
        }
    }

    private static String encodeHeader(String value) {
        return "=?UTF-8?B?" + Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8)) + "?=";
    }

    private static String escapeHtml(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    private static String blankTo(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
}
