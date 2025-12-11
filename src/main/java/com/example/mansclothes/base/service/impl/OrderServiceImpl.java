package com.example.mansclothes.base.service.impl;

import com.example.mansclothes.base.entity.*;
import com.example.mansclothes.base.exception.UnauthorizedException;
import com.example.mansclothes.base.repo.*;
import com.example.mansclothes.base.service.OrderService;
import com.example.mansclothes.constant.OrderConst;
import com.example.mansclothes.constant.VoucherConst;
import com.example.mansclothes.dto.ResultResponse;
import com.example.mansclothes.dto.request.OrderDetailOffRequest;
import com.example.mansclothes.dto.request.OrderOffRequest;
import com.example.mansclothes.dto.request.OrderRequest;
import com.example.mansclothes.dto.request.ShippingUpdate;
import com.example.mansclothes.dto.response.OrderResponse.OrderDetailProductReponse;
import com.example.mansclothes.dto.response.OrderResponse.OrderDetailReponse;
import com.example.mansclothes.dto.response.OrderResponse.OrderReponse;
import com.example.mansclothes.mapper.OrderOffMapper;
import com.example.mansclothes.utils.EmailSender;
import com.example.mansclothes.utils.SecurityUtils;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Transactional
@Service
public class OrderServiceImpl implements OrderService {
    private final OrderRepo orderRepo;
    private final WishListRepo wishlistRepo;
    private final ProductDetailRepo productDetailRepo;
    private final OrderDetailRepo orderDetailRepo;
    private final VoucherRepo voucherRepo;
    private final ShippingAddressRepo shippingAddressRepo;
    private final EmailSender emailSender;
    private final UserRepo userRepo;
    private final TimeLineRepo timeLineRepo;

    @Autowired
    private OrderOffMapper orderOffMapper;

