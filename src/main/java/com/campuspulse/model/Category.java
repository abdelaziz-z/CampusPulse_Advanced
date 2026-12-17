package com.campuspulse.model;

import jakarta.persistence.*;

/** Event category such as "Technology" or "Career". */
@Entity
@Table(name = "categories")
public class Category {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true, length = 80)
	private String name;

	@Column(length = 255)
	private String description;

	/** Colour used for the category badge, e.g. #2f4b9a */
	@Column(nullable = false, length = 7)
	private String color = "#7a1f3d";

	public Category() {
	}

	public Category(String name, String description, String color) {
		this.name = name;
		this.description = description;
		this.color = color;
	}

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public String getName() { return name; }
	public void setName(String name) { this.name = name; }
	public String getDescription() { return description; }
	public void setDescription(String description) { this.description = description; }
	public String getColor() { return color; }
	public void setColor(String color) { this.color = color; }
}
