
<%@ page contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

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

    <title>Rate Worker | WorkConnect</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/review.css">

</head>

<body>

<header>

    <h2>WorkConnect</h2>

    <a href="${pageContext.request.contextPath}/user/bookings">
        My Bookings
    </a>

</header>

<div class="review-container">

    <h1>Rate Your Worker</h1>

    <div class="worker-icon">👷</div>

    <h2>
        <%= escapeHtml(
            (String) request.getAttribute("workerName")) %>
    </h2>

    <p>Share your experience with this worker.</p>

    <form action="${pageContext.request.contextPath}/user/review"
          method="post">

        <input type="hidden"
               name="bookingId"
               value="${bookingId}">

        <input type="hidden"
               name="reviewToken"
               value="${sessionScope.reviewToken}">

        <fieldset class="rating-group">

            <legend>Select your rating</legend>

            <div class="stars">

                <input type="radio" id="star5"
                       name="rating" value="5" required>
                <label for="star5" title="Excellent">★</label>

                <input type="radio" id="star4"
                       name="rating" value="4">
                <label for="star4" title="Very Good">★</label>

                <input type="radio" id="star3"
                       name="rating" value="3">
                <label for="star3" title="Good">★</label>

                <input type="radio" id="star2"
                       name="rating" value="2">
                <label for="star2" title="Fair">★</label>

                <input type="radio" id="star1"
                       name="rating" value="1">
                <label for="star1" title="Poor">★</label>

            </div>

        </fieldset>

        <label for="comment">Your Review</label>

        <textarea id="comment"
                  name="comment"
                  placeholder="Write your experience..."
                  maxlength="1000"
                  rows="5"
                  required></textarea>

        <button type="submit">

            Submit Review

        </button>

    </form>

    <a class="back-link"
       href="${pageContext.request.contextPath}/user/bookings">

        Back to My Bookings

    </a>

</div>

</body>
</html>
