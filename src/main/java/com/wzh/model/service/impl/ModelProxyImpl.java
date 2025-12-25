package com.wzh.model.service.impl;

import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.ObjectUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.wzh.model.config.ModelConfigs;
import com.wzh.model.entrance.ModelParamOperator;
import com.wzh.model.entrance.impl.DeepSeekModelParamOperator;
import com.wzh.model.entrance.impl.DouBaoModelParamOperator;
import com.wzh.model.entrance.impl.QwenModelParamOperator;
import com.wzh.model.service.ModelProxy;
import com.wzh.model.enums.ReturnType;
import com.wzh.model.exception.ModelException;
import com.wzh.model.model.TokenLog;
import com.wzh.model.model.request.ModelRequest;
import com.wzh.model.model.request.TrackingRequest;
import com.wzh.model.model.response.ModelStreamResponse;
import com.wzh.model.model.response.ModelSynResponse;
import com.wzh.model.model.response.Usage;
import com.wzh.model.service.TokenLogService;
import com.wzh.model.service.TrackingEvent;
import com.wzh.model.utils.CodeUtil;
import com.wzh.model.utils.JsonUtil;
import com.wzh.model.utils.XmlUtil;
import io.micrometer.common.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.sse.EventSource;
import okhttp3.sse.EventSourceListener;
import okhttp3.sse.EventSources;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.io.IOException;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author wangzhaohui
 * @version 1.0.0-SNAPSHOT
 * @since 2025-06-20
 *        模型SDK主入口类
 *        提供简洁的API供客户端调用
 */
@Slf4j
@Component
public class ModelProxyImpl implements ModelProxy, InitializingBean {
    private Map<String, ModelParamOperator> modelParamOperatorMap;
    private ModelConfigs modelConfigs;
    @Autowired
    private MongoTemplate mongoTemplate;
    @Autowired
    private TokenLogService tokenLogService;
    @Autowired
    private ThreadPoolTaskExecutor threadPool;

    @Autowired
    public void setModelConfigs(ModelConfigs modelConfigs) {
        this.modelConfigs = modelConfigs;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        if (Objects.isNull(modelConfigs)) {
            return;
        }

        modelParamOperatorMap = modelConfigs.getModelConfigs().stream()
                .filter(item -> Objects.nonNull(item.getModelName()))
                .map(item -> {
                    switch (item.getType()) {
                        case QWEN:
                            return new QwenModelParamOperator(item);
                        case DEEPSEEK:
                            return new DeepSeekModelParamOperator(item);
                        case DOUBAO:
                            return new DouBaoModelParamOperator(item);
                        default:
                            return null;
                    }
                }).filter(Objects::nonNull)
                .collect(Collectors.toMap(item -> item.getModelConfig().getModelName(), Function.identity()));
    }

    private ModelParamOperator getModelParamOperator(String modelName) throws ModelException {
        log.info("模型名称是:{}", modelName);
        if (Objects.isNull(modelName) || !this.modelParamOperatorMap.containsKey(modelName)) {
            throw new ModelException("Model name is null or not found");
        }
        return modelParamOperatorMap.get(modelName);
    }

    /**
     * 限流控制
     */
    private void applyRateLimiting(ModelParamOperator modelParamOperator) throws ModelException {
        if (!modelParamOperator.getModelConfig().getRateLimiter().tryAcquire(1, 10, TimeUnit.SECONDS)) {
            throw new ModelException("请求频率过高，已触发限流保护");
        }
    }

    /**
     * 构建HTTP请求对象
     */
    private Request buildHttpRequest(ModelParamOperator modelParamOperator, String requestBody) {
        Request.Builder requestBuilder = new Request.Builder()
                .url(modelParamOperator.getModelConfig().getBaseUrl())
                .addHeader("Content-Type", "application/json")
                .post(RequestBody.create(requestBody, MediaType.get("application/json")));

        // 如果是 DeepSeek 模型，强制使用固定 Token
        if ("DeepSeek-R1".equalsIgnoreCase(modelParamOperator.getModelConfig().getModelName())) {
            requestBuilder.addHeader("Authorization", "Bearer token-j0864321dh3c4bh94hf268d9c9i3");
        } else {
            // 其他模型使用配置的 API Key
            requestBuilder.addHeader("Authorization", "Bearer " + modelParamOperator.getModelConfig().getApiKey());
        }

        return requestBuilder.build();
    }

