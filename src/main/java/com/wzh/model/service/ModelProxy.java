package com.wzh.model.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.wzh.model.enums.ReturnType;
import com.wzh.model.exception.ModelException;
import com.wzh.model.model.request.ModelRequest;
import com.wzh.model.model.request.TrackingRequest;
import com.wzh.model.model.response.ModelStreamResponse;
import com.wzh.model.model.response.ModelSynResponse;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

import java.io.IOException;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * @author wzh
 */
public interface ModelProxy {

    ModelSynResponse chatCompletions(ModelRequest request) throws ModelException, IOException;

    String chatContent(ModelRequest request) throws ModelException, IOException;

    String chatContentForMarkDown(ModelRequest request) throws ModelException, IOException;

    <T> T chatCompletionsXmlOrJson(ModelRequest request, TypeReference<T> typeReference, ReturnType type) throws ModelException, IOException;

    <T> T chatCompletionsXmlOrJson(ModelRequest request, Class<T> clazz, ReturnType type) throws ModelException, IOException;


    void chatStreamForContent(ModelRequest request, Consumer<String> contentConsumer) throws ModelException, IOException;

    void chatStreamForResponse(ModelRequest request, Consumer<ModelStreamResponse> responseConsumer) throws ModelException, IOException;

    SseEmitter streamChat(ModelRequest request) throws ModelException;

    SseEmitter streamChatForContent(ModelRequest request) throws ModelException;

    void trackEvent(TrackingRequest request);

     Flux<Object> chatStreamForFlux(ModelRequest request, Function<ModelStreamResponse, Object> mapper) throws ModelException;

}
