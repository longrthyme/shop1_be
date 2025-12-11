package com.example.mansclothes.base.service.impl;

import com.example.mansclothes.base.entity.ProductDetail;
import com.example.mansclothes.base.entity.User;
import com.example.mansclothes.base.entity.Wishlist;
import com.example.mansclothes.base.repo.ProductDetailRepo;
import com.example.mansclothes.base.repo.ProductRepo;
import com.example.mansclothes.base.repo.WishListRepo;
import com.example.mansclothes.base.service.WishListService;
import com.example.mansclothes.dto.request.wishlist.WishListAddRequest;
import com.example.mansclothes.dto.request.wishlist.WishListRequestChangeQuantity;
import com.example.mansclothes.dto.response.WistListResponse;
import com.example.mansclothes.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class WishListServiceImpl implements WishListService {
    private final WishListRepo wishListRepo;
    private final ProductRepo productRepo;
    private final ProductDetailRepo productDetailRepo;

    @Override
    public Map<String, Object> getWistList() {
        Map<String, Object> result = new HashMap<>();
        Long currentUser = SecurityUtils.getUserId();
        List<WistListResponse> wishlist = wishListRepo.getWishListByUserId(currentUser);
        if (wishlist.isEmpty()) {
            result.put("result", "không có sản phẩm trong giỏ hàng");
            return result;
        }
        result.put("result", wishlist);
        return result;
    }

    @Override
    public Map<String, Object> changQuantityInWishList(WishListRequestChangeQuantity request) {
        Map<String, Object> result = new HashMap<>();
        Wishlist wishlist = wishListRepo.findById(request.getWishListId()).orElseThrow(() -> new EmptyResultDataAccessException("Sản Phẩm trong giỏ hàng không tồn tại, Không thể thay đổi số lượng sản phẩm", 0));
        if(request.getQuantity() == 0){
            removeWishList(request.getWishListId());
        }
        wishlist.setQuantity(request.getQuantity());
        wishListRepo.save(wishlist);
        result.put("result", "Cập nhật số lương sản phẩm thành công");
        return result;
    }

    @Override
    public Map<String, Object> removeWishList(Long id) {
        Map<String, Object> result = new HashMap<>();
        Wishlist wishlist = wishListRepo.findById(id).orElseThrow(() -> new EmptyResultDataAccessException("Sản Phẩm trong giỏ hàng không tồn tại, Không thể thay đổi số lượng sản phẩm", 0));
        wishListRepo.delete(wishlist);
        result.put("result", "Xoá sản phẩm ra khỏi giỏ hàng");
        return result;
    }

    @Override
    public Map<String, Object> addItemToWishList(WishListAddRequest request) {
        User user = SecurityUtils.getUser();
        Map<String, Object> result = new HashMap<>();
        ProductDetail productDetail = productDetailRepo.findById(request.getProductDetailId()).orElseThrow(()-> new EmptyResultDataAccessException("Sản phẩm không tồn tại",0));
        Optional<Wishlist> exist =wishListRepo.findWishlistByProductDetailId(request.getProductDetailId());
        Wishlist data = null;
        if(exist.isPresent()){
            int newQuantity = exist.get().getQuantity() + request.getQuantity();
            exist.get().setQuantity(newQuantity);
            wishListRepo.save(exist.get());
            data = exist.get();
        }
        else{
            Wishlist wishlist = new Wishlist();
            wishlist.setQuantity(request.getQuantity());
            wishlist.setProductDetail(productDetail);
            wishlist.setUser(user);
            wishListRepo.save(wishlist);
            data = wishlist;
        }
        result.put("result", "Đã thêm sản phẩm vào giỏ hàng");
        List<WistListResponse> list = wishListRepo.getWishListById(data.getId());
        result.put("data", list);
        return result;
    }

}
