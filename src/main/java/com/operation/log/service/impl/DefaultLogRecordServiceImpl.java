package com.operation.log.service.impl;

import com.operation.log.model.LogRecordDTO;
import com.operation.log.service.ILogRecordService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DefaultLogRecordServiceImpl implements ILogRecordService {
    @Override
    public void record(LogRecordDTO logRecord) {
        log.info("【操作日志落库-默认实现】: {}", logRecord);
    }
}
