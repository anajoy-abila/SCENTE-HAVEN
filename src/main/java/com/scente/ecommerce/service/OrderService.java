package com.scente.ecommerce.service;

import com.scente.ecommerce.dto.*;
import com.scente.ecommerce.dto.request.*;
import com.scente.ecommerce.model.*;
import com.scente.ecommerce.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final OrderItemRepository orderItemRepository;
    private final UserRepository userRepository;
    private final InventoryService inventoryService;
    private final DiscountService discountService;

    private static final BigDecimal VAT_RATE          = new BigDecimal("0.12");
    private static final BigDecimal BASE_SHIPPING      = new BigDecimal("100.00");
    private static final BigDecimal SENIOR_PWD_RATE   = new BigDecimal("0.20");   // 20% PH law

    // =========================================================
    // POST — Place order (checkout)
    // =========================================================
    @Transactional
    public OrderDTO placeOrder(String email, CheckoutRequest request) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));

        // 1. Get cart
        List<Cart> cartItems = cartRepository.findByUserId(user.getId());
        if (cartItems.isEmpty()) {
            throw new RuntimeException("Your cart is empty");
        }

        // 2. Validate stock for every item
        for (Cart item : cartItems) {
            inventoryService.validateStock(
                item.getProduct().getId(), item.getQuantity());
        }

        // 3. Calculate merchandise subtotal
        BigDecimal subtotal = cartItems.stream()
            .map(i -> i.getProduct().getPrice()
                .multiply(BigDecimal.valueOf(i.getQuantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        
        // 4. Senior / PWD discount (20% off subtotal, applied BEFORE VAT — PH law)
        BigDecimal seniorPwdDiscount = BigDecimal.ZERO;
        String discountCode = request.getDiscountCode();
        if (discountCode != null && !discountCode.isBlank()) {
            DiscountResponseDTO validation = discountService.validate(discountCode);
            if (validation.isValid() &&
            (validation.getType() == Discount.Type.SENIOR ||
                validation.getType() == Discount.Type.PWD)) {

                seniorPwdDiscount = subtotal
                    .multiply(SENIOR_PWD_RATE)
                    .setScale(2, RoundingMode.HALF_UP);
                log.info("Senior/PWD discount applied for order by {}: -{}", email, seniorPwdDiscount);
            }
        }

        // 5. VAT is computed on the discounted subtotal
        BigDecimal discountedSubtotal = subtotal.subtract(seniorPwdDiscount);
        BigDecimal taxAmount = discountedSubtotal
            .multiply(VAT_RATE)
            .setScale(2, RoundingMode.HALF_UP);

        // 6. Shipping fee and shipping voucher discount
        BigDecimal shippingFee      = BASE_SHIPPING;
        BigDecimal shippingDiscount = BigDecimal.ZERO;  // default no discount

        String voucherCode = request.getVoucherCode();
        if (voucherCode != null && !voucherCode.isBlank()) {
            DiscountResponseDTO voucher = discountService.validateShippingVoucher(voucherCode);
            if (voucher.isValid()) {
                if (voucher.getType() == Discount.Type.FIXED) {
                    // e.g. ₱100 off shipping — cap at actual shipping fee
                    shippingDiscount = BigDecimal.valueOf(voucher.getValue())
                            .min(shippingFee)
                            .setScale(2, RoundingMode.HALF_UP);
                } else if (voucher.getType() == Discount.Type.PERCENTAGE) {
                    // e.g. 100% off shipping
                    shippingDiscount = shippingFee
                            .multiply(BigDecimal.valueOf(voucher.getValue() / 100))
                            .setScale(2, RoundingMode.HALF_UP);
                }
                log.info("Shipping voucher applied for order by {}: -{}", email, shippingDiscount);
            }
        }

        // 7. Total discount saved (Senior/PWD + shipping voucher)
        BigDecimal totalDiscount = seniorPwdDiscount.add(shippingDiscount);

        // 8. Grand total  =  discountedSubtotal + VAT + shipping − shippingDiscount
        BigDecimal totalAmount = discountedSubtotal
            .add(taxAmount)
            .add(shippingFee)
            .subtract(shippingDiscount)
            .max(BigDecimal.ZERO); // safety guard — never go negative

        // 9. Create Order
        Order order = Order.builder()
            .user(user)
            .orderNumber(generateOrderNumber())
            .status(Order.OrderStatus.PENDING)
            .billingFirstName(request.getBillingFirstName())
            .billingLastName(request.getBillingLastName())
            .billingEmail(request.getBillingEmail())
            .billingPhone(request.getBillingPhone())
            .billingAddress(request.getBillingAddress())
            .billingCity(request.getBillingCity())
            .billingProvince(request.getBillingProvince())
            .billingZip(request.getBillingZip())
            .shippingAddress(request.getShippingAddress())
            .shippingCity(request.getShippingCity())
            .shippingProvince(request.getShippingProvince())
            .shippingZip(request.getShippingZip())
            .subtotal(subtotal)
            .discountAmount(totalDiscount)   // total savings stored
            .taxAmount(taxAmount)
            .shippingFee(shippingFee)
            .totalAmount(totalAmount)
            .paymentMethod(Order.PaymentMethod.valueOf(request.getPaymentMethod().toUpperCase()))
            .build();

        order = orderRepository.save(order);

        // 10. Create OrderItems
        List<OrderItem> orderItems = new ArrayList<>();
        for (Cart cartItem : cartItems) {
            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProduct(cartItem.getProduct());
            item.setProductName(cartItem.getProduct().getName());
            item.setProductPrice(cartItem.getProduct().getPrice());
            item.setQuantity(cartItem.getQuantity());
            item.setSubtotal(cartItem.getProduct().getPrice()
                .multiply(BigDecimal.valueOf(cartItem.getQuantity())));
            orderItems.add(item);
        }
        orderItemRepository.saveAll(orderItems);

        // 11. Deduct stock
        for (Cart item : cartItems) {
            inventoryService.deductStock(
                item.getProduct().getId(), item.getQuantity());
        }

        // 12. Clear cart
        cartRepository.deleteAllByUserId(user.getId());

        // 13. Increment discount code usage if Senior/PWD was applied  
        if (discountCode != null && !discountCode.isBlank()) {
            discountService.incrementUses(discountCode);
        }

        // 14. Increment voucher usage                             
        if (voucherCode != null && !voucherCode.isBlank()) {
            discountService.incrementUses(voucherCode);
        }

        log.info("Order {} placed by {} | subtotal={} discount={} tax={} shipping={} total={}",
            order.getOrderNumber(), email,
            subtotal, totalDiscount, taxAmount, shippingFee, totalAmount);

        return toDTO(order, orderItems);
    }

    // =========================================================
    // GET my orders (customer)
    // =========================================================
    public Page<OrderDTO> getMyOrders(String email, Pageable pageable) {
    User user = userRepository.findByEmail(email)
        .orElseThrow(() -> new RuntimeException("User not found"));
    return orderRepository.findByUserIdAndDeletedFalse(user.getId(), pageable)
        .map(o -> toDTO(o, orderItemRepository.findByOrderId(o.getId())));
}

    // =========================================================
    // GET all orders (admin)
    // =========================================================
    public Page<OrderDTO> getAllOrders(Pageable pageable) {
    return orderRepository.findAllByDeletedFalse(pageable)
        .map(o -> toDTO(o, orderItemRepository.findByOrderId(o.getId())));
}

    // =========================================================
    // GET single order
    // =========================================================
    public OrderDTO getOrderById(Long id) {
        Order order = orderRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Order not found: " + id));
        return toDTO(order, orderItemRepository.findByOrderId(id));
    }

    // =========================================================
    // PUT update order status (admin)
    // =========================================================
    @Transactional
    public OrderDTO updateStatus(Long id, UpdateOrderStatusRequest request) {
        Order order = orderRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Order not found: " + id));

        Order.OrderStatus newStatus =
            Order.OrderStatus.valueOf(request.getStatus().toUpperCase());

        // If cancelling, restore stock
        if (newStatus == Order.OrderStatus.CANCELLED) {
            List<OrderItem> items = orderItemRepository.findByOrderId(id);
            for (OrderItem item : items) {
                inventoryService.restoreStock(
                    item.getProduct().getId(), item.getQuantity());
            }
        }

        order.setStatus(newStatus);
        order = orderRepository.save(order);
        log.info("Order {} status updated to {}", order.getOrderNumber(), newStatus);

        return toDTO(order, orderItemRepository.findByOrderId(id));
    }

    // =========================================================
    // PATCH — Customer cancels their own order
    // =========================================================
    @Transactional
    public OrderDTO cancelOrder(Long id, String email) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));

        Order order = orderRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Order not found: " + id));

        // Security: ensure the order belongs to this customer
        if (!order.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized: this order does not belong to you");
        }

        // Only allow cancellation for these statuses
        List<Order.OrderStatus> cancellable = List.of(
            Order.OrderStatus.PENDING,
            Order.OrderStatus.CONFIRMED,
            Order.OrderStatus.PROCESSING
        );

        if (!cancellable.contains(order.getStatus())) {
            throw new RuntimeException(
                "Order cannot be cancelled at status: " + order.getStatus());
        }

        // Restore stock
        List<OrderItem> items = orderItemRepository.findByOrderId(id);
        for (OrderItem item : items) {
            inventoryService.restoreStock(
                item.getProduct().getId(), item.getQuantity());
        }

        order.setStatus(Order.OrderStatus.CANCELLED);
        order = orderRepository.save(order);
        log.info("Order {} cancelled by customer {}", order.getOrderNumber(), email);

        return toDTO(order, items);
    }

    @Transactional
    public void deleteOrder(Long id) {
        Order order = orderRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Order not found: " + id));

        order.setDeleted(true);
        orderRepository.save(order);

        log.info("Order {} soft-deleted by admin", order.getOrderNumber());
    }


    // =========================================================
    // Helpers
    // =========================================================
    private String generateOrderNumber() {
        String ts = LocalDateTime.now()
            .format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return "ORD-" + ts;
    }

    private OrderDTO toDTO(Order order, List<OrderItem> items) {
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setOrderNumber(order.getOrderNumber());
        dto.setStatus(order.getStatus().name());
        dto.setSubtotal(order.getSubtotal());
        dto.setDiscountAmount(order.getDiscountAmount());
        dto.setShippingFee(order.getShippingFee());
        dto.setTaxAmount(order.getTaxAmount());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setShippingProvince(order.getShippingProvince());
        dto.setOrderedAt(order.getOrderedAt());
        if (order.getUser() != null) {
            dto.setCustomerEmail(order.getUser().getEmail());
        }
        dto.setItems(items.stream().map(i -> {
            OrderItemDTO itemDTO = new OrderItemDTO();
            itemDTO.setId(i.getId());
            itemDTO.setProductId(i.getProduct() != null ? i.getProduct().getId() : null);
            itemDTO.setProductName(i.getProductName());
            itemDTO.setProductPrice(i.getProductPrice());
            itemDTO.setProductImageUrl(i.getProduct() != null ? i.getProduct().getImageUrl() : null);
            itemDTO.setQuantity(i.getQuantity());
            itemDTO.setSubtotal(i.getSubtotal());
            return itemDTO;
        }).collect(Collectors.toList()));
        return dto;
    }
}