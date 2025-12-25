package com.wzh.model.config;

import com.wzh.model.service.TokenLogService;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.util.List;


/**
 * @author wzh
 */
@Data
@Configuration
@ComponentScan(basePackages = "com.wzh.model")
@ConfigurationProperties(prefix = "ai.models")
public class ModelConfigs {

    private List<ModelConfig> modelConfigs;


    @Bean
    public TokenLogService tokenLogService(MongoTemplate mongoTemplate){
        return new TokenLogService(mongoTemplate);
    }
}
