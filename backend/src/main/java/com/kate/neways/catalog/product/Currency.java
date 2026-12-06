package com.kate.neways.catalog.product;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "currency")
public class Currency {

    @Id
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(length = 3)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private short minorUnits;

    protected Currency() {
    }

    public Currency(String code, String name, short minorUnits) {
        this.code = code;
        this.name = name;
        this.minorUnits = minorUnits;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public short getMinorUnits() {
        return minorUnits;
    }
}
