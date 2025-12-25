package com.wzh.model.entrance.impl;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.wzh.model.config.ModelConfig;
import com.wzh.model.entrance.AbstractModelParamOperator;
import com.wzh.model.exception.ModelException;
import com.wzh.model.model.request.ModelRequest;
import com.wzh.model.model.response.ModelStreamResponse;
import com.wzh.model.model.response.ModelSynResponse;
import com.wzh.model.model.response.Usage;
import com.wzh.model.utils.JsonUtil;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
/**
 * @author wzh
 */
@Slf4j
public class DouBaoModelParamOperator extends AbstractModelParamOperator {
    public DouBaoModelParamOperator(ModelConfig modelConfig) {
        super(modelConfig);
    }

    private final static String enableThinkKey = "thinking";

    enum EnableThink { disabled,enabled}
    @Override
    @SneakyThrows
    public String serialize(ModelRequest request) {
        Map<String, Object> map = new HashMap<>();
        if(null !=request.getTemperature()){
            map.put("temperature",request.getTemperature());
        }
        if(null !=request.getTopP()){
            map.put("top_p",request.getTopP());
        }
        if( null !=request.getMaxTokens()){
            map.put("max_tokens",request.getMaxTokens());
        }
        try {
            map = JsonUtil.toMap(request);
            map.remove("top_k");
        }catch (Exception e){
            log.error("error: ",e);
        }

        if (request.getStream() != null && request.getStream()) {
            HashMap<String, Boolean> streamOptions = new HashMap<>();
            streamOptions.put("include_usage",true);
            map.put("stream_options",streamOptions);
        }
        HashMap<String, Object> thinkMap = new HashMap<>();
        if(request.getEnableThinking()){
            Boolean enableThink = modelConfig.getEnableThink();
            if(!enableThink){
                throw new ModelException("当前模型暂不支持深度思考功能");
            }
            thinkMap.put("type",EnableThink.enabled);
            map.put(enableThinkKey,thinkMap);
        }else {
            thinkMap.put("type",EnableThink.disabled);
            map.put(enableThinkKey,thinkMap);
        }
        return JsonUtil.toString(map);
    }

    @Override
    public ModelSynResponse deserializeForMarkdown(String responseBody) throws JsonProcessingException {
        System.out.println(responseBody);
        ModelSynResponse modelSynResponse = JsonUtil.getMapper().readValue(responseBody, ModelSynResponse.class);

        for (ModelSynResponse.Choice choice : modelSynResponse.getChoices()) {
            if (choice != null && choice.getMessage() != null){
                ModelSynResponse.Message message = choice.getMessage();
                String content = message.getContent();

                if (content != null && !content.isEmpty()) {
                    if (content.startsWith("```markdown")) {
                        content = content.substring("```markdown".length()).trim();
                    }

                    if (content.endsWith("```")) {
                        content = content.substring(0, content.length() - 3).trim();
                    }

                    message.setContent(content);
                }
            }
        }
        return modelSynResponse;
    }

    @Override
    public ModelSynResponse deserialize(String responseBody) throws JsonProcessingException {
        ModelSynResponse modelSynResponse = JsonUtil.getMapper().readValue(responseBody, ModelSynResponse.class);

        for (ModelSynResponse.Choice choice : modelSynResponse.getChoices()) {
            if (choice != null && choice.getMessage() != null){
                ModelSynResponse.Message message = choice.getMessage();
                String content = message.getContent();
                String thinkContent = message.getReasoningContent();
                if (content != null && !content.isEmpty()) {
                    int startIndex = content.indexOf("{");
                    // 找到 JSON 结束位置
                    int endIndex = content.lastIndexOf("}");
                    if (startIndex != endIndex) {
                        content = content.substring(startIndex, endIndex + 1);
                    }
                    message.setContent(content);
                }
                message.setReasoningContent(thinkContent);
            }
        }
        return modelSynResponse;
    }

    public ModelStreamResponse deserializeStreamResp(String line) {
        if (line == null || StrUtil.isBlank(line)) {
            return new ModelStreamResponse();
        }

        String processedLine = line.trim();
        // 2. 处理特殊标记 [DONE]
        if ("[DONE]".equals(processedLine)) {
            ModelStreamResponse response = new ModelStreamResponse();
            response.setComplete(true);
            return response;
        }

        // 3. 移除SSE前缀 "data:"
        if (processedLine.startsWith("data:")) {
            processedLine = processedLine.substring(5).trim();
        }

        try {
            JsonNode rootNode = JsonUtil.toJsonNode(processedLine);
            ModelStreamResponse response = parseResponse(rootNode);
            response.setCreated(System.currentTimeMillis());
            return response;
        } catch (Exception e) {
            log.error("解析数据失败 | Line: {}", processedLine, e);
            return new ModelStreamResponse();
        }
    }

    // 5. 提取独立解析方法
    private ModelStreamResponse parseResponse(JsonNode rootNode) {
        ModelStreamResponse response = new ModelStreamResponse();
        JsonNode choices = rootNode.get("choices");
        JsonNode usage = rootNode.get("usage");

        if (usage != null && (choices == null || choices.isEmpty())) {
            response.setUsage(JsonUtil.toObject(usage, Usage.class));
            response.setComplete(true);
            return response;
        }

        if (choices != null && choices.isArray() && !choices.isEmpty()) {
            JsonNode deltaNode = choices.get(0).get("delta");
            if (deltaNode != null && deltaNode.has("reasoning_content")) {
                ModelStreamResponse.Delta delta = new ModelStreamResponse.Delta();
                delta.setReasoningContent(deltaNode.get("reasoning_content").asText(null));
                ModelStreamResponse.Choice choice = new ModelStreamResponse.Choice();
                choice.setDelta(delta);
                response.setChoices(Collections.singletonList(choice));
            }else {
                if (deltaNode != null && deltaNode.has("content")) {
                    ModelStreamResponse.Delta delta = new ModelStreamResponse.Delta();
                    delta.setContent(deltaNode.get("content").asText(null));
                    ModelStreamResponse.Choice choice = new ModelStreamResponse.Choice();
                    choice.setDelta(delta);
                    response.setChoices(Collections.singletonList(choice));
                }
            }
        }
        return response;
    }

}
