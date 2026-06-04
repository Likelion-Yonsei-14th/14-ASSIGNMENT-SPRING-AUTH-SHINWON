package com.example.shopapp.controller;

import com.example.shopapp.auth.LoginMemberResolver;
import com.example.shopapp.dto.ProductCreateRequest;
import com.example.shopapp.dto.ProductResponse;
import com.example.shopapp.dto.ProductUpdateRequest;
import com.example.shopapp.service.ProductService;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;
    private final LoginMemberResolver loginMemberResolver;

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(
            @RequestBody ProductCreateRequest request,
            HttpSession session,
            @Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String authorizationHeader
    ) {
        Long loginMemberId = loginMemberResolver.resolve(session, authorizationHeader);
        ProductResponse response = productService.createProduct(request, loginMemberId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<ProductResponse>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    @GetMapping("/{productId}")
    public ResponseEntity<ProductResponse> getProduct(@PathVariable Long productId) {
        return ResponseEntity.ok(productService.getProduct(productId));
    }

    @PatchMapping("/{productId}")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable Long productId,
            @RequestBody ProductUpdateRequest request,
            HttpSession session,
            @Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String authorizationHeader
    ) {
        Long loginMemberId = loginMemberResolver.resolve(session, authorizationHeader);
        return ResponseEntity.ok(productService.updateProduct(productId, request, loginMemberId));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<Map<String, String>> deleteProduct(
            @PathVariable Long productId,
            HttpSession session,
            @Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String authorizationHeader
    ) {
        Long loginMemberId = loginMemberResolver.resolve(session, authorizationHeader);
        productService.deleteProduct(productId, loginMemberId);
        return ResponseEntity.ok(Map.of("message", "상품이 삭제되었습니다."));
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProductResponse>> searchProducts(@RequestParam String keyword) {
        return ResponseEntity.ok(productService.searchProducts(keyword));
    }
}
