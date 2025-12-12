package com.operation.log.annotation;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
public @interface LogRecord {
    String success();
    String fail() default "";
    String operator() default "";
    String bizNo();
    String category() default "";
    String detail() default "";
    String condition() default "";
}
