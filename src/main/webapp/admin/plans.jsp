<%@ include file="../includes/header.jsp" %>

<div class="container mt-4">
    <h3>Membership Plans</h3>

    <c:if test="${param.msg == 'plan_saved'}"><div class="alert alert-success">Plan saved.</div></c:if>
    <c:if test="${param.msg == 'plan_deleted'}"><div class="alert alert-info">Plan deleted.</div></c:if>
    <c:if test="${param.msg == 'plan_failed'}"><div class="alert alert-danger">Could not save the plan.</div></c:if>
    <c:if test="${param.msg == 'plan_delete_failed'}"><div class="alert alert-danger">Could not delete the plan (members may be using it).</div></c:if>

    <div class="card shadow-sm mt-3">
        <div class="card-header fw-bold">${empty editPlan ? 'Add a new plan' : 'Edit plan'}</div>
        <div class="card-body">
            <form class="row g-3" action="plans" method="post">
                <input type="hidden" name="id" value="${editPlan.id}">
                <div class="col-md-3">
                    <label class="form-label">Plan name</label>
                    <input type="text" class="form-control" name="name" value="${editPlan.name}" required>
                </div>
                <div class="col-md-2">
                    <label class="form-label">Duration (months)</label>
                    <input type="number" class="form-control" name="durationMonths" min="1" value="${editPlan.durationMonths}" required>
                </div>
                <div class="col-md-2">
                    <label class="form-label">Price (₹)</label>
                    <input type="number" step="0.01" class="form-control" name="price" min="1" value="${editPlan.price}" required>
                </div>
                <div class="col-md-3">
                    <label class="form-label">Description</label>
                    <input type="text" class="form-control" name="description" value="${editPlan.description}">
                </div>
                <div class="col-md-2 d-flex align-items-end">
                    <button type="submit" class="btn btn-danger w-100">${empty editPlan ? 'Add Plan' : 'Save Changes'}</button>
                </div>
            </form>
        </div>
    </div>

    <div class="table-responsive mt-4">
        <table class="table table-striped align-middle">
            <thead class="table-dark"><tr><th>ID</th><th>Name</th><th>Duration</th><th>Price</th><th>Monthly fee</th><th>Description</th><th></th><th></th></tr></thead>
            <tbody>
            <c:forEach var="p" items="${plans}">
                <tr>
                    <td>${p.id}</td>
                    <td>${p.name}</td>
                    <td>${p.durationMonths} month(s)</td>
                    <td>₹ ${p.price}</td>
                    <td>₹ ${p.monthlyFee}</td>
                    <td>${p.description}</td>
                    <td><a class="btn btn-outline-secondary btn-sm" href="plans?edit=${p.id}">Edit</a></td>
                    <td>
                        <form action="deleteplan" method="post" onsubmit="return confirm('Delete this plan?');">
                            <input type="hidden" name="planId" value="${p.id}">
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
