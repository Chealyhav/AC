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
	
	<h1>Update User</h1>

	<form action = "main.jsp" method = "POST">
		
		<div class="mb-3">
          <label for="name" class="form-label">Name</label>
          <input type="text" class="form-control" id="name" aria-describedby="nameHelp">
		 </div>
		 <div class="mb-3">
		     <label for="dob" class="form-label"> Date of Birth</label>
		     <input type="text" class="form-control" id="dob" aria-describedby="dobHelp">
		   </div>
		 <div class="mb-3">
		       <label for="age" class="form-label">Age</label>
		       <input type="text" class="form-control" id="age" aria-describedby="dobHelp">
		     </div>
	  <div class="mb-3">
	    <label for="address" class="form-label">Address</label>
	    <input type="text" class="form-control" id="address" aria-describedby="addressHelp">
	  </div>
	  <div class="mb-3">
	        <label for="phone" class="form-label">Phone Number</label>
	        <input type="text" class="form-control" id="phone" aria-describedby="phoneHelp">
	      </div>


	  <button type="submit" class="btn btn-primary">Submit</button>
	</form>
	
</div>
    <script src="/resources/js/jquery.min.js"></script>
	 <script src="/resources/js/jquery-ui.js"></script>
     <script src="/resources/js/jquery-ui.min.js"></script>
     <script src="/resources/js/bootstrap.min.js"></script>
	 <script src="https://cdnjs.cloudflare.com/ajax/libs/jqueryui/1.12.1/jquery-ui.min.js"></script>
    <script src="<c:url value='/resources/js/bootstrap.bundle.min.js' />"></script>
<script>
	
    $(document).ready(function () {
		const dobInput = $('#dob');
		const ageInput = $('#age');
		const phoneInput = $('#phone');
		const addressInput = $('#address');
		const nameInput = $('#name');
		
		//submit button
		$('form').on('submit', function (event) {
			event.preventDefault(); 
			const name = nameInput.val();
			const dob = dobInput.val();
			const age = ageInput.val();
			const phone = phoneInput.val();
			const address = addressInput.val();
			
			alert('Name: ' + name + '\n' + 
                  'Date of Birth: ' + dob + '\n' +
                  'Age: ' + age + '\n' +
                  'Phone: ' + phone + '\n' +
                  'Address: ' + address);
			});
				
    });
	
	</script>
</body>
</html>
