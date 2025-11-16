package com.example.team_dashboard_app.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.team_dashboard_app.entity.WorkLog;

public interface WorkLogRepository extends JpaRepository<WorkLog, Long> {

	List<WorkLog> findByWorkDateBetween(LocalDate from, LocalDate to);

}