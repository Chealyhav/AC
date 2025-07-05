package com.example.demo.dao;

import com.example.demo.model.DobVerificationResult;
import com.example.demo.model.ResponseObjects;
import com.example.demo.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Repository
public class AuthDao {

    @Autowired
    private DataSource dataSource;

    public ResponseObjects<Object> registerUser(User user) {
        try (Connection conn = dataSource.getConnection();
             CallableStatement cs = conn.prepareCall("{call register_user(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}")) {
            
            cs.setString(1, user.getName());
            cs.setString(2, user.getEmail());
            cs.setString(3, user.getPhone());
            // Convert String dob to Date if not null
            java.sql.Date dobDate = null;
            if (user.getDob() != null && !user.getDob().trim().isEmpty()) {
                try {
                    dobDate = java.sql.Date.valueOf(user.getDob());
                } catch (IllegalArgumentException e) {
                    // If date format is invalid, set to null
                    dobDate = null;
                }
            }
            cs.setDate(4, dobDate);
            cs.setString(5, user.getPassword());
            cs.setDate(6, new java.sql.Date(user.getCreatedAt().getTime()));
            cs.setDate(7, new java.sql.Date(user.getUpdatedAt().getTime()));
            cs.setString(8, user.getStatus());
            
            cs.registerOutParameter(9, Types.VARCHAR); // message
            cs.registerOutParameter(10, Types.INTEGER); // code
            cs.registerOutParameter(11, Types.VARCHAR); // status
            cs.registerOutParameter(12, Types.VARCHAR); // request_id
            
            cs.execute();
            
            String message = cs.getString(9);
            int code = cs.getInt(10);
            String status = cs.getString(11);
            String requestId = cs.getString(12);
            
            return new ResponseObjects<>(status, message, requestId, code);
        } catch (SQLException e) {
            return new ResponseObjects<>("ERROR", "Database error: " + e.getMessage(), null, 500);
        }
    }

    public ResponseObjects<Object> loginUser(User user) {
        String sql = "{call login_user(?, ?, ?, ?, ?)}";
        try (Connection conn = dataSource.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            
            cs.setString(1, user.getEmail());
            cs.setString(2, user.getPassword());
            
            cs.registerOutParameter(3, Types.VARCHAR); // message
            cs.registerOutParameter(4, Types.INTEGER); // code
            cs.registerOutParameter(5, Types.VARCHAR); // status
            
            cs.execute();
            
            String message = cs.getString(3);
            int code = cs.getInt(4);
            String status = cs.getString(5);
            
            if (status.equals("SUCCESS")) {
                try (ResultSet rs = cs.getResultSet()) {
                    if (rs.next()) {
                        User loggedInUser = new User();
                        loggedInUser.setId(rs.getInt("id"));
                        loggedInUser.setName(rs.getString("name"));
                        loggedInUser.setEmail(rs.getString("email"));
                        loggedInUser.setPhone(rs.getString("phone"));
                        loggedInUser.setDob(String.valueOf(rs.getDate("dob").toLocalDate()));
                        loggedInUser.setStatus(rs.getString("status"));
                        return new ResponseObjects<>(message, code, status, loggedInUser);
                    }
                }
            }
            
            return new ResponseObjects<>(message, code, status, null);
        } catch (SQLException e) {
            return new ResponseObjects<>("ERROR", "Login failed: " + e.getMessage(), null, 500);
        }
    }

    public ResponseObjects<Object> verifyWebToken(User user) {
        String sql = "{call verify_webtoken(?, ?, ?, ?, ?)}";
        try (Connection conn = dataSource.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            
            cs.setString(1, user.getEmail());
            cs.setString(2, user.getPhone());
            
            cs.registerOutParameter(3, Types.VARCHAR); // message
            cs.registerOutParameter(4, Types.INTEGER); // code
            cs.registerOutParameter(5, Types.VARCHAR); // status
            
            cs.execute();
            
            String message = cs.getString(3);
            int code = cs.getInt(4);
            String status = cs.getString(5);
            
            if (status.equals("SUCCESS")) {
                try (ResultSet rs = cs.getResultSet()) {
                    if (rs.next()) {
                        User verifiedUser = new User();
                        verifiedUser.setId(rs.getInt("id"));
                        verifiedUser.setName(rs.getString("name"));
                        verifiedUser.setEmail(rs.getString("email"));
                        verifiedUser.setPhone(rs.getString("phone"));
                        verifiedUser.setStatus(rs.getString("status"));
                        verifiedUser.setRequestId(rs.getString("request_id"));
                        return new ResponseObjects<>(message, code, status, verifiedUser);
                    }
                }
            }
            
            return new ResponseObjects<>(message, code, status, null);
        } catch (SQLException e) {
            return new ResponseObjects<>("ERROR", "Token verification failed: " + e.getMessage(), null, 500);
        }
    }

