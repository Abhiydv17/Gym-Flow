<%@ include file="includes/header.jsp" %>

<div class="container mt-5" style="max-width: 480px;">
    <div class="card shadow">
        <div class="card-body p-4">
            <h3 class="mb-3 text-center">Login to GymFlow</h3>
            <c:if test="${param.error == 'invalid'}"><div class="alert alert-danger">Invalid email or password.</div></c:if>
            <c:if test="${param.msg == 'registered'}"><div class="alert alert-success">Account created. Please log in.</div></c:if>
            <form action="login" method="post">
                <div class="mb-3">
                    <label class="form-label">Email</label>
                    <input type="email" class="form-control" name="email" required>
                </div>
                <div class="mb-3">
                    <label class="form-label">Password</label>
                    <input type="password" class="form-control" name="password" required>
                </div>
                <button type="submit" class="btn btn-danger w-100">Login</button>
            </form>
            <p class="text-center mt-3 mb-0">New member? <a href="register.jsp">Register here</a></p>
        </div>
    </div>
</div>

<%@ include file="includes/footer.jsp" %>
