<%@ include file="../includes/header.jsp" %>

<div class="container mt-4">
    <h3>Attendance</h3>
    <p class="text-muted">Mark any member present today - with or without a trainer. Untick to mark absent.</p>

    <c:if test="${param.msg == 'saved'}"><div class="alert alert-success">Today's attendance saved.</div></c:if>

    <div class="row g-3 mt-2">
        <div class="col-md-4"><div class="card stat-card shadow-sm bg-success text-white"><div class="card-body">
            <h2>${presentCount}</h2><p class="mb-0">Present today</p></div></div></div>
        <div class="col-md-4"><div class="card stat-card shadow-sm bg-danger text-white"><div class="card-body">
            <h2>${absentCount}</h2><p class="mb-0">Absent today</p></div></div></div>
        <div class="col-md-4"><div class="card stat-card shadow-sm bg-primary text-white"><div class="card-body">
            <h2>${totalMembers}</h2><p class="mb-0">Total members</p></div></div></div>
    </div>

    <c:choose>
        <c:when test="${isToday}">
            <form action="attendance" method="post" class="mt-4">
                <div class="table-responsive">
                    <table class="table table-striped align-middle">
                        <thead class="table-dark"><tr><th>Present</th><th>Member</th><th>Trainer</th><th>Membership</th><th>Today</th><th>Marked by</th></tr></thead>
                        <tbody>
                        <c:forEach var="u" items="${members}">
                            <c:set var="ms" value="${membershipByMember[u.id]}"/>
                            <tr>
                                <td><input type="checkbox" class="form-check-input gf-check" name="present" value="${u.id}" ${presentIds.contains(u.id) ? 'checked' : ''}></td>
                                <td><strong>${u.name}</strong></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${empty ms or empty ms.trainerName}"><span class="badge bg-secondary">No trainer</span></c:when>
                                        <c:otherwise>${ms.trainerName}</c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${empty ms}"><span class="badge bg-secondary">NO MEMBERSHIP</span></c:when>
                                        <c:when test="${ms.status == 'ACTIVE'}"><span class="badge bg-success">ACTIVE</span></c:when>
                                        <c:when test="${ms.status == 'EXPIRING SOON'}"><span class="badge bg-warning text-dark">EXPIRING SOON</span></c:when>
                                        <c:otherwise><span class="badge bg-danger">EXPIRED</span></c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${presentIds.contains(u.id)}"><span class="badge bg-success">PRESENT ✔</span></c:when>
                                        <c:otherwise><span class="badge bg-danger">ABSENT</span></c:otherwise>
                                    </c:choose>
                                </td>
                                <td>${markedByByMember[u.id]}</td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
                <button type="submit" class="btn btn-danger mt-3">Save Today's Attendance</button>
            </form>
        </c:when>
        <c:otherwise>
            <h5 class="mt-4">${records.size()} check-in(s) on ${date}</h5>
            <div class="table-responsive">
                <table class="table table-striped align-middle">
                    <thead class="table-dark"><tr><th>Member</th><th>Date</th><th>Marked by</th></tr></thead>
                    <tbody>
                    <c:forEach var="a" items="${records}">
                        <tr><td>${a.memberName}</td><td>${a.attDate}</td><td>${a.markedBy}</td></tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>

    <form class="row g-3 mt-4" action="attendance" method="get">
        <div class="col-md-3">
            <label class="form-label">View another date</label>
            <input type="date" class="form-control" name="date" value="${date}">
        </div>
        <div class="col-md-2 d-flex align-items-end">
            <button type="submit" class="btn btn-danger w-100">View</button>
        </div>
    </form>
</div>

<%@ include file="../includes/footer.jsp" %>
