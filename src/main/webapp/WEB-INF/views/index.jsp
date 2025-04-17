<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>User Management</title>
    <link href="/resources/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
<div class="container mt-4">
    <h1>User Management</h1>

    <div class="toast position-fixed top-0 end-0 m-3" role="alert" aria-live="assertive" aria-atomic="true" id="testToast">
        <div class="toast-header text-bg-primary">

            <strong class="me-auto">User Management</strong>
            <button type="button" class="btn-close btn-danger" data-bs-dismiss="toast" aria-label="Close"></button>
        </div>
        <div class="toast-body">
            <span class="fw-bold" id="messageText"></span>
        </div>
    </div>
	
	


    <button type="button" class="btn btn-primary mb-3" data-bs-toggle="modal" data-bs-target="#userModal">
        Add New User
    </button>

    <table id="usersTable" class="table table-striped table-bordered">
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
        <tbody id="usersTableBody">
        </tbody>
    </table>
</div>

<div class="modal fade" id="userModal" tabindex="-1">


    <div class="modal-dialog">
        <div class="modal-content">
            <div class="modal-header">
                <h5 class="modal-title">${empty user.id ? 'Create New User' : 'Update User'}</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
            </div>
            <div class="modal-body">
                <form id="userForm">
                    <div class="row">
                        <input type="hidden" id="userId">
                        <div class="mb-3 col-12 col-md-6">
                            <label for="name" class="form-label">Name</label>
                            <input type="text" class="form-control" id="name" required>
                            <span class="text-danger" id="nameError"></span>
                        </div>
                        <div class="mb-3 col-12 col-md-6">
                            <label for="dob" class="form-label">Date of Birth</label>
                            <input type="date" class="form-control" id="dob" required>
                            <span class="text-danger" id="dobError"></span>
                        </div>
                        <div class="mb-3 col-12 col-md-6">
                            <label for="age" class="form-label">Age</label>
                            <input type="number" class="form-control" id="age" required>
                            <span class="text-danger" id="ageError"></span>
                        </div>
                        <div class="mb-3 col-12 col-md-6">
                            <label for="phone" class="form-label">Phone Number</label>
                            <input type="tel" class="form-control" id="phone" required>
                            <span class="text-danger" id="phoneError"></span>
                        </div>
                        <div class="mb-3 col-12 col-md-6">
                            <label for="address" class="form-label">Address</label>
                            <textarea class="form-control"  placeholder="" id="address" required></textarea>
                            <span class="text-danger" id="addressError"></span>
                        </div>
                    </div>

                </form>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Close</button>
                <button type="button" class="btn btn-primary" id="saveUser">${empty user.id ? 'Create' : 'Update'}</button>
            </div>
        </div>
    </div>
