<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Test 1</title>
    <link href="<c:url value='/resources/css/bootstrap.min.css'/>" rel="stylesheet">
    <link rel="stylesheet" href="<c:url value='/resources/js/jquery-ui.css' />">
    <link rel="stylesheet" href="<c:url value='/resources/css/red.css' />">
    <script src="<c:url value='/resources/js/jquery.min.js' />"></script>
    <script src="<c:url value='/resources/js/jquery-ui.min.js' />"></script>
    <script src="<c:url value='/resources/js/bootstrap.bundle.min.js' />"></script>
</head>
<body>
<div class="container mt-5">
    <a href="<c:url value='/users'/>">Home</a>
	<div class="d-flex justify-bettween pa-4"><button id="add" class="btn btn-primary">
		
    <a href="/add" id="">Add User</a>
	</button> <h1>User List</h1></div>   
	
	<table class="table table-bordered">
        <thead>
            <tr>
                <th>ID</th>
                <th>Name</th>
			   <th>Date of Birth</th>
				<th>Age</th>
				<th>Phone Number</th>
			    <th>Address</th>
                <th>Actions</th>
            </tr>
        </thead>
        <tbody>
            <c:forEach var="user" items="${userList}">
                <tr>
                    <td>${user.id}</td>
                    <td>${user.name}</td>
					 <td>${user.dob}</td>
					 <td>${user.age}</td>
					 <td>${user.phone}</td>
	                 <td>${user.address}</td>
                    <td><a href="edit?id=${user.id}" id="edit">Edit</a> <br/> 
						<a href="delete?id=${user.id}"  id="delete" >Delete</a>
					</td>
					
                </tr>
            </c:forEach>
        </tbody>
		    </table>
			<button id="showAlertBtn" class="btn btn-primary">Show Alert</button>
</div>
    <script src="/resources/js/jquery.min.js"></script>
	
	    <script src="/resources/js/jquery-ui.js"></script>
		
    <script src="/resources/js/jquery-ui.min.js"></script>
     <script src="/resources/js/bootstrap.min.js"></script>
	 <script src="https://cdnjs.cloudflare.com/ajax/libs/jqueryui/1.12.1/jquery-ui.min.js"></script>
    <script src="<c:url value='/resources/js/bootstrap.bundle.min.js' />"></script>
<script>
	
    $(document).ready(function () {
        $("#showAlertBtn").click(function () {
			const date = $("#datepicker").hide();
            alert("Button clicked!");
			
        });
		
		 $("#add").click(function () {
            alert("Add user button clicked!");
        });
		
		$("#edit").click(function () {
            alert("Edit button clicked!");
        });

		$("#delete").click(function () {
            alert("Delete button clicked!");
        });
		
		
		
		
		
    });
	



	</script>
</body>
</html>
