package com.pharmaflow.demo.Services.Impl;

import com.pharmaflow.demo.Dto.CategoryDto;
import com.pharmaflow.demo.Entities.Category;
import com.pharmaflow.demo.Exceptions.BadRequestException;
import com.pharmaflow.demo.Exceptions.ResourceNotFoundException;
import com.pharmaflow.demo.Mappers.CategoryMapper;
import com.pharmaflow.demo.Repositories.CategoryRepository;
import com.pharmaflow.demo.Repositories.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    @Mock
    private CategoryMapper categoryMapper;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    @Test
    void createCategoryMapsSavesAndReturnsTheSavedCategory() {
        CategoryDto request = CategoryDto.builder().name("Vitamins").description("Vitamin products").build();
        Category entity = new Category("Vitamins", "Vitamin products");
        Category saved = new Category("Vitamins", "Vitamin products");
        CategoryDto expected = CategoryDto.builder().id(UUID.randomUUID())
                .name("Vitamins").description("Vitamin products").build();

        when(categoryMapper.toEntity(request)).thenReturn(entity);
        when(categoryRepository.save(entity)).thenReturn(saved);
        when(categoryMapper.toDto(saved)).thenReturn(expected);

        CategoryDto actual = categoryService.createCategory(request);

        assertThat(actual).isEqualTo(expected);
        verify(categoryMapper).toEntity(request);
        verify(categoryRepository).save(entity);
        verify(categoryMapper).toDto(saved);
    }

    @Test
    void getCategoryByIdThrowsWhenCategoryDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(categoryRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.getCategoryById(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Category Not Found!");

        verifyNoInteractions(categoryMapper);
    }

    @Test
    void deleteCategoryRejectsTheDefaultCategoryWithoutChangingProducts() {
        Category defaultCategory = new Category("generalCategory", "Default category");
        UUID defaultId = UUID.randomUUID();
        defaultCategory.setId(defaultId);
        when(categoryRepository.findByName("generalCategory")).thenReturn(Optional.of(defaultCategory));

        assertThatThrownBy(() -> categoryService.deleteCategory(defaultId))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Cannot delete the default category");

        verifyNoInteractions(productRepository);
    }

    @Test
    void deleteCategoryMovesProductsBeforeDeletingCategory() {
        UUID categoryId = UUID.randomUUID();
        Category defaultCategory = new Category("generalCategory", "Default category");
        defaultCategory.setId(UUID.randomUUID());
        when(categoryRepository.findByName("generalCategory")).thenReturn(Optional.of(defaultCategory));

        categoryService.deleteCategory(categoryId);

        var order = org.mockito.Mockito.inOrder(productRepository, categoryRepository);
        order.verify(productRepository).changeAllProductCategory(categoryId, defaultCategory);
        order.verify(categoryRepository).deleteById(categoryId);
    }
}
