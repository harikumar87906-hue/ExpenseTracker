package com.example.expensetracker.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.expensetracker.dto.IncomeDTO;
import com.example.expensetracker.service.IncomeService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/incomes")
public class IncomeController {
	
	private final IncomeService incomeService;
	
	@PostMapping
	public ResponseEntity<IncomeDTO> addIncome(@RequestBody IncomeDTO incomeDTO) {
		IncomeDTO createdIncome = incomeService.addIncome(incomeDTO);
		return ResponseEntity.status(HttpStatus.CREATED).body(createdIncome);
	}
	
	@GetMapping
	public ResponseEntity<List<IncomeDTO>> getCurrentMonthExpensesForCurrentUser() {
		List<IncomeDTO> expenses = incomeService.getCurrentMonthExpensesForCurrentUser();
		return ResponseEntity.ok(expenses);
	}
	
	@PostMapping("/delete/{id}")
	public ResponseEntity<Void> deleteIncomeById(@RequestBody Long id) {
		incomeService.deleteIncomeById(id);
		return ResponseEntity.noContent().build();
	}
}