    public ResponseObjects<Object> generateAndSendOtp(User user) {
        String sql = "{call generate_and_send_otp(?, ?, ?, ?, ?)}";
        try (Connection conn = dataSource.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            
            cs.setString(1, user.getEmail());
            cs.setString(2, user.getRequestId());
            
            cs.registerOutParameter(3, Types.VARCHAR); // message
            cs.registerOutParameter(4, Types.INTEGER); // code
            cs.registerOutParameter(5, Types.VARCHAR); // status
            
            cs.execute();
            
            String message = cs.getString(3);
            int code = cs.getInt(4);
            String status = cs.getString(5);
            
            return new ResponseObjects<>(message, code, status, null);
        } catch (SQLException e) {
            return new ResponseObjects<>("ERROR", "OTP generation failed: " + e.getMessage(), null, 500);
        }
    }

    public ResponseObjects<Object> verifyOtp(User user) {
        String sql = "{call verify_otp(?, ?, ?, ?, ?)}";
        try (Connection conn = dataSource.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            
            cs.setString(1, user.getRequestId());
            cs.setString(2, user.getOtp());
            
            cs.registerOutParameter(3, Types.VARCHAR); // message
            cs.registerOutParameter(4, Types.INTEGER); // code
            cs.registerOutParameter(5, Types.VARCHAR); // status
            
            cs.execute();
            
            String message = cs.getString(3);
            int code = cs.getInt(4);
            String status = cs.getString(5);
            
            if (status.equals("SUCCESS")) {
                try (ResultSet rs = cs.getResultSet()) {
                    if (rs.next()) {
                        User verifiedUser = new User();
                        verifiedUser.setId(rs.getInt("id"));
                        verifiedUser.setName(rs.getString("name"));
                        verifiedUser.setEmail(rs.getString("email"));
                        verifiedUser.setPhone(rs.getString("phone"));
                        verifiedUser.setStatus(rs.getString("status"));
                        return new ResponseObjects<>(message, code, status, verifiedUser);
                    }
                }
            }
            
            return new ResponseObjects<>(message, code, status, null);
        } catch (SQLException e) {
            return new ResponseObjects<>("ERROR", "OTP verification failed: " + e.getMessage(), null, 500);
        }
    }

    public ResponseObjects<Object> resetPassword(User user) {
        String sql = "{call reset_password(?, ?, ?, ?, ?)}";
        try (Connection conn = dataSource.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            
            cs.setString(1, user.getRequestId());
            cs.setString(2, user.getPassword());
            
            cs.registerOutParameter(3, Types.VARCHAR); // message
            cs.registerOutParameter(4, Types.INTEGER); // code
            cs.registerOutParameter(5, Types.VARCHAR); // status
            
            cs.execute();
            
            String message = cs.getString(3);
            int code = cs.getInt(4);
            String status = cs.getString(5);
            
            return new ResponseObjects<>(message, code, status, null);
        } catch (SQLException e) {
            return new ResponseObjects<>("ERROR", "Password reset failed: " + e.getMessage(), null, 500);
        }
    }

    public ResponseObjects<Object> getProfile(User user) {
        String sql = "{call get_profile(?, ?, ?, ?)}";
        try (Connection conn = dataSource.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            
            cs.setInt(1, user.getId());
            
            cs.registerOutParameter(2, Types.VARCHAR); // message
            cs.registerOutParameter(3, Types.INTEGER); // code
            cs.registerOutParameter(4, Types.VARCHAR); // status
            
            cs.execute();
            
            String message = cs.getString(2);
            int code = cs.getInt(3);
            String status = cs.getString(4);
            
            if (status.equals("SUCCESS")) {
                try (ResultSet rs = cs.getResultSet()) {
                    if (rs.next()) {
                        User profile = new User();
                        profile.setId(rs.getInt("id"));
                        profile.setName(rs.getString("name"));
                        profile.setEmail(rs.getString("email"));
                        profile.setPhone(rs.getString("phone"));
                        profile.setDob(rs.getString("dob"));
                        profile.setStatus(rs.getString("status"));
                        return new ResponseObjects<>(message, code, status, profile);
                    }
                }
            }
            
            return new ResponseObjects<>(message, code, status, null);
        } catch (SQLException e) {
            return new ResponseObjects<>("ERROR", "Failed to get profile: " + e.getMessage(), null, 500);
        }
    }

