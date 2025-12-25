package com.wzh.model.model.request;

import lombok.Data;

import java.util.Date;
import java.util.Map;
/**
 * @author wzh
 */
@Data
public class TrackingRequest {
    private String eventType;
    private String requestId;
    private String platform;
    private String userId;
    private UserInfo userInfo;
    private String appName;
    private Date eventTime;
    private String question;
    private String answer;
    private Boolean feedback;
    private Map<String, Object> eventData;

    @Data
    public static class UserInfo {
        private String employeeId;
        private String department;
    }
}