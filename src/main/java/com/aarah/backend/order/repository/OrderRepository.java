package com.aarah.backend.order.repository;

import com.aarah.backend.order.entity.Order;
import com.aarah.backend.order.enums.OrderStatus;
import com.aarah.backend.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing {@link Order} entities.
 *
 * <p>
 * Provides database operations related to orders.
 * Extends {@link JpaRepository} to inherit standard CRUD methods.
 * </p>
 *
 * <p>
 * Custom query methods are defined to support:
 * - fetching orders by user
 * - fetching order by order number
 * </p>
 */
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Retrieves all orders belonging to a specific user.
     *
     * <p>
     * ⚠️ Not recommended for large datasets.
     * Use {@link #findByUser(User, Pageable)} for pagination.
     * </p>
     *
     * @param user user entity
     * @return list of orders placed by the user
     */
    List<Order> findByUser(User user);
    /**
     * Retrieves an order by its public order number.
     *
     * @param orderNumber unique order number
     * @return optional order
     */
    Optional<Order> findByOrderNumber(String orderNumber);

    Optional<Order> findByOrderNumberAndUser(String orderNumber, User user);

    /**
     * Retrieves paginated orders for a specific user.
     *
     * @param user     user entity
     * @param pageable pagination information
     * @return paginated orders
     */
    Page<Order> findByUser(User user, Pageable pageable);

    /**
     * Retrieves all orders with pagination (Admin use case).
     *
     * <p>
     * This method supports efficient retrieval of large datasets
     * using pagination.
     * </p>
     *
     * @param pageable pagination information
     * @return paginated orders
     */
    Page<Order> findAll(Pageable pageable);

    /**
     * Retrieves orders filtered by status with pagination.
     *
     * @param status   order status
     * @param pageable pagination information
     * @return paginated orders
     */
    Page<Order> findByStatus(OrderStatus status, Pageable pageable);

    /**
     * Finds an order owned by the given user.
     *
     * @param id     order pk
     * @param userId owner user id
     * @return order if found
     */
    Optional<Order> findByIdAndUser_Id(Long id, Long userId);

    /**
     * Admin page with optional status and text search.
     *
     * @param status optional order status
     * @param search optional text against order number, shipping name, or tracking id
     * @param pageable paging
     * @return paged orders
     */
    @Query("""
            select o from Order o
            where (:status is null or o.status = :status)
              and (
                    :search is null or :search = '' or
                    lower(o.orderNumber) like lower(concat('%', :search, '%')) or
                    lower(concat(o.shippingFirstName, ' ', o.shippingLastName)) like lower(concat('%', :search, '%')) or
                    lower(coalesce(o.trackingId, '')) like lower(concat('%', :search, '%'))
                  )
            order by o.createdAt desc
            """)
    Page<Order> searchForAdmin(@Param("status") OrderStatus status,
                               @Param("search") String search,
                               Pageable pageable);

    /**
     * Recent orders for dashboard.
     *
     * @param pageable limit
     * @return recent orders
     */
    @Query("select o from Order o order by o.createdAt desc")
    Page<Order> findRecent(Pageable pageable);

    /**
     * Revenue grouped by date bucket (DB date) after a start instant.
     *
     * @param start start instant inclusive
     * @return rows [date, revenue]
     */
    @Query("""
            select cast(o.createdAt as date), coalesce(sum(o.totalAmount), 0)
            from Order o
            where o.createdAt >= :start and o.status <> com.aarah.backend.order.enums.OrderStatus.CANCELLED
            group by cast(o.createdAt as date)
            order by cast(o.createdAt as date)
            """)
    List<Object[]> revenueByDaySince(@Param("start") LocalDateTime start);
}