    /**
     * 执行HTTP请求并处理重试逻辑
     */
    private String executeWithRetry(ModelParamOperator modelParamOperator, Request httpRequest)
            throws ModelException {
        int retryCount = 0;
        ModelException lastException = null;

        while (retryCount <= modelParamOperator.getModelConfig().getMaxRetries()) {
            try (Response response = modelParamOperator.getModelConfig().getOkHttpClient().newCall(httpRequest)
                    .execute()) {
                if (!response.isSuccessful()) {
                    throw new ModelException("请求失败状态码为: " + response.code() +
                            ", message: " + response.message());
                }
                return response.body().string(); // 成功时直接返回响应
            } catch (IOException e) {
                lastException = new ModelException(String.format(
                        "第%d次请求失败 (最大重试次数: %d, 重试间隔: %dms) - 原因: %s",
                        retryCount + 1,
                        modelParamOperator.getModelConfig().getMaxRetries(),
                        modelParamOperator.getModelConfig().getRetryInterval(),
                        e.getMessage()
                ), e);
                retryCount++;
                if (retryCount <= modelParamOperator.getModelConfig().getMaxRetries()) {
                    try {
                        Thread.sleep(modelParamOperator.getModelConfig().getRetryInterval());
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new ModelException("Request was interrupted", ie);
                    }
                }
            }
        }
        // 所有重试都失败后抛出异常
        throw lastException != null ? lastException
                : new ModelException(
                "Request failed after " + modelParamOperator.getModelConfig().getMaxRetries() + " retries");
    }

    /**
     * 同步调用大模型返回 ModelSynResponse
     *
     * @param request 请求参数
     * @return 返回 ModelSynResponse
     * @throws ModelException 模型异常
     */

    public ModelSynResponse chatCompletions(ModelRequest request) throws ModelException, IOException {
       // request.validateMessageLength();
        long startTime = System.currentTimeMillis();
        if (request.getModel() == null || request.getModel().isEmpty()){
            request.setModel("qwen3-32b");
        }
        ModelParamOperator modelParamOperator = getModelParamOperator(request.getModel());
        ModelSynResponse modelSynResponse = null;
        try {
            // 1. 序列化请求体
            String requestBody = modelParamOperator.serialize(request);
            log.info("requestBody: {}", requestBody);
            // 2. 限流控制
            applyRateLimiting(modelParamOperator);

            // 3. 构建HTTP请求
            Request httpRequest = buildHttpRequest(modelParamOperator, requestBody);

            // 4. 发送请求并处理重试
            String responseBody = executeWithRetry(modelParamOperator, httpRequest);

            // 5. 解析响应为JsonNode
            modelSynResponse = modelParamOperator.deserialize(responseBody);

            return modelSynResponse;
        } catch (Exception e) {
            // 可选：记录异常信息到埋点中
            System.err.println("请求失败：" + e.getMessage());
            // 抛出原始异常
            if (e instanceof ModelException) {
                throw (ModelException) e;
            } else if (e instanceof IOException) {
                throw (IOException) e;
            } else {
                throw new ModelException("请求过程中发生异常", e);
            }
        } finally {
            if (modelSynResponse != null) {
                long endTime = System.currentTimeMillis();
                recordTokenLog(request.getTokenLog(), modelSynResponse.getUsage(), request.getModel(), startTime, endTime);
            }
        }
    }

