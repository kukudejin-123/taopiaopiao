package com.taopiaopiao.Service;

import com.taopiaopiao.Entity.OrderInfo;
import com.taopiaopiao.Entity.OrderSeat;
import com.taopiaopiao.Mapper.CouponInfoMapper;
import com.taopiaopiao.Mapper.OrderInfoMapper;
import com.taopiaopiao.Mapper.OrderSeatMapper;
import com.taopiaopiao.Mapper.UserInfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Service
public class OrderService {

    private static final int POINTS_RATE = 10;

    @Autowired
    private OrderInfoMapper orderInfoMapper;
    @Autowired
    private OrderSeatMapper orderSeatMapper;
    @Autowired
    private UserInfoMapper userInfoMapper;
    @Autowired
    private CouponInfoMapper couponInfoMapper;

    @Transactional
    public OrderInfo createOrder(Long userId, Long scheduleId, BigDecimal totalAmount,
                                  List<Long> seatIds, BigDecimal seatPrice,
                                  Long couponId, Integer pointsUsed, Integer pointsEarned) {
        OrderInfo order = new OrderInfo();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setScheduleId(scheduleId);
        order.setTotalAmount(totalAmount);
        order.setStatus(0);
        order.setPayType("微信");
        order.setCouponId(couponId);
        order.setPointsUsed(pointsUsed);
        order.setPointsEarned(pointsEarned);
        orderInfoMapper.insert(order);

        for (Long seatId : seatIds) {
            OrderSeat os = new OrderSeat();
            os.setOrderId(order.getId());
            os.setSeatId(seatId);
            os.setPrice(seatPrice);
            orderSeatMapper.insert(os);
        }
        return order;
    }

    @Transactional
    public boolean payOrder(Long orderId) {
        OrderInfo order = orderInfoMapper.findById(orderId);
        if (order == null || order.getStatus() != 0) return false;

        orderInfoMapper.payOrder(orderId, "微信");

        int earnedPoints = order.getTotalAmount().multiply(BigDecimal.valueOf(POINTS_RATE)).intValue();
        if (earnedPoints > 0) {
            userInfoMapper.addPoints(order.getUserId(), earnedPoints);
        }
        return true;
    }

    @Transactional
    public boolean refundOrder(Long orderId) {
        OrderInfo order = orderInfoMapper.findById(orderId);
        if (order == null || order.getStatus() != 1) return false;

        if (order.getStartTime() != null) {
            LocalDateTime deadline = order.getStartTime().minusHours(2);
            if (LocalDateTime.now().isAfter(deadline)) return false;
        }

        int earnedPoints = order.getTotalAmount().multiply(BigDecimal.valueOf(POINTS_RATE)).intValue();
        if (earnedPoints > 0) {
            userInfoMapper.deductPoints(order.getUserId(), earnedPoints);
        }

        if (order.getPointsUsed() != null && order.getPointsUsed() > 0) {
            userInfoMapper.addPoints(order.getUserId(), order.getPointsUsed());
        }

        if (order.getCouponId() != null && order.getCouponId() > 0) {
            couponInfoMapper.refundCoupon(order.getCouponId());
        }

        orderInfoMapper.updateStatus(orderId, 3);
        return true;
    }

    public boolean canRefund(OrderInfo order) {
        if (order == null || order.getStatus() != 1) return false;
        if (order.getStartTime() == null) return true;
        LocalDateTime deadline = order.getStartTime().minusHours(2);
        return LocalDateTime.now().isBefore(deadline);
    }

    public int cancelExpiredOrders() {
        return orderInfoMapper.cancelExpiredOrders();
    }

    @Transactional
    public boolean cancelOrder(Long orderId) {
        OrderInfo order = orderInfoMapper.findById(orderId);
        if (order == null || order.getStatus() != 0) return false;

        if (order.getPointsUsed() != null && order.getPointsUsed() > 0) {
            userInfoMapper.addPoints(order.getUserId(), order.getPointsUsed());
        }
        if (order.getCouponId() != null && order.getCouponId() > 0) {
            couponInfoMapper.refundCoupon(order.getCouponId());
        }

        orderInfoMapper.updateStatus(orderId, 2);
        return true;
    }

    public boolean deleteOrder(Long orderId) {
        OrderInfo order = orderInfoMapper.findById(orderId);
        if (order == null) return false;
        if (order.getStatus() == 0 || order.getStatus() == 2) {
            orderSeatMapper.deleteByOrderId(orderId);
            return orderInfoMapper.deleteById(orderId) > 0;
        }
        return false;
    }

    @Transactional
    public void resetUserData(Long userId) {
        orderSeatMapper.deleteByUserId(userId);
        orderInfoMapper.deleteByUserId(userId);
        userInfoMapper.resetPoints(userId);
        couponInfoMapper.refundAllByUserId(userId);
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