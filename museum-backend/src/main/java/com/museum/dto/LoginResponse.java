package com.museum.dto;

public class LoginResponse {
    private String token;
    private String role;
    private String realName;
    private String staffId;

    public LoginResponse() {}

    public LoginResponse(String token, String role, String realName, String staffId) {
        this.token = token;
        this.role = role;
        this.realName = realName;
        this.staffId = staffId;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }
    public String getStaffId() { return staffId; }
    public void setStaffId(String staffId) { this.staffId = staffId; }
}
