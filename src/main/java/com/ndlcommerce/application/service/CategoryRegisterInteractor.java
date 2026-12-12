package com.ndlcommerce.application.service;

import com.ndlcommerce.application.dto.category.CategoryDbRequestDTO;
import com.ndlcommerce.application.dto.category.CategoryGatewayResponseDTO;
import com.ndlcommerce.application.dto.category.CategoryRequestDTO;
import com.ndlcommerce.application.dto.category.CategoryResponseDTO;
import com.ndlcommerce.application.model.PaginatedResult;
import com.ndlcommerce.application.port.in.CategoryInputBoundary;
import com.ndlcommerce.application.port.out.CategoryPresenter;
import com.ndlcommerce.application.port.out.CategoryRegisterDsGateway;
import com.ndlcommerce.domain.factory.interfaces.CategoryFactory;
import com.ndlcommerce.domain.model.interfaces.Category;
import java.util.Optional;
import java.util.UUID;

public class CategoryRegisterInteractor implements CategoryInputBoundary {

  private final CategoryRegisterDsGateway categoryDsGateway;
  private final CategoryPresenter categoryPresenter;
  private final CategoryFactory categoryFactory;

  public CategoryRegisterInteractor(
      CategoryRegisterDsGateway categoryDsGateway,
      CategoryPresenter categoryPresenter,
      CategoryFactory categoryFactory) {
    this.categoryDsGateway = categoryDsGateway;
    this.categoryPresenter = categoryPresenter;
    this.categoryFactory = categoryFactory;
  }

  @Override
  public CategoryResponseDTO create(CategoryRequestDTO requestDTO) {

    Category category = categoryFactory.create(requestDTO.getName());

    if (!category.nameIsValid()) {
      return categoryPresenter.prepareFailView("NameNotValid");
    }

    if (categoryDsGateway.existsByName(category.getName())) {
      return categoryPresenter.prepareFailView("ExistByName");
    }

    if (requestDTO.getParentId() != null
        && !categoryDsGateway.existsById(requestDTO.getParentId())) {
      return categoryPresenter.prepareFailView("ParentNotFound");
    }

    CategoryDbRequestDTO dbRequest =
        new CategoryDbRequestDTO(category.getName(), requestDTO.getParentId());
    CategoryGatewayResponseDTO categoryGatewayResponseDTO = categoryDsGateway.save(dbRequest);
    CategoryResponseDTO categoryResponseDTO = mapToCategoryResponseDTO(categoryGatewayResponseDTO);
    return categoryPresenter.prepareSuccessView(categoryResponseDTO);
  }

  @Override
  public PaginatedResult<CategoryResponseDTO> list(CategoryRequestDTO filter, int page, int size) {
    CategoryDbRequestDTO request =
        new CategoryDbRequestDTO(
            filter != null ? filter.getName() : null, filter != null ? filter.getParentId() : null);

    PaginatedResult<CategoryGatewayResponseDTO> paginatedResultCategoryResponseDTO =
        categoryDsGateway.list(request, page, size);

    if (paginatedResultCategoryResponseDTO == null) {
      return categoryPresenter.prepareListSuccessView(null);
    }
    return categoryPresenter.prepareListSuccessView(
        paginatedResultCategoryResponseDTO.map(this::mapToCategoryResponseDTO));
  }

  @Override
  public CategoryResponseDTO getById(UUID uuid) {

    Optional<CategoryGatewayResponseDTO> optionalCategoryData = categoryDsGateway.getById(uuid);
    if (optionalCategoryData.isEmpty()) {
      return categoryPresenter.prepareFailView("NotFound");
    }
    return categoryPresenter.prepareSuccessView(
        mapToCategoryResponseDTO(optionalCategoryData.get()));
  }

  @Override
  public CategoryResponseDTO updateCategory(UUID categoryId, CategoryRequestDTO requestDTO) {
    Optional<CategoryGatewayResponseDTO> opt = categoryDsGateway.getById(categoryId);

    if (opt.isEmpty()) {
      return categoryPresenter.prepareFailView("NotFound");
    }

    if (categoryDsGateway.existsByNameAndNotId(requestDTO.getName(), categoryId)) {
      return categoryPresenter.prepareFailView("ExistByName");
    }

    Category category = categoryFactory.create(requestDTO.getName());

    if (!category.nameIsValid()) {
      return categoryPresenter.prepareFailView("NameNotValid");
    }

    CategoryDbRequestDTO categoryDbRequestDTO =
        new CategoryDbRequestDTO(category.getName(), requestDTO.getParentId());
    CategoryGatewayResponseDTO updated = categoryDsGateway.update(categoryId, categoryDbRequestDTO);

    return categoryPresenter.prepareSuccessView(mapToCategoryResponseDTO(updated));
  }

  @Override
  public Object deleteCategory(UUID categoryId) {
    Optional<CategoryGatewayResponseDTO> opt = categoryDsGateway.getById(categoryId);

    if (opt.isEmpty()) {
      return categoryPresenter.prepareFailView("NotFound");
    }

    categoryDsGateway.delete(categoryId);

    return categoryPresenter.prepareSuccessView(null);
  }

  private CategoryResponseDTO mapToCategoryResponseDTO(
      CategoryGatewayResponseDTO categoryGatewayResponseDTO) {
    if (categoryGatewayResponseDTO != null) {
      return new CategoryResponseDTO(
          categoryGatewayResponseDTO.id(),
          categoryGatewayResponseDTO.name(),
          categoryGatewayResponseDTO.parentId(),
          categoryGatewayResponseDTO.createdAt().toString());
    }
    return null;
  }
}