    public ModelSynResponse chatCompletionsForMarkdown(ModelRequest request) throws ModelException, IOException {
        // request.validateMessageLength();
        long startTime = System.currentTimeMillis();
        if (request.getModel() == null || request.getModel().isEmpty()){
            request.setModel("qwen3-32b");
        }
        ModelParamOperator modelParamOperator = getModelParamOperator(request.getModel());
        ModelSynResponse modelSynResponse = null;
        try {
            // 1. 序列化请求体
            String requestBody = modelParamOperator.serialize(request);
            log.info("requestBody: {}", requestBody);
            // 2. 限流控制
            applyRateLimiting(modelParamOperator);

            // 3. 构建HTTP请求
            Request httpRequest = buildHttpRequest(modelParamOperator, requestBody);

            // 4. 发送请求并处理重试
            String responseBody = executeWithRetry(modelParamOperator, httpRequest);

            // 5. 解析响应为JsonNode
            modelSynResponse = modelParamOperator.deserializeForMarkdown(responseBody);

            return modelSynResponse;
        } catch (Exception e) {
            // 可选：记录异常信息到埋点中
            System.err.println("请求失败：" + e.getMessage());
            // 抛出原始异常
            if (e instanceof ModelException) {
                throw (ModelException) e;
            } else if (e instanceof IOException) {
                throw (IOException) e;
            } else {
                throw new ModelException("请求过程中发生异常", e);
            }
        } finally {
            if (modelSynResponse != null) {
                long endTime = System.currentTimeMillis();
                recordTokenLog(request.getTokenLog(), modelSynResponse.getUsage(), request.getModel(), startTime, endTime);
            }
        }
    }

    /**
     * 同步调用大模型返回第一个 choice 的 content 内容
     *
     * @param request 请求参数
     * @return 返回 content 字符串
     * @throws ModelException 响应为空或 content 缺失时抛出
     */
    public String chatContent(ModelRequest request) throws ModelException, IOException {
       // request.validateMessageLength();
        request.setStream(false);
        ModelSynResponse response = chatCompletions(request);
        // 检查response和choices是否为空
        if (response == null || response.getChoices() == null || response.getChoices().isEmpty()) {
            throw new ModelException("模型响应为空或 choices 字段缺失");
        }

        // 获取第一个choice
        ModelSynResponse.Choice firstChoice = response.getChoices().get(0);

        // 检查message和content是否为空
        if (firstChoice.getMessage() == null || firstChoice.getMessage().getContent() == null) {
            throw new ModelException("Response content is missing in choices");
        }

        // 返回content字符串
        return firstChoice.getMessage().getContent();
    }

    @Override
    public String chatContentForMarkDown(ModelRequest request) throws ModelException, IOException {
        request.setStream(false);
        ModelSynResponse response = chatCompletionsForMarkdown(request);
        // 检查response和choices是否为空
        if (response == null || response.getChoices() == null || response.getChoices().isEmpty()) {
            throw new ModelException("模型响应为空或 choices 字段缺失");
        }

        // 获取第一个choice
        ModelSynResponse.Choice firstChoice = response.getChoices().get(0);

        // 检查message和content是否为空
        if (firstChoice.getMessage() == null || firstChoice.getMessage().getContent() == null) {
            throw new ModelException("Response content is missing in choices");
        }

        // 返回content字符串
        return firstChoice.getMessage().getContent();
    }

    /**
     * 反序列化 content 成指定类型对象（支持 JSON/XML）
     *
     * @param request       请求参数
     * @param typeReference 目标类型（泛型支持）
     * @param type          返回类型（JSON / XML）
     * @return 解析后的对象
     * @throws ModelException 解析失败时抛出
     */
    @Override
    public <T> T chatCompletionsXmlOrJson(ModelRequest request, TypeReference<T> typeReference, ReturnType type)
            throws ModelException, IOException {

        String content = chatContent(request);
        if (content == null) {
            throw new ModelException("Failed to get content from model response");
        }

        try {
            if (type == ReturnType.JSON) {
                String json = CodeUtil.deserializedContentExtraction(content, "json");
                if (StringUtils.isBlank(json)) {
                    throw new ModelException("JSON content is empty");
                }
                return JsonUtil.toObject(json, typeReference);
            } else if (type == ReturnType.XML) {
                String xml = CodeUtil.deserializedContentExtraction(content, "xml");
                if (StringUtils.isBlank(xml)) {
                    throw new ModelException("XML content is empty");
                }
                return XmlUtil.toObject(xml, typeReference);
            } else {
                throw new ModelException("Unsupported return type: " + type);
            }
        } catch (Exception e) {
            throw new ModelException("解析响应内容失败，请检查返回格式是否符合 JSON 或 XML 规范", e);
        }
    }

