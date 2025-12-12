package com.operation.log.demo;

import javax.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DemoController {

    @Resource
    private OrderService orderService;

    @GetMapping("/test")
    public String test() {
        orderService.update(new OrderService.OrderRequest("1001", "新地址(望京)"));
        return "success";
    }
}
