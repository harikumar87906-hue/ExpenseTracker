package com.example.expensetracker.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.expensetracker.dto.ExpenseDTO;
import com.example.expensetracker.dto.FilterDTO;
import com.example.expensetracker.dto.IncomeDTO;
import com.example.expensetracker.service.ExpenseService;
import com.example.expensetracker.service.IncomeService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/filter")
@RequiredArgsConstructor
public class FilterController {
	
	private final ExpenseService expenseService;
	private final IncomeService incomeService;
	
	@PostMapping
	public ResponseEntity<?> filterTransactions(@RequestBody FilterDTO filterDTO){
		//prepare filter parameters with defaults
		LocalDate startDate = filterDTO.getStartDate() != null ? filterDTO.getStartDate() : LocalDate.MIN;
		LocalDate endDate = filterDTO.getEndDate() != null ? filterDTO.getEndDate() : LocalDate.now();
		String keyword = filterDTO.getKeyword() != null ? filterDTO.getKeyword() : ""; // can be null
		String sortField = filterDTO.getSortField() != null ? filterDTO.getSortField() : "date";
		Sort.Direction sortDirection = "desc".equalsIgnoreCase(filterDTO.getSortOrder()) ? Sort.Direction.DESC : Sort.Direction.ASC;
		Sort sort = Sort.by(sortDirection, sortField);
		
		if ("income".equalsIgnoreCase(filterDTO.getType())) {
			List<IncomeDTO> incomes = incomeService.filterIncomes(startDate, endDate, keyword, sort);
			return ResponseEntity.ok(incomes);
		} else if ("expense".equalsIgnoreCase(filterDTO.getType())) {
			List<ExpenseDTO> expenses = expenseService.filterExpenses(startDate, endDate, keyword, sort);
			return ResponseEntity.ok(expenses);
		} else {
			return ResponseEntity.badRequest().body("Invalid type. Must be 'income' or 'expense'.");
			
		}
	}
}
