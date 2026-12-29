<!DOCTYPE html>
<html>
<head>
    <title>Datacard Editor - Main Menu</title>
    <style>
        body {
            margin: 0;
            font-family: Arial, Tahoma, sans-serif;
            background: #d4d0c8;
            color: #000;
        }

        .window {
            max-width: 860px;
            margin: 40px auto;
            border: 1px solid #9e9e9e;
            background: #f0f0f0;
            box-shadow: inset 1px 1px #fff, inset -1px -1px #b5b5b5;
            padding: 12px;
        }

        .titlebar {
            background: linear-gradient(#1d4f9d, #0c3672);
            color: #fff;
            font-weight: bold;
            border: 1px solid #0b224a;
            padding: 7px 10px;
            margin-bottom: 12px;
        }

        .menu-box {
            border: 1px solid #c4c4c4;
            background: #ffffff;
            padding: 12px;
        }

        .menu-item {
            border: 1px solid #d1d1d1;
            background: #f7f7f7;
            margin-bottom: 10px;
            padding: 10px;
        }

        .menu-item a {
            font-weight: bold;
            text-decoration: none;
            color: #0b3d91;
        }

        .menu-item p {
            margin: 6px 0 0;
            font-size: 13px;
        }

        .back-link {
            display: inline-block;
            margin-top: 10px;
            text-decoration: none;
            border: 1px solid #aaa;
            background: #e8e8e8;
            color: #000;
            padding: 6px 10px;
        }
    </style>
</head>
<body>
<div class="window">
    <div class="titlebar">Datacard Editor - Main Menu</div>

    <div class="menu-box">
        <div class="menu-item">
            <a href="${pageContext.request.contextPath}/admin/datacard/project/new">1. Create New Project</a>
            <p>Initialize a new Spacecraft project database.</p>
        </div>

        <div class="menu-item">
            <a href="${pageContext.request.contextPath}/admin/datacard/connector/new">2. Add New Connector (Datacard)</a>
            <p>Open the datacard editor to add a new connector to the hierarchy.</p>
        </div>

        <div class="menu-item">
            <a href="${pageContext.request.contextPath}/admin/datacard/manage">3. Manage Datacards</a>
            <p>View, search, and delete existing datacards.</p>
        </div>
    </div>

    <a class="back-link" href="${pageContext.request.contextPath}/admin/dashboard">Back to Dashboard</a>
</div>
</body>
</html>
