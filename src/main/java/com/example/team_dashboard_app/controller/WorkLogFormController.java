package com.example.team_dashboard_app.controller;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.antlr.v4.runtime.misc.NotNull;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.team_dashboard_app.entity.Project;
import com.example.team_dashboard_app.entity.User;
import com.example.team_dashboard_app.entity.WorkLog;
import com.example.team_dashboard_app.repository.ProjectRepository;
import com.example.team_dashboard_app.repository.UserRepository;
import com.example.team_dashboard_app.repository.WorkLogRepository;

@Controller
@RequestMapping("/worklogs")
public class WorkLogFormController {

	private final WorkLogRepository workLogRepository;
	private final UserRepository userRepository;
	private final ProjectRepository projectRepository;

	public WorkLogFormController(WorkLogRepository workLogRepository,
			UserRepository userRepository,
			ProjectRepository projectRepository) {
		this.workLogRepository = workLogRepository;
		this.userRepository = userRepository;
		this.projectRepository = projectRepository;
	}

	@GetMapping("/new")
	public String newForm(Model model) {
		model.addAttribute("pageTitle", "工数登録");
		model.addAttribute("users", userRepository.findAll());
		model.addAttribute("projects", projectRepository.findAll());
		model.addAttribute("today", LocalDate.now());
		return "worklog_form";
	}

	@PostMapping
	public String create(
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate workDate,
			@RequestParam Long userId,
			@RequestParam Long projectId,
			@RequestParam @NotNull BigDecimal hours,
			@RequestParam(required = false) String category,
			@RequestParam(required = false) String note) {

		User user = userRepository.findById(userId)
				.orElseThrow(() -> new IllegalArgumentException("Invalid userId"));
		Project project = projectRepository.findById(projectId)
				.orElseThrow(() -> new IllegalArgumentException("Invalid projectId"));

		WorkLog log = new WorkLog(workDate, hours, category, note, user, project);
		workLogRepository.save(log);

		return "redirect:/dashboard";
	}
}