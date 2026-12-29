<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
    

<!DOCTYPE html>
<html>
<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>User Dashboard | WorkConnect</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/dashboard.css">

</head>

<body>

<header>

    <div class="logo">WorkConnect</div>

    <form action="${pageContext.request.contextPath}/user/logout"
          method="post">

        <input type="hidden" name="userToken"
               value="${sessionScope.userToken}">

        <button class="logout" type="submit">
            Logout
        </button>

    </form>

</header>

<div class="sidebar">

    <h3>User Panel</h3>

    <a href="${pageContext.request.contextPath}/user/dashboard">
        Dashboard
    </a>

    <a href="${pageContext.request.contextPath}/workers">
        All Workers
    </a>

<a href="${pageContext.request.contextPath}/user/bookings">

    My Bookings

</a>

    <span>Booking History</span>

<a href="${pageContext.request.contextPath}/user/profile">

    👤 My Profile

</a>

<a href="${pageContext.request.contextPath}/user/payments">

    💳 Payment History

</a>
</div>

<main>

    <section class="welcome">

        <h1>Welcome to WorkConnect!</h1>

        <p>Find skilled professionals near you.</p>

        <p>Customer ID: ${sessionScope.userId}</p>

    </section>

    <section class="profile-section">

        <h2>Looking for a worker?</h2>

        <p>
            Find electricians, plumbers, carpenters,
            painters and other professionals.
        </p>

        <a href="${pageContext.request.contextPath}/workers"
           class="profile-btn">

            View All Workers

        </a>

    </section>
<div class="profile-section">

    <h2>My Bookings</h2>

    <p>Track your bookings and worker confirmation status.</p>

    <a class="profile-btn"
       href="${pageContext.request.contextPath}/user/bookings">

        View My Bookings

    </a>

</div>
</main>

</body>
</html>