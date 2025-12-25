package com.wzh.model.entrance;

import com.wzh.model.config.ModelConfig;
import com.wzh.model.model.request.ModelRequest;
import com.wzh.model.model.response.ModelStreamResponse;
import com.wzh.model.model.response.ModelSynResponse;

/**
 * @author wzh
 */
public interface ModelParamOperator {
    
    String serialize(ModelRequest request) throws Exception;

    ModelSynResponse deserialize(String responseBody) throws Exception;

    ModelSynResponse deserializeForMarkdown(String responseBody) throws Exception;

    ModelStreamResponse deserializeStreamResp(String line);

    ModelConfig getModelConfig();

}
