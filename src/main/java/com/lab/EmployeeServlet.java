package com.lab;

import java.io.IOException;
import java.sql.*;
import javax.naming.InitialContext;
import javax.sql.DataSource;
import javax.servlet.http.*;

public class EmployeeServlet extends HttpServlet {

    @Override
    protected void doGet(
        HttpServletRequest request,
        HttpServletResponse response
    ) throws IOException {

        response.setContentType("text/plain;charset=UTF-8");

        try {
            DataSource ds = (DataSource)
                new InitialContext().lookup("jdbc/AppDB");

            try (
                Connection conn = ds.getConnection();
                PreparedStatement stmt = conn.prepareStatement(
                    "SELECT * FROM employees"
                );
                ResultSet rs = stmt.executeQuery()
            ) {
                while (rs.next()) {
                    response.getWriter().println(
                        rs.getInt("id") + " | " +
                        rs.getString("name") + " | " +
                        rs.getString("department")
                    );
                }
            }

        } catch (Exception e) {
            log("Database request failed", e);
            response.setStatus(500);
            response.getWriter().println("Database error");
        }
    }
}
