package com.kate.neways.account;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "role")
public class Role {

    @Id
    @Column(length = 30)
    private String code;

    protected Role() {
    }

    public Role(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
