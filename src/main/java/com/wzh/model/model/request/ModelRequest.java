package com.wzh.model.model.request;

import com.fasterxml.jackson.annotation.*;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.wzh.model.enums.Role;
import com.wzh.model.model.TokenLog;
import lombok.*;

import java.util.List;
import java.util.Map;

/**
 * @author wzh
 */
@Setter
@Data
@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ModelRequest {

    private String id;
    // 模型名称
    private String model;
    // 消息列表，包含对话历史
    private List<Message> messages;
    // 温度参数，控制生成随机性(0-1)
    private Float temperature;
    // Top-p采样参数
    @JsonProperty("top_p")
    private Float topP;
    // Top-k采样参数
    @JsonProperty("top_k")
    private Integer topK;
    // 最大生成token数
    @JsonProperty("max_tokens")
    private Integer maxTokens;
    // 是否使用流式输出
    private Boolean stream;
    //遇到指定字符串时停止生成 ["\n", "。"]
    private List<String> stopStrings;
    // 频率惩罚，降低重复生成
    private Float frequencyPenalty;
    // 存在惩罚，降低已存在内容的生成
    private Float presencePenalty;
    // 额外参数，用于扩展请求
    private Map<String, Object> extraParams;
    //json/xml/markdown
    private String responseFormat;
    // token日志, 用于记录token使用情况
    private TokenLog tokenLog;
    // 是否开启联网检索
    private Boolean networkedSearch;
    // 是否开启深度思考
    @JsonIgnore
    private Boolean enableThinking = false;

    /**
     * 消息类，表示对话中的一个消息
     */
    @NoArgsConstructor
    @AllArgsConstructor
    @Data
    public static class Message {

        private Role role;

        private String content;
    }


    /**
     * 计算所有消息的总长度（简单按字符数计算）
     * 注意：实际token数可能需要使用tokenizer进行精确计算
     */
    private int calculateTotalMessageLength() {
        return this.messages.stream()
                .filter(message -> message.getContent() != null)
                .mapToInt(message -> message.getContent().length())
                .sum();
    }
}