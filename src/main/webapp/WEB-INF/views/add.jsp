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
	
	<h1>Create User</h1>
	<form action = "main.jsp" method = "POST">
		
		<div class="mb-3">
          <label for="name" class="form-label">Name</label>
          <input type="text" class="form-control" id="name" aria-describedby="nameHelp">
		   <span >${errorMessage}</span>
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
		
		//validation form
		
		
		const dobInput = $('#dob');
		const ageInput = $('#age');
		const phoneInput = $('#phone');
		const addressInput = $('#address');
		const nameInput = $('#name');
		
	
		var error = false;
		var errorMessage = '';
		
		//name validation
		nameInput.on('input', function () {
            const name = nameInput.val();
            if (name === '') {
                alert('Please enter your name');
			  this.error = true;
			  this.errorMessage = 'Please enter your name';
            } else if (name.length < 3) {
                alert('Name must be at least 3 characters long');
            } else if (name.length > 50) {
                alert('Name must be less than 50 characters long');
            } else if (name.length < 3) {
                alert('Name must be at least 3 characters long');
            } else if (name.length > 50) {
                alert('Name must be less than 50 characters long');
            } else if (!/^[a-zA-Z\s]+$/.test(name)) {
                alert('Name can only contain letters and spaces');
            }
        });
		
		//date of birth validation
		dobInput.on('input', function () {
            const dob = dobInput.val();
            const regex = /^\d{4}-\d{2}-\d{2}$/;
            if (!regex.test(dob)) {
                alert('Please enter a valid date of birth in the format YYYY-MM-DD');
            }
        });
		
		//submit button
		$('form').on('submit', function (event) {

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
				  
			$.ajax({
				
				type: 'POST',
				url: 'HomeController',
				contentType: 'application/json',
				data: {
                    name: nameInput.val(),
                    dob: dobInput.val(),
                    age: ageInput.val(),
                    phone: phoneInput.val(),
                    address: addressInput.val()
                },
				dataType: 'json',
				success: function (response) {
					alert('Data submitted successfully!');
					window.location.href = 'index.jsp';
                },
				error: function (error) {
					
					alert('Error submitting data!');
                }
            });

			});
	
		
    });
	
	</script>
</body>
</html>
