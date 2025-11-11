<%@ page import="java.sql.*" %>
<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<html>
<head>
    <title>Student Management System</title>
    <style>
        body { font-family: Arial, sans-serif; background-color: #eef1f6; }
        .container { width: 420px; margin: 30px auto; padding: 25px; background: #fff; border-radius: 10px; box-shadow: 0 0 10px #ccc; }
        input[type=text], input[type=number] {
            width: 100%; padding: 8px; margin: 5px 0 15px 0; border: 1px solid #ccc; border-radius: 5px;
        }
        input[type=submit], .btn {
            padding: 6px 12px; margin: 3px; border: none; border-radius: 5px; color: white; cursor: pointer;
        }
        input[type=submit] { background: #007bff; width: 48%; }
        input[type=submit]:hover { background: #0056b3; }
        .btn-update { background-color: #28a745; }
        .btn-delete { background-color: #dc3545; }
        .btn-update:hover { background-color: #1f7a2b; }
        .btn-delete:hover { background-color: #b02a37; }
        table {
            width: 90%; margin: 30px auto; border-collapse: collapse; background: #fff;
        }
        th, td {
            border: 1px solid #ccc; padding: 10px; text-align: center;
        }
        th { background-color: #007bff; color: white; }
        h2 { text-align: center; color: #333; }
        p.message { text-align:center; font-weight:bold; }
        p.success { color: green; }
        p.error { color: red; }
    </style>
</head>
<body>

<%
    String url = "jdbc:mysql://localhost:3306/studentdb";
    String user = "root";
    String pass = "";

    Connection con = null;
    PreparedStatement pst = null;
    ResultSet rs = null;

    String action = request.getParameter("action");
    String editId = request.getParameter("editId");
    String deleteId = request.getParameter("deleteId");
    String message = null;
    String messageClass = "";

    String name = "";
    String email = "";
    String course = "";
    String fee = "";
    String id = "";

    // --- Handle Delete action ---
    if (deleteId != null) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(url, user, pass);
            pst = con.prepareStatement("DELETE FROM students WHERE id=?");
            pst.setInt(1, Integer.parseInt(deleteId));
            pst.executeUpdate();
            message = "Record deleted successfully!";
            messageClass = "success";
        } catch (Exception ex) {
            message = "Error deleting record: " + ex.getMessage();
            messageClass = "error";
        } finally { try { if (pst != null) pst.close(); if (con != null) con.close(); } catch (Exception e) {} }
    }

    // --- Load data for editing ---
    if (editId != null) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(url, user, pass);
            pst = con.prepareStatement("SELECT * FROM students WHERE id=?");
            pst.setInt(1, Integer.parseInt(editId));
            rs = pst.executeQuery();
            if (rs.next()) {
                id = String.valueOf(rs.getInt("id"));
                name = rs.getString("name");
                email = rs.getString("email");
                course = rs.getString("course");
                fee = String.valueOf(rs.getDouble("fee"));
            }
        } catch (Exception ex) {
            message = "Error loading record: " + ex.getMessage();
            messageClass = "error";
        } finally { try { if (rs != null) rs.close(); if (pst != null) pst.close(); if (con != null) con.close(); } catch (Exception e) {} }
    }

    // --- Handle Add action ---
    if ("Add".equals(action)) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(url, user, pass);
            pst = con.prepareStatement("INSERT INTO students(name, email, course, fee) VALUES(?, ?, ?, ?)");
            pst.setString(1, request.getParameter("name"));
            pst.setString(2, request.getParameter("email"));
            pst.setString(3, request.getParameter("course"));
            pst.setDouble(4, Double.parseDouble(request.getParameter("fee")));
            pst.executeUpdate();
            message = "Student added successfully!";
            messageClass = "success";
        } catch (Exception ex) {
            message = "Error adding student: " + ex.getMessage();
            messageClass = "error";
        } finally { try { if (pst != null) pst.close(); if (con != null) con.close(); } catch (Exception e) {} }
    }

    // --- Handle Update action ---
    if ("Update".equals(action)) {
        String updId = request.getParameter("id");
        if (updId != null && !updId.isEmpty()) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                con = DriverManager.getConnection(url, user, pass);
                pst = con.prepareStatement("UPDATE students SET name=?, email=?, course=?, fee=? WHERE id=?");
                pst.setString(1, request.getParameter("name"));
                pst.setString(2, request.getParameter("email"));
                pst.setString(3, request.getParameter("course"));
                pst.setDouble(4, Double.parseDouble(request.getParameter("fee")));
                pst.setInt(5, Integer.parseInt(updId));
                pst.executeUpdate();
                message = "Record updated successfully!";
                messageClass = "success";
            } catch (Exception ex) {
                message = "Error updating record: " + ex.getMessage();
                messageClass = "error";
            } finally { try { if (pst != null) pst.close(); if (con != null) con.close(); } catch (Exception e) {} }
        }
    }
%>

<div class="container">
    <h2>Student Management</h2>
    
    <% if (message != null) { %>
        <p class="message <%= messageClass %>"><%= message %></p>
    <% } %>
    
    <form method="post" action="student_form.jsp">
        <input type="hidden" name="id" value="<%= id %>">
        
        <label>Name:</label>
        <input type="text" name="name" value="<%= name %>">
        
        <label>Email:</label>
        <input type="text" name="email" value="<%= email %>">
        
        <label>Course:</label>
        <input type="text" name="course" value="<%= course %>">
        
        <label>Fee:</label>
        <input type="number" step="0.01" name="fee" value="<%= fee %>">
        
        <div>
            <input type="submit" name="action" value="<%= (id.isEmpty() ? "Add" : "Update") %>">
            <input type="submit" name="action" value="View" formnovalidate>
        </div>
    </form>
</div>

<%
    // Show records when View is clicked or after Add/Update/Delete
    if ("View".equals(action) || "Add".equals(action) || "Update".equals(action) || deleteId != null) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(url, user, pass);
            Statement st = con.createStatement();
            rs = st.executeQuery("SELECT * FROM students");
%>
            <h3 style="text-align:center;">Student Records</h3>
            <table>
                <tr>
                    <th>ID</th><th>Name</th><th>Email</th><th>Course</th><th>Fee</th><th>Action</th>
                </tr>
            <% while (rs.next()) { %>
                <tr>
                    <td><%= rs.getInt("id") %></td>
                    <td><%= rs.getString("name") %></td>
                    <td><%= rs.getString("email") %></td>
                    <td><%= rs.getString("course") %></td>
                    <td><%= rs.getDouble("fee") %></td>
                    <td>
                        <a class="btn btn-update" href="student_form.jsp?editId=<%= rs.getInt("id") %>">Update</a>
                        <a class="btn btn-delete" href="student_form.jsp?deleteId=<%= rs.getInt("id") %>" 
                           onclick="return confirm('Are you sure to delete this record?');">Delete</a>
                    </td>
                </tr>
            <% } %>
            </table>
<%
            rs.close();
            st.close();
        } catch (Exception ex) {
            out.println("<p style='color:red;text-align:center;'>Error: "+ex.getMessage()+"</p>");
        } finally {
            try { if (con != null) con.close(); } catch (Exception e) {}
        }
    }
%>

</body>
</html>
