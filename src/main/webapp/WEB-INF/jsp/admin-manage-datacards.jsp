<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Manage Datacards</title>
    <style>
        body {
            margin: 0;
            font-family: Arial, Tahoma, sans-serif;
            background: #d4d0c8;
            color: #000;
        }

        .app-window {
            max-width: 1240px;
            margin: 16px auto;
            background: #f0f0f0;
            border: 1px solid #a6a6a6;
            box-shadow: inset 1px 1px #fff, inset -1px -1px #b8b8b8;
            padding: 10px;
        }

        .title {
            font-weight: bold;
            color: #fff;
            background: linear-gradient(#1d4f9e, #0d3774);
            border: 1px solid #092149;
            padding: 7px 10px;
            margin-bottom: 10px;
        }

        .toolbar {
            border: 1px solid #c2c2c2;
            background: #e9e9e9;
            padding: 8px;
            margin-bottom: 10px;
        }

        .toolbar a {
            color: #000;
            text-decoration: none;
            border: 1px solid #a9a9a9;
            background: #efefef;
            padding: 5px 8px;
            margin-right: 6px;
            display: inline-block;
        }

        .filter-box {
            border: 1px solid #c3c3c3;
            padding: 10px;
            margin-bottom: 10px;
            background: #f2f2f2;
        }

        .filter-row {
            display: grid;
            grid-template-columns: 100px 1fr 110px 1fr 120px;
            gap: 8px;
            align-items: center;
        }

        .filter-row label {
            color: #ff0000;
            font-weight: bold;
            text-align: right;
        }

        select, button {
            height: 30px;
            border: 1px solid #9a9a9a;
            background: #fff;
            font-size: 13px;
            padding: 2px 6px;
        }

        button {
            background: #dddddd;
            cursor: pointer;
        }

        .table-box {
            border: 1px solid #c3c3c3;
            background: #fff;
            overflow-x: auto;
        }

        table {
            width: 100%;
            border-collapse: collapse;
            border: 1px solid #ccc;
            font-size: 13px;
        }

        th, td {
            border: 1px solid #ccc;
            padding: 7px;
            text-align: left;
            vertical-align: middle;
            white-space: nowrap;
        }

        th {
            background: #d9d9d9;
        }

        .delete-btn {
            color: #a10000;
            border: 1px solid #9b7f7f;
            background: #ece0e0;
            height: 26px;
            padding: 2px 9px;
        }

        .edit-pins-btn {
            color: #003a70;
            border: 1px solid #7f9bb5;
            background: #e0ecf5;
            height: 26px;
            padding: 2px 9px;
            text-decoration: none;
            display: inline-block;
            margin-right: 5px;
        }

        .edit-pins-btn:hover {
            background: #d0e0f0;
        }

        .actions-cell {
            display: flex;
            gap: 5px;
            align-items: center;
        }

        .alert {
            font-weight: bold;
            margin-bottom: 8px;
            padding: 8px;
            border: 1px solid;
        }

        .alert.error {
            color: #c00000;
            border-color: #c00000;
            background: #ffefef;
        }

        .alert.success {
            color: #0b7a20;
            border-color: #0b7a20;
            background: #efffed;
        }

        .pagination {
            margin-top: 10px;
            display: flex;
            gap: 6px;
            align-items: center;
        }

        .pagination a, .pagination span {
            border: 1px solid #aaa;
            background: #efefef;
            padding: 4px 8px;
            color: #000;
            text-decoration: none;
        }

        .pagination .active {
            background: #d5d5d5;
            font-weight: bold;
        }
    </style>
</head>
<body>

<div class="app-window">
    <div class="title">Datacard Editor - Manage Datacards</div>

    <div class="toolbar">
        <a href="${pageContext.request.contextPath}/admin/dashboard">Dashboard</a>
        <a href="${pageContext.request.contextPath}/admin/datacard/home">Datacard Main Menu</a>
        <a href="${pageContext.request.contextPath}/admin/datacard/connectors/new">1.a.i. Add New Connector</a>
    </div>

    <c:if test="${param.error eq 'true'}">
        <div class="alert error">Could not delete the Datacard. It may already be deleted or unavailable.</div>
    </c:if>
    <c:if test="${error eq true}">
        <div class="alert error">Unable to load datacard list. Please verify filters or database connectivity.</div>
    </c:if>
    <c:if test="${param.deleted eq 'true'}">
        <div class="alert success">Datacard deleted successfully.</div>
    </c:if>
    <c:if test="${not empty success}">
        <div class="alert success">${success}</div>
    </c:if>
    <c:if test="${not empty errorMessage}">
        <div class="alert error">${errorMessage}</div>
    </c:if>

    <form class="filter-box" method="get" action="${pageContext.request.contextPath}/admin/datacard/manage">
        <div class="filter-row">
            <label for="projectId">Project</label>
            <select id="projectId" name="projectId" onchange="this.form.submit()">
                <option value="">-- All Projects --</option>
                <c:forEach items="${projects}" var="project">
                    <option value="${project.id}" ${selectedProjectId == project.id ? 'selected' : ''}>${project.name}</option>
                </c:forEach>
            </select>

            <label for="subsystemId">Subsystem</label>
            <select id="subsystemId" name="subsystemId">
                <option value="">-- All Subsystems --</option>
                <c:forEach items="${subsystemOptions}" var="subsystem">
                    <option value="${subsystem.id}" ${selectedSubsystemId == subsystem.id ? 'selected' : ''}>${subsystem.name}</option>
                </c:forEach>
            </select>
            <button type="submit">Search</button>
        </div>
    </form>

    <div class="table-box">
        <table>
            <thead>
            <tr>
                <th>Project</th>
                <th>Subsystem</th>
                <th>Unit Desc.</th>
                <th>Connector Code</th>
                <th>Type</th>
                <th>Pins</th>
                <th>Actions</th>
            </tr>
            </thead>
            <tbody>
            <c:choose>
                <c:when test="${empty connectors}">
                    <tr>
                        <td colspan="7">No Datacards found for selected filter.</td>
                    </tr>
                </c:when>
                <c:otherwise>
                    <c:forEach items="${connectors}" var="connector">
                        <tr>
                            <td>${connector.unit.subsystem.project.name}</td>
                            <td>${connector.unit.subsystem.name}</td>
                            <td>${connector.unit.description}</td>
                            <td>${connector.connectorCode}</td>
                            <td>${connector.type}</td>
                            <td>${connector.noOfPins}</td>
                            <td>
                                <div class="actions-cell">
                                    <a href="${pageContext.request.contextPath}/admin/datacard/eid/editor/${connector.id}"
                                       class="edit-pins-btn">Edit pins</a>
                                    <form method="post"
                                          action="${pageContext.request.contextPath}/admin/datacard/connector/delete/${connector.id}"
                                          onsubmit="return confirm('Are you sure you want to delete this Datacard? This action cannot be undone.');">
                                        <input type="hidden" name="projectId" value="${selectedProjectId}">
                                        <input type="hidden" name="subsystemId" value="${selectedSubsystemId}">
                                        <input type="hidden" name="page" value="${currentPage}">
                                        <button class="delete-btn" type="submit">Delete</button>
                                    </form>
                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                </c:otherwise>
            </c:choose>
            </tbody>
        </table>
    </div>

    <c:if test="${totalPages > 1}">
        <div class="pagination">
            <c:if test="${currentPage > 0}">
                <a href="${pageContext.request.contextPath}/admin/datacard/manage?projectId=${selectedProjectId}&subsystemId=${selectedSubsystemId}&page=${currentPage - 1}">
                    Prev
                </a>
            </c:if>

            <c:forEach begin="0" end="${totalPages - 1}" var="p">
                <a class="${p == currentPage ? 'active' : ''}"
                   href="${pageContext.request.contextPath}/admin/datacard/manage?projectId=${selectedProjectId}&subsystemId=${selectedSubsystemId}&page=${p}">
                        ${p + 1}
                </a>
            </c:forEach>

            <c:if test="${currentPage + 1 < totalPages}">
                <a href="${pageContext.request.contextPath}/admin/datacard/manage?projectId=${selectedProjectId}&subsystemId=${selectedSubsystemId}&page=${currentPage + 1}">
                    Next
                </a>
            </c:if>
        </div>
    </c:if>
</div>

</body>
</html>
