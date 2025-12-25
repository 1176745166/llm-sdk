package com.wzh.model.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;
import org.springframework.data.mongodb.core.mapping.Document;


/**
 * @author wzh
 */
@ToString
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document("token_log")

public  class TokenLog {

    @JsonProperty("_id")
    private String id;

    @NotBlank(message = "reqId不能为空")
    @JsonProperty("req_id")
    private String reqId;

    @JsonProperty("model_name")
    private String modelName;

    @NotBlank(message = "consumptionType不能为空")
    @JsonProperty("consumption_type")
    private String consumptionType;

    @PositiveOrZero(message = "reqToken不能小于0")
    @JsonProperty("req_token")
    private int reqToken;

    @PositiveOrZero(message = "respToken不能小于0")
    @JsonProperty("resp_token")
    private int respToken;

    @PositiveOrZero(message = "totalToken不能小于0")
    @JsonProperty("total_token")
    private int totalToken;

    @PositiveOrZero(message = "costTime不能小于0")
    @JsonProperty("cost_time")
    private Long costTime;

    @NotNull(message = "startTime不能为空")
    @JsonProperty("start_time")
    private Long startTime;

    @NotNull(message = "endTime不能为空")
    @JsonProperty("end_time")
    private Long endTime;

    @JsonProperty("meta")
    private Object meta;

//    /**
//     * 项目名称，用于区分不同项目的日志序列化策略
//     */
//    @JsonProperty("project_name")
//    private ProjectName projectName;

}
