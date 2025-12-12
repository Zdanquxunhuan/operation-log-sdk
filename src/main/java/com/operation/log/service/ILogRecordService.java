package com.operation.log.service;

import com.operation.log.model.LogRecordDTO;

public interface ILogRecordService {
    void record(LogRecordDTO logRecord);
}