    @Override
    public Map<String, String> createOrder(OrderRequest request) {

        Map<String, String> result = new HashMap<>();
        User user = SecurityUtils.getUser();
        if (Objects.isNull(user)) {
            throw new UnauthorizedException("bạn cần đăng nhập thể thực hiện tạo hoá đơn");
        }
        List<Wishlist> wishlists = wishlistRepo.findWishlistsByIdInAndUserId(request.getCartIdList(), user.getId());
        if (wishlists.isEmpty()) {
            throw new IllegalArgumentException("Không tìm thay san pham trong danh sach mua hang");
        }

        List<Long> listIDProduct = wishlists.stream()
                .map(item -> item.getProductDetail().getId())
                .toList();
        List<ProductDetail> productDetails = productDetailRepo.findAllByIdIn(listIDProduct);
        Map<Long, Integer> productStockMap = productDetails.stream()
                .collect(Collectors.toMap(
                        ProductDetail::getId,
                        ProductDetail::getQuantity
                ));

        for (Wishlist wishlist : wishlists) {
            Long productId = wishlist.getProductDetail().getId();
            int requiredQuantity = wishlist.getQuantity();

            Integer availableStock = productStockMap.get(productId);
            if (availableStock == null || availableStock < requiredQuantity) {
                throw new IllegalArgumentException("Sản phẩm " + wishlist.getProductDetail().getProduct().getName() + " " + wishlist.getProductDetail().getColor().getName()
                        + " " + wishlist.getProductDetail().getSize().getName() + " số lượng còn lại là: " + wishlist.getProductDetail().getQuantity());
            } else {
                // Nếu đủ số lượng, cập nhật lại số lượng trong kho
                productStockMap.put(productId, availableStock - requiredQuantity);
            }
        }

        // Sau khi duyệt qua tất cả wishlist, cập nhật số lượng tồn kho vào cơ sở dữ liệu
        for (ProductDetail productDetail : productDetails) {
            Integer newQuantity = productStockMap.get(productDetail.getId());
            if (newQuantity != null) {
                productDetail.setQuantity(newQuantity);
            }
        }

        // Lưu cập nhật vào kho
        productDetailRepo.saveAll(productDetails);
        ShippingAddress shippingAddress = new ShippingAddress();
        if (OrderConst.TYPE_ONLINE.equals(request.getType())) {
            ShippingAddress address = ShippingAddress.builder()
                    .nguoiNhan(request.getNguoiNhan())
                    .address(request.getAddress())
                    .idTinhThanh(request.getIdTinhThanh())
                    .phone(request.getPhone())
                    .idQuanHuyen(request.getIdQuanHuyen())
                    .idPhuongXa(request.getIdPhuongXa())
                    .note(request.getNote())
                    .build();
            shippingAddress = shippingAddressRepo.save(address);

        }

        Order order = Order.builder()
                .email(request.getEmail())
                .shippingFee(request.getShippingFee())
                .total(wishlists.stream().mapToInt(wishlist -> wishlist.getProductDetail().getPrice() * wishlist.getQuantity()).sum())
                .shippingAddress(shippingAddress).status(OrderConst.STATUS_PENDING).type(OrderConst.TYPE_ONLINE)
                .user(user)
                .build();
        order.setFinalTotal(order.getShippingFee() + order.getTotal());

        Optional<Voucher> voucherOtp = voucherRepo.findByCode(request.getVoucherCode());
        if (voucherOtp.isPresent()) {
            if (VoucherConst.STATUS_INACTIVE.equals(voucherOtp.get().getStatus())) {
                throw new IllegalArgumentException("Voucher đã ngừng hoạt động");
            }
            // check startDate, endDate
            Date currentDate = new Date();
            if (currentDate.before(voucherOtp.get().getStartDate()) || currentDate.after(voucherOtp.get().getEndDate())) {
                throw new IllegalArgumentException("Voucher không nằm trong chương trình khuyến mãi hiện tại");
            }
            //moi
            Voucher voucher = voucherOtp.get();
            if (voucher.getUsage() == null) {
                voucher.setUsage(0);
            }
            if (voucher.getMaxUsage() != null && voucher.getUsage() >= voucher.getMaxUsage()) {
                throw new IllegalArgumentException("Voucher đã hết lượt sử dụng");
            }
            voucher.setUsage(voucher.getUsage() + 1);
            voucher.setMaxUsage(voucher.getMaxUsage() - 1);
            voucherRepo.save(voucher);
            order.setVoucher(voucher);
            //
            if (voucherOtp.get().getMinTotal() != null && order.getTotal() < voucherOtp.get().getMinTotal()) {
                throw new IllegalArgumentException("Giá trị của đơn hàng chưa đủ đủ để sử dụng voucher");
            }
            order.setVoucher(voucherOtp.get());
            voucherOtp.get().setUsage(voucherOtp.get().getUsage() + 1);
            voucherRepo.save(voucherOtp.get());

            // tinh toan discount
            int discount = voucherOtp.get().getDiscountValue(order.getTotal());
            order.setDiscount(discount);
            order.setFinalTotal(order.getFinalTotal() - discount);
        }
        else {
            order.setFinalTotal(order.getFinalTotal());
            order.setDiscount(0);
        }

        Order orderSaved = this.orderRepo.save(order);
        List<OrderDetail> orderDetails = OrderDetail.fromWishList(wishlists, orderSaved);
        orderSaved.setOrderDetails(orderDetails);
        orderDetailRepo.saveAll(orderDetails);
        TimeLine timeLine = new TimeLine();
        timeLine.setOrder(orderSaved);
        timeLine.setNote("Tạo đơn hàng");
        timeLine.setStatus(OrderConst.STATUS_PENDING);
        timeLineRepo.save(timeLine);

        if (OrderConst.TYPE_ONLINE.equals(request.getType())) {
            ExecutorService executor = Executors.newSingleThreadExecutor();
            ShippingAddress finalShippingAddress = shippingAddress;
//            executor.execute(() -> {
//                try {
//                    emailSender.sendOrderCreate(orderSaved, finalShippingAddress);
//                } catch (IOException | MessagingException e) {
//                    e.printStackTrace();
//                }
//            });
        }
        wishlistRepo.deleteAllInBatch(wishlists);
        result.put("result", "Bạn đã đặt hàng thành công");
        return result;

    }

