<%@ include file="../includes/header.jsp" %>

<div class="container mt-4">
    <h3>Mark Today's Attendance</h3>

    <c:if test="${param.msg == 'marked'}"><div class="alert alert-success">Attendance marked.</div></c:if>
    <c:if test="${param.msg == 'already'}"><div class="alert alert-info">That member is already marked present today.</div></c:if>

    <c:choose>
        <c:when test="${empty members}"><div class="alert alert-info mt-3">No members are assigned to you yet.</div></c:when>
        <c:otherwise>
            <div class="table-responsive mt-3">
                <table class="table table-striped align-middle">
                    <thead class="table-dark"><tr><th>Member</th><th>Goal</th><th>Today</th><th></th></tr></thead>
                    <tbody>
                    <c:forEach var="u" items="${members}">
                        <tr>
                            <td><strong>${u.name}</strong></td>
                            <td>${u.goal}</td>
                            <td>
                                <c:choose>
                                    <c:when test="${presentIds.contains(u.id)}"><span class="badge bg-success">PRESENT ✔</span></c:when>
                                    <c:otherwise><span class="badge bg-secondary">Not marked</span></c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                                <c:if test="${not presentIds.contains(u.id)}">
                                    <form action="attendance" method="post">
                                        <input type="hidden" name="memberId" value="${u.id}">
                                        <button type="submit" class="btn btn-danger btn-sm">Mark Present</button>
                                    </form>
                                </c:if>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="../includes/footer.jsp" %>
