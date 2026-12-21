<%@ include file="../includes/header.jsp" %>

<div class="container mt-4">
    <h3>Owner Dashboard</h3>
    <p class="text-muted">Every figure below is computed live - nothing is typed in by hand.</p>

    <div class="row g-3 mt-2">
        <div class="col-md-3"><div class="card stat-card shadow-sm bg-primary text-white"><div class="card-body">
            <h2>${totalMembers}</h2><p class="mb-0">Total members</p></div></div></div>
        <div class="col-md-3"><div class="card stat-card shadow-sm bg-success text-white"><div class="card-body">
            <h2>${activeMemberships}</h2><p class="mb-0">Active memberships</p></div></div></div>
        <div class="col-md-3"><div class="card stat-card shadow-sm bg-info text-white"><div class="card-body">
            <h2>${todayAttendance} <small class="text-muted">present · ${todayAbsent} absent</small></h2><p class="mb-0">Attendance today</p></div></div></div>
        <div class="col-md-3"><div class="card stat-card shadow-sm bg-danger text-white"><div class="card-body">
            <h2>${overdueCount}</h2><p class="mb-0">Fees overdue</p></div></div></div>
        <div class="col-md-3"><div class="card stat-card shadow-sm bg-warning"><div class="card-body">
            <h2>₹ ${todayCollections}</h2><p class="mb-0">Collected today</p></div></div></div>
        <div class="col-md-3"><div class="card stat-card shadow-sm bg-secondary text-white"><div class="card-body">
            <h2>₹ ${monthCollections}</h2><p class="mb-0">Collected this month</p></div></div></div>
        <div class="col-md-3"><div class="card stat-card shadow-sm bg-dark text-white"><div class="card-body">
            <h2>${totalTrainers}</h2><p class="mb-0">Trainers</p></div></div></div>
        <div class="col-md-3"><div class="card stat-card shadow-sm"><div class="card-body">
            <h2>🔔</h2><p class="mb-0"><a href="alerts">Open today's alerts</a></p></div></div></div>
    </div>

    <h5 class="mt-5">Members &amp; membership status <small class="text-muted">(status is automatic)</small></h5>
    <div class="table-responsive">
        <table class="table table-striped align-middle">
            <thead class="table-dark"><tr><th>Member</th><th>Plan</th><th>Trainer</th><th>Start</th><th>Expires</th><th>Days left</th><th>Status</th></tr></thead>
            <tbody>
            <c:forEach var="m" items="${memberships}">
                <tr>
                    <td>${m.memberName}</td>
                    <td>${m.planName}</td>
                    <td>${empty m.trainerName ? '—' : m.trainerName}</td>
                    <td>${m.startDate}</td>
                    <td>${m.endDate}</td>
                    <td>${m.daysLeft}</td>
                    <td>
                        <c:choose>
                            <c:when test="${m.status == 'ACTIVE'}"><span class="badge bg-success">ACTIVE</span></c:when>
                            <c:when test="${m.status == 'EXPIRING SOON'}"><span class="badge bg-warning text-dark">EXPIRING SOON</span></c:when>
                            <c:otherwise><span class="badge bg-danger">EXPIRED</span></c:otherwise>
                        </c:choose>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>

    <h5 class="mt-4">Overdue fees</h5>
    <c:choose>
        <c:when test="${empty overdueFees}"><p class="text-muted">No overdue fees. 🎉</p></c:when>
        <c:otherwise>
            <div class="table-responsive">
                <table class="table table-striped align-middle">
                    <thead class="table-dark"><tr><th>Member</th><th>Amount</th><th>Due date</th><th></th></tr></thead>
                    <tbody>
                    <c:forEach var="f" items="${overdueFees}">
                        <tr>
                            <td>${f.memberName}</td>
                            <td>₹ ${f.amount}</td>
                            <td>${f.dueDate}</td>
                            <td><a class="btn btn-outline-primary btn-sm" href="alerts">Remind on WhatsApp</a></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="../includes/footer.jsp" %>
