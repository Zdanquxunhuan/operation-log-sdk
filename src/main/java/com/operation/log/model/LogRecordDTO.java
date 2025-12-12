package com.operation.log.model;

import lombok.Builder;
import lombok.Data;

import java.util.Date;

@Data
@Builder
public class LogRecordDTO {
    private String tenant;
    private String bizNo;
    private String operator;
    private String action;
    private String category;
    private String detail;
    private boolean success;
    private String errorMsg;
    private Date createTime;
}
