package com.operation.log.service;

public interface IParseFunction {
    String functionName();
    String apply(String value);
    // 如果为 true，框架会在方法执行前预先运行此函数，常用于查询修改前的旧值
    default boolean executeBefore() {
        return false;
    }
}