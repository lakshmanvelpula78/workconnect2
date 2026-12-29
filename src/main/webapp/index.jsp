<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>


<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" 
          content="width=device-width, initial-scale=1.0">

    <title>WorkConnect | Student Project Demo</title>
    <link rel="stylesheet" 
          href="css/style.css">
</head>

<body>
<div style="background:#fff3cd;
            color:#664d03;
            padding:12px;
            text-align:center;
            font-size:14px;">

    WorkConnect is an educational student project.
    This website is for demonstration and testing purposes.
    No real payments are processed.
    Please use test information only.

</div>
    <!-- Navigation Bar -->
    <header>
        <div class="logo">WorkConnect</div>

        <nav>
            <a href="index.jsp">Home</a>
            <a href="#services">Services</a>
            <a href="#about">About Us</a>
            <a href="#contact">Contact</a>
        </nav>
    </header>

    <!-- Hero Section -->
    <section class="hero">

        <h1>Find Skilled Workers Near You</h1>

        <p>Explore a demonstration platform for finding
and booking skilled workers.</p>
        <div class="search-box">

            <input type="text" id="location"
                   placeholder="Enter your location">

            <select id="category">
                <option value="">Select Service</option>
                <option>Electrician</option>
                <option>Plumber</option>
                <option>Carpenter</option>
                <option>Painter</option>
                <option>Construction</option>
                <option>Cleaning</option>
            </select>

            <button onclick="searchWorkers()">
                Find Workers
            </button>

        </div>

    </section>

    <!-- Services Section -->
    <section class="services" id="services">

        <h2>Our Services</h2>

        <div class="service-container">

            <div class="service-card"
                 onclick="selectService('Electrician')">
                <span>⚡</span>
                <h3>Electrician</h3>
                <p>Electrical repairs and installation</p>
            </div>

            <div class="service-card"
                 onclick="selectService('Plumber')">
                <span>🔧</span>
                <h3>Plumber</h3>
                <p>Water leakage and pipe repairs</p>
            </div>

            <div class="service-card"
                 onclick="selectService('Carpenter')">
                <span>🪚</span>
                <h3>Carpenter</h3>
                <p>Furniture and wood works</p>
            </div>

            <div class="service-card"
                 onclick="selectService('Painter')">
                <span>🎨</span>
                <h3>Painter</h3>
                <p>House and commercial painting</p>
            </div>

            <div class="service-card"
                 onclick="selectService('Construction')">
                <span>👷</span>
                <h3>Construction</h3>
                <p>Building and construction works</p>
            </div>

            <div class="service-card"
                 onclick="selectService('Cleaning')">
                <span>🧹</span>
                <h3>Cleaning</h3>
                <p>Home and office cleaning</p>
            </div>

        </div>

    </section>

    <!-- Login Section -->
    <section class="login-section">

        <h2>Join WorkConnect</h2>

        <div class="login-container">

            <div class="login-card">

    <span>👤</span>

    <h3>Customer</h3>

    <p>Find and book skilled workers</p>

    <a href="user/login.jsp" class="btn">
        User Login
    </a>

    <a href="user/register.jsp" class="btn">
        Register as User
    </a>

</div>

            <div class="login-card">

    <span>👷</span>

    <h3>Worker</h3>

    <p>Find jobs and earn money</p>

    <a href="worker/login.jsp" class="btn">
        Worker Login
    </a>

    <a href="worker/register.jsp" class="btn">
        Register as Worker
    </a>

</div>

           <div class="login-card">

    <span>🛡️</span>

    <h3>Admin</h3>

    <p>Manage WorkConnect platform</p>

    <a href="admin/login.jsp" class="btn">
        Admin Login
    </a>

</div>

        </div>

    </section>

    <!-- About Section -->
<section class="about" id="about">

    <h2>About WorkConnect</h2>

    <p>
        WorkConnect is a student-developed Java Full Stack
        project designed to demonstrate an online worker
        booking system.
    </p>

    <p>
        This application demonstrates customer registration,
        worker management, admin approval, service booking
        and simulated payments.
    </p>

    <p>
        This is an educational prototype and not a
        commercial service. No real financial
        transactions are processed.
    </p>

</section>
    <!-- Footer -->
<footer id="contact">

    <h3>WorkConnect</h3>

    <p>Connecting People with Skills</p>

    <p>Educational Student Project</p>

    <p>For Demonstration Purposes Only</p>

    <p>&copy; 2026 WorkConnect</p>

</footer>
    <script src="js/script.js"></script>

</body>
</html>
    