    /**
     * 负责content的反序列化，反序列化方式根据ReturnType判断
     *
     * @param clazz 请求参数
     * @param type  返回类型
     * @return 返回content
     * @throws ModelException 模型异常
     */
    @Override
    public <T> T chatCompletionsXmlOrJson(ModelRequest request, Class<T> clazz, ReturnType type)
            throws ModelException, IOException {

        String content = chatContent(request);
        if (content == null) {
            throw new ModelException("从模型响应中获取content失败");
        }

        try {
            if (type == ReturnType.JSON) {
                String json = CodeUtil.deserializedContentExtraction(content, "json");
                if (StringUtils.isBlank(json)) {
                    throw new ModelException("提取的JSON的content为空");
                }
                return JsonUtil.toObject(json, clazz);
            } else if (type == ReturnType.XML) {
                String xml = CodeUtil.deserializedContentExtraction(content, "xml");
                if (StringUtils.isBlank(xml)) {
                    throw new ModelException("提取的XML的content为空");
                }
                return XmlUtil.toObject(xml, clazz);
            } else {
                throw new ModelException("不支持的返回类型: " + type);
            }
        } catch (Exception e) {
            throw new ModelException("解析模型响应content失败", e);
        }
    }

    /**
     * 流式调用，返回 content 内容
     */
    public void chatStreamForContent(ModelRequest request, Consumer<String> contentConsumer)
            throws ModelException {
        //request.validateMessageLength();
        try {
            this.chatStreamForResponse(request, response -> {
                if (ObjUtil.isNotNull(response)) {
                    if (response.isComplete()) {
                        contentConsumer.accept("[DONE]");
                    }
                    for (ModelStreamResponse.Choice choice : response.getChoices()) {
                        ModelStreamResponse.Delta delta = choice.getDelta();
                        if (ObjUtil.isNotNull(delta)) {
                            if (StringUtils.isNotBlank(delta.getReasoningContent())) {
                                contentConsumer.accept(delta.getReasoningContent());
                            } else if (StringUtils.isNotBlank(delta.getContent())) {
                                contentConsumer.accept(delta.getContent());
                            }
                        }
                    }
                } else {
                    contentConsumer.accept("[DONE]");
                }
            });
        } catch (Exception e) {
            throw new ModelException("流式调用失败", e);
        }
    }

    /**
     * 流式调用，返回 ModelStreamResponse 对象
     */
    @Override
    public void chatStreamForResponse(ModelRequest request, Consumer<ModelStreamResponse> responseConsumer)
            throws ModelException {
       // request.validateMessageLength();
        ModelParamOperator modelParamOperator = getModelParamOperator(request.getModel());
        long startTime = System.currentTimeMillis();

        request.setStream(true);
        try {
            // 1. 序列化请求体
            String requestBody = modelParamOperator.serialize(request);
            log.info("requestBody: {}", requestBody);
            // 2. 限流控制
            applyRateLimiting(modelParamOperator);
            // 3. 构建HTTP请求
            Request httpRequest = buildHttpRequest(modelParamOperator, requestBody);
            // 4. 发送请求并处理流式响应
            EventSourceListener eventSourceListener = new EventSourceListener() {
                @Override
                public void onEvent(EventSource eventSource, String id, String type, @NotNull String data) {
                    ModelStreamResponse modelStreamResponse = modelParamOperator.deserializeStreamResp(data);
                    if (modelStreamResponse.isComplete()) {
                        long endTime = System.currentTimeMillis();
                        recordTokenLog(request.getTokenLog(), modelStreamResponse.getUsage(), request.getModel(), startTime, endTime);
                    }
                    responseConsumer.accept(modelStreamResponse);
                }
            };
            EventSources.createFactory(modelParamOperator.getModelConfig().getOkHttpClient()).newEventSource(httpRequest, eventSourceListener);
        } catch (Exception e) {
            throw new ModelException("流式调用失败", e);
        }
    }
    @Override
    public SseEmitter streamChat(ModelRequest request) {
        SseEmitter emitter = new SseEmitter(60_000L); // 设置超时时间

        new Thread(() -> {
            try {
                chatStreamForResponse(request, response -> {
                    try {
                        emitter.send(response);
                    } catch (IOException e) {
                        emitter.complete();
                    }
                });
                emitter.complete();
            } catch (Exception ex) {
                emitter.completeWithError(ex);
            }
        }).start();

        return emitter;
    }

