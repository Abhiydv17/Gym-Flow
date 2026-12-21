<%@ include file="../includes/header.jsp" %>

<div class="container mt-4">
    <h3>Fee Desk</h3>
    <p class="text-muted">The schedule below was generated automatically from memberships. Recording a payment flips the row to PAID and logs it.</p>

    <c:if test="${param.msg == 'fee_paid'}"><div class="alert alert-success">Payment recorded.</div></c:if>
    <c:if test="${param.msg == 'fee_pay_failed'}"><div class="alert alert-danger">Could not record the payment (it may already be paid).</div></c:if>
    <c:if test="${param.msg == 'upi_approved'}"><div class="alert alert-success">UPI payment verified - fee marked PAID.</div></c:if>
    <c:if test="${param.msg == 'upi_rejected'}"><div class="alert alert-warning">UPI payment rejected - fee is back to PENDING.</div></c:if>
    <c:if test="${param.msg == 'upi_verify_failed'}"><div class="alert alert-danger">Could not update that payment (it may already be verified).</div></c:if>

    <c:if test="${not empty pendingVerifications}">
        <h5 class="mt-4">💳 UPI payments awaiting verification</h5>
        <p class="text-muted">These members say they paid via UPI. Check your UPI account, then Approve or Reject.</p>
        <div class="table-responsive">
            <table class="table table-striped align-middle">
                <thead class="table-dark"><tr><th>Member</th><th>Phone</th><th>Due date</th><th>Amount</th><th>Verify</th></tr></thead>
                <tbody>
                <c:forEach var="f" items="${pendingVerifications}">
                    <tr>
                        <td>${f.memberName}</td>
                        <td>${f.memberPhone}</td>
                        <td>${f.dueDate}</td>
                        <td>₹ ${f.amount}</td>
                        <td>
                            <form class="d-inline" action="verifyfee" method="post">
                                <input type="hidden" name="feeId" value="${f.id}">
                                <input type="hidden" name="action" value="approve">
                                <button type="submit" class="btn btn-success btn-sm">✅ Approve</button>
                            </form>
                            <form class="d-inline" action="verifyfee" method="post">
                                <input type="hidden" name="feeId" value="${f.id}">
                                <input type="hidden" name="action" value="reject">
                                <button type="submit" class="btn btn-outline-danger btn-sm">Reject</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </c:if>

    <div class="table-responsive mt-3">
        <table class="table table-striped align-middle">
            <thead class="table-dark"><tr><th>#</th><th>Member</th><th>Due date</th><th>Amount</th><th>Status</th><th>Paid on</th><th>Record payment</th></tr></thead>
            <tbody>
            <c:forEach var="f" items="${fees}">
                <tr>
                    <td>${f.id}</td>
                    <td>${f.memberName}</td>
                    <td>${f.dueDate}</td>
                    <td>₹ ${f.amount}</td>
                    <td>
                        <c:choose>
                            <c:when test="${f.status == 'PAID'}"><span class="badge bg-success">PAID</span></c:when>
                            <c:when test="${f.status == 'VERIFY_PENDING'}"><span class="badge bg-info">VERIFYING</span></c:when>
                            <c:when test="${f.overdue}"><span class="badge bg-danger">OVERDUE</span></c:when>
                            <c:otherwise><span class="badge bg-warning text-dark">PENDING</span></c:otherwise>
                        </c:choose>
                    </td>
                    <td>${empty f.paidDate ? '—' : f.paidDate}</td>
                    <td>
                        <c:if test="${f.status == 'PENDING'}">
                            <form class="d-flex gap-2" action="payfee" method="post">
                                <input type="hidden" name="feeId" value="${f.id}">
                                <select class="form-select form-select-sm" name="method" style="width:auto;">
                                    <option>Cash</option><option>UPI</option><option>Card</option>
                                </select>
                                <button type="submit" class="btn btn-success btn-sm">Mark Paid</button>
                            </form>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>

    <h5 class="mt-5">Payment history</h5>
    <div class="table-responsive">
        <table class="table table-striped align-middle">
            <thead class="table-dark"><tr><th>#</th><th>Member</th><th>Amount</th><th>Date</th><th>Method</th><th>Recorded by</th></tr></thead>
            <tbody>
            <c:forEach var="p" items="${payments}">
                <tr><td>${p.id}</td><td>${p.memberName}</td><td>₹ ${p.amount}</td><td>${p.paymentDate}</td><td>${p.method}</td><td>${p.recordedBy}</td></tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="../includes/footer.jsp" %>
