package com.wzh.model.enums;

/**
 * @author wzh
 */

public enum Role {

    user("user"),
    system("system");
    private final String value;

    Role(String value) {
        this.value = value;
    }

    public String getValue() {
        return this.value;
    }
}
