package com.pmds2.oneonone.dto;

import com.pmds2.oneonone.entity.User;
import lombok.Data;

@Data
public class UserResponse {
    private String bu;
    private String emplid;
    private Integer rcd;
    private String emailId;
    private String name;
    private String companyName;
    private String deptId;
    private String deptName;
    private String position;
    private Integer age;

    public static UserResponse fromEntity(User user) {
        UserResponse response = new UserResponse();
        response.setBu(user.getBu());
        response.setEmplid(user.getEmplid());
        response.setRcd(user.getRcd());
        response.setEmailId(user.getEmailId());
        response.setName(user.getName());
        response.setCompanyName(user.getCompanyName());
        response.setDeptId(user.getDeptId());
        response.setDeptName(user.getDeptName());
        response.setPosition(user.getPosition());
        response.setAge(user.getAge());
        return response;
    }
}

