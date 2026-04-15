package com.aarah.backend.order.service.impl;

import com.aarah.backend.address.entity.Address;
import com.aarah.backend.address.repository.AddressRepository;
import com.aarah.backend.cart.entity.Cart;
import com.aarah.backend.cart.entity.CartItem;
import com.aarah.backend.cart.repository.CartItemRepository;
import com.aarah.backend.cart.repository.CartRepository;
import com.aarah.backend.exception.BadRequestException;
import com.aarah.backend.exception.ResourceNotFoundException;
import com.aarah.backend.exception.UnauthorizedException;
import com.aarah.backend.order.dto.OrderRequest;
import com.aarah.backend.order.dto.OrderResponse;
import com.aarah.backend.order.dto.OrderTrackingPatchRequest;
import com.aarah.backend.order.dto.OrderTrackingResponse;
import com.aarah.backend.order.dto.TimelineItem;
import com.aarah.backend.order.entity.Order;
import com.aarah.backend.order.entity.OrderItem;
import com.aarah.backend.order.enums.OrderStatus;
import com.aarah.backend.order.enums.PaymentStatus;
import com.aarah.backend.order.mapper.OrderMapper;
import com.aarah.backend.order.repository.OrderItemRepository;
import com.aarah.backend.order.repository.OrderRepository;
import com.aarah.backend.order.service.OrderService;
import com.aarah.backend.product.entity.Product;
import com.aarah.backend.product.entity.ProductSize;
import com.aarah.backend.product.repository.ProductSizeRepository;
import com.aarah.backend.product.util.ProductPricing;
import com.aarah.backend.user.entity.User;
import com.aarah.backend.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Order lifecycle: stock movement, status machine, and mapping to DTOs.
 */
