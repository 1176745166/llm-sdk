package com.wzh.model.enums;

import lombok.Getter;

/**
 * @author wzh
 */

@Getter
public enum SearchWayEnum {

    SINGLE_DOC_QA(0, "单文档问答"),

    /**
     * 大模型问答
     */
    KNOWLEDGE_BASE_QA(1, "知识库问答"),

    /**
     * 大模型问答
     */
    LLM_MODEL_QA(2, "大模型问答");

    private final int code;
    private final String description;

    SearchWayEnum(int code, String description) {
        this.code = code;
        this.description = description;
    }
}