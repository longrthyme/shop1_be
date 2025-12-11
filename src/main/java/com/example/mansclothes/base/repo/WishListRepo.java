package com.example.mansclothes.base.repo;

import com.example.mansclothes.base.entity.User;
import com.example.mansclothes.base.entity.Wishlist;
import com.example.mansclothes.dto.response.WistListResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
@Repository
public interface WishListRepo extends JpaRepository<Wishlist, Long> {
    @Query(value = "select new com.example.mansclothes.dto.response.WistListResponse(wl.id,p.name,pd.id,s.name,c.name,wl.quantity,pd.price,pd.image) from Product p join p.productDetails pd on p.id =pd.product.id join Wishlist wl on pd.id = wl.productDetail.id join Size s on pd.size.id = s.id join Color c on pd.color.id = c.id join User u on wl.user.id = u.id where u.id =?1")
    List<WistListResponse> getWishListByUserId(Long userId);


    @Query(value = "select new com.example.mansclothes.dto.response.WistListResponse(wl.id,p.name,pd.id,s.name,c.name,wl.quantity,pd.price,pd.image) " +
            "from Product p join p.productDetails pd on p.id =pd.product.id " +
            "join Wishlist wl on pd.id = wl.productDetail.id " +
            "join Size s on pd.size.id = s.id " +
            "join Color c on pd.color.id = c.id join " +
            "User u on wl.user.id = u.id where wl.id =?1")
    List<WistListResponse> getWishListById(Long id);

    List<Wishlist> findWishlistsByIdInAndUserId(Collection<Long> id, Long userId);
    Optional<Wishlist> findWishlistByProductDetailId(Long id);
}
