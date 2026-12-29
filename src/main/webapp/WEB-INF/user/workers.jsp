<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>



<%@ page import="java.util.List"%>
<%@ page import="com.workconnect.model.WorkerListing"%>

<%!
    private String escapeHtml(String value) {

        if (value == null) return "";

        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }
%>

<!DOCTYPE html>
<html>
<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Find Workers | WorkConnect</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/workers.css">

</head>

<body>

<header>

    <h2>WorkConnect</h2>

    <a href="${pageContext.request.contextPath}/user/dashboard">
        Back to Dashboard
    </a>

</header>

<section class="hero">

    <h1>Find Your Professional</h1>

    <p>Find available workers for your daily needs.</p>

</section>

<div class="container">

    <div class="search-box">

        <h2>Search Workers</h2>

        <%
            String selectedCategory =
                (String) request.getAttribute("category");

            String selectedLocation =
                (String) request.getAttribute("location");

            String selectedRate =
                (String) request.getAttribute("maxRate");

            String[] professions = {
                "Electrician",
                "Plumber",
                "Carpenter",
                "Painter",
                "Construction",
                "Cleaning"
            };
        %>

        <form action="${pageContext.request.contextPath}/workers"
              method="get"
              class="search-form">

            <div class="form-group">

                <label>Profession</label>

                <select name="category">

                    <option value="">All Professions</option>

                    <% for (String profession : professions) { %>

                        <option value="<%= profession %>"
                            <%= profession.equals(selectedCategory)
                                ? "selected" : "" %>>

                            <%= profession %>

                        </option>

                    <% } %>

                </select>

            </div>

            <div class="form-group">

                <label>Location</label>

                <input type="text"
                       name="location"
                       maxlength="100"
                       value="<%= escapeHtml(selectedLocation) %>"
                       placeholder="Enter location">

            </div>

            <div class="form-group">

                <label>Maximum Hourly Rate</label>

                <input type="number"
                       name="maxRate"
                       min="0"
                       max="99999999.99"
                       step="0.01"
                       value="<%= escapeHtml(selectedRate) %>"
                       placeholder="Enter amount">

            </div>

            <button type="submit" class="search-btn">
                Search Workers
            </button>

            <a class="clear-btn"
               href="${pageContext.request.contextPath}/workers">
                Clear
            </a>

        </form>

    </div>

    <h2 class="section-title">Available Workers</h2>

    <div class="worker-grid">

        <%
            List<?> workers =
                (List<?>) request.getAttribute("workers");

            if (workers != null && !workers.isEmpty()) {

                for (Object obj : workers) {

                    WorkerListing worker =
                        (WorkerListing) obj;
        %>

        <div class="worker-card">

            <div class="worker-icon">👷</div>

            <h2><%= escapeHtml(worker.name()) %></h2>

            <p class="profession">
                <%= escapeHtml(worker.category()) %>
            </p>
            <div class="worker-rating">

    <% if (worker.reviewCount() > 0) { %>

        ★ <%= String.format("%.1f", worker.averageRating()) %>/5

        (<%= worker.reviewCount() %> reviews)

    <% } else { %>

        No ratings yet

    <% } %>

</div>

            <p>
                📍 Location:
                <%= escapeHtml(worker.location()) %>
            </p>

            <p>
                Experience:
                <%= worker.experience() %> years
            </p>

            <p class="verified">
                ✓ Admin Approved
            </p>

            <p class="available">
                ● Available for Work
            </p>

            <div class="price">

                ₹<%= worker.hourlyRate().toPlainString() %>

                <span>/ hour</span>

            </div>

         <a class="book-btn"
   href="${pageContext.request.contextPath}/user/book?workerId=<%= worker.id() %>">

    Book Now

</a>

        </div>

        <%
                }

            } else {
        %>

        <div class="empty">

            <h3>No available workers found.</h3>

            <p>Try changing your search filters.</p>

        </div>

        <% } %>

    </div>

</div>

<footer>

    WorkConnect | Connecting People with Professionals

</footer>

</body>
</html>
    