    @Override
    public SseEmitter streamChatForContent(ModelRequest request) {
        SseEmitter emitter = new SseEmitter(60_000L); // 设置超时时间

        new Thread(() -> {
            try {
                chatStreamForContent(request, response -> {
                    try {
                        emitter.send(response);
                    } catch (IOException e) {
                        emitter.complete();
                    }
                });
                emitter.complete();
            } catch (Exception ex) {
                emitter.completeWithError(ex);
            }
        }).start();

        return emitter;
    }

    @Override
    public void trackEvent(TrackingRequest request) {
        // 验证必要字段
        if (request.getEventType() == null) {
            throw new IllegalArgumentException("事件类型不能为空");
        }

        // 转换DTO为实体
        TrackingEvent event = new TrackingEvent();
        event.setEventType(request.getEventType());
        event.setRequestId(request.getRequestId());
        event.setPlatform(request.getPlatform());
        event.setUserId(request.getUserId());
        event.setUserInfo(convertUserInfo(request.getUserInfo()));
        event.setAppName(request.getAppName());
        event.setEventTime(request.getEventTime());
        event.setEventData(request.getEventData());
        event.setFeedback(request.getFeedback());

        // 保存到MongoDB
        mongoTemplate.save(event);
    }

    private TrackingEvent.UserInfo convertUserInfo(TrackingRequest.UserInfo source) {
        if (source == null) {
            return null;
        }
        TrackingEvent.UserInfo target = new TrackingEvent.UserInfo();
        target.setEmployeeId(source.getEmployeeId());
        target.setDepartment(source.getDepartment());
        return target;
    }


    private void recordTokenLog(TokenLog tokenLog, Usage usage, String modelName, Long startTime, Long endTime) {
        if (ObjectUtil.isNotNull(tokenLog) && ObjectUtil.isNotNull(usage)) {
            CompletableFuture<Void> voidCompletableFuture = CompletableFuture.runAsync(() -> {
                try {
                    tokenLog.setReqToken(usage.getPromptTokens());
                    tokenLog.setRespToken(usage.getCompletionTokens());
                    tokenLog.setTotalToken(usage.getTotalTokens());
                    tokenLog.setStartTime(startTime);
                    tokenLog.setEndTime(endTime);
                    tokenLog.setCostTime(endTime - startTime);
                    tokenLog.setModelName(modelName);
                    tokenLogService.recordTokenLog(tokenLog);
                    log.info("埋点日志记录成功:{}", tokenLog);
                } catch (Exception logEx) {
                    log.error("埋点日志记录失败: " + logEx.getMessage());
                }
            }, threadPool);
            try {
                voidCompletableFuture.get();
            }catch (Exception e){
                log.error("埋点日志记录失败: " + e.getMessage());
            }

        }
    }

