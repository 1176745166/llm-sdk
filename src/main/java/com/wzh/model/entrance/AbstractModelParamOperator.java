package com.wzh.model.entrance;

import com.wzh.model.config.ModelConfig;

/**
 * @author wzh
 */
public abstract class AbstractModelParamOperator implements ModelParamOperator {

    protected final ModelConfig modelConfig;

    protected AbstractModelParamOperator(ModelConfig modelConfig) {
        this.modelConfig = modelConfig;
    }

    @Override
    public ModelConfig getModelConfig() {
        return modelConfig;
    }
    
}
