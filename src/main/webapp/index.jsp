<%@ include file="includes/header.jsp" %>

<div class="hero py-5">
    <div class="container">
        <span class="gf-kicker">⚡ Gym Management &amp; Automation</span>
        <h1 class="display-5 fw-bold">Run your gym on <span class="gf-accent">autopilot</span></h1>
        <p class="lead">GymFlow manages members, trainers, fees and attendance - and automates the
            boring parts: fee schedules, expiry alerts and WhatsApp payment reminders.</p>
        <c:if test="${empty sessionScope.user}">
            <a class="btn btn-light btn-lg me-2" href="login.jsp">Login</a>
            <a class="btn btn-outline-light btn-lg" href="register.jsp">Join as a member</a>
        </c:if>
    </div>
</div>

<div class="container mt-5">
    <div class="row text-center">
        <div class="col-md-4 mb-3">
            <div class="card h-100 shadow-sm"><div class="card-body">
                <h5>⚡ Automatic fee schedules</h5>
                <p class="text-muted">Create a membership and the monthly fee rows for the whole plan are generated instantly - no manual entry.</p>
            </div></div>
        </div>
        <div class="col-md-4 mb-3">
            <div class="card h-100 shadow-sm"><div class="card-body">
                <h5>🔔 Smart alerts</h5>
                <p class="text-muted">Overdue fees, fees due in 3 days and memberships in their last 5 days surface on their own - each with a one-click WhatsApp reminder.</p>
            </div></div>
        </div>
        <div class="col-md-4 mb-3">
            <div class="card h-100 shadow-sm"><div class="card-body">
                <h5>🥗 One-click plans</h5>
                <p class="text-muted">Trainers assign a ready-made workout + diet plan matched to the member's goal - Weight Loss, Muscle Gain and more - in a single click.</p>
            </div></div>
        </div>
    </div>

    <div class="card shadow-sm mt-4">
        <div class="card-header fw-bold">Demo logins (after loading database.sql)</div>
        <div class="card-body">
            <div class="row">
                <div class="col-md-4"><strong>Gym Owner</strong><br>admin@gymflow.com / admin123</div>
                <div class="col-md-4"><strong>Trainer</strong><br>trainer1@gymflow.com / trainer123</div>
                <div class="col-md-4"><strong>Member</strong><br>rohit@gymflow.com / member123</div>
            </div>
        </div>
    </div>
</div>

<%@ include file="includes/footer.jsp" %>
