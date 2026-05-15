package com.taopiaopiao.Controller;

import com.taopiaopiao.Entity.MovieSchedule;
import com.taopiaopiao.Entity.OrderInfo;
import com.taopiaopiao.Entity.OrderSeat;
import com.taopiaopiao.Entity.SeatInfo;
import com.taopiaopiao.Entity.UserInfo;
import com.taopiaopiao.Service.OrderService;
import com.taopiaopiao.Service.ScheduleService;
import com.taopiaopiao.Service.SeatService;
import com.taopiaopiao.Service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class OrderController {

    @Autowired
    private ScheduleService scheduleService;

    @Autowired
    private SeatService seatService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    @GetMapping("/schedule/{scheduleId}/seats")
    public String selectSeats(@PathVariable Long scheduleId, Model model, HttpSession session) {
        MovieSchedule schedule = scheduleService.getScheduleById(scheduleId);
        if (schedule == null) {
            return "redirect:/";
        }

        List<SeatInfo> allSeats = seatService.getSeatsByHallId(schedule.getHallId());
        List<Long> soldSeatIds = seatService.getSoldSeatIds(scheduleId);

        Map<String, List<SeatInfo>> seatsByRow = allSeats.stream()
                .collect(Collectors.groupingBy(SeatInfo::getRowNo,
                        Collectors.mapping(s -> s, Collectors.toList())));

        model.addAttribute("schedule", schedule);
        model.addAttribute("seatsByRow", seatsByRow);
        model.addAttribute("soldSeatIds", soldSeatIds);
        Object userId = session.getAttribute("userId");
        if (userId != null) {
            model.addAttribute("loginUser", userService.getUserById((Long) userId));
        }
        return "seat_selection";
    }

    @PostMapping("/order/confirm")
    public String confirmOrder(@RequestParam Long scheduleId,
                                @RequestParam String seatIds,
                                Model model,
                                HttpSession session) {
        MovieSchedule schedule = scheduleService.getScheduleById(scheduleId);
        if (schedule == null) {
            return "redirect:/";
        }

        Long userId = (Long) session.getAttribute("userId");
        UserInfo user = userService.getUserById(userId);

        String[] seatIdArray = seatIds.split(",");
        List<Long> seatIdList = new ArrayList<>();
        for (String s : seatIdArray) {
            seatIdList.add(Long.parseLong(s.trim()));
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

        model.addAttribute("schedule", schedule);
        model.addAttribute("seatIds", seatIds);
        model.addAttribute("seatDesc", seatDesc.toString());
        model.addAttribute("seatCount", seatIdList.size());
        model.addAttribute("totalAmount", totalAmount);
        model.addAttribute("user", user);
        model.addAttribute("loginUser", user);
        return "order_confirm";
    }

    @PostMapping("/order/create")
    public String createOrder(@RequestParam Long scheduleId,
                               @RequestParam String seatIds,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            UserInfo user = userService.getUserById(userId);
            MovieSchedule schedule = scheduleService.getScheduleById(scheduleId);

            String[] seatIdArray = seatIds.split(",");
            List<Long> seatIdList = new ArrayList<>();
            for (String s : seatIdArray) {
                seatIdList.add(Long.parseLong(s.trim()));
            }

            BigDecimal totalAmount = schedule.getPrice().multiply(BigDecimal.valueOf(seatIdList.size()));

            OrderInfo order = orderService.createOrder(user.getId(), scheduleId, totalAmount,
                    seatIdList, schedule.getPrice());

            redirectAttributes.addFlashAttribute("success", true);
            redirectAttributes.addFlashAttribute("orderId", order.getId());
            return "redirect:/order/success";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "下单失败：" + e.getMessage());
            return "redirect:/";
        }
    }

    @GetMapping("/order/success")
    public String orderSuccess(Model model) {
        Object orderId = model.getAttribute("orderId");
        if (orderId == null) {
            return "redirect:/";
        }
        model.addAttribute("order", orderService.getOrderById((Long) orderId));
        return "order_success";
    }

    @GetMapping("/orders")
    public String orderList(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        UserInfo user = userService.getUserById(userId);
        List<OrderInfo> orders = orderService.getOrdersByUserId(userId);
        for (OrderInfo order : orders) {
            List<OrderSeat> seats = orderService.getOrderSeats(order.getId());
            StringBuilder sb = new StringBuilder();
            for (OrderSeat seat : seats) {
                if (sb.length() > 0) sb.append("、");
                if (seat.getRowNo() != null) {
                    sb.append(seat.getRowNo()).append("排").append(seat.getColNo()).append("座");
                } else {
                    sb.append(seat.getSeatId());
                }
            }
            order.setSeatsInfo(sb.length() > 0 ? sb.toString() : "无");
        }
        model.addAttribute("orders", orders);
        model.addAttribute("user", user);
        model.addAttribute("loginUser", user);
        return "order_list";
    }
}
