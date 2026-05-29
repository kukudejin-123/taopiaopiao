package com.taopiaopiao.Controller;

import com.taopiaopiao.Entity.CouponInfo;
import com.taopiaopiao.Entity.MovieSchedule;
import com.taopiaopiao.Entity.OrderInfo;
import com.taopiaopiao.Entity.OrderSeat;
import com.taopiaopiao.Entity.SeatInfo;
import com.taopiaopiao.Entity.UserInfo;
import com.taopiaopiao.Service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
public class OrderController {

    private static final int POINTS_RATE = 10;
    private static final int POINTS_TO_YUAN = 100;

    @Autowired
    private OrderService orderService;
    @Autowired
    private ScheduleService scheduleService;
    @Autowired
    private SeatService seatService;
    @Autowired
    private UserService userService;
    @Autowired
    private CouponService couponService;

    @GetMapping("/schedule/{id}/seats")
    public String seatSelection(@PathVariable Long id, Model model) {
        MovieSchedule schedule = scheduleService.getScheduleById(id);
        if (schedule == null) return "redirect:/";
        model.addAttribute("schedule", schedule);

        List<SeatInfo> allSeats = seatService.getSeatsByHallId(schedule.getHallId());
        List<Long> soldSeatIds = seatService.getSoldSeatIds(id);

        Map<String, List<SeatInfo>> seatsByRow = new LinkedHashMap<>();
        for (SeatInfo seat : allSeats) {
            seatsByRow.computeIfAbsent(seat.getRowNo(), k -> new ArrayList<>()).add(seat);
        }

        model.addAttribute("allSeats", allSeats);
        model.addAttribute("soldSeatIds", soldSeatIds);
        model.addAttribute("seatsByRow", seatsByRow);
        return "seat_selection";
    }

    @PostMapping("/order/confirm")
    public String orderConfirm(@RequestParam Long scheduleId,
                                @RequestParam String seatIds,
                                HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        MovieSchedule schedule = scheduleService.getScheduleById(scheduleId);
        if (schedule == null) return "redirect:/";

        String[] seatIdArr = seatIds.split(",");
        List<Long> seatIdList = new ArrayList<>();
        for (String sid : seatIdArr) {
            seatIdList.add(Long.parseLong(sid.trim()));
        }

        BigDecimal totalAmount = schedule.getPrice().multiply(BigDecimal.valueOf(seatIdList.size()));

        List<SeatInfo> seats = seatService.getSeatsByHallId(schedule.getHallId());
        StringBuilder seatDesc = new StringBuilder();
        for (Long sid : seatIdList) {
            for (SeatInfo seat : seats) {
                if (seat.getId().equals(sid)) {
                    if (seatDesc.length() > 0) seatDesc.append("、");
                    seatDesc.append(seat.getRowNo()).append("排").append(seat.getColNo()).append("座");
                    break;
                }
            }
        }

        UserInfo user = userService.getUserById(userId);
        List<CouponInfo> coupons = couponService.getAvailableCoupons(userId);

        model.addAttribute("schedule", schedule);
        model.addAttribute("seatIds", seatIds);
        model.addAttribute("seatDesc", seatDesc.toString());
        model.addAttribute("seatCount", seatIdList.size());
        model.addAttribute("totalAmount", totalAmount);
        model.addAttribute("user", user);
        model.addAttribute("loginUser", user);
        model.addAttribute("coupons", coupons);
        model.addAttribute("pointsRate", POINTS_RATE);
        model.addAttribute("pointsToYuan", POINTS_TO_YUAN);
        return "order_confirm";
    }

    @PostMapping("/order/create")
    public String createOrder(@RequestParam Long scheduleId,
                               @RequestParam String seatIds,
                               @RequestParam(required = false) Long userCouponId,
                               @RequestParam(defaultValue = "0") int pointsUsed,
                               HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        MovieSchedule schedule = scheduleService.getScheduleById(scheduleId);
        if (schedule == null) return "redirect:/";

        String[] seatIdArr = seatIds.split(",");
        List<Long> seatIdList = new ArrayList<>();
        for (String sid : seatIdArr) {
            seatIdList.add(Long.parseLong(sid.trim()));
        }

        BigDecimal seatPrice = schedule.getPrice();
        BigDecimal subtotal = seatPrice.multiply(BigDecimal.valueOf(seatIdList.size()));

        Long couponId = null;
        BigDecimal couponDiscount = BigDecimal.ZERO;
        if (userCouponId != null && userCouponId > 0) {
            CouponInfo coupon = couponService.getCouponByUserCouponId(userCouponId);
            if (coupon != null) {
                couponDiscount = couponService.calculateDiscount(coupon, subtotal);
                couponService.useCoupon(userCouponId);
                couponId = userCouponId;
            }
        }

        BigDecimal pointsDeduction = BigDecimal.ZERO;
        if (pointsUsed > 0) {
            pointsDeduction = BigDecimal.valueOf(pointsUsed).divide(BigDecimal.valueOf(POINTS_TO_YUAN), 2, BigDecimal.ROUND_HALF_UP);
            userService.deductPoints(userId, pointsUsed);
        }

        BigDecimal totalAmount = subtotal.subtract(couponDiscount).subtract(pointsDeduction);
        if (totalAmount.compareTo(BigDecimal.ZERO) < 0) totalAmount = BigDecimal.ZERO;

        int pointsEarned = totalAmount.multiply(BigDecimal.valueOf(POINTS_RATE)).intValue();

        OrderInfo order = orderService.createOrder(userId, scheduleId, totalAmount, seatIdList, seatPrice,
                couponId, pointsUsed, pointsEarned);

        return "redirect:/order/" + order.getId();
    }

