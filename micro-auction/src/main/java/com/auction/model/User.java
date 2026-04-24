package com.auction.model;

public class User {
    private int id;
    private String name;
    private String email;
    private String password;
    private String role;       // "STUDENT" or "ADMIN"
    private String department;

    public User(int id, String name, String email, String password, String role, String department) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
        this.department = department;
    }

    public int getId()           { return id; }
    public String getName()      { return name; }
    public String getEmail()     { return email; }
    public String getPassword()  { return password; }
    public String getRole()      { return role; }
    public String getDepartment(){ return department; }

    public void setName(String name)           { this.name = name; }
    public void setEmail(String email)         { this.email = email; }
    public void setDepartment(String dept)     { this.department = dept; }

    @Override public String toString() { return name + " (" + email + ")"; }
}
