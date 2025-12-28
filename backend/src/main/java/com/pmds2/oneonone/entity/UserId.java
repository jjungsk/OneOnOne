package com.pmds2.oneonone.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserId implements Serializable {

    private String bu;
    private String emplid;
    private Integer rcd;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserId userId = (UserId) o;
        return Objects.equals(bu, userId.bu) &&
                Objects.equals(emplid, userId.emplid) &&
                Objects.equals(rcd, userId.rcd);
    }

    @Override
    public int hashCode() {
        return Objects.hash(bu, emplid, rcd);
    }
}