</div>
<script src="/resources/js/jquery.min.js"></script>
<script src="/resources/js/bootstrap.bundle.min.js"></script>
<script>
    $(document).ready(function() {

        loadUsers();
        var userid = 0;
        function showMessage(message, status) {
            const messageArea = $('#messageArea');
            const messageText = $('#messageText');

            messageArea.removeClass('alert-success alert-danger alert-warning');
            messageText.text(message);

            switch(status) {
                case 'SUCCESS':
                    messageArea.addClass('alert-success');
                    break;
                case 'ERROR':
                    messageArea.addClass('alert-danger');
                    break;
                case 'FAIL':
                    messageArea.addClass('alert-warning');
                    break;
            }

            messageArea.show();
            setTimeout(hideMessage, 5000);
        }

        function hideMessage() {
            $('#messageArea').hide();
        }
        function loadUsers() {
            $.ajax({
                url: '/users/data',
                method: 'GET',
                contentType: 'application/json',
                dataType: 'json',
                success: function(result) {
                    console.log(result);
                    console.log("data is:"+ result.object[0].name);
                    $.each(result.object, function (index, item) {
                        $("#usersTableBody").append(
                            "<tr><td>" +
                            item.id +
                            "</td><td>" +
                            item.name +
                            "</td><td>" +
                            item.dob +
                            "</td><td>" +
                            item.age +
                            "</td><td>" +
                            item.phone +
                            "</td><td>" +
                            item.address +
                            "</td><td><button class='btn btn-primary' onclick='editUser(" +
                            item.id +
                            ")'>Edit</button>" +

                            "</td><td><button class='btn btn-danger' onclick='deleteUser(" +
                            item.id +
                            ")'>Delete</button></td></tr>"
                        );
                       //  const $row = $('<tr>');
                       //
                       //  const $idCell = $('<td>').text(item.id); // ID column
                       //  const $nameCell = $('<td>').text(item.name); // Name column
                       //  const $ageCell = $('<td>').text(item.age); // Age column
                       //  const $phoneCell = $('<td>').text(item.phone); // Phone column
                       //  const $addressCell = $('<td>').text(item.address); // Address column
                       //  const $editCell = $('<td>').html(
                       //      //not work
                       //      `<button class="btn btn-primary" onclick="editUser()" >Edit</button>`
                       //  );
                       //  const $deleteCell = $('<td>').html(
                       //      `<button class="btn btn-danger" onclick="deleteUser(1)">Delete</button>`
                       //  );
                       //
                       // $row.append($idCell, $nameCell, $ageCell, $phoneCell, $addressCell, $editCell, $deleteCell);
                       // $('#usersTableBody').append($row);
                    });
                },
                error: function(xhr) {
                    const result = xhr.responseJSON;
                    showMessage(result.message || 'Failed to load users!', result.status || 'ERROR');
                }
            });
        }

     editUser = (id) => {
            this.userid = id;
            $.ajax({
                url: '/users/' + id,
                method: 'GET',
                success: function(re) {
                    const user = re.object;
                    $('#userId').val(user.id);
                    $('#name').val(user.name);
                    $('#dob').val(user.dob);
                    $('#age').val(user.age);
                    $('#phone').val(user.phone);
                    $('#address').val(user.address);
                    $('#userModal').modal('show');
                    loadUsers();
                    //read data table
                    $('#usersTableBody').empty();
                },
                error: function(xhr) {
                    const result = xhr.responseJSON;
                    showMessage(result.message || 'Failed to load user!', result.status || 'ERROR');

                }
            });
        };
        $('#saveUser').click(function() {
            const user = {
                id: $('#userId').val(),
                name: $('#name').val(),
                dob: $('#dob').val(),
                age: parseInt($('#age').val()),
                phone: $('#phone').val(),
                address: $('#address').val()
            };

            console.log("check user id",user.id);
            //support for english
            const regex = /^[a-zA-Z\s]+$/;
            if (!regex.test(user.name)) {
                const message = $('#nameError');
                message.text('Name must be in English!');
                return;
            } else if (user.name.replace(/\s/g, '').length === 0  ) {
                const message = $('#nameError');
                message.text('Name cannot be empty!');
                return;
            }
            //age validation
            if (user.age <= 0 ) {
                const message = $('#ageError');
                message.text('Age must be greater than 0!');
                return;
            } else if (user.age > 200) {
                const message = $('#ageError');
                message.text('Age must be less than 200!');
                return;
            }
            //dob validation
            if (user.dob === Date.now()){
                const message = $('#dobError');
                message.text('Date of Birth cannot be in the future!');
                return;
            }
            //phone validation
            if (user.phone.length < 10) {
                const message = $('#phoneError');
                message.text('Phone Number cannot be less than 10 digits!');
                return;
            } else if (user.phone.substring(0, 1) !== '0') {
                const message = $('#phoneError');
                message.text('Phone Number must start with 0!');
                return;
            }

            //address validation
            if (user.address.replace(/\s/g, '').length === 0) {
                const message = $('#addressError');
                message.text('Address cannot be empty!');
                return;
            }

            const url =  user.id ? '/users/' + user.id : '/users';
            const method = user.id ? 'PUT' : 'POST';

            $.ajax({
                url: url,
                method: method,
                contentType: 'application/json',
                data: JSON.stringify(user),
                success: function(result) {
                    $('#userModal').modal('hide');

                    $('#userId').val('');
                    //toast
                    const toast = new bootstrap.Toast($('#testToast'));
                    toast.show();
					
                    $('#messageText').text(result.message ||  user.id ? 'User updated successfully!': "User saved successfully!");
                    loadUsers();
                    //read data table
                    $('#usersTableBody').empty();
                    $('#userForm')[0].reset();
                },
                error: function(xhr) {
                    const toast = new bootstrap.Toast($('#testToast'));
                    toast.show();
                    const result = xhr.responseJSON;
                    showMessage(result.message || 'Failed to save user!');
                }
            });
        });

            deleteUser = (id) => {

                if (confirm('Are you sure you want to delete this user?' + id)) {
                    $.ajax({
                        url: '/users/' + id,
                        method: 'DELETE',
                        success: function(result) {
                            loadUsers();
                            //read data table
                            $('#usersTableBody').empty();
                            showMessage(result.message || 'User deleted successfully!', result.status || 'SUCCESS');

                        },
                        error: function(xhr) {
                            const result = xhr.responseJSON;
                            showMessage(result.message || 'Failed to delete user!', result.status || 'ERROR');
                        }
                    });
                }
            }

        $('#userModal').on('hidden.bs.modal', function() {
            $('#userForm')[0].reset();
            $('#userId').val('');
        });
    });
</script>
</body>
</html>