@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final AddressRepository addressRepository;
    private final UserRepository userRepository;
    private final ProductSizeRepository productSizeRepository;

    /**
     * Constructs the service with required repositories.
     */
    public OrderServiceImpl(OrderRepository orderRepository,
                            OrderItemRepository orderItemRepository,
                            CartRepository cartRepository,
                            CartItemRepository cartItemRepository,
                            AddressRepository addressRepository,
                            UserRepository userRepository,
                            ProductSizeRepository productSizeRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
        this.productSizeRepository = productSizeRepository;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public OrderResponse createOrder(OrderRequest request, User user) {

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new BadRequestException("Cart not found"));

        List<CartItem> cartItems = cartItemRepository.findByCart(cart);

        if (cartItems.isEmpty()) {
            throw new BadRequestException("Cart is empty");
        }

        Address address = addressRepository.findById(request.getAddressId())
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));

        if (!address.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Invalid address selection");
        }

        for (CartItem cartItem : cartItems) {
            ProductSize ps = cartItem.getProductSize();
            int next = ps.getStock() - cartItem.getQuantity();
            if (next < 0) {
                throw new BadRequestException("Insufficient stock for variant " + ps.getId());
            }
        }

        for (CartItem cartItem : cartItems) {
            ProductSize ps = cartItem.getProductSize();
            ps.setStock(ps.getStock() - cartItem.getQuantity());
            productSizeRepository.save(ps);
        }

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CartItem cartItem : cartItems) {
            BigDecimal price = ProductPricing.unitPrice(cartItem.getProductSize());
            totalAmount = totalAmount.add(price.multiply(BigDecimal.valueOf(cartItem.getQuantity())));
        }

        Order order = new Order();
        order.setUser(user);
        order.setOrderNumber(generateOrderNumber());
        order.setStatus(OrderStatus.PENDING);
        order.setPaymentStatus(PaymentStatus.PENDING);
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        order.setTotalAmount(totalAmount);

        order.setShippingFirstName(address.getFirstName());
        order.setShippingLastName(address.getLastName());
        order.setShippingPhone(address.getPhone());
        order.setShippingAddressLine1(address.getAddressLine1());
        order.setShippingAddressLine2(address.getAddressLine2());
        order.setShippingCity(address.getCity());
        order.setShippingState(address.getState());
        order.setShippingPostalCode(address.getPostalCode());
        order.setShippingCountry(address.getCountry());

        Order savedOrder = orderRepository.save(order);

        for (CartItem cartItem : cartItems) {
            ProductSize ps = cartItem.getProductSize();
            Product product = ps.getProduct();
            BigDecimal price = ProductPricing.unitPrice(ps);

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(savedOrder);
            orderItem.setProduct(product);
            orderItem.setProductName(product.getName());
            orderItem.setSize(ps.getSize().name());
            orderItem.setColor(ps.getColor());
            orderItem.setProductSize(ps);
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPrice(price);
            orderItem.setSubtotal(price.multiply(BigDecimal.valueOf(cartItem.getQuantity())));
            orderItemRepository.save(orderItem);
        }

        savedOrder.setTotalAmount(totalAmount);
        orderRepository.save(savedOrder);

        List<OrderItem> orderItems = orderItemRepository.findByOrder(savedOrder);
        return OrderMapper.toResponse(savedOrder, orderItems);
    }

    private String generateOrderNumber() {
        return "ARH-" + System.currentTimeMillis();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<OrderResponse> getUserOrders(User user) {
        List<Order> orders = orderRepository.findByUser(user);
        List<OrderResponse> responses = new ArrayList<>();
        for (Order order : orders) {
            List<OrderItem> items = orderItemRepository.findByOrder(order);
            responses.add(OrderMapper.toResponse(order, items));
        }
        return responses;
    }

    @Override
    public List<OrderResponse> getOrdersByUser(User user) {
        return getUserOrders(user);
    }

    @Override
    public OrderResponse getOrderById(Long orderId, User user) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        if (!order.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("You are not authorized to view this order");
        }
        List<OrderItem> items = orderItemRepository.findByOrder(order);
        return OrderMapper.toResponse(order, items);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Page<OrderResponse> getUserOrders(Long customerId, User principal, Pageable pageable) {
        Long effectiveCustomerId = customerId == null ? principal.getId() : customerId;
        if (!principal.getId().equals(effectiveCustomerId)) {
            throw new BadRequestException("customerId does not match authenticated user");
        }
        User u = userRepository.findById(effectiveCustomerId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Page<Order> ordersPage = orderRepository.findByUser(u, pageable);
        return ordersPage.map(order -> {
            List<OrderItem> items = orderItemRepository.findByOrder(order);
            return OrderMapper.toResponse(order, items);
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public OrderResponse getOrderByOrderNumber(String orderNumber, User user) {
        Order order = orderRepository.findByOrderNumberAndUser(orderNumber, user)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        List<OrderItem> items = orderItemRepository.findByOrder(order);
        return OrderMapper.toResponse(order, items);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public OrderResponse cancelOrderById(Long orderId, Long userId) {
        Order order = orderRepository.findByIdAndUser_Id(orderId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        return cancelOrderInternal(order);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<OrderResponse> getAllOrders() {
        List<Order> orders = orderRepository.findAll();
        List<OrderResponse> responses = new ArrayList<>();
        for (Order order : orders) {
            List<OrderItem> items = orderItemRepository.findByOrder(order);
            responses.add(OrderMapper.toResponse(order, items));
        }
        return responses;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Page<OrderResponse> getUserOrders(User user, Pageable pageable) {
        Page<Order> ordersPage = orderRepository.findByUser(user, pageable);
        return ordersPage.map(order -> {
            List<OrderItem> items = orderItemRepository.findByOrder(order);
            return OrderMapper.toResponse(order, items);
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Page<OrderResponse> getAllOrders(Pageable pageable) {
        Page<Order> ordersPage = orderRepository.findAll(pageable);
        return ordersPage.map(order -> {
            List<OrderItem> items = orderItemRepository.findByOrder(order);
            return OrderMapper.toResponse(order, items);
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Page<OrderResponse> getAllOrders(OrderStatus status, Pageable pageable) {
        Page<Order> ordersPage = status != null
                ? orderRepository.findByStatus(status, pageable)
                : orderRepository.findAll(pageable);
        return ordersPage.map(order -> {
            List<OrderItem> items = orderItemRepository.findByOrder(order);
            return OrderMapper.toResponse(order, items);
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Page<OrderResponse> getAllOrdersForAdmin(OrderStatus status, String search, Pageable pageable) {
        Page<Order> ordersPage = orderRepository.searchForAdmin(status, search, pageable);
        return ordersPage.map(order -> {
            List<OrderItem> items = orderItemRepository.findByOrder(order);
            return OrderMapper.toResponse(order, items);
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public OrderResponse getOrderForAdmin(String orderNumber) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        List<OrderItem> items = orderItemRepository.findByOrder(order);
        return OrderMapper.toResponse(order, items);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public OrderResponse updateOrderStatus(String orderNumber, OrderStatus status) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        OrderStatus current = order.getStatus();
        validateStatusTransition(current, status);

        if (status == OrderStatus.CANCELLED
                && (current == OrderStatus.PENDING || current == OrderStatus.CONFIRMED)) {
            restoreStock(order);
        }
        if (status == OrderStatus.RETURNED && current == OrderStatus.DELIVERED) {
            restoreStock(order);
        }

        order.setStatus(status);
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.save(order);

        List<OrderItem> items = orderItemRepository.findByOrder(order);
        return OrderMapper.toResponse(order, items);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public OrderResponse updateOrderStatusById(Long orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        return updateOrderStatus(order.getOrderNumber(), status);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public OrderTrackingResponse getTracking(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        return buildTrackingResponse(order);
    }

    @Override
    public OrderTrackingResponse getTrackingForUser(Long orderId, User user) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        if (!order.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedException("You are not authorized to view tracking for this order");
        }
        return buildTrackingResponse(order);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public OrderTrackingResponse updateTracking(Long orderId, OrderTrackingPatchRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        order.setCourierName(request.getCourierName());
        order.setTrackingId(request.getTrackingId());
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.save(order);
        return buildTrackingResponse(order);
    }

    /**
     * Courier fields plus current status and a synthetic timeline (no per-status history in DB).
     */
    private OrderTrackingResponse buildTrackingResponse(Order order) {
        return new OrderTrackingResponse(
                order.getId(),
                order.getCourierName(),
                order.getTrackingId(),
                order.getStatus(),
                buildTimeline(order));
    }

    private List<TimelineItem> buildTimeline(Order order) {
        LocalDateTime created = order.getCreatedAt();
        LocalDateTime updated = order.getUpdatedAt();
        if (created == null) {
            created = updated != null ? updated : LocalDateTime.now();
        }
        LocalDateTime laterTs = updated != null ? updated : created;

        OrderStatus current = order.getStatus();
        List<TimelineItem> items = new ArrayList<>();

        if (current == OrderStatus.CANCELLED) {
            items.add(new TimelineItem(OrderStatus.PENDING, created));
            items.add(new TimelineItem(OrderStatus.CANCELLED, laterTs));
            return items;
        }

        if (current == OrderStatus.RETURNED) {
            items.add(new TimelineItem(OrderStatus.PENDING, created));
            items.add(new TimelineItem(OrderStatus.CONFIRMED, laterTs));
            items.add(new TimelineItem(OrderStatus.SHIPPED, laterTs));
            items.add(new TimelineItem(OrderStatus.DELIVERED, laterTs));
            items.add(new TimelineItem(OrderStatus.RETURNED, laterTs));
            return items;
        }

        items.add(new TimelineItem(OrderStatus.PENDING, created));

        int rank = switch (current) {
            case PENDING -> 0;
            case CONFIRMED -> 1;
            case SHIPPED -> 2;
            case DELIVERED -> 3;
            case CANCELLED, RETURNED ->
                    throw new IllegalStateException("timeline branch should have returned earlier");
        };

        if (rank >= 1) {
            items.add(new TimelineItem(OrderStatus.CONFIRMED, laterTs));
        }
        if (rank >= 2) {
            items.add(new TimelineItem(OrderStatus.SHIPPED, laterTs));
        }
        if (rank >= 3) {
            items.add(new TimelineItem(OrderStatus.DELIVERED, laterTs));
        }

        return items;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public OrderResponse cancelOrder(String orderNumber, Long userId) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        if (!order.getUser().getId().equals(userId)) {
            throw new BadRequestException("You cannot cancel this order");
        }
        return cancelOrderInternal(order);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public OrderResponse cancelOrderByAdmin(String orderNumber) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        return cancelOrderInternal(order);
    }

    @Override
    @Transactional
    public void cancelOrder(Long orderId, User user) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        if (!order.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("You are not authorized to cancel this order");
        }
        if (order.getStatus() != OrderStatus.PENDING && order.getStatus() != OrderStatus.CONFIRMED) {
            throw new BadRequestException("Only pending or placed orders can be cancelled");
        }
        restoreStock(order);
        order.setStatus(OrderStatus.CANCELLED);
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.save(order);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void markOrderConfirmedAfterPayment(Order order) {
        if (order.getStatus() != OrderStatus.PENDING) {
            return;
        }
        order.setStatus(OrderStatus.CONFIRMED);
        order.setPaymentStatus(PaymentStatus.SUCCESS);
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.save(order);
    }

    private OrderResponse cancelOrderInternal(Order order) {
        validateCancellation(order);
        if (order.getStatus() == OrderStatus.PENDING || order.getStatus() == OrderStatus.CONFIRMED) {
            restoreStock(order);
        }
        order.setStatus(OrderStatus.CANCELLED);
        order.setUpdatedAt(LocalDateTime.now());
        Order savedOrder = orderRepository.save(order);
        List<OrderItem> items = orderItemRepository.findByOrder(savedOrder);
        return OrderMapper.toResponse(savedOrder, items);
    }

    private void restoreStock(Order order) {
        List<OrderItem> items = orderItemRepository.findByOrder(order);
        for (OrderItem oi : items) {
            if (oi.getProductSize() == null) {
                continue;
            }
            ProductSize ps = productSizeRepository.findById(oi.getProductSize().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Variant not found"));
            ps.setStock(ps.getStock() + oi.getQuantity());
            productSizeRepository.save(ps);
        }
    }

    private void validateCancellation(Order order) {
        OrderStatus status = order.getStatus();
        if (status == OrderStatus.DELIVERED) {
            throw new BadRequestException("Order cannot be cancelled after delivery");
        }
        if (status == OrderStatus.CANCELLED) {
            throw new BadRequestException("Order already cancelled");
        }
        if (status == OrderStatus.RETURNED) {
            throw new BadRequestException("Order already returned");
        }
    }

    private void validateStatusTransition(OrderStatus currentStatus, OrderStatus newStatus) {
        Set<OrderStatus> allowed = VALID_TRANSITIONS.get(currentStatus);
        if (allowed == null || !allowed.contains(newStatus)) {
            throw new BadRequestException(
                    "Invalid status transition from " + currentStatus + " to " + newStatus);
        }
    }

    private static final Map<OrderStatus, Set<OrderStatus>> VALID_TRANSITIONS = Map.of(
            OrderStatus.PENDING, Set.of(OrderStatus.CONFIRMED, OrderStatus.CANCELLED),
            OrderStatus.CONFIRMED, Set.of(OrderStatus.SHIPPED, OrderStatus.CANCELLED),
            OrderStatus.SHIPPED, Set.of(OrderStatus.DELIVERED, OrderStatus.CANCELLED),
            OrderStatus.DELIVERED, Set.of(OrderStatus.RETURNED),
            OrderStatus.CANCELLED, Set.of(),
            OrderStatus.RETURNED, Set.of()
    );
}
