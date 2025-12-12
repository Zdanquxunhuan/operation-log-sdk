package com.operation.log.demo;

import com.operation.log.service.IParseFunction;
import org.springframework.stereotype.Component;

@Component
public class UserParseFunction implements IParseFunction {
    @Override
    public String functionName() {
        return "getUserName"; // 函数名
    }

    @Override
    public String apply(String userId) {
        // 模拟查库
        return "用户_" + userId;
    }
}
