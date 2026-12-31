package com.buy_right_here.cart_service.cart.service;

import com.buy_right_here.cart_service.cart.client.ProductClient;
import com.buy_right_here.cart_service.cart.dto.CartItemResponse;
import com.buy_right_here.cart_service.cart.dto.CartResponse;
import com.buy_right_here.cart_service.cart.dto.ProductSummary;
import com.buy_right_here.cart_service.cart.exception.CartItemNotFoundException;
import com.buy_right_here.cart_service.cart.exception.CartQuantityLimitException;
import com.buy_right_here.cart_service.cart.exception.ProductUnavailableException;
import com.buy_right_here.cart_service.config.CartProperties;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class CartService {

    private static final String CART_KEY_PREFIX = "cart:user:";
    private static final int MAX_QUANTITY_PER_REQUEST = 99;
    private static final RedisScript<Long> ADD_ITEM_SCRIPT = new DefaultRedisScript<>(
            "local quantity = redis.call('HINCRBY', KEYS[1], ARGV[1], ARGV[2]) "
                    + "redis.call('EXPIRE', KEYS[1], ARGV[3]) "
                    + "return quantity",
            Long.class);

    private final StringRedisTemplate redisTemplate;
    private final ProductClient productClient;
    private final CartProperties properties;

    public CartService(
            StringRedisTemplate redisTemplate,
            ProductClient productClient,
            CartProperties properties) {
        this.redisTemplate = redisTemplate;
        this.productClient = productClient;
        this.properties = properties;
    }

    public CartResponse getCart(String userId, String accessToken) {
        String key = cartKey(userId);
        Map<Object, Object> quantities = redisTemplate.opsForHash().entries(key);
        if (quantities.isEmpty()) {
            return new CartResponse(List.of(), 0, BigDecimal.ZERO, null);
        }

        redisTemplate.expire(key, properties.ttl());
        Instant expiresAt = Instant.now().plus(properties.ttl());
        List<CartItemResponse> items = new ArrayList<>(quantities.size());
        long totalQuantity = 0;
        BigDecimal subtotal = BigDecimal.ZERO;
        for (Map.Entry<Object, Object> entry : quantities.entrySet()) {
            long productId = Long.parseLong(entry.getKey().toString());
            long quantity = Long.parseLong(entry.getValue().toString());
            ProductSummary product;
            try {
                product = productClient.getProduct(productId, accessToken);
            } catch (ProductUnavailableException exception) {
                redisTemplate.opsForHash().delete(key, Long.toString(productId));
                continue;
            }
            BigDecimal itemSubtotal = BigDecimal.valueOf(product.price())
                    .multiply(BigDecimal.valueOf(quantity));
            boolean available = !"SOLD_OUT".equals(product.stockLabel())
                    && (product.stock() == null || product.stock() >= quantity);
            items.add(new CartItemResponse(productId, quantity, product, itemSubtotal, available));
            totalQuantity += quantity;
            subtotal = subtotal.add(itemSubtotal);
        }

        return new CartResponse(
                items,
                totalQuantity,
                subtotal,
                items.isEmpty() ? null : expiresAt);
    }

    public CartResponse addItem(String userId, String accessToken, long productId, int quantity) {
        validateQuantity(quantity);
        validateProductId(productId);
        productClient.getProduct(productId, accessToken);
        String key = cartKey(userId);
        redisTemplate.execute(
                ADD_ITEM_SCRIPT,
                List.of(key),
                Long.toString(productId),
                Integer.toString(quantity),
                Long.toString(Math.max(1, properties.ttl().toSeconds())));
        return getCart(userId, accessToken);
    }

    public CartResponse updateItem(String userId, String accessToken, long productId, int quantity) {
        validateQuantity(quantity);
        validateProductId(productId);
        String key = cartKey(userId);
        Boolean exists = redisTemplate.opsForHash().hasKey(key, Long.toString(productId));
        if (!Boolean.TRUE.equals(exists)) {
            throw new CartItemNotFoundException(productId);
        }
        productClient.getProduct(productId, accessToken);
        redisTemplate.opsForHash().put(key, Long.toString(productId), Integer.toString(quantity));
        redisTemplate.expire(key, properties.ttl());
        return getCart(userId, accessToken);
    }

    public CartResponse removeItem(String userId, String accessToken, long productId) {
        validateProductId(productId);
        String key = cartKey(userId);
        redisTemplate.opsForHash().delete(key, Long.toString(productId));
        return getCart(userId, accessToken);
    }

    public void clearCart(String userId) {
        redisTemplate.delete(cartKey(userId));
    }

    private void validateQuantity(int quantity) {
        if (quantity <= 0 || quantity > MAX_QUANTITY_PER_REQUEST) {
            throw new CartQuantityLimitException(MAX_QUANTITY_PER_REQUEST);
        }
    }

    private void validateProductId(long productId) {
        if (productId <= 0) {
            throw new ProductUnavailableException(productId);
        }
    }

    private String cartKey(String userId) {
        return CART_KEY_PREFIX + userId;
    }
}
