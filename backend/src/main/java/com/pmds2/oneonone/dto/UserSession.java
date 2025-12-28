package com.pmds2.oneonone.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserSession {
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
}