    public Flux<Object> chatStreamForFlux(ModelRequest request, Function<ModelStreamResponse, Object> mapper) throws ModelException {
        if (request.getModel() == null || request.getModel().isEmpty()){
            request.setModel("qwen3-32b");
        }
        ModelParamOperator modelParamOperator = getModelParamOperator(request.getModel());
        long startTime = System.currentTimeMillis();
        if (request.getModel() == null || request.getModel().isEmpty()){
            request.setModel("qwen3-32b");
        }
        request.setStream(true);

        Sinks.Many<Object> sink = Sinks.many().multicast().onBackpressureBuffer();
        TokenLog tokenLog = initTokenLog(request.getTokenLog(), request.getModel(), startTime);
        request.setTokenLog(tokenLog);

        try {
            String requestBody = modelParamOperator.serialize(request);
            log.info("chatStreamForFlux - requestBody: {}", requestBody);
            applyRateLimiting(modelParamOperator);
            Request httpRequest = buildHttpRequest(modelParamOperator, requestBody);

            EventSourceListener eventSourceListener = new EventSourceListener() {
                @Override
                public void onEvent(EventSource eventSource, String id, String type, @NotNull String data) {
                    try {
                        ModelStreamResponse response = modelParamOperator.deserializeStreamResp(data);
                        if (response.isComplete()) {
                            long endTime = System.currentTimeMillis();
                            updateTokenLog(tokenLog,response.getUsage(),request.getModel(),startTime,endTime);
                        }
                        Object mapped = mapper.apply(response);
                        if (mapped != null) {
                            sink.tryEmitNext(mapped);
                        }
                    } catch (Exception e) {
                        sink.tryEmitError(Objects.requireNonNull(e, "异常对象不能为空"));
                    }
                }

                @Override
                public void onClosed(EventSource eventSource) {
                    sink.tryEmitComplete();
                }

                @Override
                public void onFailure(EventSource eventSource, Throwable throwable, Response response) {
                    log.error("流式请求失败");
                    if (response != null) {
                        try {
                            log.error("响应状态码: {} {}", response.code(), response.message());
                            log.error("响应内容: {}", response.body().string());
                        } catch (IOException e) {
                            log.error("读取响应失败", e);
                        }
                    }

                    Throwable safeThrowable = Optional.ofNullable(throwable)
                            .orElse(new ModelException("流式请求失败，异常原因未知"));

                    log.error("流式请求失败", safeThrowable);
                    sink.tryEmitError(safeThrowable);
                }
            };

            EventSources.createFactory(modelParamOperator.getModelConfig().getOkHttpClient())
                    .newEventSource(httpRequest, eventSourceListener);

        } catch (Exception e) {
            sink.tryEmitError(new ModelException("流式调用失败", e));
        }

        return sink.asFlux();
    }

    private void updateTokenLog(TokenLog tokenLog,Usage usage, String model, long startTime, long endTime) {

        if (ObjectUtil.isNotNull(tokenLog) && ObjectUtil.isNotNull(usage)) {
            CompletableFuture<Void> voidCompletableFuture = CompletableFuture.runAsync(() -> {
                try {
                    Update update = new Update();
                    update.set("reqToken", usage.getPromptTokens());
                    update.set("respToken", usage.getCompletionTokens());
                    update.set("totalToken", usage.getTotalTokens());
                    update.set("costTime", endTime - startTime);
                    update.set("modelName", model);
                    update.set("endTime",endTime);
                    tokenLogService.updateTokenLog(tokenLog,update);
                    log.info("更新  埋点日志成功:{}", tokenLog);
                } catch (Exception logEx) {
                    log.error("更新   埋点日志失败: " + logEx.getMessage());
                }
            }, threadPool);
            try {
                voidCompletableFuture.get();
            }catch (Exception e){
                log.error("更新   埋点日志失败: " + e.getMessage());
            }

        }
    }

    private TokenLog initTokenLog(TokenLog tokenLog, String model, long startTime) {

        if (ObjectUtil.isNotNull(tokenLog)) {
            CompletableFuture<TokenLog> voidCompletableFuture = CompletableFuture.supplyAsync(() -> {
                try {
                    tokenLog.setStartTime(startTime);
                    tokenLog.setModelName(model);
                    TokenLog tokenLog1 = tokenLogService.recordTokenLog(tokenLog);
                    log.info("初始化 埋点日志记录成功:{}", tokenLog);
                    return tokenLog1;
                } catch (Exception logEx) {
                    log.error("初始化 埋点日志记录失败: " + logEx.getMessage());
                    return null;
                }
            }, threadPool);
            try {
                return voidCompletableFuture.get();
            }catch (Exception e){
                log.error("初始化 埋点日志记录失败: " + e.getMessage());
            }

        }
        return null;
    }
}

