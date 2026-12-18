<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.sql.Connection" %>
<%@ page import="ecommerce.util.DBConnection" %>
<%@ page import="ecommerce.util.DatabaseInitializer" %>
<!DOCTYPE html><html><head><meta charset="UTF-8"><title>Database Test</title><style>body{font-family:Arial;background:#fffaf7;padding:40px;color:#432f35}.box{max-width:850px;margin:auto;background:#fff;border:1px solid #f0e4e8;border-radius:20px;padding:30px;box-shadow:0 12px 40px #00000012}.ok{color:#2e7d32}.bad{color:#b3261e}pre{background:#272124;color:#f7dce5;padding:18px;border-radius:12px;overflow:auto}</style></head><body><div class="box"><h1>🧶 Aesthetic Kookie Crochet — Database Test</h1><%
try {
    DatabaseInitializer.initialize();
    try(Connection con=DBConnection.getConnection()) {
        out.println("<h2 class='ok'>✅ Database connected successfully</h2>");
        out.println("<p>Database: <b>"+con.getCatalog()+"</b></p>");
        out.println("<p>Server: <b>"+con.getMetaData().getDatabaseProductVersion()+"</b></p>");
    }
} catch(Exception e) {
    out.println("<h2 class='bad'>❌ Database connection failed</h2>");
    out.println("<pre>"); e.printStackTrace(new java.io.PrintWriter(out)); out.println("</pre>");
}
%><p><a href="home.jsp">← Back to shop</a></p></div></body></html>
