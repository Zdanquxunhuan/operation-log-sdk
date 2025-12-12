package com.operation.log.demo;

import com.operation.log.annotation.LogRecord;
import com.operation.log.context.LogRecordContext;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    // 重点看这里：
    // 1. 中文和 #{} 混合
    // 2. #functionService.execute('queryOldAddress', ...) 会被自动识别并在方法执行前调用
    @LogRecord(
            success = "修改地址：从【#{#functionService.execute('queryOldAddress', #request.id)}】改为【#{#request.newAddr}】",
            bizNo = "#request.id",
            category = "ORDER"
    )
    public void update(OrderRequest request) {
        System.out.println(">>> 执行业务逻辑: 更新数据库...");
    }

    public static class OrderRequest {
        public String id;
        public String newAddr;
        public OrderRequest(String id, String newAddr) { this.id = id; this.newAddr = newAddr; }
    }
}
