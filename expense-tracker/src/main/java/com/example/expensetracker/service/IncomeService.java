package com.example.expensetracker.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.example.expensetracker.dto.ExpenseDTO;
import com.example.expensetracker.dto.IncomeDTO;
import com.example.expensetracker.entity.CategoryEntity;
import com.example.expensetracker.entity.ExpenseEntity;
import com.example.expensetracker.entity.IncomeEntity;
import com.example.expensetracker.entity.ProfileEntity;
import com.example.expensetracker.repository.CategoryRepository;
import com.example.expensetracker.repository.IncomeRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class IncomeService {
	private final CategoryRepository categoryRepository;
	private final IncomeRepository incomeRepository;
	private final ProfileService profileService;
	
	public IncomeDTO addIncome(IncomeDTO incomeDTO) {
		ProfileEntity profileEntity = profileService.getCurrentProfile();
		CategoryEntity categoryEntity = categoryRepository.findById(incomeDTO.getCategoryId())
			.orElseThrow(() -> new RuntimeException("Category not found"));
		IncomeEntity incomeEntity = toEntity(incomeDTO, profileEntity, categoryEntity);
		incomeEntity = incomeRepository.save(incomeEntity);
		return toDTO(incomeEntity);	
	}
	
	//Returns the total incomes for the current month
	public List<IncomeDTO> getCurrentMonthExpensesForCurrentUser() {
		ProfileEntity profileEntity = profileService.getCurrentProfile();
		LocalDate now = LocalDate.now();
		LocalDate startDate = now.withDayOfMonth(1);
		LocalDate endDate = now.withDayOfMonth(now.lengthOfMonth());
		List<IncomeEntity> list = incomeRepository.findByProfileIdAndDateBetween(profileEntity.getId(), startDate, endDate);
		return list.stream().map(this::toDTO).toList();		
	}
	
	//Delete income by id for current user
	public void deleteIncomeById(Long incomeId) {
		ProfileEntity profileEntity = profileService.getCurrentProfile();
		IncomeEntity incomeEntity = incomeRepository.findById(incomeId)
			.orElseThrow(() -> new RuntimeException("Income not found"));
		if (!incomeEntity.getProfile().getId().equals(profileEntity.getId())) {
			throw new RuntimeException("Unauthorized to delete this expense");
		}
		incomeRepository.delete(incomeEntity);
	}	
	
	//Get latest 5 expenses for current user
	public List<IncomeDTO> getLatest5ExpensesForCurrentUser() {
		ProfileEntity profileEntity = profileService.getCurrentProfile();
		List<IncomeEntity> list = incomeRepository.findTop5ByProfileIdOrderByDateDesc(profileEntity.getId());
		return list.stream().map(this::toDTO).toList();
	}
	
	//Get total expenses for current user
	public BigDecimal getTotalIncomesForCurrentUser() {
		ProfileEntity profileEntity = profileService.getCurrentProfile();
		BigDecimal totalIncome = incomeRepository.findTotalExpenseByProfileId(profileEntity.getId());
		return totalIncome != null ? totalIncome : BigDecimal.ZERO;
	}
	
	//filter incomes by date range and keyword
	public List<IncomeDTO> filterIncomes(LocalDate startDate, LocalDate endDate, String keyword, Sort sort) {
		ProfileEntity profileEntity = profileService.getCurrentProfile();
		List<IncomeEntity> list = incomeRepository.findByProfileIdAndDateBetweenAndNameContainingIgnoreCase(profileEntity.getId(), startDate, endDate, keyword, sort);
		return list.stream().map(this::toDTO).toList();
	}
	
	//helper method 
	public IncomeEntity toEntity(IncomeDTO incomeDTO, ProfileEntity profile, CategoryEntity category) {
		return IncomeEntity.builder()
				.name(incomeDTO.getName())
				.icon(incomeDTO.getIcon())
				.amount(incomeDTO.getAmount())
				.profile(profile)
				.category(category)
				.build();
	}
		
	public IncomeDTO toDTO(IncomeEntity incomeEntity) {
		return IncomeDTO.builder()
                .id(incomeEntity.getId())
                .name(incomeEntity.getName())
                .icon(incomeEntity.getIcon())
                .categoryId(incomeEntity.getCategory() != null ? incomeEntity.getCategory().getId(): null)
                .categoryName(incomeEntity.getCategory() != null ? incomeEntity.getCategory().getName(): null)
                .amount(incomeEntity.getAmount())
                .date(incomeEntity.getDate())
                .createdAt(incomeEntity.getCreatedAt())
                .updatedAt(incomeEntity.getUpdatedAt())
                .build();
	}
		

}
