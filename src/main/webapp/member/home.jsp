<%@ include file="../includes/header.jsp" %>

<div class="container mt-4">
    <h3>My Gym</h3>

    <c:if test="${param.msg == 'weight_logged'}"><div class="alert alert-success">Weight logged. Keep it up!</div></c:if>
    <c:if test="${param.msg == 'weight_failed'}"><div class="alert alert-danger">Could not log the weight.</div></c:if>
    <c:if test="${param.msg == 'payment_claimed'}"><div class="alert alert-success">Payment submitted for verification. The gym owner will confirm it shortly.</div></c:if>
    <c:if test="${param.msg == 'payment_claim_failed'}"><div class="alert alert-danger">Could not submit the payment. Please try again or pay at the gym desk.</div></c:if>
    <c:if test="${param.msg == 'pay_unavailable'}"><div class="alert alert-warning">That fee is not available for online payment.</div></c:if>

    <div class="card shadow-sm mt-3">
        <div class="card-header fw-bold">My membership</div>
        <div class="card-body">
            <c:choose>
                <c:when test="${empty membership}">
                    <p class="mb-0">You don't have a membership yet. Please visit the gym desk to join a plan.</p>
                </c:when>
                <c:otherwise>
                    <div class="row">
                        <div class="col-md-3"><strong>Plan</strong><br>${membership.planName}</div>
                        <div class="col-md-3"><strong>Trainer</strong><br>${empty membership.trainerName ? 'Not assigned yet' : membership.trainerName}</div>
                        <div class="col-md-2"><strong>Started</strong><br>${membership.startDate}</div>
                        <div class="col-md-2"><strong>Expires</strong><br>${membership.endDate} (${membership.daysLeft} days left)</div>
                        <div class="col-md-2"><strong>Status</strong><br>
                            <c:choose>
                                <c:when test="${membership.status == 'ACTIVE'}"><span class="badge bg-success">ACTIVE</span></c:when>
                                <c:when test="${membership.status == 'EXPIRING SOON'}"><span class="badge bg-warning text-dark">EXPIRING SOON</span></c:when>
                                <c:otherwise><span class="badge bg-danger">EXPIRED</span></c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

    <div class="row g-3 mt-2">
        <div class="col-md-6">
            <div class="card shadow-sm h-100">
                <div class="card-header fw-bold">💳 My fees</div>
                <div class="card-body">
                    <table class="table table-striped align-middle mb-0">
                        <thead class="table-dark"><tr><th>Due date</th><th>Amount</th><th>Status</th><th></th></tr></thead>
                        <tbody>
                        <c:forEach var="f" items="${fees}">
                            <tr>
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
                                <td>
                                    <c:if test="${f.status == 'PENDING'}">
                                        <a class="btn btn-success btn-sm" href="payfee?feeId=${f.id}">💳 Pay via UPI</a>
                                    </c:if>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                    <c:if test="${not empty payments}">
                        <h6 class="mt-3">Payment history</h6>
                        <ul class="list-unstyled mb-0">
                            <c:forEach var="p" items="${payments}">
                                <li>₹ ${p.amount} - ${p.paymentDate} (${p.method})</li>
                            </c:forEach>
                        </ul>
                    </c:if>
                </div>
            </div>
        </div>
        <div class="col-md-6">
            <div class="card shadow-sm h-100">
                <div class="card-header fw-bold">⚖️ My weight progress</div>
                <div class="card-body">
                    <form class="d-flex gap-2 mb-3" action="logweight" method="post">
                        <input type="number" step="0.1" min="20" max="400" class="form-control" name="weightKg" placeholder="Today's weight (kg)" required>
                        <button type="submit" class="btn btn-danger">Log</button>
                    </form>
                    <table class="table table-striped align-middle mb-0">
                        <thead class="table-dark"><tr><th>Date</th><th>Weight (kg)</th></tr></thead>
                        <tbody>
                        <c:forEach var="w" items="${weightLogs}">
                            <tr><td>${w.logDate}</td><td>${w.weightKg}</td></tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>

    <div class="row g-3 mt-2">
        <div class="col-md-6">
            <div class="card shadow-sm h-100">
                <div class="card-header fw-bold">🏋️ My workout plan</div>
                <div class="card-body">
                    <c:choose>
                        <c:when test="${empty workoutPlans}"><p class="text-muted mb-0">No workout plan assigned yet - your trainer will add one.</p></c:when>
                        <c:otherwise>
                            <c:forEach var="p" items="${workoutPlans}">
                                <h6>${p.title} <small class="text-muted">by ${p.trainerName}</small></h6>
                                <p class="pre-box">${p.details}</p>
                                <hr>
                            </c:forEach>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>
        <div class="col-md-6">
            <div class="card shadow-sm h-100">
                <div class="card-header fw-bold">🥗 My diet plan</div>
                <div class="card-body">
                    <c:choose>
                        <c:when test="${empty dietPlans}"><p class="text-muted mb-0">No diet plan assigned yet - your trainer will add one.</p></c:when>
                        <c:otherwise>
                            <c:forEach var="p" items="${dietPlans}">
                                <h6>${p.title} <small class="text-muted">by ${p.trainerName}</small></h6>
                                <p class="pre-box">${p.details}</p>
                                <hr>
                            </c:forEach>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>
    </div>

    <div class="card shadow-sm mt-3">
        <div class="card-header fw-bold">📅 My attendance (recent)</div>
        <div class="card-body">
            <c:choose>
                <c:when test="${empty attendance}"><p class="text-muted mb-0">No check-ins recorded yet.</p></c:when>
                <c:otherwise>
                    <p class="mb-0">
                        <c:forEach var="a" items="${attendance}">
                            <span class="badge bg-secondary me-1">${a.attDate}</span>
                        </c:forEach>
                    </p>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</div>

<%@ include file="../includes/footer.jsp" %>
