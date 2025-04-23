<%@ page import="java.text.SimpleDateFormat" %>
<%@ page import="java.util.Date" %><%--&lt;%&ndash;--%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<html>
<head>
    <title>Title</title>
</head>
<body>
<%--jsp syntax all--%>
<h1>${user}</h1>
<%--java code--%>
<%--<p>date time <% out.print(new java.util.Date()); %> </p>--%>

<%--&lt;%&ndash;java code varibale&ndash;%&gt;--%>
<%--<% int count = 10; System.out.println(count); %>--%>
<%--&lt;%&ndash;java code condition&ndash;%&gt;--%>
<%--<% if (count > 5) { %>--%>
<%--    <p>Count is greater than 5</p>--%>
<%--<% } else { %>--%>
<%--    <p>Count is less than or equal to 5</p>--%>
<%--<% } %>--%>
<%--&lt;%&ndash;java code loop&ndash;%&gt;--%>
<%--<% for (int i = 0; i < 10; i++) { %>--%>
<%--    <p>Iteration: ${i}</p>--%>
<%--<% } %>--%>
<%--&lt;%&ndash;java code function&ndash;%&gt;--%>
<%--<%!--%>
<%--    public String formatDate(Date date) {--%>
<%--        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");--%>
<%--        return sdf.format(date);--%>
<%--    }--%>
<%--%>--%>
<%----%>



</body>
<%-- get id  pass from controller  and  make varibbale  and  return  to javacript--%>
    <script>
        document.addEventListener("DOMContentLoaded", function () {
            //get id from controller and pass to javacript by using ${id} or ${param.id} = object and property
            var id = "${id}";
            console.log("ID from JSP: " + id);
        });
    </script>
</html>

