package com.example.mansclothes.utils;

import com.example.mansclothes.base.entity.Order;
import com.example.mansclothes.base.entity.OrderDetail;
import com.example.mansclothes.base.entity.ShippingAddress;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

@Component
public class EmailSender {

    private final JavaMailSender javaMailSender;

    // Existing template for order confirmation
    @Value("classpath:static/email_template/order_create.html")
    private Resource orderCreateTemplate;

    // New template for password reset
    @Value("classpath:static/email_template/reset_password.html")
    private Resource resetPasswordTemplate;

    public EmailSender(JavaMailSender javaMailSender) {
        this.javaMailSender = javaMailSender;
    }

    // Existing method - keep unchanged
    public void sendOrderCreate(Order order, ShippingAddress shippingAddress) throws IOException, MessagingException {
        File file = orderCreateTemplate.getFile();
        String content = Files.readString(file.toPath());

        content = content.replace("{{fullName}}", shippingAddress.getNguoiNhan());

        StringBuilder orderDetails = new StringBuilder();
        for (OrderDetail detail : order.getOrderDetails()) {
            orderDetails.append("<tr>")
                    .append("<td>").append(detail.getProductDetail().getProduct().getName()).append("</td>")
                    .append("<td>").append(detail.getQuantity()).append("</td>")
                    .append("<td>").append(detail.getPrice()).append("</td>")
                    .append("<td>").append(detail.getTotal()).append("</td>")
                    .append("</tr>");
        }
        orderDetails.append("<tr>")
                .append("<td colspan='3'>Phí vận chuyển</td>")
                .append("<td>").append(order.getShippingFee()).append("</td>")
                .append("</tr>");
        orderDetails.append("<tr>")
                .append("<td colspan='3'>Giảm giá</td>")
                .append("<td>").append(order.getDiscount()).append("</td>")
                .append("</tr>");

        content = content.replace("{{orderDetails}}", orderDetails.toString());
        content = content.replace("{{finalTotal}}", String.valueOf(order.getFinalTotal()));

        MimeMessage mimeMessage = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, StandardCharsets.UTF_8.name());
        helper.setTo(order.getEmail());
        helper.setSubject("Xác nhận Đơn hàng");
        helper.setText(content, true);
        javaMailSender.send(helper.getMimeMessage());
    }

    // NEW METHOD: Send Password Reset OTP Email
    public void sendResetPasswordOtp(String email, String otp) throws IOException, MessagingException {
        File file = resetPasswordTemplate.getFile();
        String content = Files.readString(file.toPath(), StandardCharsets.UTF_8);

        // Replace placeholders in the template
        content = content.replace("{{otp}}", otp);
        content = content.replace("{{email}}", email); // optional, if you want to show email

        MimeMessage mimeMessage = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, StandardCharsets.UTF_8.name());

        helper.setTo(email);
        helper.setSubject("Yêu cầu đặt lại mật khẩu - Mã OTP");
        helper.setText(content, true); // true = is HTML

        javaMailSender.send(mimeMessage);
    }
}