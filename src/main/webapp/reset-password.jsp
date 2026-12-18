<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
String token=request.getParameter("token");
if(token==null) token="";
String error=(String)session.getAttribute("resetError");
session.removeAttribute("resetError");
%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>Reset Password | Aesthetic Kookie Crochet</title>
<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
<link href="https://fonts.googleapis.com/css2?family=DM+Sans:wght@400;500;600;700;800&family=Playfair+Display:wght@500;600;700&display=swap" rel="stylesheet">
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.2/css/all.min.css">
<style>
:root{--pink:#ef5f91;--dark:#432f35;--cream:#fffaf7;--line:#f0e4e8}
body{margin:0;background:linear-gradient(135deg,#fffaf7,#fff0f5);font-family:"DM Sans",sans-serif;color:var(--dark);min-height:100vh}
.top{background:#f9c4d8;padding:9px;text-align:center;font-size:12px;font-weight:800}
.navbar{background:#fff;border-bottom:1px solid var(--line)}
.brand{color:var(--pink);font-size:21px;font-weight:800;text-decoration:none}
.box{max-width:570px;margin:auto;background:#fff;border:1px solid var(--line);border-radius:28px;box-shadow:0 20px 55px rgba(74,43,54,.10);padding:48px}
.icon{width:70px;height:70px;border-radius:22px;background:#fff0f5;color:var(--pink);display:flex;align-items:center;justify-content:center;font-size:28px}
.eyebrow{color:var(--pink);font-weight:800;text-transform:uppercase;letter-spacing:2px;font-size:11px}
.title{font-family:"Playfair Display",serif;font-size:42px}
.form-label{font-size:12px;font-weight:800}
.form-control{border:1px solid var(--line);border-radius:14px;padding:13px 15px}
.form-control:focus{border-color:#f1a5bd;box-shadow:0 0 0 4px rgba(239,95,145,.1)}
.btn-pink{background:var(--pink);border:1px solid var(--pink);color:white;border-radius:50px;padding:13px;font-weight:800}
.btn-pink:hover{background:#d94b7c;color:white}
.hint{font-size:11px;color:#8e7d83}
@media(max-width:600px){.box{padding:32px 24px}.title{font-size:36px}}
</style>
</head>
<body>
<div class="top">🧶 Handmade with love · 🚚 Free shipping above ₹999 · 🎁 Gift-ready favourites</div>
<nav class="navbar py-3">
<div class="container">
<a class="brand" href="home.jsp">🧶 Aesthetic Kookie Crochet</a>
<a href="login.jsp" class="btn btn-sm btn-light rounded-pill">Login</a>
</div>
</nav>
<main class="container py-5">
<div class="box">
<div class="icon"><i class="fa-solid fa-lock"></i></div>
<div class="eyebrow mt-4">Secure account recovery</div>
<h1 class="title mt-1">Create a new password</h1>
<p class="text-muted small">Choose a new password with at least 6 characters.</p>
<%if(error!=null){%><div class="alert alert-danger py-2 small"><%=error%></div><%}%>
<%if(token.isEmpty()){%>
<div class="alert alert-warning small">This page needs a valid reset link from your email. Please request a new one.</div>
<a href="forgot-password.jsp" class="btn btn-pink w-100">Request a new link</a>
<%}else{%>
<form action="ResetPasswordServlet" method="post" class="mt-4">
<input type="hidden" name="token" value="<%=token.replace("&","&amp;").replace("\"","&quot;")%>">
<div class="mb-3">
<label class="form-label">NEW PASSWORD</label>
<div class="input-group">
<input id="newPassword" class="form-control" type="password" name="password" minlength="6" placeholder="At least 6 characters" required>
<button class="btn btn-light border" type="button" onclick="togglePassword('newPassword','newEye')" aria-label="Show password"><i id="newEye" class="fa-solid fa-eye"></i></button>
</div>
</div>
<div class="mb-3">
<label class="form-label">CONFIRM PASSWORD</label>
<div class="input-group">
<input id="confirmPassword" class="form-control" type="password" name="confirmPassword" minlength="6" placeholder="Re-enter your new password" required>
<button class="btn btn-light border" type="button" onclick="togglePassword('confirmPassword','confirmEye')" aria-label="Show password"><i id="confirmEye" class="fa-solid fa-eye"></i></button>
</div>
</div>
<button class="btn btn-pink w-100 mt-2" type="submit"><i class="fa-solid fa-key me-2"></i>Change my password</button>
</form>
<p class="hint mt-4 mb-0">The reset link expires after 30 minutes and can only be used once.</p>
<%}%>
</div>
</main>
<script>
function togglePassword(inputId, iconId){
 const input=document.getElementById(inputId);
 const icon=document.getElementById(iconId);
 if(input.type==="password"){
   input.type="text";
   icon.classList.remove("fa-eye");
   icon.classList.add("fa-eye-slash");
 }else{
   input.type="password";
   icon.classList.remove("fa-eye-slash");
   icon.classList.add("fa-eye");
 }
}
</script>
</body>
</html>
