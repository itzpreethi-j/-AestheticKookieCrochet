<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.ArrayList" %>
<%@ page import="ecommerce.model.Product" %>
<%@ page import="ecommerce.model.ProductData" %>

<%
    String action = request.getParameter("action");
    String id = request.getParameter("id");

    List<String> wishlistIds =
        (List<String>) session.getAttribute("wishlistIds");

    if (wishlistIds == null) {
        wishlistIds = new ArrayList<String>();
        session.setAttribute("wishlistIds", wishlistIds);
    }

    if ("add".equals(action) && id != null && !wishlistIds.contains(id)) {
        wishlistIds.add(id);
    }

    if ("remove".equals(action) && id != null) {
        wishlistIds.remove(id);
    }

    if ("clear".equals(action)) {
        wishlistIds.clear();
    }

    List<Product> wishlistProducts = new ArrayList<Product>();

    for (Product p : ProductData.getProducts()) {
        if (wishlistIds.contains(p.getId())) {
            wishlistProducts.add(p);
        }
    }
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <title>My Wishlist - Aesthetic Kookie Crochet</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">

    <style>
        body {
            background: #fff8f5;
        }

        .navbar-brand {
            color: #f45b91 !important;
            font-weight: bold;
            font-size: 25px;
        }

        .wishlist-title {
            color: #34233d;
            font-weight: bold;
        }

        .product-card {
            background: white;
            border: none;
            border-radius: 20px;
            overflow: hidden;
            box-shadow: 0 5px 20px rgba(0,0,0,.08);
            height: 100%;
        }

        .product-img {
            width: 100%;
            height: 280px;
            object-fit: cover;
        }

        .price {
            color: #e91e63;
            font-weight: bold;
            font-size: 22px;
        }

        .old-price {
            color: #777;
            text-decoration: line-through;
            font-size: 15px;
            margin-left: 8px;
        }

        .rating {
            color: #ff9800;
        }

        .empty-box {
            background: white;
            border-radius: 20px;
            padding: 70px 20px;
            text-align: center;
            box-shadow: 0 5px 20px rgba(0,0,0,.06);
        }

        .btn-pink {
            background: #f45b91;
            color: white;
            border: none;
            border-radius: 30px;
        }

        .btn-pink:hover {
            background: #e84c82;
            color: white;
        }

        .btn {
            border-radius: 30px;
        }
    </style>
</head>

<body>

<nav class="navbar navbar-expand-lg bg-white shadow-sm">
    <div class="container py-3">

        <a class="navbar-brand" href="home.jsp">
            &#129526; Aesthetic Kookie Crochet
        </a>

        <div class="ms-auto d-flex gap-2">
            <a href="home.jsp" class="btn btn-outline-dark">
                Home
            </a>

            <a href="cart.jsp" class="btn btn-outline-dark">
                &#128722; Cart
            </a>
        </div>

    </div>
</nav>

<div class="container py-5">

    <div class="d-flex justify-content-between align-items-center mb-4">

        <h1 class="wishlist-title">
            &#10084; My Wishlist
        </h1>

        <% if (!wishlistProducts.isEmpty()) { %>
            <a href="wishlist.jsp?action=clear"
               class="btn btn-outline-danger"
               onclick="return confirm('Remove all wishlist items?');">
                Clear Wishlist
            </a>
        <% } %>

    </div>

    <% if (wishlistProducts.isEmpty()) { %>

        <div class="empty-box">

            <h2>&#10084; Your Wishlist is Empty</h2>

            <p class="text-muted mt-3">
                You haven't added any products to your wishlist yet.
            </p>

            <a href="home.jsp"
               class="btn btn-pink px-4 py-2 mt-3">
                Continue Shopping
            </a>

        </div>

    <% } else { %>

        <div class="row g-4">

            <% for (Product p : wishlistProducts) {
                double originalPrice = p.getOriginalPrice();
            %>

                <div class="col-lg-4 col-md-6">

                    <div class="product-card">

                        <img src="<%=p.getImage()%>"
                             class="product-img"
                             alt="<%=p.getName()%>">

                        <div class="p-4">

                            <small class="text-muted">
                                Handmade Crochet
                            </small>

                            <h4 class="mt-2">
                                <%=p.getName()%>
                            </h4>

                            <div class="rating mb-2">
                                &#9733;&#9733;&#9733;&#9733;&#9733;
                                <span class="text-dark">
                                    (<%=p.getRating()%>)
                                </span>
                            </div>

                            <div class="price">
                                &#8377;<%=p.getPrice()%>

                                <span class="old-price">
                                    &#8377;<%=String.format("%.0f", originalPrice)%>
                                </span>
                            </div>

                            <div class="d-grid gap-2 mt-3">

                                <a href="product.jsp?id=<%=p.getId()%>"
                                   class="btn btn-outline-dark">
                                    View Details
                                </a>

                                <form action="CartServlet"
                                      method="post"
                                      class="m-0">

                                    <input type="hidden"
                                           name="id"
                                           value="<%=p.getId()%>">

                                    <input type="hidden"
                                           name="quantity"
                                           value="1">

                                    <button type="submit"
                                            class="btn btn-pink w-100">
                                        &#128722; Add to Cart
                                    </button>

                                </form>

                                <a href="wishlist.jsp?action=remove&id=<%=p.getId()%>"
                                   class="btn btn-outline-danger">
                                    Remove from Wishlist
                                </a>

                            </div>

                        </div>
                    </div>

                </div>

            <% } %>

        </div>

    <% } %>

</div>

<footer class="bg-dark text-white mt-5">
    <div class="container py-4">
        <p class="text-center mb-0">
            © 2026 Aesthetic Kookie Crochet.
            All Rights Reserved.
        </p>
    </div>
</footer>

</body>
</html>