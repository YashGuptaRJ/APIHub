
package com.apihub.core.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.apihub.core.entity.ApiKey;

public interface ApiKeyRepository extends JpaRepository<ApiKey, Long> {

	// kisi subscription se linked API Keys fetch karega.
	List<ApiKey> findBySubscriptionId(Long subscriptionId);

	// API Key ko uski unique value se search karega.
	Optional<ApiKey> findByKeyValue(String keyValue);

	@Query("""
			    SELECT a FROM ApiKey a
			    JOIN FETCH a.subscription s
			    JOIN FETCH s.user
			    WHERE a.id = :apiKeyId
			""")
	Optional<ApiKey> findByIdWithSubscriptionAndUser(@Param("apiKeyId") Long apiKeyId);

	@Query("""
			    SELECT a FROM ApiKey a
			    JOIN FETCH a.subscription s
			    WHERE a.keyValue = :keyValue
			""")
	Optional<ApiKey> findByKeyValueWithSubscription(@Param("keyValue") String keyValue);

	// Is query se API Key ke saath uski Subscription aur Subscription ka Plan bhi
	// load hoga.
	// Humein Plan ka requestLimit check karna hai.
	@Query("""
			    SELECT a FROM ApiKey a
			    JOIN FETCH a.subscription s
			    JOIN FETCH s.plan
			    WHERE a.keyValue = :keyValue
			""")
	Optional<ApiKey> findByKeyValueWithSubscriptionAndPlan(@Param("keyValue") String keyValue);



	// Gateway ke liye API Key + Subscription + User + Plan + API fetch karega.
	@Query("""
			    SELECT a FROM ApiKey a
			    JOIN FETCH a.subscription s
			    JOIN FETCH s.user
			    JOIN FETCH s.plan p
			    JOIN FETCH p.api
			    WHERE a.keyValue = :keyValue
			""")
	Optional<ApiKey> findByKeyValueWithSubscriptionPlanAndApi(
			@Param("keyValue") String keyValue);


}
