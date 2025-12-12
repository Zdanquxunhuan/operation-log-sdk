package com.operation.log.demo;

import com.operation.log.service.IParseFunction;
import org.springframework.stereotype.Component;

@Component
public class QueryOldAddressFunction implements IParseFunction {
    @Override
    public String functionName() { return "queryOldAddress"; }

    @Override // 开启前置执行
    public boolean executeBefore() { return true; }

    @Override
    public String apply(String id) {
        // 模拟数据库查询旧值
        System.out.println(">>> 正在执行前置查询，ID: " + id);
        return "旧地址(中关村)";
    }
}
