package com.example.team_dashboard_app.controller;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.team_dashboard_app.repository.ProjectRepository;
import com.example.team_dashboard_app.repository.UserRepository;

@Controller
public class DashboardController {

	private final UserRepository userRepository;
	private final ProjectRepository projectRepository;

	public DashboardController(UserRepository userRepository,
			ProjectRepository projectRepository) {
		this.userRepository = userRepository;
		this.projectRepository = projectRepository;
	}

	@GetMapping("/")
	public String root() {
		return "redirect:/dashboard";
	}

	@GetMapping("/dashboard")
	public String dashboard(
			@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
			@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
			Long userId,
			Long projectId,
			Model model) {

		LocalDate defaultTo = (to != null) ? to : LocalDate.now();
		LocalDate defaultFrom = (from != null) ? from : defaultTo.minusDays(6);

		model.addAttribute("pageTitle", "チーム工数ダッシュボード");
		model.addAttribute("users", userRepository.findAll());
		model.addAttribute("projects", projectRepository.findAll());
		model.addAttribute("from", defaultFrom);
		model.addAttribute("to", defaultTo);
		model.addAttribute("selectedUserId", userId);
		model.addAttribute("selectedProjectId", projectId);

		return "dashboard";
	}
}