package com.example.team_dashboard_app.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.team_dashboard_app.dto.WorkLogDto;
import com.example.team_dashboard_app.entity.WorkLog;
import com.example.team_dashboard_app.repository.WorkLogRepository;

@RestController
public class WorkLogApiController {

	private final WorkLogRepository workLogRepository;

	public WorkLogApiController(WorkLogRepository workLogRepository) {
		this.workLogRepository = workLogRepository;
	}

	@GetMapping("/api/worklogs")
	public List<WorkLogDto> getWorkLogs(
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
			@RequestParam(required = false) Optional<Long> userId,
			@RequestParam(required = false) Optional<Long> projectId) {

		List<WorkLog> logs = workLogRepository.findByWorkDateBetween(from, to);

		return logs.stream()
				.filter(log -> userId.map(id -> log.getUser().getId().equals(id)).orElse(true))
				.filter(log -> projectId.map(id -> log.getProject().getId().equals(id)).orElse(true))
				.map(log -> new WorkLogDto(
						log.getId(),
						log.getWorkDate(),
						log.getHours(),
						log.getCategory(),
						log.getNote(),
						log.getUser().getId(),
						log.getUser().getName(),
						log.getProject().getId(),
						log.getProject().getName()))
				.collect(Collectors.toList());
	}
}