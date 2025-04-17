package com.example.demo.service;

import com.example.demo.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class Test implements TestI {

  final test2 test = new test2();
  @Autowired
  private UserService userService;
  private test2 test2;
    @Override
    public List<User> getAllUsers() {

      var users = userService.getAllUsers();

        return users;
    }

  @Override
  public User getUserById(int id) {
    return null;
  }

  @Override
  public User saveUser(User user) {
    return null;
  }

  @Override
  public User updateUser(User user) {
    return null;
  }

  @Override
  public void deleteUser(int id) {

  }
}
