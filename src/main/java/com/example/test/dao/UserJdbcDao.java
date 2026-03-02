//package com.example.test.dao;
//
//import com.example.test.model.User;
//import com.example.test.model.ResponseObject;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.jdbc.core.JdbcTemplate;
//import org.springframework.stereotype.Repository;
//
//@Repository
//public class UserJdbcDao {
//
//    @Autowired
//    private JdbcTemplate jdbcTemplate;
//
//    public ResponseObject<String> save(String email, String requestId, String otp) {
//        ResponseObject<String> response = new ResponseObject<>();
//        String sql = "INSERT INTO users (request_id, email) VALUES (?, ?)";
//        try {
//            jdbcTemplate.update(sql, requestId, email);
//            response.setData(requestId);
//            response.setMessage("User saved successfully");
//            response.setStatus("SUCCESS");
//        } catch (Exception e) {
//            response.setData(null);
//            response.setMessage("Error saving user: " + e.getMessage());
//            response.setStatus("ERROR");
//        }
//        return response;
//    }
//
//    public User findByRequestId(String requestId) {
//        String sql = "SELECT * FROM users WHERE request_id = ?";
//        try {
//            return jdbcTemplate.queryForObject(sql, new Object[]{requestId}, (rs, rowNum) -> {
//                User user = new User();
//                user.setRequestId(rs.getString("request_id"));
//                user.setEmail(rs.getString("email"));
//                user.setOtp(rs.getString("otp"));
//                return user;
//            });
//        } catch (Exception e) {
//            return null; // or handle the exception as needed
//        }
//    }
//}