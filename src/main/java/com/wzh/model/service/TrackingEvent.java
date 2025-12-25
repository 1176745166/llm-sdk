package com.wzh.model.service;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;
import java.util.Map;

/**
 * @author wzh
 */
@Document(collection = "track_logs")
@Data
public class TrackingEvent {

    @Id
    private String id;

    private String eventType;

    private String requestId;
    private String platform;
    private String userId;
    private UserInfo userInfo;
    private String appName;
    private Date eventTime;
    private Boolean feedback;
    // 业务字段(动态)
    private Map<String, Object> eventData;

    @Data
    public static class UserInfo {
        private String employeeId;
        private String department;
    }
}
