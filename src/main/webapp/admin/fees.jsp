<%@ include file="../includes/header.jsp" %>

<div class="container mt-4">
    <h3>Fee Desk</h3>
    <p class="text-muted">The schedule below was generated automatically from memberships. Recording a payment flips the row to PAID and logs it.</p>

    <c:if test="${param.msg == 'fee_paid'}"><div class="alert alert-success">Payment recorded.</div></c:if>
    <c:if test="${param.msg == 'fee_pay_failed'}"><div class="alert alert-danger">Could not record the payment (it may already be paid).</div></c:if>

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
