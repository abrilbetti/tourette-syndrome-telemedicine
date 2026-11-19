package org.tourette.common.model;

import org.tourette.common.model.enums.Role;

public class User {
    final int userID;
    final String username; // final because we do not allow users to change their username
    String password;
    final Role role; // we do not allow our users to change roles


    public User(int userID, String username, String password, Role role) {
        this.userID = userID;
        this.username = username;
        this.password = password;
        this.role = role;
    }
/*
    public User1(String username, String password, Role role) {
        // TODO CHANGE THE USER ID LINE BELOW!!!!
        this.userID = -1;
        this.username = username;
        this.password = password;
        this.role = role;
    }

 */

    // Getters
    public int getUserID() {
        return userID;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public Role getRole() {
        return role;
    }

    // Setters
    public void setPassword(String password) {
        this.password = password;
    }
}
