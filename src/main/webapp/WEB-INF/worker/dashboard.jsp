<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>


<!DOCTYPE html>
<html>
<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Worker Dashboard | WorkConnect</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/dashboard.css">

</head>

<body>

<header>

    <div class="logo">WorkConnect</div>

    <form action="${pageContext.request.contextPath}/worker/logout"
          method="post">

        <input type="hidden" name="logoutToken"
               value="${sessionScope.logoutToken}">

        <button class="logout" type="submit">
            Logout
        </button>

    </form>

</header>

<div class="sidebar">

    <h3>Worker Panel</h3>

    <a href="${pageContext.request.contextPath}/worker/dashboard">
        🏠 Dashboard
    </a>

    <a href="${pageContext.request.contextPath}/worker/profile">
    👤 My Profile
</a>

  <a href="${pageContext.request.contextPath}/worker/bookings">

    Booking Requests

</a>

   <a href="${pageContext.request.contextPath}/worker/completed-jobs">

    ✅ Completed Jobs

</a>

<a href="${pageContext.request.contextPath}/worker/earnings">

    💰 My Earnings

</a>

</div>

<main>

    <section class="welcome">

        <h1>Welcome, Worker!</h1>

        <p>Manage your services and job requests.</p>

        <p>Worker Account ID: ${sessionScope.workerId}</p>

    </section>

    
<div class="cards">

    <div class="card">

        <h3>Booking Requests</h3>

        <h2>${pendingBookings}</h2>

    </div>

    <div class="card">

        <h3>Completed Jobs</h3>

        <h2>${completedJobs}</h2>

    </div>

    <div class="card">

        <h3>Estimated Earnings</h3>

        <h2>₹${totalEarnings}</h2>

    </div>

<div class="card">

    <h3>Demo Payments Received</h3>

    <h2>₹${paidEarnings}</h2>

</div>
</div>


    <section class="profile-section">

        <h2>Complete Your Worker Profile</h2>

        <p>
            Add your name, profession, location,
            experience and service charges.
        </p>

<a class="profile-btn"
   href="${pageContext.request.contextPath}/worker/profile">

    View or Update My Profile

</a>    </section>
    <div class="profile-section">

    <h2>Booking Requests</h2>

    <p>View and manage your customer bookings.</p>

    <a class="profile-btn"
       href="${pageContext.request.contextPath}/worker/bookings">

        View Booking Requests

    </a>

</div>

</main>

</body>
</html>
    