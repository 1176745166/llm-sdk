package com.wzh.model.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.Arrays;

/**
 * @author wzh
 */

@Getter
public enum ModelTypeEnums {
    QWEN("qwen"),
    DOUBAO("doubao"),
    DEEPSEEK("deepseek");

    private final String type;

    ModelTypeEnums(String type) {
        this.type = type;
    }

    // 反序列化：从字符串到枚举
    @JsonCreator
    public static ModelTypeEnums fromString(String value) {
        return Arrays.stream(values())
                .filter(e -> e.type.equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid model type: " + value));
    }

    @JsonValue
    public String getType() {
        return type;
    }
}

