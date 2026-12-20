<%@ include file="../includes/header.jsp" %>

<div class="container mt-4">
    <h3>My Members</h3>
    <p class="text-muted">Members whose current membership is assigned to you.</p>

    <c:choose>
        <c:when test="${empty members}"><div class="alert alert-info mt-3">No members are assigned to you yet. Ask the gym owner to assign some.</div></c:when>
        <c:otherwise>
            <div class="table-responsive mt-3">
                <table class="table table-striped align-middle">
                    <thead class="table-dark"><tr><th>Member</th><th>Goal</th><th>Phone</th><th>Plan</th><th>Expires</th><th>Status</th><th></th></tr></thead>
                    <tbody>
                    <c:forEach var="u" items="${members}">
                        <c:set var="ms" value="${membershipByMember[u.id]}"/>
                        <tr>
                            <td><strong>${u.name}</strong></td>
                            <td>${u.goal}</td>
                            <td>${u.phone}</td>
                            <td>${empty ms ? '—' : ms.planName}</td>
                            <td>${empty ms ? '—' : ms.endDate}</td>
                            <td>
                                <c:choose>
                                    <c:when test="${ms.status == 'ACTIVE'}"><span class="badge bg-success">ACTIVE</span></c:when>
                                    <c:when test="${ms.status == 'EXPIRING SOON'}"><span class="badge bg-warning text-dark">EXPIRING SOON</span></c:when>
                                    <c:otherwise><span class="badge bg-danger">EXPIRED</span></c:otherwise>
                                </c:choose>
                            </td>
                            <td><a class="btn btn-danger btn-sm" href="memberplans?memberId=${u.id}">Plans &amp; Progress</a></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="../includes/footer.jsp" %>
