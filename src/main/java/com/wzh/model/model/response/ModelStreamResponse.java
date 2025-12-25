package com.wzh.model.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.wzh.model.model.TokenLog;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author wzh
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ModelStreamResponse implements Serializable {

    /**
     * 本次对话的唯一标识ID
     */
    @JsonProperty("id")
    private String id;

    /**
     * 对象类型，固定为"chat.completion.chunk"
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
     * 服务等级（通常为null）
     */
    @JsonProperty("service_tier")
    private String serviceTier;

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
     * Token使用统计信息（最后一个chunk才有值）
     */
    @JsonProperty("usage")
    private Usage usage;

    private boolean isComplete;

    private TokenLog tokenLog;

    /**
     * 候选回答选项
     */
    @Data
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Choice implements Serializable {
        /**
         * 增量内容
         */
        @JsonProperty("delta")
        private Delta delta;

        /**
         * 结束原因：
         * "stop" - 正常结束
         * "length" - 达到最大token限制
         * "content_filter" - 内容被过滤
         * null - 表示未结束
         */
        @JsonProperty("finish_reason")
        private String finishReason;

        /**
         * 候选答案的索引（从0开始）
         */
        @JsonProperty("index")
        private Integer index;

        /**
         * 每个token的对数概率（通常为null）
         */
        @JsonProperty("logprobs")
        private Object logprobs;
    }

    /**
     * 增量内容
     */
    @Data
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Delta implements Serializable {
        /**
         * 增量文本内容
         */
        @JsonProperty("content")
        private String content;

        @JsonProperty("reasoning_content")
        private String reasoningContent;

        /**
         * 角色（assistant/user/system）
         */
        @JsonProperty("role")
        private String role;

        /**
         * 函数调用信息（通常为null）
         */
        @JsonProperty("function_call")
        private Object functionCall;

        /**
         * 拒绝回答信息（通常为null）
         */
        @JsonProperty("refusal")
        private Object refusal;

        /**
         * 工具调用信息（通常为null）
         */
        @JsonProperty("tool_calls")
        private Object toolCalls;
    }

}