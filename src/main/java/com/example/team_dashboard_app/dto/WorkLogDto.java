package com.example.team_dashboard_app.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class WorkLogDto {

	private Long id;
	private LocalDate workDate;
	private BigDecimal hours;
	private String category;
	private String note;
	private Long userId;
	private String userName;
	private Long projectId;
	private String projectName;

	public WorkLogDto() {
	}

	public WorkLogDto(Long id,
			LocalDate workDate,
			BigDecimal hours,
			String category,
			String note,
			Long userId,
			String userName,
			Long projectId,
			String projectName) {
		this.id = id;
		this.workDate = workDate;
		this.hours = hours;
		this.category = category;
		this.note = note;
		this.userId = userId;
		this.userName = userName;
		this.projectId = projectId;
		this.projectName = projectName;
	}

	public Long getId() {
		return id;
	}

	public LocalDate getWorkDate() {
		return workDate;
	}

	public BigDecimal getHours() {
		return hours;
	}

	public String getCategory() {
		return category;
	}

	public String getNote() {
		return note;
	}

	public Long getUserId() {
		return userId;
	}

	public String getUserName() {
		return userName;
	}

	public Long getProjectId() {
		return projectId;
	}

	public String getProjectName() {
		return projectName;
	}
}