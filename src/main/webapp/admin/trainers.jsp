<%@ include file="../includes/header.jsp" %>

<div class="container mt-4">
    <h3>Trainers</h3>

    <c:if test="${param.msg == 'trainer_added'}"><div class="alert alert-success">Trainer added.</div></c:if>
    <c:if test="${param.msg == 'trainer_deleted'}"><div class="alert alert-info">Trainer deleted.</div></c:if>
    <c:if test="${param.msg == 'trainer_failed'}"><div class="alert alert-danger">Could not add the trainer (email may already exist).</div></c:if>
    <c:if test="${param.msg == 'trainer_delete_failed'}"><div class="alert alert-danger">Could not delete the trainer.</div></c:if>

    <div class="card shadow-sm mt-3">
        <div class="card-header fw-bold">Add a trainer</div>
        <div class="card-body">
            <form class="row g-3" action="trainers" method="post">
                <div class="col-md-3"><label class="form-label">Name</label><input type="text" class="form-control" name="name" required></div>
                <div class="col-md-3"><label class="form-label">Email</label><input type="email" class="form-control" name="email" required></div>
                <div class="col-md-2"><label class="form-label">Phone</label><input type="tel" class="form-control" name="phone" required></div>
                <div class="col-md-2"><label class="form-label">Password</label><input type="text" class="form-control" name="password" value="trainer123" required></div>
                <div class="col-md-2 d-flex align-items-end"><button type="submit" class="btn btn-danger w-100">Add Trainer</button></div>
            </form>
        </div>
    </div>

    <div class="table-responsive mt-4">
        <table class="table table-striped align-middle">
            <thead class="table-dark"><tr><th>ID</th><th>Name</th><th>Email</th><th>Phone</th><th></th></tr></thead>
            <tbody>
            <c:forEach var="t" items="${trainers}">
                <tr>
                    <td>${t.id}</td><td>${t.name}</td><td>${t.email}</td><td>${t.phone}</td>
                    <td>
                        <form action="deletetrainer" method="post" onsubmit="return confirm('Delete this trainer?');">
                            <input type="hidden" name="trainerId" value="${t.id}">
                            <button type="submit" class="btn btn-outline-danger btn-sm">Delete</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="../includes/footer.jsp" %>
