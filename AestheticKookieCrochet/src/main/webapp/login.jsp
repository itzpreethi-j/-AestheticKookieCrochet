<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
String error=(String)session.getAttribute("loginError");
String success=(String)session.getAttribute("registerSuccess");
String loginSuccess=(String)session.getAttribute("loginSuccess");
session.removeAttribute("loginError");
session.removeAttribute("registerSuccess");
session.removeAttribute("loginSuccess");
%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>Login | Aesthetic Kookie Crochet</title>
<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
<link href="https://fonts.googleapis.com/css2?family=DM+Sans:wght@400;500;600;700;800&family=Playfair+Display:wght@500;600;700&display=swap" rel="stylesheet">
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.2/css/all.min.css">
<style>
:root{--pink:#ef5f91;--dark:#432f35;--cream:#fffaf7;--line:#f0e4e8}
body{margin:0;background:linear-gradient(135deg,#fffaf7,#fff0f5);font-family:"DM Sans",sans-serif;color:var(--dark);min-height:100vh}
.top{background:#f9c4d8;padding:9px;text-align:center;font-size:12px;font-weight:800}
.navbar{background:#fff;border-bottom:1px solid var(--line)}
.brand{color:var(--pink);font-size:21px;font-weight:800}
.card-auth{background:#fff;border:1px solid var(--line);border-radius:28px;box-shadow:0 20px 55px rgba(74,43,54,.10);overflow:hidden}
.art{min-height:590px;background:url('images/banners/banner8.jpg') center/cover;position:relative}
.art:after{content:"";position:absolute;inset:0;background:linear-gradient(180deg,rgba(67,47,53,.10),rgba(67,47,53,.72))}
.art-copy{position:absolute;z-index:2;left:35px;right:35px;bottom:35px;color:white}
.art-copy h2{font-family:"Playfair Display",serif;font-size:42px}
.form-side{padding:45px}.eyebrow{color:var(--pink);font-weight:800;text-transform:uppercase;letter-spacing:2px;font-size:11px}
.title{font-family:"Playfair Display",serif;font-size:42px;margin:8px 0}
.form-label{font-size:12px;font-weight:800}.form-control{border:1px solid var(--line);border-radius:14px;padding:13px 15px}
.form-control:focus{border-color:#f1a5bd;box-shadow:0 0 0 4px rgba(239,95,145,.1)}
.btn-pink{background:var(--pink);border:1px solid var(--pink);color:white;border-radius:50px;padding:13px;font-weight:800}
.btn-pink:hover{background:#d94b7c;color:white}.small-link{color:var(--pink);font-weight:700}
.footer-note{font-size:11px;color:#8f7e84;text-align:center;margin-top:18px}
@media(max-width:767px){.art{display:none}.form-side{padding:32px 24px}.title{font-size:36px}}
</style>
</head>
<body>
<div class="top">🧶 Handmade with love · 🚚 Free shipping above ₹999 · 🎁 Gift-ready favourites</div>
<nav class="navbar py-3">
<div class="container">
<a class="brand" href="home.jsp">🧶 Aesthetic Kookie Crochet</a>
<a href="home.jsp" class="btn btn-sm btn-light rounded-pill">Back to shop</a>
</div>
</nav>
<main class="container py-5">
<div class="card-auth">
<div class="row g-0">
<div class="col-lg-6 art">
<div class="art-copy">
<div class="fw-bold">WELCOME TO THE KOOKIE FAMILY</div>
<h2>Handmade little joys, made for you.</h2>
<p class="mb-0">Sign in to keep your shopping journey simple and lovely.</p>
</div>
</div>
<div class="col-lg-6">
<div class="form-side">
<div class="eyebrow">Welcome back</div>
<h1 class="title">Login</h1>
<p class="text-muted small">Enter your account details to continue shopping.</p>
<%if(error!=null){%><div class="alert alert-danger py-2 small"><%=error%></div><%}%>
<%if(success!=null){%><div class="alert alert-success py-2 small"><%=success%></div><%}%>
<%if(loginSuccess!=null){%><div class="alert alert-success py-2 small"><%=loginSuccess%></div><%}%>
<form action="LoginServlet" method="post" class="mt-4">
<div class="mb-3">
<label class="form-label">EMAIL ADDRESS</label>
<input class="form-control" type="email" name="email" placeholder="you@example.com" required>
</div>
<div class="mb-3">
<label class="form-label">PASSWORD</label>
<div class="input-group">
<input id="loginPassword" class="form-control" type="password" name="password" placeholder="Enter your password" required>
<button class="btn btn-light border" type="button" onclick="togglePassword('loginPassword','loginEye')" aria-label="Show password">
<i id="loginEye" class="fa-solid fa-eye"></i>
</button>
</div>
</div>
<button class="btn btn-pink w-100 mt-2" type="submit"><i class="fa-solid fa-right-to-bracket me-2"></i>Login to my account</button>
</form>
<div class="text-end mt-2"><a class="small-link" href="forgot-password.jsp">Forgot password?</a></div>
<div class="text-center mt-4 small">Don't have an account? <a class="small-link" href="register.jsp">Create one</a></div>
<div class="footer-note">Your account details are used only for your store account and orders.</div>
</div>
</div>
</div>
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
