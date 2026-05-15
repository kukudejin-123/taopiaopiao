package com.taopiaopiao.Entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class OrderSeat {
    private Long id;
    private Long orderId;
    private Long seatId;
    private BigDecimal price;
    private Integer status;
    private LocalDateTime createTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public Long getSeatId() { return seatId; }
    public void setSeatId(Long seatId) { this.seatId = seatId; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    // JOIN fields from seat_info
    private String rowNo;
    private Integer colNo;

    public String getRowNo() { return rowNo; }
    public void setRowNo(String rowNo) { this.rowNo = rowNo; }
    public Integer getColNo() { return colNo; }
    public void setColNo(Integer colNo) { this.colNo = colNo; }
}
