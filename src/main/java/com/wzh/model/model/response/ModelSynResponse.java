package com.wzh.model.model.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * API响应封装类
 *
 * @author wzh
 */
@Setter
@Getter
@Data
public class ModelSynResponse {
    /**
     * 本次对话的唯一标识ID
     */
    @JsonProperty("id")
    private String id;


    /**
     * 对象类型，固定为"chat.completion"
     */
    @JsonProperty("object")
    private String object;

    /**
     * 对话创建时间戳（秒级）
     */
    @JsonProperty("created")
    private Long created;

    /**
     * 使用的模型名称
     */
    @JsonProperty("model")
    private String model;

    /**
     * 系统指纹，可用于追踪模型版本
     */
    @JsonProperty("system_fingerprint")
    private String systemFingerprint;

    /**
     * 生成的候选回答列表
     */
    @JsonProperty("choices")
    private List<Choice> choices;

    /**
     * Token使用统计信息
     */
    @JsonProperty("usage")
    private Usage usage;

    /**
     * 候选回答选项
     */
    @Data
    public static class Choice {
        /**
         * 候选答案的索引（从0开始）
         */
        @JsonProperty("index")
        private Integer index;

        /**
         * 消息内容
         */
        @JsonProperty("message")
        private Message message;

        /**
         * 结束原因：
         * "stop" - 正常结束
         * "length" - 达到最大token限制
         * "content_filter" - 内容被过滤
         * "null" - 流式响应中表示未结束
         */
        @JsonProperty("finish_reason")
        private String finishReason;

        /**
         * 每个token的对数概率（通常为null）
         */
        @JsonProperty("logprobs")
        private Object logprobs;
    }

    /**
     * 消息内容
     */
    @Data
    public static class Message {
        /**
         * 角色："assistant"表示AI回答
         */
        @JsonProperty("role")
        private String role;

        /**
         * 消息内容（JSON字符串格式）
         * 实际结构为：{"answer": [{"index":1, "paragraph":"内容"},...]}
         */
        @JsonProperty("content")
        private String content;

        /**
         *  深度思考内容，普通字符串;
         */
        @JsonProperty("reasoning_content")
        private String reasoningContent;

    }
}