    public ResponseObjects<Object> updateProfile(User user) {
        String sql = "{call update_profile(?, ?, ?, ?, ?, ?, ?, ?)}";
        try (Connection conn = dataSource.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            
            cs.setInt(1, user.getId());
            cs.setString(2, user.getName());
            cs.setString(3, user.getPhone());
            cs.setDate(4, Date.valueOf(user.getDob()));
            cs.setTimestamp(5, new Timestamp(user.getUpdatedAt().getTime()));
            
            cs.registerOutParameter(6, Types.VARCHAR); // message
            cs.registerOutParameter(7, Types.INTEGER); // code
            cs.registerOutParameter(8, Types.VARCHAR); // status
            
            cs.execute();
            
            String message = cs.getString(6);
            int code = cs.getInt(7);
            String status = cs.getString(8);
            
            return new ResponseObjects<>(message, code, status, null);
        } catch (SQLException e) {
            return new ResponseObjects<>("ERROR", "Profile update failed: " + e.getMessage(), null, 500);
        }
    }

    public ResponseObjects<Object> changePassword(User user) {
        String sql = "{call change_password(?, ?, ?, ?, ?, ?)}";
        try (Connection conn = dataSource.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            
            cs.setInt(1, user.getId());
            cs.setString(2, user.getPassword());
            cs.setString(3, user.getPassword());
            
            cs.registerOutParameter(4, Types.VARCHAR); // message
            cs.registerOutParameter(5, Types.INTEGER); // code
            cs.registerOutParameter(6, Types.VARCHAR); // status
            
            cs.execute();
            
            String message = cs.getString(4);
            int code = cs.getInt(5);
            String status = cs.getString(6);
            
            return new ResponseObjects<>(message, code, status, null);
        } catch (SQLException e) {
            return new ResponseObjects<>("ERROR", "Password change failed: " + e.getMessage(), null, 500);
        }
    }


    /**
     * Verify DOB for registration using improved stored procedure
     * @param user_id User ID as String
     * @param dobString Date of birth as string (YYYY-MM-DD format)
     * @return DobVerificationResult with detailed validation results
     */
    public DobVerificationResult verifyDobForRegistration(int user_id, String dobString) {
        try (Connection conn = dataSource.getConnection();
             CallableStatement stmt = conn.prepareCall("{ call SP_VERIFY_DOB_FOR_REGISTRATION(?, ?, ?, ?, ?) }")) {

            stmt.setInt(1, user_id); // Set user_id as String
            stmt.setDate(2, java.sql.Date.valueOf(dobString)); // Set DOB as Date
            // Register output parameters
            stmt.registerOutParameter(3, Types.INTEGER);    // result_code
            stmt.registerOutParameter(4, Types.VARCHAR);    // result_message
            stmt.registerOutParameter(5, Types.VARCHAR);    // result_status

            // Execute stored procedure
            stmt.execute();

            // Get results
            int resultCode = stmt.getInt(3);
            String resultMessage = stmt.getString(4);
            String resultStatus = stmt.getString(5);

            return new DobVerificationResult(resultCode, resultMessage, resultStatus);

        } catch (SQLException e) {
            return new DobVerificationResult(500, "Database error: " + e.getMessage(), "ERROR");
        }
    }

    /**
     * Verify DOB by user ID using stored procedure
     * @param userId User ID
     * @param dob Date of birth
     * @return ResponseObjects with verification result
     */
    public ResponseObjects<Object> verifyDobByUserId(int userId, LocalDate dob) {
        String sql = "{CALL SP_VERIFY_DOB_BY_USERID(?, ?, ?, ?)}";

        try (Connection conn = dataSource.getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {

            stmt.setInt(1, userId);
            stmt.setDate(2, java.sql.Date.valueOf(dob));
            stmt.registerOutParameter(3, java.sql.Types.INTEGER); // OUT: code
            stmt.registerOutParameter(4, java.sql.Types.VARCHAR); // OUT: message

            stmt.execute();

            int code = stmt.getInt(3);
            String message = stmt.getString(4);

            // Determine status based on code
            String status = (code == 0) ? "SUCCESS" : "ERROR";
            
            // Create verification result object
            DobVerificationResult verificationResult = new DobVerificationResult(code, message, status);
            
            return new ResponseObjects<>(message, code == 0 ? 200 : 400, status, verificationResult);
            
        } catch (SQLException e) {
            return new ResponseObjects<>("Database error: " + e.getMessage(), 500, "ERROR", null);
        }
    }



} 