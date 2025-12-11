package com.example.mansclothes.base.entity;

import com.example.mansclothes.constant.VoucherConst;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import java.util.Random;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Setter
@Getter
@Entity
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
public class Voucher extends BaseEntity {
    private String name; // tên voucher
    private String code; // mã voucher
    private Integer discount; // phần trăm giảm giá
    private Integer minTotal; // số tiền tối thiểu để sử dụng voucher
    private Integer maxDiscount; // số tiền tối đa được giảm
    private Integer maxUsage; // số lần sử dụng tối đa'
    @Column(name = "`usage`")
    private Integer usage; // số lần đã sử dụng
    private String status;

    @Temporal(TemporalType.TIMESTAMP)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm")
    private Date startDate; // ngày bắt đầu

    @Temporal(TemporalType.TIMESTAMP)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm")
    private Date endDate; // ngày kết thúc

    private String description; // mô tả
    @Column(name = "`type`")
    private String type; // discount, fixed


    @Override
    public void prePersist() {
        super.prePersist();
        if (this.usage == null) {
            this.usage = 0;
        }
        if (this.status == null) {
            this.status = VoucherConst.STATUS_ACTIVE;
        }
        // Tự động sinh mã voucher nếu chưa có mã
        if (this.code == null || this.code.isEmpty()) {
            this.code = generateVoucherCode();
        }
    }
    private String generateVoucherCode() {
        int length = 8; // Độ dài mã voucher
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        Random random = new Random();
        StringBuilder voucherCode = new StringBuilder();

        for (int i = 0; i < length; i++) {
            int index = random.nextInt(characters.length());
            voucherCode.append(characters.charAt(index));
        }

        return voucherCode.toString();
    }
    public int getDiscountValue(int total) {
        if (total < this.minTotal) {
            return 0; // Không đủ điều kiện để sử dụng voucher
        }
        int discountValue;
        if (this.type.equals(VoucherConst.TYPE_FIXED)) {
            discountValue = this.discount; // Giảm giá cố định
        } else {
            discountValue = (int) ((this.discount / 100.0) * total);
            if (discountValue > this.maxDiscount) {
                discountValue = this.maxDiscount; // Giới hạn số tiền giảm tối đa
            }// Giảm giá phần trăm
        }
        return discountValue;
    }

    public String getStatus() {
        Date currentDate = new Date();
        if (this.usage != null && this.maxUsage != null && this.usage >= this.maxUsage) {
            return VoucherConst.STATUS_OUT_OF_STOCK; // Hoặc "OUT_OF_STOCK"
        }
        // Ưu tiên trạng thái đã được lưu trong cơ sở dữ liệu
        if (this.status != null && !this.status.equals(VoucherConst.STATUS_ACTIVE)) {
            return this.status; // Trả về trạng thái hiện tại nếu không phải ACTIVE
        }

        // Kiểm tra trạng thái "Sắp diễn ra"
        if (this.startDate != null && this.startDate.after(currentDate)) {
            return VoucherConst.STATUS_TT; // Sắp diễn ra
        }
        // Kiểm tra trạng thái "Đang hoạt động"
        else if (this.startDate != null && this.startDate.before(currentDate) &&
                this.endDate != null && this.endDate.after(currentDate)) {
            return VoucherConst.STATUS_ACTIVE; // Đang hoạt động
        }
        // Kiểm tra trạng thái "Ngừng hoạt động"
        else if (this.endDate != null && this.endDate.before(currentDate)) {
            return VoucherConst.STATUS_INACTIVE; // Ngừng hoạt động
        }

        // Mặc định trả về trạng thái hiện tại
        return this.status;
    }

}
