<%@ include file="../includes/header.jsp" %>

<div class="container mt-4">
    <h3>🔔 Today's Alerts</h3>
    <p class="text-muted">Generated automatically: overdue fees, fees due within 3 days, and memberships expiring within 7 days.
        Every row has a WhatsApp reminder with the message already written - just click and send.</p>

    <c:if test="${param.msg == 'fee_paid'}"><div class="alert alert-success">Payment recorded.</div></c:if>

    <c:choose>
        <c:when test="${empty alerts}"><div class="alert alert-success mt-3">All clear - nothing needs attention today. 🎉</div></c:when>
        <c:otherwise>
            <div class="table-responsive mt-3">
                <table class="table table-striped align-middle">
                    <thead class="table-dark"><tr><th>Type</th><th>Member</th><th>Phone</th><th>Detail</th><th>Remind</th></tr></thead>
                    <tbody>
                    <c:forEach var="a" items="${alerts}">
                        <tr>
                            <td>
                                <c:choose>
                                    <c:when test="${a.category == 'OVERDUE FEE'}"><span class="badge bg-danger">OVERDUE FEE</span></c:when>
                                    <c:when test="${a.category == 'FEE DUE SOON'}"><span class="badge bg-warning text-dark">FEE DUE SOON</span></c:when>
                                    <c:otherwise><span class="badge bg-info">MEMBERSHIP EXPIRING</span></c:otherwise>
                                </c:choose>
                            </td>
                            <td>${a.memberName}</td>
                            <td>${a.phone}</td>
                            <td>${a.detail}</td>
                            <td><a class="btn btn-success btn-sm" href="${a.whatsappUrl}" target="_blank" rel="noopener">💬 WhatsApp</a></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="../includes/footer.jsp" %>
