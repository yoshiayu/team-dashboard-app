package com.example.team_dashboard_app.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.team_dashboard_app.entity.Project;

public interface ProjectRepository extends JpaRepository<Project, Long> {
}