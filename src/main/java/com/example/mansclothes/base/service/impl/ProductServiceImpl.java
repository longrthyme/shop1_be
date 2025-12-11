package com.example.mansclothes.base.service.impl;

import com.example.mansclothes.base.entity.*;
import com.example.mansclothes.base.repo.*;
import com.example.mansclothes.base.service.ProductService;
import com.example.mansclothes.constant.VoucherConst;
import com.example.mansclothes.dto.ResultResponse;
import com.example.mansclothes.dto.request.ProductRequets;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import com.example.mansclothes.utils.ProductConst;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl implements ProductService {
    @Autowired
    ProductRepo productRepo;
    @Autowired
    BrandRepo brandRepo;
    @Autowired
    CategoryRepo categoryRepo;
    @Autowired
    MaterialRepo materialRepo;
    @Autowired
    TagRepo tagContentRepo;
    @Autowired
    ProductDetailRepo productDetailRepo;
    @Autowired
    private OrderDetailRepo orderDetailRepo;

    @Transactional
    @Override
    public void updateProduct(Long id, ProductRequets request) {
        // Kiểm tra xem sản phẩm đã tồn tại hay chưa

        // Tìm sản phẩm tồn tại bằng ID
        Product a = productRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy sản phẩm với ID: " + id));

        // Lấy Brand từ brandRepo
        Brand brand = brandRepo.findById(request.getBrandId())
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy thương hiệu với ID: " + request.getBrandId()));

        // Lấy Category từ categoryRepo
        Category category = categoryRepo.findById(request.getCategoryId())
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy thể loại với ID: " + request.getCategoryId()));

        Material material = null;
        if (request.getMaterialId() != null) {
            material = materialRepo.findById(request.getMaterialId())
                    .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy chất liệu với ID: " + request.getMaterialId()));
        }


        // Kiểm tra xem tên sản phẩm đã tồn tại hay chưa, trừ trường hợp đó là tên của sản phẩm hiện tại
        if (!a.getName().equals(request.getName())) {
            boolean exists = productRepo.existsByName(request.getName());
            if (exists) {
                throw new IllegalArgumentException("Tên sản phẩm đã tồn tại");
            }
        }
        a.setName(request.getName());
        a.setDescription(request.getDescription());
        a.setDiscountPercent(request.getDiscountPercent());
        a.setStatus(request.getStatus());
        a.setBrand(brand);
        a.setCategory(category);
        a.setMaterial(material);
        a.setIsDeleted(request.isDeleted());
        a.setStatus(request.getStatus());

        if (request.getTagIds() != null) {
            List<TagContent> tags = request.getTagIds().stream()
                    .map(tagId -> tagContentRepo.findById(tagId)
                            .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy TagContent với ID: " + tagId)))
                    .collect(Collectors.toList());
            a.setTags(tags); // Gán danh sách tags vào product
        }

        productRepo.save(a);
    }

    @Override
    public void deleteProduct(Long id) {
        Optional<Product> optional = productRepo.findById(id);
        if (optional.isPresent()) {
            Product product = optional.get();
            product.setStatus(VoucherConst.STATUS_INACTIVE); // Đặt trạng thái thành inactive
            productRepo.save(product); // Cập nhật voucher trong cơ sở dữ liệu
        } else {
            throw new EntityNotFoundException(" not found");
        }
    }

    @Override
    public void deactivateProductStatus(Long id) {
        // Tìm sản phẩm theo ID
        Product product = productRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy sản phẩm với ID: " + id));


        product.setStatus(ProductConst.STATUS_INACTIVE);

        // Lưu sản phẩm đã cập nhật vào cơ sở dữ liệu
        productRepo.save(product);
    }


    @Override
    public Product getProductById(Long id) {
        // Sử dụng id từ BaseEntity (Product kế thừa từ BaseEntity)
        return productRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy sản phẩm với id: " + id));
    }


    @Transactional
    @Override
    public ResultResponse<?> getAllProduct(int page, int size, String sortBy, Long brandId,
                                           Long categoryId, Long materialId, Double minPrice,
                                           Double maxPrice, String name, String priceType) {

        // Nếu không truyền sortBy thì mặc định "newest"
        if (sortBy == null || sortBy.isEmpty()) {
            sortBy = "newest";
        }

        // Xác định field sắp xếp theo giá
        String sortField = (priceType != null && (priceType.equals("price") || priceType.equals("inputPrice")))
                ? priceType
                : "price"; // default là price

        Pageable pageable;
        switch (sortBy) {
            case "price_desc":
                pageable = PageRequest.of(page - 1, size, Sort.by(sortField).descending());
                break;
            case "price_asc":
                pageable = PageRequest.of(page - 1, size, Sort.by(sortField).ascending());
                break;
            case "quantity_desc":
                pageable = PageRequest.of(page - 1, size, Sort.by("totalQuantity").descending());
                break;
            case "quantity_asc":
                pageable = PageRequest.of(page - 1, size, Sort.by("totalQuantity").ascending());
                break;
            case "oldest":
                pageable = PageRequest.of(page - 1, size, Sort.by("createAt").ascending());
                break;
            case "newest":
            default:
                pageable = PageRequest.of(page - 1, size, Sort.by("createAt").descending());
                break;
        }

        // Tạo điều kiện lọc
        Specification<Product> spec = Specification.where(null);

        if (brandId != null) {
            spec = spec.and(ProductSpecification.hasBrandId(brandId));
        }
        if (categoryId != null) {
            spec = spec.and(ProductSpecification.hasCategoryId(categoryId));
        }
        if (materialId != null) {
            spec = spec.and(ProductSpecification.hasMaterialId(materialId));
        }
        if (minPrice != null || maxPrice != null) {
            spec = spec.and(ProductSpecification.hasDynamicPrice(minPrice, maxPrice, sortField));
        }
        if (name != null && !name.isEmpty()) {
            spec = spec.and(ProductSpecification.hasNameContaining(name));
        }

        // Query repo
        Page<Product> productPage = productRepo.findAll(spec, pageable);

        // Tính toán giá và tồn kho
        List<Product> products = productPage.getContent();
        for (Product product : products) {
            computePrices(product);
            computeTotalQuantity(product);
        }

        return new ResultResponse<>(products, productPage.getTotalElements());
    }

    private void computeTotalQuantity(Product product) {
        List<ProductDetail> details = product.getProductDetails();

        if (details != null && !details.isEmpty()) {
            int totalQuantity = details.stream()
                    .filter(detail -> detail.getQuantity() != null) // Bỏ qua các ProductDetail có quantity = null
                    .mapToInt(ProductDetail::getQuantity)           // Lấy quantity
                    .sum();                                         // Tính tổng

            product.setTotalQuantity(totalQuantity);
        } else {
            product.setTotalQuantity(0);
        }
    }

    private void computePrices(Product product) {
        List<ProductDetail> details = product.getProductDetails();

        if (details != null && !details.isEmpty()) {
            // Tính toán giá bán
            List<Integer> prices = details.stream()
                    .filter(detail -> detail.getPrice() != null)
                    .map(ProductDetail::getPrice)
                    .distinct()
                    .toList();

            if (prices.size() == 1) {
                product.setPrice(prices.get(0));
            } else if (prices.size() > 1) {
                double averagePrice = prices.stream().mapToInt(Integer::intValue).average().orElse(0.0);
                product.setPrice((int) Math.round(averagePrice));
            } else {
                product.setPrice(null);
            }

            // Tính toán giá nhập
            List<Integer> inputPrices = details.stream()
                    .filter(detail -> detail.getInputPrice() != null)
                    .map(ProductDetail::getInputPrice)
                    .distinct()
                    .toList();

            if (inputPrices.size() == 1) {
                product.setInputPrice(inputPrices.get(0));
            } else if (inputPrices.size() > 1) {
                double averageInputPrice = inputPrices.stream().mapToInt(Integer::intValue).average().orElse(0.0);
                product.setInputPrice((int) Math.round(averageInputPrice));
            } else {
                product.setInputPrice(null);
            }
        } else {
            product.setPrice(null);
            product.setInputPrice(null);
        }
    }


//    @Transactional
//    @Override
//    public ResultResponse<?> getAllProduct(
//            int page,
//            int size,
//            String sortBy,
//            Long brandId,
//            Long categoryId,
//            Long materialId,
//            Double minPrice,
//            Double maxPrice,
//            String name,
//            String priceType
//    ) {
//        // Xử lý sortBy mặc định nếu không được cung cấp
//        if (sortBy == null || sortBy.isEmpty()) {
//            sortBy = "name"; // Giá trị mặc định là "name"
//        }
//
//        // Xác định trường cần sắp xếp (priceField: "price" hoặc "inputPrice")
//        String sortField = (priceType != null && (priceType.equals("price") || priceType.equals("inputPrice")))
//                ? priceType
//                : "price"; // Giá trị mặc định là "price"
//
//        // Xử lý sắp xếp theo trường và thứ tự
//        Pageable pageable;
//        if ("price_desc".equals(sortBy)) {
//            pageable = PageRequest.of(page - 1, size, Sort.by(sortField).descending());
//        } else if ("price_asc".equals(sortBy)) {
//            pageable = PageRequest.of(page - 1, size, Sort.by(sortField).ascending());
//        } else {
//            pageable = PageRequest.of(page - 1, size, Sort.by(sortBy).ascending());
//        }
//
//        // Tạo điều kiện lọc rỗng ban đầu
//        Specification<Product> spec = Specification.where(null);
//
//        // Thêm các điều kiện lọc dựa trên các tham số
//        if (brandId != null) {
//            spec = spec.and(ProductSpecification.hasBrandId(brandId));
//        }
//        if (categoryId != null) {
//            spec = spec.and(ProductSpecification.hasCategoryId(categoryId));
//        }
//        if (materialId != null) {
//            spec = spec.and(ProductSpecification.hasMaterialId(materialId));
//        }
//        if (minPrice != null || maxPrice != null) {
//            spec = spec.and(ProductSpecification.hasDynamicPrice(minPrice, maxPrice, sortField));
//        }
//        if (name != null && !name.isEmpty()) {
//            spec = spec.and(ProductSpecification.hasNameContaining(name));
//        }
//
//        // Lấy dữ liệu từ repository
//        Page<Product> productPage = productRepo.findAll(spec, pageable);
//
//        return new ResultResponse<>(productPage.getContent(), productPage.getTotalElements());
//    }


    @Override
    public List<Product> getAll() {
        return productRepo.findAll();
    }

    @Transactional
    @Override
    public ResultResponse<?> getAllProductsUser(
            int page, int size, String sortBy, Long brandId, Long categoryId, Long materialId,
            Double minPrice, Double maxPrice, String name, List<Long> sizeIds, List<Long> colorIds) {

        Pageable pageable;
        if ("price_desc".equals(sortBy)) {
            pageable = PageRequest.of(page - 1, size, Sort.by("price").descending());
        } else if ("price_asc".equals(sortBy)) {
            pageable = PageRequest.of(page - 1, size, Sort.by("price").ascending());
        } else {
            pageable = PageRequest.of(page - 1, size, Sort.by(sortBy != null ? sortBy : "name"));
        }

        Specification<Product> spec = Specification.where(null);

        if (brandId != null) spec = spec.and(ProductSpecificationUser.hasBrandId(brandId));
        if (categoryId != null) spec = spec.and(ProductSpecificationUser.hasCategoryId(categoryId));
        if (materialId != null) spec = spec.and(ProductSpecificationUser.hasMaterialId(materialId));
        if (minPrice != null || maxPrice != null)
            spec = spec.and(ProductSpecificationUser.hasPriceInProductDetail(minPrice, maxPrice));
        if (name != null && !name.isEmpty()) spec = spec.and(ProductSpecificationUser.hasNameContaining(name));
        if (sizeIds != null && !sizeIds.isEmpty()) spec = spec.and(ProductSpecificationUser.hasSizeIds(sizeIds));
        if (colorIds != null && !colorIds.isEmpty()) spec = spec.and(ProductSpecificationUser.hasColorIds(colorIds));

        spec = spec.and(ProductSpecificationUser.hasStatus("ACTIVE"));
        spec = spec.and(ProductSpecificationUser.hasActiveCategory());
        spec = spec.and(ProductSpecificationUser.hasActiveCBrand());
        spec = spec.and(ProductSpecificationUser.hasActiveMaterial());
        // spec = spec.and(ProductSpecificationUser.hasColor());
        // spec = spec.and(ProductSpecificationUser.hasSize());

        Page<Product> productPage = productRepo.findAll(spec, pageable);


        return new ResultResponse<>(productPage.getContent(), productPage.getTotalElements());
    }


    public List<Product> getNewProduct(int limit) {
        Pageable pageable = PageRequest.of(0, limit, Sort.by("createAt").descending()); // Sử dụng thuộc tính chính xác
        return productRepo.findAll(pageable).getContent();
    }

    @Override
    public Integer getTotalQuantityByProductId(Long productId) {
        return productDetailRepo.findTotalQuantityByProductId(productId)
                .orElse(0);
    }

    public Integer getAvailableQuantityByProductDetailId(Long productDetailId) {
        return productDetailRepo.findQuantityByProductDetailId(productDetailId)
                .orElse(0);
    }

    @Transactional
    @Override
    public String getProductPrice(Long productId) {
        // Lấy tất cả các mức giá của sản phẩm
        List<Integer> prices = productDetailRepo.findPriceByProductId(productId);

        // Kiểm tra nếu tất cả mức giá giống nhau
        boolean allPricesAreSame = prices.stream().distinct().count() == 1;

        // Nếu tất cả giá giống nhau, chỉ trả về một giá duy nhất
        if (allPricesAreSame) {
            return prices.get(0) + "";  // Trả về giá duy nhất
        }

        // Nếu có nhiều mức giá khác nhau, lấy giá thấp nhất và cao nhất
        int minPrice = Collections.min(prices);  // Lấy giá thấp nhất
        int maxPrice = Collections.max(prices);  // Lấy giá cao nhất

        // Trả về dải giá dưới dạng chuỗi
        return String.format("%,d - %,d", minPrice, maxPrice);
    }

    // Trong ProductServiceImpl.java
    @Transactional
    @Override
    public Integer getProductPriceBySizeColor(Long productId, Long sizeId, Long colorId) {
        // Tìm ProductDetail theo productId, sizeId và colorId
        ProductDetail productDetail = productDetailRepo.findByProductIdAndSizeIdAndColorId(productId, sizeId, colorId)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy ProductDetail với sizeId: " + sizeId + " và colorId: " + colorId));

        // Trả về giá của ProductDetail (kiểu Integer)
        return productDetail.getPrice();
    }


    @Override
    public List<Map<String, Object>> getTop5ProductsSold() {
        // Tạo Pageable để giới hạn kết quả về 5 sản phẩm bán chạy nhất
        Pageable pageable = PageRequest.of(0, 5);

        // Gọi phương thức repository để lấy dữ liệu
        Page<Object[]> results = orderDetailRepo.findTop5ProductsByCompletedOrders(pageable);

        // Chuyển đổi kết quả sang danh sách Map chứa thông tin sản phẩm và số lượng bán
        List<Map<String, Object>> topProducts = results.getContent().stream()
                .map(result -> {
                    Product product = (Product) result[0]; // Lấy đối tượng Product
                    Long totalQuantity = (Long) result[1]; // Lấy tổng số lượng bán

                    // Tạo Map để chứa thông tin sản phẩm
                    Map<String, Object> productData = new HashMap<>();
                    productData.put("productId", product.getId());
                    productData.put("productName", product.getName());
                    productData.put("description", product.getDescription());
                    productData.put("price", product.getPrice());
                   // productData.put("imageUrl", imageUrl); // Sử dụng trường 'image' từ Product
                    productData.put("totalQuantity", totalQuantity);
                    return productData;
                })
                .collect(Collectors.toList());

        return topProducts;
    }



}
