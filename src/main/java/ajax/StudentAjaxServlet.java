package ajax;

import com.google.gson.JsonObject;
import jakarta.servlet.http.*;
import org.apache.velocity.Template;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

public class StudentAjaxServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws IOException {

        response.setContentType("text/html");

        VelocityEngine ve = (VelocityEngine)
                getServletContext().getAttribute("templateEngine");

        Template template = ve.getTemplate("static/searchStudent.html");
        template.merge(new VelocityContext(), response.getWriter());
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws IOException {

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        String name = request.getParameter("name");

        String user = System.getenv("USERNAME");
        String password = System.getenv("PASSWORD");
        String database = System.getenv("DB");

        String url = "jdbc:mysql://localhost:3306/" + database +
                "?useSSL=false&allowPublicKeyRetrieval=true";

        JsonObject obj = new JsonObject();

        try (Connection connection =
                     DriverManager.getConnection(url, user, password)) {

            PreparedStatement stmt = connection.prepareStatement(
                    "SELECT id, name, username, GPA FROM students WHERE name = ?"
            );

            stmt.setString(1, name);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                obj.addProperty("success", true);
                obj.addProperty("id", rs.getInt("id"));
                obj.addProperty("name", rs.getString("name"));
                obj.addProperty("username", rs.getString("username"));
                obj.addProperty("gpa", rs.getDouble("GPA"));
            } else {
                obj.addProperty("success", false);
                obj.addProperty("error", "Student not found.");
            }

        } catch (SQLException e) {
            obj.addProperty("success", false);
            obj.addProperty("error", "Database error.");
        }

        out.println(obj);
    }
}