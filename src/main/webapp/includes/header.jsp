<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>GymFlow - Gym Management &amp; Automation</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        body { background: #f6f7fb; }
        .navbar-brand { font-weight: 700; letter-spacing: .5px; }
        .hero { background: linear-gradient(120deg, #212529, #b02a37); color: #fff; }
        .stat-card { border: none; border-radius: 1rem; }
        .pre-box { white-space: pre-wrap; font-family: inherit; }
    </style>
</head>
<body>
<nav class="navbar navbar-expand-lg navbar-dark bg-dark">
    <div class="container">
        <a class="navbar-brand" href="${pageContext.request.contextPath}/index.jsp">🏋️ GymFlow</a>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navMenu">
            <span class="navbar-toggler-icon"></span>
        </button>
        <div class="collapse navbar-collapse" id="navMenu">
            <ul class="navbar-nav ms-auto">
                <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/index.jsp">Home</a></li>
                <c:choose>
                    <c:when test="${sessionScope.user.owner}">
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/admin/dashboard">Dashboard</a></li>
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/admin/members">Members</a></li>
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/admin/trainers">Trainers</a></li>
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/admin/plans">Plans</a></li>
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/admin/fees">Fees</a></li>
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/admin/attendance">Attendance</a></li>
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/admin/alerts">Alerts 🔔</a></li>
                    </c:when>
                    <c:when test="${sessionScope.user.trainer}">
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/trainer/dashboard">My Members</a></li>
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/trainer/attendance">Mark Attendance</a></li>
                    </c:when>
                    <c:when test="${sessionScope.user.member}">
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/member/home">My Gym</a></li>
                    </c:when>
                </c:choose>
                <c:choose>
                    <c:when test="${not empty sessionScope.user}">
                        <li class="nav-item"><span class="nav-link text-info">Hi, ${sessionScope.user.name} (${sessionScope.user.role})</span></li>
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/logout">Logout</a></li>
                    </c:when>
                    <c:otherwise>
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/login.jsp">Login</a></li>
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/register.jsp">Register</a></li>
                    </c:otherwise>
                </c:choose>
            </ul>
        </div>
    </div>
</nav>
