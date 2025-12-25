package com.wzh.model.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author wzh
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Usage implements Serializable {
    /**
     * 提示部分消耗的token数
     */
    @JsonProperty("prompt_tokens")
    private Integer promptTokens;

    /**
     * 生成部分消耗的token数
     */
    @JsonProperty("completion_tokens")
    private Integer completionTokens;

    /**
     * 总token数
     */
    @JsonProperty("total_tokens")
    private Integer totalTokens;

    /**
     * 生成token的详细信息（通常为null）
     */
    @JsonProperty("completion_tokens_details")
    private Object completionTokensDetails;

    /**
     * 提示token的详细信息
     */
    @JsonProperty("prompt_tokens_details")
    private PromptTokensDetails promptTokensDetails;

    /**
     * 提示token详细信息
     */
    @Data
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class PromptTokensDetails implements Serializable {
        /**
         * 音频token数（通常为null）
         */
        @JsonProperty("audio_tokens")
        private Object audioTokens;

        /**
         * 缓存的token数量
         */
        @JsonProperty("cached_tokens")
        private Integer cachedTokens;
    }
}

