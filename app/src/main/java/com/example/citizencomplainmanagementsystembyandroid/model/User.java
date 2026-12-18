package com.example.citizencomplainmanagementsystembyandroid.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class User {
    @SerializedName("user_id")
    private String userId;

    @SerializedName("full_name")
    private String fullName;

    @SerializedName("email")
    private String email;

    @SerializedName("phone")
    private String phone;

    @SerializedName("account_status")
    private String accountStatus;

    @SerializedName("roles")
    private List<Object> roles;

    @SerializedName("roleNames")
    private List<String> roleNames;

    public User() {}

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAccountStatus() { return accountStatus; }
    public void setAccountStatus(String accountStatus) { this.accountStatus = accountStatus; }

    public List<Object> getRoles() { return roles; }
    public void setRoles(List<Object> roles) { this.roles = roles; }

    public List<String> getRoleNames() { return roleNames; }
    public void setRoleNames(List<String> roleNames) { this.roleNames = roleNames; }

    public boolean isCitizen() {
        if (roles != null) {
            for (Object r : roles) {
                if ("Citizen".equalsIgnoreCase(String.valueOf(r))) return true;
                if (r.toString().contains("Citizen")) return true;
            }
        }
        if (roleNames != null) return roleNames.contains("Citizen");
        return true;
    }

    public boolean isStaffOrAdmin() {
        if (roles != null) {
            for (Object r : roles) {
                String str = String.valueOf(r);
                if (str.contains("Official") || str.contains("Officer") || str.contains("Manager") || str.contains("Admin")) return true;
            }
        }
        if (roleNames != null) {
            return roleNames.contains("Department Official") ||
                   roleNames.contains("Case Officer") ||
                   roleNames.contains("System Administrator") ||
                   roleNames.contains("Manager");
        }
        return false;
    }
}
