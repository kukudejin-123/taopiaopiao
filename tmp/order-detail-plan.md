# 订单详情功能实现计划

## 功能清单

1. **订单详情页面** - 展示完整订单信息，根据状态显示不同按钮
2. **付款功能** - 未支付订单可付款（扣积分）
3. **退款功能** - 已支付且电影开场2小时前可退款（返还积分+优惠券）
4. **30分钟自动取消** - 待支付订单超时自动取消
5. **删除订单** - 待支付/已取消订单可删除
6. **数据重置** - 清除所有订单，重置积分和优惠券

---

## 实现步骤

### 第1步：数据库变更

在 order_info 表增加 `status` 语义扩展和 `coupon_id` 字段：

```sql
-- status: 0=待支付, 1=已支付, 2=已取消, 3=已退款
-- 新增 coupon_id 字段记录使用的优惠券（退款时需要返还）
ALTER TABLE order_info ADD COLUMN coupon_id BIGINT DEFAULT NULL COMMENT '使用的优惠券ID(user_coupon表)';
-- 新增 points_used 字段记录使用的积分（退款时需要返还）
ALTER TABLE order_info ADD COLUMN points_used INT DEFAULT 0 COMMENT '使用的积分数量';
-- 新增 points_earned 字段记录奖励的积分（退款时需要扣回）
ALTER TABLE order_info ADD COLUMN points_earned INT DEFAULT 0 COMMENT '奖励的积分数量';
```

### 第2步：Entity 变更

**OrderInfo.java** 新增字段：
- `couponId` (Long) - 使用的优惠券ID
- `pointsUsed` (Integer) - 使用积分数量
- `pointsEarned` (Integer) - 奖励积分数量

### 第3步：Mapper 层变更

**OrderInfoMapper.java** 新增方法：
```java
@Update("UPDATE order_info SET status=#{status}, update_time=NOW() WHERE id=#{id}")
int updateStatus(@Param("id") Long id, @Param("status") Integer status);

@Update("UPDATE order_info SET status=2, update_time=NOW() WHERE status=0 AND create_time < DATE_SUB(NOW(), INTERVAL 30 MINUTE)")
int cancelExpiredOrders();

@Delete("DELETE FROM order_info WHERE id=#{id} AND status IN (0, 2)")
int deleteById(@Param("id") Long id);

@Select("SELECT oi.*, m.name as movie_name, c.name as cinema_name, h.hall_name, ms.start_time " +
        "FROM order_info oi ... WHERE oi.id=#{id}")
OrderInfo findByIdWithDetails(@Param("id") Long id);
```

**OrderSeatMapper.java** 新增：
```java
@Delete("DELETE FROM order_seat WHERE order_id=#{orderId}")
int deleteByOrderId(@Param("orderId") Long orderId);
```

**CouponInfoMapper.java** 新增：
```java
@Update("UPDATE user_coupon SET status=0, used_at=NULL WHERE id=#{userCouponId}")
int refundCoupon(@Param("userCouponId") Long userCouponId);
```

### 第4步：Service 层变更

**OrderService.java** 新增方法：
- `payOrder(orderId, userId)` - 支付订单（扣积分、奖励积分）
- `refundOrder(orderId, userId)` - 退款（返还积分、返还优惠券、更新状态为3）
- `cancelExpiredOrders()` - 取消超时订单
- `deleteOrder(orderId, userId)` - 删除订单（仅待支付/已取消）

**退款逻辑**：
1. 校验订单属于当前用户
2. 校验订单状态为已支付
3. 校验电影开始时间 > 2小时后
4. 扣回奖励积分（pointsEarned）
5. 返还使用积分（pointsUsed）
6. 返还优惠券（user_coupon.status 改回0）
7. 更新订单状态为3（已退款）

### 第5步：Controller 层变更

**OrderController.java** 新增路由：
```
GET  /order/{id}           - 订单详情页
POST /order/{id}/pay       - 支付订单
GET  /order/{id}/refund    - 退款确认页
POST /order/{id}/refund    - 执行退款
POST /order/{id}/delete    - 删除订单
```

### 第6步：前端模板

**新增 order_detail.html**：
- 订单信息展示（电影名、影院、影厅、座位、时间、金额）
- 状态标签（待支付/已支付/已取消/已退款）
- 按钮逻辑：
  - 待支付(status=0)：显示「立即支付」按钮
  - 已支付(status=1)且开场>2h：显示「申请退款」按钮
  - 已支付(status=1)且开场<=2h：无操作按钮
  - 已取消(status=2)：显示「删除订单」按钮
  - 已退款(status=3)：无操作按钮

**新增 order_refund.html**：
- 退款确认弹窗/页面
- 显示退款详情（返还积分、返还优惠券、退款金额）

### 第7步：定时任务

使用 Spring `@Scheduled` 每1分钟检查超时订单：
```java
@Scheduled(fixedRate = 60000)
public void cancelExpiredOrders() {
    orderService.cancelExpiredOrders();
}
```

### 第8步：修改现有订单创建逻辑

在 OrderController.createOrder 中，将优惠券ID和使用积分数量保存到订单：
- 订单创建时 status=0（待支付）
- 保存 couponId 和 pointsUsed
- 点击付款后才执行积分扣减和奖励

### 第9步：数据重置

```sql
DELETE FROM order_seat;
DELETE FROM order_info;
UPDATE user_info SET points = 0;
UPDATE user_coupon SET status = 0, used_at = NULL WHERE status = 1;
```
