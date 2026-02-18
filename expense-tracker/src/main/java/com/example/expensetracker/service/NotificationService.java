package com.example.expensetracker.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.example.expensetracker.dto.ExpenseDTO;
import com.example.expensetracker.entity.ProfileEntity;
import com.example.expensetracker.repository.ProfileRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {
	
	private final EmailService emailService;
	private final ProfileRepository profileRepository;
	private final ExpenseService expenseService;
	
	@Value("${money.manager.fronteend.url}")
	private String frontendUrl;
	
	@Scheduled(cron = "0 0 8 * * ?" ,zone = "IST") // Every day at 8 AM
	public void sendDailyIncomeExpenseRemainder() {
		log.info("Starting daily income and expense reminder task");
		profileRepository.findAll().forEach(profile -> {
			try {
				var expenses = expenseService.getCurrentMonthExpensesForCurrentUser();
				if (expenses.isEmpty()) {
					emailService.sendEmail(profile.getEmail(), "Daily Expense Reminder",
							"This is the daily remainder for the expense manager. Please log in to your account and add your expenses: "
									+ frontendUrl);
					System.out.println("Sent daily reminder email to profile id " + profile.getId());
				}
			} catch (Exception e) {
				log.error("Error sending daily reminder email to profile id {}: {}", profile.getId(), e.getMessage());
			}
		});
	}
	
	@Scheduled(cron = "0 0 23 * * ?" ,zone = "IST") // Every day at 11  PM
	public void sendDailyExpenseSummary() {
		log.info("Starting daily expense summary task");
		List<ProfileEntity> profiles = profileRepository.findAll();
		for (ProfileEntity profile : profiles) {
			List<ExpenseDTO> todaysExpenses = expenseService.getExpensesForToday(profile.getId(),LocalDate.now());
			if (profile != null) {
				StringBuilder table = new StringBuilder();
				table.append("Today expense");
				table.append("\n");
				int i = 1;
				for (ExpenseDTO expense : todaysExpenses) {
					table.append(i++).append(". ").append(expense.getName()).append(" - ").append(expense.getAmount())
							.append("\n");
				}
				
				String body = "Dear " + profile.getFullName() + ",\n\nHere is your daily expense summary:\n\n"
						+ table.toString() + "\n\nPlease log in to your account for more details: " + frontendUrl;
				emailService.sendEmail(profile.getEmail(), "Daily Expense Summary", body);
			}
		}
	}
	
	
}