    @Override
    @Transactional
    public ResultResponse<Order> addOrder(OrderOffRequest orderRequest) {
        try {
            // Chuyển đổi từ OrderOffRequest thành Order entity
            Order order = orderOffMapper.toEntity(orderRequest);

            // Kiểm tra userId và gán User nếu tồn tại
            if (orderRequest.getUserId() != null) {
                User user = userRepo.findById(orderRequest.getUserId())
                        .orElseThrow(() -> new RuntimeException("User not found"));
                order.setUser(user);

            }

            // Kiểm tra voucherId và gán Voucher nếu tồn tại
            if (orderRequest.getVoucherId() != null) {
                Voucher voucher = voucherRepo.findById(orderRequest.getVoucherId())
                        .orElseThrow(() -> new RuntimeException("Voucher not found"));

                // Kiểm tra xem voucher còn có thể sử dụng không
                if (voucher.getUsage() >= voucher.getMaxUsage()) {
                    voucher.setStatus("OUT_OF_STOCK");
                    throw new RuntimeException("Voucher đã đạt đến giới hạn sử dụng tối đa.");
                }
//moi
                voucher.setUsage(voucher.getUsage() + 1);
                voucher.setMaxUsage(voucher.getMaxUsage() - 1);
                voucherRepo.save(voucher);
                //
                // Gán voucher cho order
                order.setVoucher(voucher);
            }

            // Kiểm tra và cập nhật số lượng tồn kho của các sản phẩm trong OrderDetail
            for (OrderDetail orderDetail : order.getOrderDetails()) {
                Long productDetailId = orderDetail.getProductDetail().getId();
                int quantity = orderDetail.getQuantity();

                int updatedRows = productDetailRepo.reduceStock(productDetailId, quantity);

                if (updatedRows == 0) {
                    throw new RuntimeException("Không đủ hàng cho ID Chi tiết Sản phẩm.: " + productDetailId);
                }
            }
            order.setStatus(OrderConst.STATUS_COMPLETED);
            order.setType("OFFLINE");
            // Lưu đơn hàng vào cơ sở dữ liệu
            Order savedOrder = orderRepo.save(order);

            return new ResultResponse<>(savedOrder, "Đơn hàng đã được tạo thành công.");
        } catch (Exception e) {
            e.printStackTrace();
            return new ResultResponse<>(null, "Failed to create order: " + e.getMessage());
        }
    }

//    @Override
//    public boolean checkStockAvailability(List<OrderDetailOffRequest> orderDetails) {
//        return false;
//    }


    @Override
    public ResultResponse<List<Order>> getOrderDetailsKH() {
        Map<String, Objects> result = new HashMap<>();
        Long id = SecurityUtils.getUserId();
        List<Order> a = orderRepo.findAllByUserId(id);
        return new ResultResponse<>(a, 0L);
    }

    @Override
    public ResultResponse<List<OrderReponse>> getOrderByUserId(int page, int size) {
        Long id = SecurityUtils.getUserId();
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<Order> orders = orderRepo.findOrderByTypeAndUserId("ONLINE", id, pageable);
        List<OrderReponse> result = orders.getContent().stream().map(ele -> {
            OrderReponse orderReponse = new OrderReponse();
            orderReponse.setOrderId(ele.getId());
            orderReponse.setCode(ele.getCode());
            orderReponse.setFullName(ele.getUser().getFullName());
            orderReponse.setSdt(ele.getShippingAddress().getPhone());
            orderReponse.setTotal(ele.getTotal());
            orderReponse.setType(ele.getType());
            orderReponse.setCreateDate(ele.getCreateAt());
            return orderReponse;
        }).toList();
        return new ResultResponse<>(result, orders.getTotalElements());
    }

    private OrderDetailOffRequest mapToOrderDetailOffRequest(OrderDetail orderDetail) {
        return OrderDetailOffRequest.builder()
                .productDetailId(orderDetail.getProductDetail().getId())
                .price(orderDetail.getPrice())
                .quantity(orderDetail.getQuantity())
                .total(orderDetail.getTotal())
                .orderId(orderDetail.getOrder().getId())
                .build();
    }


    @Override
    public ResultResponse<List<OrderReponse>> getOrderByStatus(String status, String search, String type, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createAt"));


        Page<Order> orders = orderRepo.findOrderByStatusAndType(status, search, type, pageable);

        List<OrderReponse> result = orders.getContent().stream().map(ele -> {
            OrderReponse orderReponse = new OrderReponse();
            orderReponse.setOrderId(ele.getId());
            orderReponse.setCode(ele.getCode());
            orderReponse.setFullName(ele.getUser() != null ? ele.getUser().getFullName() : null);
            orderReponse.setSdt(ele.getShippingAddress() != null ? ele.getShippingAddress().getPhone() : null);
            orderReponse.setStatus(ele.getStatus());
            Integer total;
            if (ele.getTotal() != null) {
                total = ele.getTotal();
            } else if (ele.getOrderDetails() != null && !ele.getOrderDetails().isEmpty()) {
                total = ele.getOrderDetails().stream()
                        .mapToInt(od -> od.getPrice() * od.getQuantity())
                        .sum();
            } else {
                total = 0;
            }

            orderReponse.setTotal(total);



            orderReponse.setType(ele.getType());
            orderReponse.setCreateDate(ele.getCreateAt());
            return orderReponse;
        }).toList();

        return new ResultResponse<>(result, orders.getTotalElements());
    }


