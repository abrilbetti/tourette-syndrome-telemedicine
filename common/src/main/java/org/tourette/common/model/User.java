package org.tourette.common.model;

public class User {
    final String username; // final because we do not allow users to change their username
    String password;
    final Role role; // we do not allow our users to change roles

    public User(String username, String password, Role role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }
}