    @GetMapping("/order/{id}")
    public String orderDetail(@PathVariable Long id, HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        OrderInfo order = orderService.getOrderById(id);
        if (order == null || !order.getUserId().equals(userId)) return "redirect:/orders";

        List<OrderSeat> orderSeats = orderService.getOrderSeats(id);
        if ((order.getSeatsInfo() == null || order.getSeatsInfo().isEmpty()) && orderSeats != null) {
            StringBuilder sb = new StringBuilder();
            for (OrderSeat os : orderSeats) {
                if (sb.length() > 0) sb.append("、");
                sb.append(os.getRowNo()).append("排").append(os.getColNo()).append("座");
            }
            order.setSeatsInfo(sb.toString());
        }

        model.addAttribute("order", order);
        model.addAttribute("orderSeats", orderSeats);
        model.addAttribute("canRefund", orderService.canRefund(order));

        if (order.getStatus() == 0) {
            long createdTs = order.getCreateTime() != null ?
                    order.getCreateTime().getYear() > 0 ?
                        java.sql.Timestamp.valueOf(order.getCreateTime()).getTime() :
                        System.currentTimeMillis() - 25 * 60 * 1000
                    : System.currentTimeMillis();
            long remaining = (createdTs + 30 * 60 * 1000) - System.currentTimeMillis();
            model.addAttribute("remainingSeconds", Math.max(0, remaining / 1000));
        } else {
            model.addAttribute("remainingSeconds", 0);
        }

        return "order_detail";
    }

    @PostMapping("/order/{id}/pay")
    public String payOrder(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        boolean success = orderService.payOrder(id);
        if (success) {
            redirectAttributes.addFlashAttribute("message", "支付成功！");
        } else {
            redirectAttributes.addFlashAttribute("error", "支付失败，订单可能已过期");
        }
        return "redirect:/order/" + id;
    }

    @GetMapping("/order/{id}/refund")
    public String refundConfirm(@PathVariable Long id, HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        OrderInfo order = orderService.getOrderById(id);
        if (order == null || !order.getUserId().equals(userId) || !orderService.canRefund(order)) {
            return "redirect:/order/" + id;
        }

        int earnedPoints = order.getTotalAmount().multiply(BigDecimal.valueOf(POINTS_RATE)).intValue();
        model.addAttribute("order", order);
        model.addAttribute("earnedPoints", earnedPoints);
        model.addAttribute("refundPoints", order.getPointsUsed());
        model.addAttribute("hasCouponRefund", order.getCouponId() != null && order.getCouponId() > 0);
        return "order_refund";
    }

    @PostMapping("/order/{id}/refund")
    public String doRefund(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        boolean success = orderService.refundOrder(id);
        if (success) {
            redirectAttributes.addFlashAttribute("message", "退款成功！积分和优惠券已返还");
        } else {
            redirectAttributes.addFlashAttribute("error", "退款失败，可能已超过退款时间");
        }
        return "redirect:/order/" + id;
    }

    @PostMapping("/order/{id}/delete")
    public String deleteOrder(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        boolean success = orderService.deleteOrder(id);
        if (success) {
            redirectAttributes.addFlashAttribute("message", "订单已删除");
        } else {
            redirectAttributes.addFlashAttribute("error", "删除失败");
        }
        return "redirect:/orders";
    }

    @GetMapping("/orders")
    public String orderList(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        List<OrderInfo> orders = orderService.getOrdersByUserId(userId);
        for (OrderInfo order : orders) {
            if ((order.getSeatsInfo() == null || order.getSeatsInfo().isEmpty())) {
                List<OrderSeat> seats = orderService.getOrderSeats(order.getId());
                if (seats != null) {
                    StringBuilder sb = new StringBuilder();
                    for (OrderSeat os : seats) {
                        if (sb.length() > 0) sb.append("、");
                        sb.append(os.getRowNo()).append("排").append(os.getColNo()).append("座");
                    }
                    order.setSeatsInfo(sb.toString());
                }
            }
        }
        UserInfo user = userService.getUserById(userId);
        model.addAttribute("orders", orders);
        model.addAttribute("user", user);
        return "order_list";
    }

    @PostMapping("/order/reset")
    public String resetData(HttpSession session, RedirectAttributes redirectAttributes) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        orderService.resetUserData(userId);
        redirectAttributes.addFlashAttribute("message", "数据已重置");
        return "redirect:/orders";
    }
}