    @Override
    public ResultResponse<OrderDetailReponse> getOrderByID(Long id) {
        Optional<Order> orderOtp = orderRepo.findById(id);
        if (orderOtp.isEmpty()) {
            throw new EmptyResultDataAccessException("Không tìm thay don hang", 1);
        }
        List<String> statusTimeLines = new ArrayList<>();
        switch (orderOtp.get().getStatus()) {
            case OrderConst.STATUS_PENDING -> statusTimeLines = List.of(OrderConst.STATUS_PENDING);
            case OrderConst.STATUS_PROCESSING ->
                    statusTimeLines = List.of(OrderConst.STATUS_PENDING, OrderConst.STATUS_PROCESSING);
            case OrderConst.STATUS_SHIPPING ->
                    statusTimeLines = List.of(OrderConst.STATUS_SHIPPING, OrderConst.STATUS_PENDING, OrderConst.STATUS_PROCESSING);
            case OrderConst.STATUS_COMPLETED ->
                    statusTimeLines = List.of(OrderConst.STATUS_SHIPPING, OrderConst.STATUS_PENDING, OrderConst.STATUS_PROCESSING, OrderConst.STATUS_COMPLETED);
            case OrderConst.STATUS_CANCELLED ->
                    statusTimeLines = List.of(OrderConst.STATUS_CANCELLED, OrderConst.STATUS_PENDING, OrderConst.STATUS_PROCESSING);
        }
        List<TimeLine> timeLines = timeLineRepo.findAllByStatus(statusTimeLines, id);
        List<OrderDetailProductReponse> orderDetailProductReponses = orderDetailRepo.getOrderDetailsByOrderId(id);
        OrderDetailReponse orderDetailReponse = new OrderDetailReponse();
        orderDetailReponse.setOrderId(orderOtp.get().getId());
        orderDetailReponse.setCode(orderOtp.get().getCode());
        orderDetailReponse.setStatus(orderOtp.get().getStatus());
        orderDetailReponse.setShippingAddress(orderOtp.get().getShippingAddress());
        orderDetailReponse.setTotal(orderOtp.get().getTotal());
        orderDetailReponse.setType(orderOtp.get().getType());
        orderDetailReponse.setShippingFee(orderOtp.get().getShippingFee());
        orderDetailReponse.setFinalTotal(orderOtp.get().getFinalTotal());
        orderDetailReponse.setTimeLines(timeLines);
        orderDetailReponse.setUser(orderOtp.get().getUser());
        orderDetailReponse.setShippingAddress(orderOtp.get().getShippingAddress());
        orderDetailReponse.setOrderDetailProductReponses(orderDetailProductReponses);
        return new ResultResponse<>(orderDetailReponse, 0L);
    }


    @Override
    public Map<String, String> updateStatusOrder(Long id, String status) {
        Map<String, String> result = new HashMap<>();
        Optional<Order> orderOtp = orderRepo.findById(id);
        if (orderOtp.isEmpty()) {
            throw new EmptyResultDataAccessException("Khong tin thay don hang", 1);
        }
        TimeLine timeLine = new TimeLine();
        if (status.equals(OrderConst.STATUS_CANCEL_SHIPPING)) {
            orderOtp.get().setStatus(OrderConst.STATUS_PROCESSING);
            timeLine.setStatus(OrderConst.STATUS_CANCEL_SHIPPING);
            timeLine.setNote("Huy Giao hang");
        } else {
            orderOtp.get().setStatus(status);
            timeLine.setStatus(status);
            switch (status) {
                case OrderConst.STATUS_PROCESSING -> timeLine.setNote("Xác nhận đơn hàng");
                case OrderConst.STATUS_SHIPPING -> timeLine.setNote("Giao hàng cho đơn vị vận chuyển");
                case OrderConst.STATUS_COMPLETED -> timeLine.setNote("hoàn thành đơn hàng");
                case OrderConst.STATUS_CANCELLED -> timeLine.setNote("Huỷ đơn hàng");
            }
        }
        Order savedOrder = orderRepo.save(orderOtp.get());
        if(status.equals(OrderConst.STATUS_CANCELLED)) {
            for (OrderDetail orderDetail : savedOrder.getOrderDetails()) {
                ProductDetail productDetail = orderDetail.getProductDetail();
                Integer quantityToIncrease = orderDetail.getQuantity();

                // Truy vấn sản phẩm từ kho
                ProductDetail inventory = productDetailRepo.findById(productDetail.getId()).orElseThrow();

                // Cập nhật số lượng trong kho
                inventory.setQuantity(inventory.getQuantity() + quantityToIncrease);
                productDetailRepo.save(inventory);
            }
        }

        timeLine.setOrder(savedOrder);
        timeLineRepo.save(timeLine);
        result.put("result", "Câp nhật trạng thái đơn hàng");
        return result;
    }


