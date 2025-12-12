package com.operation.log.service.impl;

import com.operation.log.model.Operator;

import com.operation.log.service.IOperatorGetService;

public class DefaultOperatorGetServiceImpl implements IOperatorGetService {
    @Override
    public Operator getUser() {
        return new Operator("system", "默认管理员");
    }
}
