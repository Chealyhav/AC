//package com.example.test.controller;
//
//import com.example.test.model.ResultMessage;
//import com.example.test.service.UserService;
//import com.example.test.model.ResponseObject;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Controller;
//import org.springframework.web.bind.annotation.*;
//
//@Controller
//public class UserController {
//
//    @Autowired
//    private UserService userService;
//
//    @PostMapping("/register")
//    @ResponseBody
//    public ResponseObject<String> register(@RequestParam String email, @RequestParam("resendOtpTimeStr") String resendOtpTimeStr ) {
//        try {
//            ResponseObject<String> serviceResponse = userService.registerUser(email, resendOtpTimeStr);
//            return serviceResponse;
//        } catch (Exception e) {
//            return new ResponseObject<>(null, new ResultMessage(e.getMessage(), "500", "ERROR"));
//        }
//    }
//
//    @PostMapping("/verify")
//    @ResponseBody
//    public ResponseObject<String> verifyOtp(@RequestParam String requestId, @RequestParam String otp) {
//        return userService.verifyOtp(requestId, otp);
//    }
//
//    @GetMapping("/register")
//    public String showRegisterPage() {
//        return "register";
//    }
//}