    @Override
    public ResultResponse<List<TimeLine>> History(Long id) {
        Optional<Order> orderOtp = orderRepo.findById(id);
        if (orderOtp.isEmpty()) {
            throw new EmptyResultDataAccessException("Khong tin thay don hang", 1);
        }
        List<TimeLine> timeLines = timeLineRepo.findAllByOrderId(id);
        return new ResultResponse<>(timeLines, 0L);
    }

    @Override
    public Map<String, String> updateShippingAddress(Long id, ShippingUpdate shippingUpdate) {
        Map<String, String> result = new HashMap<>();
        Optional<Order> orderOtp = orderRepo.findById(id);
        if (orderOtp.isEmpty()) {
            throw new EmptyResultDataAccessException("Khong tin thay don hang", 1);
        }

        Optional<ShippingAddress> optional = shippingAddressRepo.findById(shippingUpdate.getId());
        ;
        if (optional.isEmpty()) {
            throw new EmptyResultDataAccessException("Khong tin dia chi giao hang", 1);
        }

        orderOtp.get().setShippingFee(shippingUpdate.getNewShipping());
        orderOtp.get().setFinalTotal(orderOtp.get().getTotal() + shippingUpdate.getNewShipping());
        orderRepo.save(orderOtp.get());

        ShippingAddress shippingAddress = optional.get();
        shippingAddress.setNguoiNhan(shippingUpdate.getNguoiNhan());
        shippingAddress.setPhone(shippingUpdate.getPhone());
        shippingAddress.setIdTinhThanh(shippingUpdate.getIdTinhThanh());
        shippingAddress.setIdQuanHuyen(shippingUpdate.getIdQuanHuyen());
        shippingAddress.setIdPhuongXa(shippingUpdate.getIdPhuongXa());
        shippingAddress.setAddress(shippingUpdate.getAddress());
        shippingAddressRepo.save(shippingAddress);
        result.put("result", "Cập nhật địa chỉ giao hàng thành công");
        return result;
    }

    @Override
    public Map<String, String> updateStatusOrderForUssr(Long id, String status) {
        Map<String, String> result = new HashMap<>();
        Optional<Order> orderOtp = orderRepo.findById(id);
        if (orderOtp.isEmpty()) {
            throw new EmptyResultDataAccessException("Khong tin thay don hang", 1);
        }
        if (!Objects.equals(orderOtp.get().getStatus(), OrderConst.STATUS_PENDING)) {
            throw new IllegalArgumentException("Bạn không có quyền thay đổi đơn hàng, Vui lòng tải dữ liệu mới nhất ");
        }

        TimeLine timeLine = new TimeLine();
        timeLine.setNote("Huỷ đơn hàng");
        orderOtp.get().setStatus(status);
        Order savedOrder = orderRepo.save(orderOtp.get());

        for (OrderDetail orderDetail : savedOrder.getOrderDetails()) {
            ProductDetail productDetail = orderDetail.getProductDetail();
            Integer quantityToIncrease = orderDetail.getQuantity();

            // Truy vấn sản phẩm từ kho
            ProductDetail inventory = productDetailRepo.findById(productDetail.getId()).orElseThrow();

            // Cập nhật số lượng trong kho
            inventory.setQuantity(inventory.getQuantity() + quantityToIncrease);
            productDetailRepo.save(inventory);
        }
        timeLine.setOrder(savedOrder);
        timeLineRepo.save(timeLine);
        result.put("result", "Câp nhật trạng thái đơn hàng");
        return result;
    }
}

