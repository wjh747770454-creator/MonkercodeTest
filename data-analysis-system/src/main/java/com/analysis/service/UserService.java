package com.analysis.service;

public interface UserService {
    boolean authenticate(String username, String password);
    void initDefaultUser();
}
