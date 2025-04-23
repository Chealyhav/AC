<%--
  Created by IntelliJ IDEA.
  User: Hav
  Date: 4/22/2025
  Time: 9:47 上午
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>Title</title>
</head>
<body>
<%--deatil all jsp syntax--%>
<%--<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>--%>
<%--<%@ page import="java.util.*" %>--%>
<%--<%@ page import="java.text.*" %>--%>
<%--<%@ page import="java.io.*" %>--%>
<%--<%@ page import="java.sql.*" %>--%>
<%--<%@ page import="java.util.regex.*" %>--%>
<%--<%@ page import="java.util.Date" %>--%>
<%--<%@ page import="java.util.Calendar" %>--%>
<%--<%@ page import="java.util.Locale" %>--%>
<%--<%@ page import="java.util.TimeZone" %>--%>
<h1>${id}</h1>
<p></p>
<%! int count = 0; %>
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
