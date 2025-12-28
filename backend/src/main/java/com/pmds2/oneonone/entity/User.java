package com.pmds2.oneonone.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@IdClass(UserId.class)
public class User {

    @Id
    @Column(name = "bu", length = 50)
    private String bu;

    @Id
    @Column(name = "emplid", length = 50)
    private String emplid;

    @Id
    @Column(name = "rcd")
    private Integer rcd = 0;

    @Column(name = "email_id", length = 100, unique = true, nullable = false)
    private String emailId;

    @Column(name = "name", length = 100, nullable = false)
    private String name;

    @Column(name = "company_name", length = 100)
    private String companyName;

    @Column(name = "dept_id", length = 50)
    private String deptId;

    @Column(name = "dept_name", length = 100)
    private String deptName;

    @Column(name = "position", length = 20)
    private String position;

    @Column(name = "age")
    private Integer age;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

