package ecommerce.servlet;

import ecommerce.model.Product;
import ecommerce.model.ProductData;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/CartServlet")
public class CartServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    @SuppressWarnings("unchecked")
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        // =====================================================
        // GET PRODUCT ID
        // =====================================================

        String productId = request.getParameter("id");

        // If no ID was sent
        if (productId == null || productId.trim().isEmpty()) {

            response.sendRedirect("home.jsp");
            return;
        }

        // =====================================================
        // GET QUANTITY
        // =====================================================

        int quantity = 1;

        String quantityParameter =
                request.getParameter("quantity");

        if (quantityParameter != null
                && !quantityParameter.trim().isEmpty()) {

            try {

                quantity = Integer.parseInt(quantityParameter);

            } catch (NumberFormatException e) {

                quantity = 1;
            }
        }

        // Quantity cannot be less than 1
        if (quantity < 1) {
            quantity = 1;
        }

        // =====================================================
        // GET SESSION
        // =====================================================

        HttpSession session = request.getSession();

        // =====================================================
        // GET EXISTING CART
        // =====================================================

        List<Product> cart =
                (List<Product>) session.getAttribute("cart");

        if (cart == null) {

            cart = new ArrayList<>();
        }

        // =====================================================
        // FIND PRODUCT FROM ProductData
        // =====================================================

        Product selectedProduct = null;

        for (Product p : ProductData.getProducts()) {

            if (p.getId().equals(productId)) {

                selectedProduct = p;
                break;
            }
        }

        // =====================================================
        // PRODUCT NOT FOUND
        // =====================================================

        if (selectedProduct == null) {

            response.sendRedirect("home.jsp");
            return;
        }

        // =====================================================
        // CHECK STOCK
        // =====================================================

        if (selectedProduct.getStock() <= 0) {

            session.setAttribute(
                    "cartMessage",
                    "Sorry, " + selectedProduct.getName()
                    + " is currently out of stock."
            );

            response.sendRedirect("product.jsp?id="
                    + selectedProduct.getId());

            return;
        }

        // =====================================================
        // LIMIT QUANTITY TO AVAILABLE STOCK
        // =====================================================

        if (quantity > selectedProduct.getStock()) {

            quantity = selectedProduct.getStock();
        }

        // =====================================================
        // ADD PRODUCT TO CART
        //
        // IMPORTANT:
        // We use the SAME Product object from ProductData.
        // We do not create a different product using the
        // name/price/image sent from the browser.
        // =====================================================

        for (int i = 0; i < quantity; i++) {

            cart.add(selectedProduct);
        }

        // =====================================================
        // SAVE CART IN SESSION
        // =====================================================

        session.setAttribute("cart", cart);

        // =====================================================
        // SUCCESS MESSAGE
        // =====================================================

        session.setAttribute(
                "cartMessage",
                selectedProduct.getName()
                + " added to your cart."
        );

        // =====================================================
        // GO TO CART
        // =====================================================

        response.sendRedirect("cart.jsp");
    }


    // =========================================================
    // GET REQUEST
    // =========================================================

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        doPost(request, response);
    }
}