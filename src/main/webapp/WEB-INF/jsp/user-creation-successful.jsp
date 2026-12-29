<!DOCTYPE html>
<html>
<head>
    <title>User Created</title>
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<div class="navbar">
    Admin : User Created
</div>

<div class="container center">

    <div class="card" style="max-width: 500px; width: 100%;">

        <a class="back-link"
           href="${pageContext.request.contextPath}/admin/dashboard">
           - Back to Dashboard
        </a>

        <div class="section-title">
            User Created Successfully
        </div>

        <p class="success" style="margin-top: 15px;">
            The user account has been created successfully.
        </p>

        <p style="margin-top: 10px; color: #555;">
            A verification email has been sent to the user.
            They must verify their account before logging in.
        </p>

        <div style="margin-top: 25px;">
            <a class="back-link"
               href="${pageContext.request.contextPath}/admin/create-user"
               style="display: inline-block; margin-right: 15px;">
                + Create Another User
            </a>
        </div>

    </div>

</div>

</body>
</html>
