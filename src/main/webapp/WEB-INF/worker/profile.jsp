
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<%@ page import="com.workconnect.model.WorkerProfile"%>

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

<%
    WorkerProfile profile =
        (WorkerProfile) request.getAttribute("profile");
%>

<!DOCTYPE html>
<html>

<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Worker Profile | WorkConnect</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/profile.css">

</head>

<body>

<header>

    <h2>WorkConnect</h2>

    <a href="${pageContext.request.contextPath}/worker/dashboard">
        Back to Dashboard
    </a>

</header>

<div class="profile-container">

    <h1>My Professional Profile</h1>

    <div class="error">${error}</div>

    <% if (profile != null &&
           "1".equals(request.getParameter("saved"))) { %>

        <div class="success">

            Profile saved successfully!

        </div>

    <% } %>

    <!-- Approval Status -->

    <% if (profile != null) { %>

        <p class="status">

            Approval Status:

            <%= escapeHtml(profile.approvalStatus()) %>

        </p>

    <% } %>

    <!-- Worker Profile Form -->

    <form action="${pageContext.request.contextPath}/worker/profile"
          method="post">

        <input type="hidden"
               name="profileToken"
               value="${sessionScope.profileToken}">

        <!-- Full Name -->

        <label>Full Name</label>

        <input type="text"
               name="name"
               maxlength="100"
               value="<%= profile == null ? "" :
                   escapeHtml(profile.name()) %>"
               required>

        <!-- Mobile Number -->

        <label>Mobile Number</label>

        <input type="tel"
               name="phone"
               maxlength="10"
               pattern="[0-9]{10}"
               value="<%= profile == null ? "" :
                   escapeHtml(profile.phone()) %>"
               required>

        <!-- Profession -->

        <label>Profession</label>

        <select name="category" required>

            <option value="">Select Profession</option>

            <%
                String[] categories = {

                    "Electrician",
                    "Plumber",
                    "Carpenter",
                    "Painter",
                    "Construction",
                    "Cleaning"
                };

                for (String category : categories) {
            %>

                <option value="<%= category %>"

                    <%= profile != null &&
                        category.equals(profile.category())
                        ? "selected" : "" %>>

                    <%= category %>

                </option>

            <% } %>

        </select>

        <!-- Location -->

        <label>Location</label>

        <input type="text"
               name="location"
               maxlength="100"
               value="<%= profile == null ? "" :
                   escapeHtml(profile.location()) %>"
               required>

        <!-- Experience -->

        <label>Experience (Years)</label>

        <input type="number"
               name="experience"
               min="0"
               max="80"
               value="<%= profile == null ? 0 :
                   profile.experience() %>"
               required>

        <!-- Hourly Charges -->

        <label>Hourly Charges (₹)</label>

        <input type="number"
               name="hourlyRate"
               min="0.01"
               max="99999999.99"
               step="0.01"
               value="<%= profile == null ||
                          profile.hourlyRate() == null ? "" :
                   profile.hourlyRate().toPlainString() %>"
               required>

        <!-- Availability -->

        <label class="availability">

            <input type="checkbox"
                   name="available"
                   value="true"

                   <%= profile == null || profile.available()
                       ? "checked" : "" %>>

            Available for Work

        </label>

        <!-- Submit Button -->

        <button type="submit">

            Save Worker Profile

        </button>

    </form>

</div>

</body>

</html>
