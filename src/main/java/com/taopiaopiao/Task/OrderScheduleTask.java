package com.taopiaopiao.Task;

import com.taopiaopiao.Service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OrderScheduleTask {

    private static final Logger log = LoggerFactory.getLogger(OrderScheduleTask.class);

    @Autowired
    private OrderService orderService;

    @Scheduled(fixedRate = 60000)
    public void cancelExpiredOrders() {
        int count = orderService.cancelExpiredOrders();
        if (count > 0) {
            log.info("自动取消了 {} 个超时未支付订单", count);
        }
    }
}