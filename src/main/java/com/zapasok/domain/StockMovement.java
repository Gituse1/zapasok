package com.zapasok.domain;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "stock_movements")
public class StockMovement {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "product_id", nullable = false)
	private Long productId;

	@Column(name = "batch_id")
	private Long batchId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 16)
	private MovementType type;

	@Column(nullable = false, precision = 12, scale = 3)
	private BigDecimal quantity;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	@Column(name = "performed_by", nullable = false, length = 120)
	private String performedBy;

	public StockMovement() {
	}

	public StockMovement(
			Long id,
			Long productId,
			Long batchId,
			MovementType type,
			BigDecimal quantity,
			Instant createdAt,
			String performedBy
	) {
		this.id = id;
		this.productId = productId;
		this.batchId = batchId;
		this.type = type;
		this.quantity = quantity;
		this.createdAt = createdAt;
		this.performedBy = performedBy;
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

	public Long getBatchId() {
		return batchId;
	}

	public void setBatchId(Long batchId) {
		this.batchId = batchId;
	}

	public MovementType getType() {
		return type;
	}

	public void setType(MovementType type) {
		this.type = type;
	}

	public BigDecimal getQuantity() {
		return quantity;
	}

	public void setQuantity(BigDecimal quantity) {
		this.quantity = quantity;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Instant createdAt) {
		this.createdAt = createdAt;
	}

	public String getPerformedBy() {
		return performedBy;
	}

	public void setPerformedBy(String performedBy) {
		this.performedBy = performedBy;
	}

}
