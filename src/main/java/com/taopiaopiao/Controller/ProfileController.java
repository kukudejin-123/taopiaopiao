package com.taopiaopiao.Controller;

import com.taopiaopiao.Entity.CouponInfo;
import com.taopiaopiao.Entity.OrderInfo;
import com.taopiaopiao.Entity.OrderSeat;
import com.taopiaopiao.Entity.UserInfo;
import com.taopiaopiao.Service.CouponService;
import com.taopiaopiao.Service.OrderService;
import com.taopiaopiao.Service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class ProfileController {

    @Autowired
    private UserService userService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private CouponService couponService;

    @GetMapping("/my")
    public String myPage(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }

        UserInfo user = userService.getUserById(userId);
        int couponCount = couponService.countAvailableCoupons(userId);
        List<CouponInfo> allCoupons = couponService.getAllCoupons(userId);

        List<OrderInfo> orders = orderService.getOrdersByUserId(userId);
        for (OrderInfo order : orders) {
            List<OrderSeat> seats = orderService.getOrderSeats(order.getId());
            StringBuilder sb = new StringBuilder();
            for (OrderSeat seat : seats) {
                if (sb.length() > 0) sb.append("、");
                if (seat.getRowNo() != null) {
                    sb.append(seat.getRowNo()).append("排").append(seat.getColNo()).append("座");
                }
            }
            order.setSeatsInfo(sb.length() > 0 ? sb.toString() : "无");
        }

        model.addAttribute("user", user);
        model.addAttribute("loginUser", user);
        model.addAttribute("couponCount", couponCount);
        model.addAttribute("allCoupons", allCoupons);
        model.addAttribute("orders", orders);
        return "profile";
    }
}
