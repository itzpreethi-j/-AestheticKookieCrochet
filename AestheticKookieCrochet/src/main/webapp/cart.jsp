<%@ page language="java" contentType="text/html; charset=UTF-8"
pageEncoding="UTF-8"%>

<%@ page import="java.util.*"%>
<%@ page import="ecommerce.model.Product"%>

<%
List<Product> cart=(List<Product>)session.getAttribute("cart");

if(cart==null){
    cart=new ArrayList<>();
}

double total=0;
%>

<!DOCTYPE html>

<html>

<head>

<meta charset="UTF-8">

<title>Shopping Cart</title>

<meta name="viewport"
content="width=device-width, initial-scale=1">

<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
rel="stylesheet">

<style>

body{
background:#f8f9fa;
}

.card{
border:none;
border-radius:15px;
}

img{
height:120px;
width:120px;
object-fit:cover;
border-radius:10px;
}

.price{
color:#e91e63;
font-size:22px;
font-weight:bold;
}

.total{
font-size:30px;
font-weight:bold;
color:#198754;
}

</style>

</head>

<body>

<nav class="navbar navbar-dark bg-dark">

<div class="container">

<a href="home.jsp"
class="navbar-brand">

🧶 Aesthetic Kookie Crochet

</a>

<a href="home.jsp"
class="btn btn-light">

Continue Shopping

</a>

</div>

</nav>

<div class="container mt-5">

<h2 class="mb-4">

🛒 Shopping Cart

</h2>

<%
if(cart.size()==0){
%>

<div class="alert alert-warning">

Your cart is empty.

</div>

<a href="home.jsp"
class="btn btn-primary">

Go Shopping

</a>

<%
}else{

for(Product p:cart){

total+=p.getPrice();
%>

<div class="card shadow mb-3">

<div class="card-body">

<div class="row align-items-center">

<div class="col-md-2">

<img src="<%=p.getImage()%>">

</div>

<div class="col-md-4">

<h4>

<%=p.getName()%>

</h4>

<p>

Category :
<%=p.getCategory()%>

</p>

<p>

Rating :
★★★★★
(<%=p.getRating()%>)

</p>

</div>

<div class="col-md-2">

<p class="price">

₹<%=p.getPrice()%>

</p>

</div>

<div class="col-md-2">

Quantity

<input type="number"

value="1"

class="form-control">

</div>

<div class="col-md-2">
<form action="RemoveCartServlet" method="post">

    <input type="hidden"
           name="id"
           value="<%=p.getId()%>">

    <button type="submit"
            class="btn btn-danger w-100">

        Remove

    </button>

</form>

</div>

</div>

</div>

</div>

<%
}
%>

<hr>

<div class="row mt-5">

<div class="col-md-8">

</div>

<div class="col-md-4">

<div class="card shadow">

<div class="card-body">

<h3>

Order Summary

</h3>

<hr>

<p>

Items :
<strong><%=cart.size()%></strong>

</p>

<p>

Subtotal :

<strong>

&#8377;<%=String.format("%.2f",total)%>

</strong>

</p>

<p>

Shipping :

<strong>

FREE

</strong>

</p>

<hr>

<h3 class="total">

Total :

&#8377;<%=String.format("%.2f",total)%>

</h3>

<a href="checkout.jsp"

class="btn btn-success btn-lg w-100 mt-3">

Proceed to Checkout

</a>

</div>

</div>

</div>

</div>

<%
}
%>

</div>

<footer class="bg-dark text-white mt-5">

<div class="container py-4 text-center">

<h4>

🧶 Aesthetic Kookie Crochet

</h4>

<p>

Premium Handmade Crochet Flowers,
Plushies, Bags, Keychains &
Accessories.

</p>

<hr>

<p>

© 2026 Aesthetic Kookie Crochet

</p>

</div>

</footer>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

</body>

</html>