package com.example.expensetracker.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;

import com.example.expensetracker.dto.ExpenseDTO;
import com.example.expensetracker.dto.IncomeDTO;
import com.example.expensetracker.dto.RecentTransactionDTO;
import com.example.expensetracker.entity.ProfileEntity;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DashboardService {
	
	private final ExpenseService expenseService;
	private final IncomeService incomeService;
	private final ProfileService profileService;
	
	public Map<String, Object> getDashboardData() {
		ProfileEntity profile = profileService.getCurrentProfile();
		Map<String, Object> returnValue = new LinkedHashMap<>();
		List<ExpenseDTO> latestExpenses = expenseService.getLatest5ExpensesForCurrentUser();
		List<IncomeDTO> latestIncomes = incomeService.getLatest5ExpensesForCurrentUser();
		
		List<RecentTransactionDTO> recentTransactionDTOs = Stream.concat(
				latestIncomes.stream().map(income -> RecentTransactionDTO.builder()
				.id(income.getId())
				.profileId(profile.getId())
				.icon(income.getIcon())
				.name(income.getName())
				.amount(income.getAmount())
				.date(income.getDate())
				.createdAt(income.getCreatedAt())
				.updatedAt(income.getUpdatedAt())
				.type("income")
				.build()),
				
			latestExpenses.stream().map(expense -> RecentTransactionDTO.builder()
					.id(expense.getId())
					.profileId(profile.getId())
					.icon(expense.getIcon())
					.name(expense.getName())
					.amount(expense.getAmount())
					.date(expense.getDate())
					.createdAt(expense.getCreatedAt())
					.updatedAt(expense.getUpdatedAt())
					.type("expense")
					.build()))
				.sorted((a, b) -> {
					int cmp = b.getDate().compareTo(a.getDate());
					if (cmp == 0 && a.getCreatedAt() != null && b.getCreatedAt() != null) {
                        return b.getCreatedAt().compareTo(a.getCreatedAt());
                    } else {
                        return cmp;
					}
				}).collect(Collectors.toList());
		returnValue.put("totalBalance",incomeService.getTotalIncomesForCurrentUser()
				.subtract(expenseService.getTotalExpensesForCurrentUser()));
		returnValue.put("totalIncomes", incomeService.getTotalIncomesForCurrentUser());
		returnValue.put("totalExpenses", expenseService.getTotalExpensesForCurrentUser());
		returnValue.put("recent5Expenses", latestExpenses);
		returnValue.put("recent5Incomes", latestIncomes);
		returnValue.put("recentTransactions", recentTransactionDTOs);
		return returnValue;
	}
}
