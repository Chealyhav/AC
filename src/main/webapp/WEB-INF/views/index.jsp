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
    <button type="button" class="btn btn-primary mb-4" id="addUserButton">Add New User</button>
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
        <tbody id="usersTableBody"></tbody>
    </table>
</div>
<div class="modal fade" id="userModal" tabindex="-1">
    <div class="modal-dialog">
        <div class="modal-content">
            <div class="modal-header">
                <h5 class="modal-title" id="title"></h5>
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
                        <span class="text-danger" id="ageError"></span>
                    </div>
                    <div class="mb-3">
                        <label for="phone" class="form-label">Phone Number</label>
                        <input type="tel" class="form-control" id="phone" required>
                        <span class="text-danger" id="phoneError"></span>
                    </div>
                    <div class="mb-3">
                        <label for="address" class="form-label">Address</label>
                        <textarea class="form-control" id="address" required></textarea>
                        <span class="text-danger" id="addressError"></span>
                    </div>
                </form>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Close</button>
                <button type="button" class="btn btn-primary" id="saveUser" >Save</button>
            </div>
        </div>
    </div>
</div>

<script src="/resources/js/jquery.min.js"></script>
<script src="/resources/js/bootstrap.bundle.min.js"></script>
<script>
    $(document).ready(function () {
        loadUsers();

        $('#addUserButton').click(function () {
            resetModal();
            $('#title').text('Add New User');
            $('#saveUser').text('Save');
            $('#userModal').modal('show');
        });

        function loadUsers() {
            $('#usersTableBody').empty();
            $.ajax({
                url: '/users/data',
                method: 'GET',
                contentType: 'application/json',
                dataType: 'json',
                success: function (result) {
                    $.each(result.object, function (_, item) {
                        const id = parseInt(item.id);
                        if (isNaN(id)) {
                            console.error('Invalid ID found in dataset:', item.id);
                            return; 
                        }
                        const $row = $('<tr>');
                        $row.append(
                            $('<td>').text(id),
                            $('<td>').text(item.name),
                            $('<td>').text(item.dob),
                            $('<td>').text(item.age),
                            $('<td>').text(item.phone),
                            $('<td>').text(item.address),
                            $('<td>').append(
                                $('<button>').addClass('btn btn-sm btn-primary me-2').text('Edit').click(() => editUser(id)),
                                $('<button>').addClass('btn btn-sm btn-danger').text('Delete').click(() => deleteUser(id))
                            )
                            //
                        );
                        $('#usersTableBody').append($row);

                    });

                },
                error: function (e) {
                    showToast(e.responseJSON?.message || 'Failed to load users!', 'ERROR');
                }
            });
        }

        function editUser(id) {
            //link to new page
            <%--window.location=`/users/${id}`;--%>
            resetModal();
            $('#title').text('Update User');
            $('#saveUser').text('Update');
            $.ajax({
                url: `/users/` + id,
                method: 'GET',
                success: function (res) {
                    const user = res.object;
                    $('#userId').val(user.id);
                    $('#name').val(user.name);
                    $('#dob').val(user.dob);
                    $('#age').val(user.age);
                    $('#phone').val(user.phone);
                    $('#address').val(user.address);
                    $('#userModal').modal('show');

                },
                error: function (e) {
                    showToast(e.responseJSON?.message || 'Failed to load user!', 'ERROR');
                }
            });
        }
        function deleteUser(id) {
            if (confirm('Are you sure you want to delete this user?')) {
                $.ajax({
                    url: `/users/` + id ,
                    method: 'DELETE',
                    success: function (res) {
                        console.log(res);
                        showToast(res.message );
                        loadUsers();
                    },
                    error: function (e) {
                        showToast(e.responseJSON?.message || 'Failed to delete user!', 'ERROR');
                    }
                });
            }
        }

        $('#saveUser').click(function () {
            const user = {
                id: $('#userId').val(),
                name: $('#name').val().trim(),
                dob: $('#dob').val(),
                age: parseInt($('#age').val()),
                phone: $('#phone').val().trim(),
                address: $('#address').val().trim()
            };
            $('.text-danger').text('');
			if (!user.name) {
                $('#nameError').text('Name cannot be empty!');
                return;
            }
			if (!/^[a-zA-Z\s]+$/.test(user.name)) {
			    $('#nameError').text('Name must be in English!');
			    return;
			}
			if (!user.dob || new Date(user.dob) > new Date()) {
			     $('#dobError').text('Date of Birth cannot be in the future!');
			     return;
            }
            //check format
            if (!/^\d{4}-\d{2}-\d{2}$/.test(user.dob)) {
                $('#dobError').text('Date of Birth must be in YYYY-MM-DD format!');
                return;
            }
            if (!user.age || user.age <= 0 || user.age > 120) {
                $('#ageError').text('Age must be between 1 and 120!');
                return;
            }
            
            if (user.phone[0] !== '0' || !/^[0-9]+$/.test(user.phone) ) {
                $('#phoneError').text('Phone Number must be at least 10 digits and start with 0!');
                return;
            }
            if (!user.address) {
                $('#addressError').text('Address cannot be empty!');
                return;
            }

            const url = user.id ? `/users/` + user.id  : '/users';
            const method = user.id ? 'PUT' : 'POST';

            $.ajax({
                url: url,
                method: method,
                contentType: 'application/json',
                data: JSON.stringify(user),
                success: function (res) {
                    console.log(res);
                    $('#userModal').modal('hide');
                    resetModal();
                    showToast(res.message || (user.id ? 'User updated successfully!' : 'User saved successfully!'));
                    loadUsers();
                },
                error: function (e) {
                    console.error(e);
                    const errorMessage = e.responseJSON?.message;
                    showToast(errorMessage);
                }
            });
        });


        function resetModal() {
            $('#userForm')[0].reset();
            $('#userId').val('');
            $('.text-danger').text('');
        }

        function showToast(message, status) {
            $('#messageText').text(message);
            const toast = new bootstrap.Toast($('#testToast'));
            toast.show();
        }
    });
</script>
</body>
</html>