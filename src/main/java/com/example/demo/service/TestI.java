package com.example.demo.service;


import com.example.demo.model.User;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public interface TestI {

    public List<User> getAllUsers();

    public User getUserById(int id);

    public User saveUser(User user);

    public User updateUser(User user);

    public void deleteUser(int id);

}
