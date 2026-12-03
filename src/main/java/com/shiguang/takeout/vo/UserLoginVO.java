package com.shiguang.takeout.vo;

public class UserLoginVO {

    private String token;
    private Long id;
    private String phone;
    private String name;
    private Boolean isNewUser;

    public UserLoginVO() {}

    public UserLoginVO(String token, Long id, String phone, String name, Boolean isNewUser) {
        this.token = token;
        this.id = id;
        this.phone = phone;
        this.name = name;
        this.isNewUser = isNewUser;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Boolean getIsNewUser() { return isNewUser; }
    public void setIsNewUser(Boolean isNewUser) { this.isNewUser = isNewUser; }
}
