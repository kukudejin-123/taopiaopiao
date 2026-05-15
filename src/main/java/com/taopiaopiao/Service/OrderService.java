package com.taopiaopiao.Service;

import com.taopiaopiao.Entity.OrderInfo;
import com.taopiaopiao.Entity.OrderSeat;
import com.taopiaopiao.Mapper.OrderInfoMapper;
import com.taopiaopiao.Mapper.OrderSeatMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Service
public class OrderService {

    @Autowired
    private OrderInfoMapper orderInfoMapper;

    @Autowired
    private OrderSeatMapper orderSeatMapper;

    @Transactional
    public OrderInfo createOrder(Long userId, Long scheduleId, BigDecimal totalAmount,
                                  List<Long> seatIds, BigDecimal seatPrice) {
        OrderInfo order = new OrderInfo();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setScheduleId(scheduleId);
        order.setTotalAmount(totalAmount);
        order.setStatus(1); // 已支付
        order.setPayType("微信");
        orderInfoMapper.insert(order);

        for (Long seatId : seatIds) {
            OrderSeat os = new OrderSeat();
            os.setOrderId(order.getId());
            os.setSeatId(seatId);
            os.setPrice(seatPrice);
            os.setStatus(1);
            orderSeatMapper.insert(os);
        }
        return order;
    }

    public List<OrderInfo> getOrdersByUserId(Long userId) {
        return orderInfoMapper.findByUserId(userId);
    }

    public OrderInfo getOrderById(Long id) {
        return orderInfoMapper.findById(id);
    }

    public List<OrderSeat> getOrderSeats(Long orderId) {
        return orderSeatMapper.findByOrderId(orderId);
    }

    private String generateOrderNo() {
        return "ORD" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date()) +
               String.format("%04d", (int)(Math.random() * 10000));
    }
}
