package com.operation.log.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Operator {
    private String operatorId;
    private String operatorName;

    public Operator(String system) {
        this.operatorName = system;
    }
}
