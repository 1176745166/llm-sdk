package com.wzh.model.config;

import com.google.common.util.concurrent.RateLimiter;
import com.wzh.model.enums.ModelTypeEnums;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import okhttp3.OkHttpClient;

import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * @author wzh
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ModelConfig {

        private ModelTypeEnums type;

        // 模型名称
        private String modelName;

        // API访问密钥
        private String apiKey ;

        // 基础API地址
        private String baseUrl;

        // 最大重试次数
        private Integer maxRetries = 3 ;

        // 重试间隔时间(毫秒)
        private Long retryInterval = 1000L ;

        // 连接超时时间(秒)
        private Integer connectTimeout = 10 ;

        // 读取超时时间(秒)
        private Integer readTimeout = 60 ;

        // 写入超时时间(秒)
        private Integer writeTimeout = 60 ;

        // 额外参数，用于扩展配置
        private Map<String, Object> extraParams;

        // OkHttp客户端实例
        private transient OkHttpClient okHttpClient;


        /**
         * 每秒最大请求数（令牌数）
         * 默认每秒10个请求
         */
        private double maxRequestsPerSecond = 10.0;

        /**
         * 获取限流器实例
         */
        private RateLimiter rateLimiter;


        private Boolean enableThink;

        public RateLimiter getRateLimiter() {
                if (rateLimiter == null) {
                        this.rateLimiter = RateLimiter.create(maxRequestsPerSecond);
                }
                return rateLimiter;
        }
        /**
         * 获取配置的OkHttpClient实例，如果不存在则创建
         * @return 配置好的OkHttpClient实例
         */
        public OkHttpClient getOkHttpClient() {
            if (okHttpClient == null) {
                okHttpClient = new OkHttpClient.Builder()
                        .connectTimeout(connectTimeout, TimeUnit.SECONDS)
                        .readTimeout(readTimeout, TimeUnit.SECONDS)
                        .writeTimeout(writeTimeout, TimeUnit.SECONDS)
                        .build();
            }
            return okHttpClient;
        }

}
