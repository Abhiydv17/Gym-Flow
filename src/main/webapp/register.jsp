<%@ include file="includes/header.jsp" %>

<div class="gf-auth">
    <div class="card shadow">
        <div class="card-body p-4">
            <div class="gf-auth-brand"><div class="gf-logo">🏋️</div><h3>Join GymFlow</h3><p>Start your fitness journey today 🔥</p></div>
            <c:if test="${param.error == 'exists'}"><div class="alert alert-danger">That email is already registered. Please log in.</div></c:if>
            <form action="register" method="post">
                <div class="mb-3">
                    <label class="form-label">Full name</label>
                    <input type="text" class="form-control" name="name" required>
                </div>
                <div class="mb-3">
                    <label class="form-label">Email</label>
                    <input type="email" class="form-control" name="email" required>
                </div>
                <div class="mb-3">
                    <label class="form-label">Phone (WhatsApp)</label>
                    <input type="tel" class="form-control" name="phone" pattern="[0-9+ ]{10,15}" required>
                </div>
                <div class="mb-3">
                    <label class="form-label">Your goal</label>
                    <select class="form-select" name="goal">
                        <option>Weight Loss</option>
                        <option>Weight Gain</option>
                        <option>Muscle Gain</option>
                        <option>Maintenance</option>
                    </select>
                </div>
                <div class="mb-3">
                    <label class="form-label">Password</label>
                    <input type="password" class="form-control" name="password" required>
                </div>
                <button type="submit" class="btn btn-danger w-100">Register</button>
            </form>
            <p class="text-center mt-3 mb-0">Already a member? <a href="login.jsp">Login</a></p>
        </div>
    </div>
</div>

<%@ include file="includes/footer.jsp" %>
