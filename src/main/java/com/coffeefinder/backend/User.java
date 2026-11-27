package com.coffeefinder.backend;

import com.fasterxml.jackson.annotation.JsonProperty; // <--- Import changed
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class User {

    @Id
    public String email;
    public String name;

    // Change from @JsonIgnore to @JsonProperty(access = WRITE_ONLY)
    // This allows the browser to send the password TO Java, 
    // but prevents Java from sending the hash BACK to the browser.
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    public String password;

    public String role = "CUSTOMER";

    public User() {}

    public User(String name, String email, String password, String role) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }
}