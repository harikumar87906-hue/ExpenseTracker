package com.example.expensetracker.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.expensetracker.dto.CategoryDTO;
import com.example.expensetracker.entity.CategoryEntity;
import com.example.expensetracker.entity.ProfileEntity;
import com.example.expensetracker.repository.CategoryRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoryService {
	
	private final ProfileService profileService;
	private final CategoryRepository categoryRepository;
	
	//save category
	public CategoryDTO saveCategory(CategoryDTO categoryDTO) {
		ProfileEntity profileEntity = profileService.getCurrentProfile();
		if (categoryRepository.existsByNameAndProfileId(categoryDTO.getName(), profileEntity.getId())) {
			throw new RuntimeException("Category with the same name already exists for this profile");
		}
		CategoryEntity newCategory = toEntity(categoryDTO, profileEntity);
		newCategory = categoryRepository.save(newCategory);
		return toDTO(newCategory);
	}
	
	//get categories for current user
	public List<CategoryDTO> getCategoriesForCurrentUser() {
		ProfileEntity profileEntity = profileService.getCurrentProfile();
		List<CategoryEntity> categories = categoryRepository.findByProfileId(profileEntity.getId());
		return categories.stream().map(this::toDTO).collect(Collectors.toList());
	}
	
	//get categories by type for current user
	public List<CategoryDTO> getCategoriesByTypeForCurrentUser(String type) {
		ProfileEntity profileEntity = profileService.getCurrentProfile();
		List<CategoryEntity> categories = categoryRepository.findByTypeAndProfileId(type, profileEntity.getId());
		return categories.stream().map(this::toDTO).collect(Collectors.toList());
	}
	
	//update category for current user
	public CategoryDTO updateCategory(Long categoryId, CategoryDTO categoryDTO) {
		ProfileEntity profileEntity = profileService.getCurrentProfile();
		CategoryEntity existingCategory = categoryRepository.findByIdAndProfileId(categoryId, profileEntity.getId())
				.orElseThrow(() -> new RuntimeException("Category not found for this profile"));

		if (!existingCategory.getName().equals(categoryDTO.getName())
				&& categoryRepository.existsByNameAndProfileId(categoryDTO.getName(), profileEntity.getId())) {
			throw new RuntimeException("Another category with the same name already exists for this profile");
		}

		existingCategory.setName(categoryDTO.getName());
		existingCategory.setIcon(categoryDTO.getIcon());

		existingCategory = categoryRepository.save(existingCategory);
		return toDTO(existingCategory);
	}
	
	//helper method to convert CategoryDTO to CategoryEntity
	private CategoryEntity toEntity(CategoryDTO categoryDTO, ProfileEntity profileEntity) {
		return CategoryEntity.builder()
				.name(categoryDTO.getName())
				.icon(categoryDTO.getIcon())
				.profile(profileEntity)
				.type(categoryDTO.getType())
				.build();
	}
	
	//helper method to convert CategoryEntity to CategoryDTO
	private CategoryDTO toDTO(CategoryEntity categoryEntity) {
		return CategoryDTO.builder()
				.id(categoryEntity.getId())
				.profileId(categoryEntity.getProfile() != null ? categoryEntity.getProfile().getId() : null)
				.name(categoryEntity.getName())
				.icon(categoryEntity.getIcon())
				.type(categoryEntity.getType())
				.createdAt(categoryEntity.getCreatedAt())
				.updatedAt(categoryEntity.getUpdatedAt())
				.build();
	}
}
