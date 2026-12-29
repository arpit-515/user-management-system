<!DOCTYPE html>
<html>
<head>
    <title>Create New Project</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<div class="navbar">
    Datacard Editor : Create New Project
</div>

<div class="container center">
    <div class="card" style="max-width: 560px; width: 100%;">
        <a class="back-link" href="${pageContext.request.contextPath}/admin/dashboard">
            &larr; Back to Dashboard
        </a>

        <div class="section-title">1. Create New Project</div>
        <p>Initialize a new spacecraft project database (example: CARTOSAT2B).</p>

        <form method="post" action="${pageContext.request.contextPath}/admin/datacard/projects">
            <label for="projectName">Spacecraft Name</label>
            <input type="text" id="projectName" name="projectName" maxlength="120" required>
            <button type="submit">Create Project</button>
        </form>

        <% String success = (String) request.getAttribute("success"); %>
        <% if (success != null && !success.isBlank()) { %>
        <div class="success"><%= success %></div>
        <% } %>

        <% String error = (String) request.getAttribute("error"); %>
        <% if (error != null && !error.isBlank()) { %>
        <div class="error"><%= error %></div>
        <% } %>
    </div>
</div>

</body>
</html>
