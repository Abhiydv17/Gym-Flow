<%@ include file="../includes/header.jsp" %>

<div class="container mt-4">
    <h3>Attendance Overview</h3>

    <form class="row g-3 mt-2" action="attendance" method="get">
        <div class="col-md-3">
            <label class="form-label">Date</label>
            <input type="date" class="form-control" name="date" value="${date}">
        </div>
        <div class="col-md-2 d-flex align-items-end">
            <button type="submit" class="btn btn-danger w-100">View</button>
        </div>
    </form>

    <h5 class="mt-4">${records.size()} check-in(s) on ${date}</h5>
    <div class="table-responsive">
        <table class="table table-striped align-middle">
            <thead class="table-dark"><tr><th>Member</th><th>Date</th><th>Marked by</th></tr></thead>
            <tbody>
            <c:forEach var="a" items="${records}">
                <tr><td>${a.memberName}</td><td>${a.attDate}</td><td>${a.markedBy}</td></tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="../includes/footer.jsp" %>
