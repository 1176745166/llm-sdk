package com.wzh.model.enums;

import lombok.Getter;

/**
 * @author wzh
 */
@Getter
public enum Role {

    user("user"),
    system("system");
    private final String value;

    Role(String value) {
        this.value = value;
    }
}
