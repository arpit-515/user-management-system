<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true"%>
<!DOCTYPE html>
<html>
<head>
    <title>Error</title>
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
            background: linear-gradient(#c00, #800);
            color: #fff;
            font-weight: bold;
            padding: 8px 12px;
            border: 1px solid #600;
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
            width: 40px;
            height: 40px;
            margin-right: 15px;
            font-size: 32px;
            color: #c00;
        }

        .error-message {
            overflow: hidden;
        }

        .error-message h2 {
            margin: 0 0 10px 0;
            font-size: 16px;
            color: #c00;
        }

        .error-message p {
            margin: 5px 0;
        }

        .button-container {
            text-align: center;
        }

        .btn {
            display: inline-block;
            padding: 6px 20px;
            background: linear-gradient(#f0f0f0, #d4d0c8);
            border: 1px solid #7f7f7f;
            box-shadow: inset 1px 1px #fff, inset -1px -1px #b8b8b8;
            color: #000;
            text-decoration: none;
            cursor: pointer;
            font-size: 12px;
            margin: 0 3px;
        }

        .btn:hover {
            background: linear-gradient(#fff, #e8e8e8);
        }

        .btn:active {
            box-shadow: inset -1px -1px #fff, inset 1px 1px #7f7f7f;
        }
    </style>
</head>
<body>
    <div class="error-container">
        <div class="error-title">Error</div>
        <div class="error-content">
            <div class="error-icon">⚠</div>
            <div class="error-message">
                <h2>An error occurred</h2>
                <%
                    String errorMsg = (String) request.getAttribute("error");
                    String errorMessage = (String) request.getAttribute("errorMessage");
                    Integer statusCode = (Integer) request.getAttribute("javax.servlet.error.status_code");
                    
                    if (errorMsg != null) {
                %>
                    <p><strong>Error:</strong> <%= errorMsg %></p>
                <%
                    } else if (statusCode != null) {
                %>
                    <p><strong>Error Code:</strong> <%= statusCode %></p>
                <%
                    } else {
                %>
                    <p>An unexpected error occurred while processing your request.</p>
                <%
                    }
                    
                    if (errorMessage != null) {
                %>
                    <p><strong>Details:</strong> <%= errorMessage %></p>
                <%
                    }
                %>
            </div>
        </div>
        <div class="button-container">
            <a href="javascript:history.back()" class="btn">Go Back</a>
            <a href="/admin/dashboard" class="btn">Admin Dashboard</a>
            <a href="/admin/datacard/home" class="btn">Datacard Home</a>
        </div>
    </div>
</body>
</html>
