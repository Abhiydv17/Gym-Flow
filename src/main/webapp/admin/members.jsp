<%@ include file="../includes/header.jsp" %>

<div class="container mt-4">
    <h3>Members</h3>

    <c:if test="${param.msg == 'member_added'}"><div class="alert alert-success">Member added.</div></c:if>
    <c:if test="${param.msg == 'member_deleted'}"><div class="alert alert-info">Member deleted.</div></c:if>
    <c:if test="${param.msg == 'member_failed'}"><div class="alert alert-danger">Could not add the member (email may already exist).</div></c:if>
    <c:if test="${param.msg == 'member_delete_failed'}"><div class="alert alert-danger">Could not delete the member (they have records linked).</div></c:if>
    <c:if test="${param.msg == 'membership_saved'}"><div class="alert alert-success">Membership saved - the monthly fee schedule was generated automatically.</div></c:if>
    <c:if test="${param.msg == 'membership_failed'}"><div class="alert alert-danger">Could not save the membership.</div></c:if>
    <c:if test="${param.msg == 'trainer_assigned'}"><div class="alert alert-success">Trainer assigned.</div></c:if>
    <c:if test="${param.msg == 'trainer_assign_failed'}"><div class="alert alert-danger">Could not assign the trainer (member has no membership yet).</div></c:if>

    <div class="card shadow-sm mt-3">
        <div class="card-header fw-bold">Add a member</div>
        <div class="card-body">
            <form class="row g-3" action="members" method="post">
                <div class="col-md-3"><label class="form-label">Name</label><input type="text" class="form-control" name="name" required></div>
                <div class="col-md-3"><label class="form-label">Email</label><input type="email" class="form-control" name="email" required></div>
                <div class="col-md-2"><label class="form-label">Phone (WhatsApp)</label><input type="tel" class="form-control" name="phone" required></div>
                <div class="col-md-2"><label class="form-label">Goal</label>
                    <select class="form-select" name="goal">
                        <option>Weight Loss</option><option>Weight Gain</option><option>Muscle Gain</option><option>Maintenance</option>
                    </select></div>
                <div class="col-md-2"><label class="form-label">Password</label><input type="text" class="form-control" name="password" value="member123" required></div>
                <div class="col-md-2 d-flex align-items-end"><button type="submit" class="btn btn-danger w-100">Add Member</button></div>
            </form>
        </div>
    </div>

    <div class="table-responsive mt-4">
        <table class="table table-striped align-middle">
            <thead class="table-dark"><tr><th>Member</th><th>Contact</th><th>Goal</th><th>Plan</th><th>Trainer</th><th>Expires</th><th>Status</th><th></th></tr></thead>
            <tbody>
            <c:forEach var="u" items="${members}">
                <tr>
                    <td><strong>${u.name}</strong></td>
                    <td>${u.email}<br><small class="text-muted">${u.phone}</small></td>
                    <td>${u.goal}</td>
                    <c:set var="ms" value="${null}"/>
                    <c:forEach var="m" items="${memberships}"><c:if test="${m.memberId == u.id}"><c:set var="ms" value="${m}"/></c:if></c:forEach>
                    <td>${empty ms ? '—' : ms.planName}</td>
                    <td><c:choose><c:when test="${empty ms or empty ms.trainerName}"><span class="badge bg-secondary">No trainer</span></c:when><c:otherwise>${ms.trainerName}</c:otherwise></c:choose></td>
                    <td>${empty ms ? '—' : ms.endDate}</td>
                    <td>
                        <c:choose>
                            <c:when test="${empty ms}"><span class="badge bg-secondary">NO MEMBERSHIP</span></c:when>
                            <c:when test="${ms.status == 'ACTIVE'}"><span class="badge bg-success">ACTIVE</span></c:when>
                            <c:when test="${ms.status == 'EXPIRING SOON'}"><span class="badge bg-warning text-dark">EXPIRING SOON</span></c:when>
                            <c:otherwise><span class="badge bg-danger">EXPIRED</span></c:otherwise>
                        </c:choose>
                    </td>
                    <td>
                        <form action="deletemember" method="post" onsubmit="return confirm('Delete this member?');">
                            <input type="hidden" name="memberId" value="${u.id}">
                            <button type="submit" class="btn btn-outline-danger btn-sm">Delete</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>

    <div class="row g-3 mt-3">
        <div class="col-md-6">
            <div class="card shadow-sm h-100">
                <div class="card-header fw-bold">Create / renew membership <small class="text-muted">(fee schedule is auto-generated)</small></div>
                <div class="card-body">
                    <form class="row g-3" action="membership" method="post">
                        <div class="col-md-6"><label class="form-label">Member</label>
                            <select class="form-select" name="memberId">
                                <c:forEach var="u" items="${members}"><option value="${u.id}">${u.name}</option></c:forEach>
                            </select></div>
                        <div class="col-md-6"><label class="form-label">Plan</label>
                            <select class="form-select" name="planId">
                                <c:forEach var="p" items="${plans}"><option value="${p.id}">${p.name} - ₹${p.price}</option></c:forEach>
                            </select></div>
                        <div class="col-md-4"><label class="form-label">Trainer</label>
                            <select class="form-select" name="trainerId">
                                <option value="" selected>Without trainer (no trainer)</option>
                                <c:forEach var="t" items="${trainers}"><option value="${t.id}">${t.name}</option></c:forEach>
                            </select></div>
                        <div class="col-md-4"><label class="form-label">Start date (new only)</label>
                            <input type="date" class="form-control" name="startDate"></div>
                        <div class="col-md-4"><label class="form-label">Action</label>
                            <select class="form-select" name="action">
                                <option value="create">New membership</option>
                                <option value="renew">Renew (starts after current ends)</option>
                            </select></div>
                        <div class="col-md-6"><button type="submit" class="btn btn-danger w-100">Save Membership</button></div>
                        <div class="col-md-6"><button type="submit" name="withoutTrainer" value="1" class="btn btn-outline-primary w-100">Membership Without Trainer</button></div>
                    </form>
                </div>
            </div>
        </div>
        <div class="col-md-6">
            <div class="card shadow-sm h-100">
                <div class="card-header fw-bold">Assign trainer to a member</div>
                <div class="card-body">
                    <form class="row g-3" action="assigntrainer" method="post">
                        <div class="col-md-6"><label class="form-label">Member</label>
                            <select class="form-select" name="memberId">
                                <c:forEach var="u" items="${members}"><option value="${u.id}">${u.name}</option></c:forEach>
                            </select></div>
                        <div class="col-md-6"><label class="form-label">Trainer</label>
                            <select class="form-select" name="trainerId">
                                <c:forEach var="t" items="${trainers}"><option value="${t.id}">${t.name}</option></c:forEach>
                            </select></div>
                        <div class="col-12"><button type="submit" class="btn btn-danger w-100">Assign Trainer</button></div>
                    </form>
                </div>
            </div>
        </div>
    </div>
</div>

<%@ include file="../includes/footer.jsp" %>
