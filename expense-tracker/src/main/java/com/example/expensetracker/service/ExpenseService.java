package com.example.expensetracker.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.example.expensetracker.dto.ExpenseDTO;
import com.example.expensetracker.entity.CategoryEntity;
import com.example.expensetracker.entity.ExpenseEntity;
import com.example.expensetracker.entity.ProfileEntity;
import com.example.expensetracker.repository.CategoryRepository;
import com.example.expensetracker.repository.ExpenseRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ExpenseService {
	
	private final CategoryRepository categoryRepository;
	private final ExpenseRepository expenseRepository;
	private final ProfileService profileService;
	
	public ExpenseDTO addExpense(ExpenseDTO expenseDTO) {
		ProfileEntity profileEntity = profileService.getCurrentProfile();
		CategoryEntity categoryEntity = categoryRepository.findById(expenseDTO.getCategoryId())
			.orElseThrow(() -> new RuntimeException("Category not found"));
		ExpenseEntity expenseEntity = toEntity(expenseDTO, profileEntity, categoryEntity);
		expenseEntity = expenseRepository.save(expenseEntity);
		return toDTO(expenseEntity);	
	}
	
	//Returns the total expenses for the current month
	public List<ExpenseDTO> getCurrentMonthExpensesForCurrentUser() {
		ProfileEntity profileEntity = profileService.getCurrentProfile();
		LocalDate now = LocalDate.now();
		LocalDate startDate = now.withDayOfMonth(1);
		LocalDate endDate = now.withDayOfMonth(now.lengthOfMonth());
		List<ExpenseEntity> list = expenseRepository.findByProfileIdAndDateBetween(profileEntity.getId(), startDate, endDate);
		return list.stream().map(this::toDTO).toList();		
	}
	
	//Delete expense by id for current user
	public void deleteExpenseById(Long expenseId) {
        ProfileEntity profileEntity = profileService.getCurrentProfile();
        ExpenseEntity expenseEntity = expenseRepository.findById(expenseId)
        		.orElseThrow(() -> new RuntimeException("Expense not found"));
		if (!expenseEntity.getProfile().getId().equals(profileEntity.getId())) {
			throw new RuntimeException("Unauthorized to delete this expense");
		}
        expenseRepository.delete(expenseEntity);
	}
	
	//Get latest 5 expenses for current user
	public List<ExpenseDTO> getLatest5ExpensesForCurrentUser() {
		ProfileEntity profileEntity = profileService.getCurrentProfile();
		List<ExpenseEntity> list = expenseRepository.findTop5ByProfileIdOrderByDateDesc(profileEntity.getId());
		return list.stream().map(this::toDTO).toList();
	}
	
	//Get total expenses for current user
	public BigDecimal getTotalExpensesForCurrentUser() {
		ProfileEntity profileEntity = profileService.getCurrentProfile();
		BigDecimal total = expenseRepository.findTotalExpenseByProfileId(profileEntity.getId());
		return total != null ? total : BigDecimal.ZERO;
	}
	
	//filter expenses by date range and keyword
	public List<ExpenseDTO> filterExpenses(LocalDate startData, LocalDate endDate, String keyword, Sort sort) {
		ProfileEntity profileEntity = profileService.getCurrentProfile();
		List<ExpenseEntity> list = expenseRepository.findByProfileIdAndDateBetweenAndNameContainingIgnoreCase(profileEntity.getId(), startData, endDate, keyword, sort);
		return list.stream().map(this::toDTO).toList();
	}
	
	//Notifications
	public List<ExpenseDTO> getExpensesForToday(Long profileId, LocalDate date) {
		List<ExpenseEntity> list = expenseRepository.findByProfileIdAndDate(profileId, date);
		return list.stream().map(this::toDTO).toList();
	}
	
	//helper method 
	public ExpenseEntity toEntity(ExpenseDTO expenseDTO, ProfileEntity profile, CategoryEntity category) {
		return ExpenseEntity.builder()
				.name(expenseDTO.getName())
				.icon(expenseDTO.getIcon())
				.amount(expenseDTO.getAmount())
				.profile(profile)
				.category(category)
				.build();
	}
	
	public ExpenseDTO toDTO(ExpenseEntity expenseEntity) {
		return ExpenseDTO.builder()
                .id(expenseEntity.getId())
                .name(expenseEntity.getName())
                .icon(expenseEntity.getIcon())
                .categoryId(expenseEntity.getCategory() != null ? expenseEntity.getCategory().getId(): null)
                .categoryName(expenseEntity.getCategory() != null ? expenseEntity.getCategory().getName(): null)
                .amount(expenseEntity.getAmount())
                .date(expenseEntity.getDate())
                .createdAt(expenseEntity.getCreatedAt())
                .updatedAt(expenseEntity.getUpdatedAt())
                .build();
	}
}
