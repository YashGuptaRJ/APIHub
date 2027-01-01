
package com.apihub.subscription.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.apihub.subscription.entity.ApiKey;

public interface ApiKeyRepository extends JpaRepository<ApiKey, Long> {

    Optional<ApiKey> findByKeyValue(String keyValue);

    List<ApiKey> findBySubscriptionId(Long subscriptionId);

    Optional<ApiKey> findByIdAndSubscriptionId(Long id, Long subscriptionId);

    boolean existsByKeyValue(String keyValue);

}
