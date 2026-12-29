
<%@ page contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<!DOCTYPE html>
<html>

<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Booking Successful</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/booking.css">

</head>

<body>

<header>

    <h2>WorkConnect</h2>

</header>

<div class="booking-container">

    <div class="success-icon">✓</div>

    <h1 class="success-message">

        Booking Request Successful!

    </h1>

    <p>Booking ID: ${bookingId}</p>

    <p>Your booking request has been submitted.</p>

    <p>Status: <strong>PENDING</strong></p>

    <p>Please wait for the worker to accept your booking.</p>

    <a class="back-link"
       href="${pageContext.request.contextPath}/user/dashboard">

        Go to Dashboard

    </a>
    <a class="back-link"
   href="${pageContext.request.contextPath}/user/bookings">

    View My Bookings

</a>

    <a class="back-link"
       href="${pageContext.request.contextPath}/workers">

        Browse More Workers

    </a>

</div>

</body>
</html>
