

package com.apihub.core.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.apihub.core.entity.Subscription;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    List<Subscription> findByUserId(Long userId);

    List<Subscription> findByStatus(String status);

    Optional<Subscription> findByIdAndUserId(Long id, Long userId);

    // Find existing pending subscription for the same API.
    Optional<Subscription> findFirstByUserIdAndPlanApiIdAndStatusOrderByIdDesc(
            Long userId, Long apiId, String status);

    // Check active and unexpired subscription for the same API.

@Query("""
        SELECT s FROM Subscription s
        WHERE s.user.id = :userId
        AND s.plan.api.id = :apiId
        AND UPPER(s.status) = 'ACTIVE'
        AND s.endDate > :now
        """)
List<Subscription> findActiveSubscription(
        @Param("userId") Long userId,
        @Param("apiId") Long apiId,
        @Param("now") LocalDateTime now);


    // Existing invoice service method.
    @Query("""
            SELECT s FROM Subscription s
            JOIN FETCH s.plan
            JOIN FETCH s.user
            WHERE s.id = :subscriptionId
            """)
    Optional<Subscription> findByIdWithPlan(
            @Param("subscriptionId") Long subscriptionId);

    // Fetch subscriptions with plan and API details.
    @Query("""
            SELECT s FROM Subscription s
            JOIN FETCH s.plan p
            JOIN FETCH p.api
            WHERE s.user.id = :userId
            """)
    List<Subscription> findByUserIdWithPlanAndApi(
            @Param("userId") Long userId);
}
