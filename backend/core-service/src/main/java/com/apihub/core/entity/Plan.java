
package com.apihub.core.entity;

import java.math.BigDecimal;
import jakarta.persistence.Column;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;

@Entity
@Table(name = "plans")
public class Plan {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String planName;

	private Integer requestLimit;

	private Integer durationDays;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal price;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal extraChargePerThousandRequests;

	@JsonIgnore
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "api_id", nullable = false)
	private Api api;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getPlanName() {
		return planName;
	}

	public void setPlanName(String planName) {
		this.planName = planName;
	}

	public Integer getRequestLimit() {
		return requestLimit;
	}

	public void setRequestLimit(Integer requestLimit) {
		this.requestLimit = requestLimit;
	}

	public Integer getDurationDays() {
		return durationDays;
	}

	public void setDurationDays(Integer durationDays) {
		this.durationDays = durationDays;
	}

	public Api getApi() {
		return api;
	}

	public void setApi(Api api) {
		this.api = api;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public void setPrice(BigDecimal price) {
		this.price = price;
	}

	public BigDecimal getExtraChargePerThousandRequests() {
		return extraChargePerThousandRequests;
	}

	public void setExtraChargePerThousandRequests(BigDecimal extraChargePerThousandRequests) {
		this.extraChargePerThousandRequests = extraChargePerThousandRequests;
	}
	// Getters and Setters

}
