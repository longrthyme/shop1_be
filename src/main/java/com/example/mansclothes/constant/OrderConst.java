package com.example.mansclothes.constant;

public class OrderConst {
    public static final String STATUS_PENDING = "PENDING"; // chờ xác nhận
    public static final String STATUS_PROCESSING = "PROCESSING"; // đã xác nhận
    public static final String STATUS_COMPLETED = "COMPLETED"; // đã hoàn thành
    public static final String STATUS_CANCELLED = "CANCELED"; // đã hủy
    public static final String STATUS_REFUNDED = "REFUNDED"; // đã hoàn tiền
    public static final String STATUS_REJECTED = "REJECTED"; // đã từ chối
    public static final String STATUS_SHIPPING = "SHIPPING"; // đang giao hàng
    public static final String STATUS_CANCEL_SHIPPING = "CANCEL_SHIPPING"; // huỷ giao hàng

    // đã nhận hàng
    public static final String STATUS_RECEIVED = "RECEIVED"; // đã nhận hàng

    public static final String TYPE_ONLINE = "ONLINE"; // mua ONL
    public static final String TYPE_OFF = "OFFLINE"; // mua tại CH
    public static final String TYPE_ = ".."; // mua tại CH nhưng chon ship


}
