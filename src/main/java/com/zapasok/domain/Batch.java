package com.zapasok.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "batches")
public class Batch {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "product_id", nullable = false)
	private Long productId;

	@Column(name = "received_date", nullable = false)
	private LocalDate receivedDate;

	@Column(name = "expiry_date")
	private LocalDate expiryDate;

	@Column(name = "initial_quantity", nullable = false, precision = 12, scale = 3)
	private BigDecimal initialQuantity;

	@Column(name = "remaining_quantity", nullable = false, precision = 12, scale = 3)
	private BigDecimal remainingQuantity;

	public Batch() {
	}

	public Batch(
			Long id,
			Long productId,
			LocalDate receivedDate,
			LocalDate expiryDate,
			BigDecimal initialQuantity,
			BigDecimal remainingQuantity
	) {
		this.id = id;
		this.productId = productId;
		this.receivedDate = receivedDate;
		this.expiryDate = expiryDate;
		this.initialQuantity = initialQuantity;
		this.remainingQuantity = remainingQuantity;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getProductId() {
		return productId;
	}

	public void setProductId(Long productId) {
		this.productId = productId;
	}

	public LocalDate getReceivedDate() {
		return receivedDate;
	}

	public void setReceivedDate(LocalDate receivedDate) {
		this.receivedDate = receivedDate;
	}

	public LocalDate getExpiryDate() {
		return expiryDate;
	}

	public void setExpiryDate(LocalDate expiryDate) {
		this.expiryDate = expiryDate;
	}

	public BigDecimal getInitialQuantity() {
		return initialQuantity;
	}

	public void setInitialQuantity(BigDecimal initialQuantity) {
		this.initialQuantity = initialQuantity;
	}

	public BigDecimal getRemainingQuantity() {
		return remainingQuantity;
	}

	public void setRemainingQuantity(BigDecimal remainingQuantity) {
		this.remainingQuantity = remainingQuantity;
	}

}
