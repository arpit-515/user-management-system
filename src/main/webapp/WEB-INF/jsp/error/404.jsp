<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <title>404 - Page Not Found</title>
    <style>
        body {
            margin: 0;
            font-family: Tahoma, Arial, sans-serif;
            background: #d4d0c8;
            color: #000;
            font-size: 13px;
            display: flex;
            justify-content: center;
            align-items: center;
            min-height: 100vh;
        }

        .error-container {
            max-width: 600px;
            border: 2px solid #7f7f7f;
            background: #f0f0f0;
            box-shadow: inset 1px 1px #fff, inset -1px -1px #b8b8b8;
            padding: 20px;
        }

        .error-title {
            background: linear-gradient(#ffa500, #ff8c00);
            color: #fff;
            font-weight: bold;
            padding: 8px 12px;
            border: 1px solid #ff7000;
            margin-bottom: 20px;
        }

        .error-content {
            background: #fff;
            border: 1px solid #b2b2b2;
            padding: 15px;
            margin-bottom: 15px;
        }

        .error-icon {
            float: left;
            width: 60px;
            height: 60px;
            margin-right: 15px;
            font-size: 48px;
            color: #ffa500;
        }

        .error-message {
            overflow: hidden;
        }

        .error-message h2 {
            margin: 0 0 10px 0;
            font-size: 18px;
            color: #ff8c00;
        }

        .error-message h3 {
            margin: 5px 0;
            font-size: 32px;
            color: #ff8c00;
        }

        .error-message p {
            margin: 10px 0;
            line-height: 1.5;
        }

        .button-container {
            text-align: center;
        }

        .btn {
            display: inline-block;
            padding: 8px 24px;
            margin: 0 5px;
            background: linear-gradient(#f0f0f0, #d4d0c8);
            border: 1px solid #7f7f7f;
            box-shadow: inset 1px 1px #fff, inset -1px -1px #b8b8b8;
            color: #000;
            text-decoration: none;
            cursor: pointer;
            font-size: 12px;
        }

        .btn:hover {
            background: linear-gradient(#fff, #e8e8e8);
        }

        .btn:active {
            box-shadow: inset -1px -1px #fff, inset 1px 1px #7f7f7f;
        }

        .btn-primary {
            background: linear-gradient(#1d4e99, #083772);
            color: #fff;
            border: 1px solid #08204f;
        }

        .btn-primary:hover {
            background: linear-gradient(#2860b0, #0a4080);
        }

        .suggestions {
            background: #fffacd;
            border: 1px solid #ffa500;
            padding: 10px;
            margin-top: 10px;
        }

        .suggestions h4 {
            margin: 0 0 8px 0;
            color: #ff8c00;
        }

        .suggestions ul {
            margin: 5px 0;
            padding-left: 20px;
        }

        .suggestions li {
            margin: 3px 0;
        }

        .suggestions a {
            color: #1d4e99;
            text-decoration: underline;
        }

        .suggestions a:hover {
            color: #083772;
        }
    </style>
</head>
<body>
    <div class="error-container">
        <div class="error-title">404 - Page Not Found</div>
        <div class="error-content">
            <div class="error-icon">🔍</div>
            <div class="error-message">
                <h3>404</h3>
                <h2>Page Not Found</h2>
                <p>The page you're looking for doesn't exist or has been moved.</p>
                
                <div class="suggestions">
                    <h4>Try these instead:</h4>
                    <ul>
                        <li><a href="/admin/dashboard">Admin Dashboard</a></li>
                        <li><a href="/admin/datacard/home">Datacard Home</a></li>
                        <li><a href="/admin/datacard/projects/new">Create New Project</a></li>
                        <li><a href="/admin/datacard/connectors/new">Add New Connector</a></li>
                        <li><a href="/admin/datacard/manage">Manage Datacards</a></li>
                        <li><a href="/admin/users">Manage Users</a></li>
                    </ul>
                </div>
            </div>
        </div>
        <div class="button-container">
            <a href="javascript:history.back()" class="btn">Go Back</a>
            <a href="/admin/dashboard" class="btn btn-primary">Admin Dashboard</a>
        </div>
    </div>
</body>
</html>
