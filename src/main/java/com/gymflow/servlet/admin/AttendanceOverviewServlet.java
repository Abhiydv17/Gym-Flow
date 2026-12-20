package com.gymflow.servlet.admin;

import com.gymflow.dao.AttendanceDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Date;
import java.time.LocalDate;

/** Owner: who checked in on a given day (defaults to today). */
@WebServlet("/admin/attendance")
public class AttendanceOverviewServlet extends HttpServlet {

    private final AttendanceDAO attendanceDAO = new AttendanceDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String dateParam = req.getParameter("date");
        LocalDate date = (dateParam == null || dateParam.isEmpty())
                ? LocalDate.now() : LocalDate.parse(dateParam);
        req.setAttribute("date", date.toString());
        req.setAttribute("records", attendanceDAO.getAttendanceForDate(Date.valueOf(date)));
        req.getRequestDispatcher("/admin/attendance.jsp").forward(req, resp);
    }
}
