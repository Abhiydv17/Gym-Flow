<%@ include file="../includes/header.jsp" %>

<div class="container mt-4">
    <h3>${member.name} <small class="text-muted">- goal: ${member.goal}</small></h3>

    <c:if test="${param.msg == 'saved'}"><div class="alert alert-success">Saved.</div></c:if>
    <c:if test="${param.msg == 'failed'}"><div class="alert alert-danger">Could not save. Please try again.</div></c:if>

    <c:if test="${not empty suggestedTemplate}">
        <div class="card shadow-sm mt-3 border-success">
            <div class="card-header fw-bold bg-success text-white">⚡ Suggested for "${member.goal}" - one-click assign</div>
            <div class="card-body">
                <div class="row">
                    <div class="col-md-6">
                        <h6>${suggestedTemplate.workoutTitle}</h6>
                        <p class="pre-box text-muted">${suggestedTemplate.workoutDetails}</p>
                    </div>
                    <div class="col-md-6">
                        <h6>${suggestedTemplate.dietTitle}</h6>
                        <p class="pre-box text-muted">${suggestedTemplate.dietDetails}</p>
                    </div>
                </div>
                <form action="memberplans" method="post">
                    <input type="hidden" name="memberId" value="${member.id}">
                    <input type="hidden" name="action" value="assignTemplate">
                    <button type="submit" class="btn btn-success">Assign this workout + diet plan</button>
                </form>
            </div>
        </div>
    </c:if>

    <div class="row g-3 mt-2">
        <div class="col-md-6">
            <div class="card shadow-sm h-100">
                <div class="card-header fw-bold">🏋️ Workout plans</div>
                <div class="card-body">
                    <c:forEach var="p" items="${workoutPlans}">
                        <h6>${p.title} <small class="text-muted">(${p.createdAt})</small></h6>
                        <p class="pre-box">${p.details}</p>
                        <form action="memberplans" method="post" class="mb-3">
                            <input type="hidden" name="memberId" value="${member.id}">
                            <input type="hidden" name="action" value="deleteWorkout">
                            <input type="hidden" name="planId" value="${p.id}">
                            <button type="submit" class="btn btn-outline-danger btn-sm">Delete</button>
                        </form>
                        <hr>
                    </c:forEach>
                    <form action="memberplans" method="post">
                        <input type="hidden" name="memberId" value="${member.id}">
                        <input type="hidden" name="action" value="addWorkout">
                        <div class="mb-2"><input type="text" class="form-control" name="title" placeholder="Plan title" required></div>
                        <div class="mb-2"><textarea class="form-control" name="details" rows="5" placeholder="Mon: Chest &amp; triceps..." required></textarea></div>
                        <button type="submit" class="btn btn-danger btn-sm">Add Workout Plan</button>
                    </form>
                </div>
            </div>
        </div>
        <div class="col-md-6">
            <div class="card shadow-sm h-100">
                <div class="card-header fw-bold">🥗 Diet plans</div>
                <div class="card-body">
                    <c:forEach var="p" items="${dietPlans}">
                        <h6>${p.title} <small class="text-muted">(${p.createdAt})</small></h6>
                        <p class="pre-box">${p.details}</p>
                        <form action="memberplans" method="post" class="mb-3">
                            <input type="hidden" name="memberId" value="${member.id}">
                            <input type="hidden" name="action" value="deleteDiet">
                            <input type="hidden" name="planId" value="${p.id}">
                            <button type="submit" class="btn btn-outline-danger btn-sm">Delete</button>
                        </form>
                        <hr>
                    </c:forEach>
                    <form action="memberplans" method="post">
                        <input type="hidden" name="memberId" value="${member.id}">
                        <input type="hidden" name="action" value="addDiet">
                        <div class="mb-2"><input type="text" class="form-control" name="title" placeholder="Plan title" required></div>
                        <div class="mb-2"><textarea class="form-control" name="details" rows="5" placeholder="Breakfast: ..." required></textarea></div>
                        <button type="submit" class="btn btn-danger btn-sm">Add Diet Plan</button>
                    </form>
                </div>
            </div>
        </div>
    </div>

    <div class="card shadow-sm mt-3">
        <div class="card-header fw-bold">⚖️ Weight progress</div>
        <div class="card-body">
            <c:choose>
                <c:when test="${empty weightLogs}"><p class="text-muted mb-0">No weight entries yet - the member logs these from their own account.</p></c:when>
                <c:otherwise>
                    <table class="table table-striped align-middle mb-0">
                        <thead class="table-dark"><tr><th>Date</th><th>Weight (kg)</th></tr></thead>
                        <tbody>
                        <c:forEach var="w" items="${weightLogs}">
                            <tr><td>${w.logDate}</td><td>${w.weightKg}</td></tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</div>

<%@ include file="../includes/footer.jsp" %>
