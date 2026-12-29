<!DOCTYPE html>
<html>
<head>
    <title>Create New EID Datacard</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<div class="navbar">
    Datacard Editor : EID Datacard Menu
</div>

<div class="container">
    <a class="back-link" href="${pageContext.request.contextPath}/admin/dashboard">
        &larr; Back to Dashboard
    </a>

    <div class="card" style="max-width: 760px;">
        <div class="section-title">1.a. Create New EID Datacard</div>
        <p>Select an available project and proceed to define connectors.</p>

        <%
            java.util.List projects = (java.util.List) request.getAttribute("projects");
            if (projects == null || projects.isEmpty()) {
        %>
        <div class="error">
            No projects found. Please create a project first.
            <a href="${pageContext.request.contextPath}/admin/datacard/projects/new">Create New Project</a>
        </div>
        <%
            } else {
        %>
        <ul>
            <%
                for (Object obj : projects) {
                    com.company.usercreation.model.DcProject project = (com.company.usercreation.model.DcProject) obj;
            %>
            <li style="margin-bottom: 10px;">
                <strong><%= project.getName() %></strong>
                &nbsp;->&nbsp;
                <a href="${pageContext.request.contextPath}/admin/datacard/connectors/new?projectId=<%= project.getId() %>">
                    1.a.i. Add New Connector
                </a>
            </li>
            <%
                }
            %>
        </ul>
        <%
            }
        %>
    </div>
</div>

</body>
</html>
