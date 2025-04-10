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
        
        <!-- Message Display Area -->
        <div id="messageArea" class="alert" style="display: none;">
            <span id="messageText"></span>
            <button type="button" class="btn-close" onclick="hideMessage()"></button>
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
                <c:forEach items="${users}" var="user">
                    <tr>
                        <td>${user.id}</td>
                        <td>${user.name}</td>
                        <td>${user.dob}</td>
                        <td>${user.age}</td>
                        <td>${user.phone}</td>
                        <td>${user.address}</td>
                        <td>
                            <button type="button" class="btn btn-primary" data-bs-toggle="modal" data-bs-target="#userModal" id="editUser" data-user-id="${user.id}">Edit</button>
                            <button type="button" class="btn btn-danger" data-user-id="${user.id}" id="deleteUser">Delete</button>
                        </td>
                    </tr>
                </c:forEach>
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
                        <input type="hidden" id="userId">
                        <div class="mb-3">
                            <label for="name" class="form-label">Name</label>
                            <input type="text" class="form-control" id="name" required>
                            <span class="text-danger" id="nameError"></span>
                        </div>
                        <div class="mb-3">
                            <label for="dob" class="form-label">Date of Birth</label>
                            <input type="date" class="form-control" id="dob" required>
                            <span class="text-danger" id="dobError"></span>
                        </div>
                        <div class="mb-3">
                            <label for="age" class="form-label">Age</label>
                            <input type="number" class="form-control" id="age" required>
                        </div>
                        <div class="mb-3">
                            <label for="phone" class="form-label">Phone Number</label>
                            <input type="tel" class="form-control" id="phone" required>
                        </div>
                        <div class="mb-3">
                            <label for="address" class="form-label">Address</label>
                            <input type="text" class="form-control" id="address" required>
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
            const usersData = [];
            loadUsers();

            //validate
            const nameError = $('#nameError');;
            const dobError = $('#dobError');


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
                    url: '/users',
                    method: 'GET',
                    success: function(data) {
                        usersData.length = 0;
                        usersData.push(...data);
                    },
                    error: function(xhr) {
                        const result = xhr.responseJSON;
                        showMessage(result.message || 'Failed to load users!', result.status || 'ERROR');
                    }
                });
            }

            $('#saveUser').click(function() {
                const user = {
                    id: $('#userId').val(),
                    name: $('#name').val(),
                    dob: $('#dob').val(),
                    age: parseInt($('#age').val()),
                    phone: $('#phone').val(),
                    address: $('#address').val()
                };
                if (user.name.replace(/\s/g, '').length === 0) {
                    const message = $('#nameError');
                    message.text('Name cannot be empty!');
                    return;
                }
                if (user.dob === '' || user.dob === Date.now()){
                    const message = $('#dobError');
                    message.text('Date of Birth cannot be empty!');
                    return;
                }

                const url = user.id ? '/users/' + user.id : '/users';
                const method = user.id ? 'PUT' : 'POST';

                $.ajax({
                    url: url,
                    method: method,
                    contentType: 'application/json',
                    data: JSON.stringify(user),
                    success: function(result) {
                        $('#userModal').modal('hide');
                        loadUsers();
                        showMessage(result.message || 'User saved successfully!', result.status || 'SUCCESS');


                    },
                    error: function(xhr) {
                        const result = xhr.responseJSON;
                        showMessage(result.message || 'Failed to save user!', result.status || 'ERROR');
                    }
                });
            });

            $('#editUser').click(function() {
                const id = $(this).data('user-id');
                $.ajax({
                    url: '/users/' + id,
                    method: 'GET',
                    success: function(user) {
                        $('#userId').val(user.id);
                        $('#name').val(user.name);
                        $('#dob').val(user.dob);
                        $('#age').val(user.age);
                        $('#phone').val(user.phone);
                        $('#address').val(user.address);
                        $('#userModal').modal('show');
                    },
                    error: function(xhr) {
                        const result = xhr.responseJSON;
                        showMessage(result.message || 'Failed to load user!', result.status || 'ERROR');
                    }
                });
            });

            $('#deleteUser').click(function() {
                const id = $(this).data('user-id');
                if (confirm('Are you sure you want to delete this user?')) {
                    $.ajax({
                        url: '/users/' + id,
                        method: 'DELETE',
                        success: function(result) {
                            loadUsers();
                            showMessage(result.message || 'User deleted successfully!', result.status || 'SUCCESS');
                        },
                        error: function(xhr) {
                            const result = xhr.responseJSON;
                            showMessage(result.message || 'Failed to delete user!', result.status || 'ERROR');
                        }
                    });
                }
            });

            $('#userModal').on('hidden.bs.modal', function() {
                $('#userForm')[0].reset();
                $('#userId').val('');
            });
        });
    </script>
</body>
</html> 