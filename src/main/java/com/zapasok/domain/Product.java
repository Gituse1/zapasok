package com.zapasok.domain;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "products")
public class Product {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 120)
	private String name;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 32)
	private Category category;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 16)
	private Unit unit;

	@Column(name = "supplier_id", nullable = false)
	private Long supplierId;

	@Column(name = "default_shelf_life_days")
	private Integer defaultShelfLifeDays;

	@Column(name = "package_size", nullable = false, precision = 12, scale = 3)
	private BigDecimal packageSize;

	@Column(name = "daily_consumption", nullable = false, precision = 12, scale = 3)
	private BigDecimal dailyConsumption;

	@Column(nullable = false)
	private boolean archived;

	public Product() {
	}

	public Product(
			Long id,
			String name,
			Category category,
			Unit unit,
			Long supplierId,
			Integer defaultShelfLifeDays,
			BigDecimal packageSize,
			BigDecimal dailyConsumption,
			boolean archived
	) {
		this.id = id;
		this.name = name;
		this.category = category;
		this.unit = unit;
		this.supplierId = supplierId;
		this.defaultShelfLifeDays = defaultShelfLifeDays;
		this.packageSize = packageSize;
		this.dailyConsumption = dailyConsumption;
		this.archived = archived;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Category getCategory() {
		return category;
	}

	public void setCategory(Category category) {
		this.category = category;
	}

	public Unit getUnit() {
		return unit;
	}

	public void setUnit(Unit unit) {
		this.unit = unit;
	}

	public Long getSupplierId() {
		return supplierId;
	}

	public void setSupplierId(Long supplierId) {
		this.supplierId = supplierId;
	}

	public Integer getDefaultShelfLifeDays() {
		return defaultShelfLifeDays;
	}

	public void setDefaultShelfLifeDays(Integer defaultShelfLifeDays) {
		this.defaultShelfLifeDays = defaultShelfLifeDays;
	}

	public BigDecimal getPackageSize() {
		return packageSize;
	}

	public void setPackageSize(BigDecimal packageSize) {
		this.packageSize = packageSize;
	}

	public BigDecimal getDailyConsumption() {
		return dailyConsumption;
	}

	public void setDailyConsumption(BigDecimal dailyConsumption) {
		this.dailyConsumption = dailyConsumption;
	}

	public boolean isArchived() {
		return archived;
	}

	public void setArchived(boolean archived) {
		this.archived = archived;
	}

}
