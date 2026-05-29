package com.taopiaopiao.Service;

import com.taopiaopiao.Entity.CouponInfo;
import com.taopiaopiao.Mapper.CouponInfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CouponService {

    @Autowired
    private CouponInfoMapper couponInfoMapper;

    public List<CouponInfo> getAvailableCoupons(Long userId) {
        return couponInfoMapper.findAvailableByUserId(userId);
    }

    public List<CouponInfo> getAllCoupons(Long userId) {
        return couponInfoMapper.findAllByUserId(userId);
    }

    public int countAvailableCoupons(Long userId) {
        return couponInfoMapper.countAvailableByUserId(userId);
    }

    public CouponInfo getCouponById(Long id) {
        return couponInfoMapper.findById(id);
    }

    public CouponInfo getCouponByUserCouponId(Long userCouponId) {
        return couponInfoMapper.findByUserCouponId(userCouponId);
    }

    public BigDecimal calculateDiscount(CouponInfo coupon, BigDecimal totalAmount) {
        if (coupon == null) return BigDecimal.ZERO;
        if (totalAmount.compareTo(coupon.getMinAmount()) < 0) return BigDecimal.ZERO;

        if (coupon.getType() == 1) {
            // 满减：直接减discount金额
            return coupon.getDiscount().min(totalAmount);
        } else if (coupon.getType() == 2) {
            // 折扣：discount=0.8表示8折，优惠=原价*(1-discount)
            BigDecimal discountRate = BigDecimal.ONE.subtract(coupon.getDiscount());
            return totalAmount.multiply(discountRate).setScale(2, BigDecimal.ROUND_HALF_UP);
        }
        return BigDecimal.ZERO;
    }

    public void useCoupon(Long userCouponId) {
        couponInfoMapper.useCoupon(userCouponId);
    }
}
