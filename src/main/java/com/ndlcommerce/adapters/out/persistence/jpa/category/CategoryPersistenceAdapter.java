package com.ndlcommerce.adapters.out.persistence.jpa.category;

import com.ndlcommerce.application.dto.category.CategoryDbRequestDTO;
import com.ndlcommerce.application.dto.category.CategoryGatewayResponseDTO;
import com.ndlcommerce.application.model.PaginatedResult;
import com.ndlcommerce.application.port.out.CategoryRegisterDsGateway;
import com.ndlcommerce.application.port.out.CurrentUserProvider;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.*;

public class CategoryPersistenceAdapter implements CategoryRegisterDsGateway {
  private final JpaCategoryRepository repository;
  private final CurrentUserProvider currentUserProvider;

  public CategoryPersistenceAdapter(
      JpaCategoryRepository repository, CurrentUserProvider currentUserProvider) {
    this.repository = repository;
    this.currentUserProvider = currentUserProvider;
  }

  @Override
  public boolean existsByName(String name) {
    return repository.existsByNameAndActiveTrue(name);
  }

  @Override
  public CategoryGatewayResponseDTO save(CategoryDbRequestDTO dbRequest) {

    CategoryJpaEntity categoryJpaEntity =
        new CategoryJpaEntity(dbRequest.name(), dbRequest.parentId(), currentUserId());
    CategoryJpaEntity categoryMapper = repository.save(categoryJpaEntity);
    return mapperToDTO(categoryMapper);
  }

  @Override
  public boolean existsById(UUID parentId) {
    return repository.existsByIdAndActiveTrue(parentId);
  }

  @Override
  public PaginatedResult<CategoryGatewayResponseDTO> list(
      CategoryDbRequestDTO request, int page, int size) {

    CategoryJpaEntity dataMapper = new CategoryJpaEntity(request.getName(), request.getParentId());

    ExampleMatcher matcher =
        ExampleMatcher.matching()
            .withIgnoreCase()
            .withIgnoreNullValues()
            .withIgnorePaths("id", "createdBy", "createdAt", "updatedBy", "updatedAt")
            .withStringMatcher(ExampleMatcher.StringMatcher.CONTAINING);

    Example<CategoryJpaEntity> example = Example.of(dataMapper, matcher);

    Pageable pageable = PageRequest.of(page, size);

    Page<CategoryJpaEntity> categoryDataMapperPage = repository.findAll(example, pageable);

    PaginatedResult<CategoryGatewayResponseDTO> resultCategoryDataMapper =
        new PaginatedResult<>(
            categoryDataMapperPage.getContent().stream().map(this::mapperToDTO).toList(),
            categoryDataMapperPage.getNumber(),
            categoryDataMapperPage.getSize(),
            categoryDataMapperPage.getTotalElements(),
            categoryDataMapperPage.getTotalPages(),
            categoryDataMapperPage.isFirst(),
            categoryDataMapperPage.isLast());

    return resultCategoryDataMapper;
  }

  @Override
  public Optional<CategoryGatewayResponseDTO> getById(UUID uuid) {
    Optional<CategoryJpaEntity> mapperById = repository.findByIdAndActiveTrue(uuid);

    return mapperById.map(this::mapperToDTO);
  }

  @Override
  public boolean existsByNameAndNotId(String name, UUID uuid) {
    return repository.existsByNameAndIdNotAndActiveTrue(name, uuid);
  }

  @Override
  public CategoryGatewayResponseDTO update(
      UUID categoryUUID, CategoryDbRequestDTO categoryDbRequestDTO) {
    Optional<CategoryJpaEntity> categoryOptional = repository.findByIdAndActiveTrue(categoryUUID);

    if (categoryOptional.isEmpty()) {
      return null;
    }

    CategoryJpaEntity categoryJpaEntity = categoryOptional.get();

    categoryJpaEntity.setName(
        categoryDbRequestDTO.getName().isEmpty()
            ? categoryJpaEntity.getName()
            : categoryDbRequestDTO.getName());
    categoryJpaEntity.setParentId(
        categoryDbRequestDTO.getParentId() == null
            ? categoryJpaEntity.getParentId()
            : categoryDbRequestDTO.getParentId());
    categoryJpaEntity.setUpdatedBy(currentUserId());

    CategoryJpaEntity savedMapper = repository.save(categoryJpaEntity);
    return mapperToDTO(savedMapper);
  }

  @Override
  public void delete(UUID categoryId) {

    Optional<CategoryJpaEntity> categoryOptional = repository.findByIdAndActiveTrue(categoryId);

    if (categoryOptional.isEmpty()) {
      return;
    }

    CategoryJpaEntity categoryJpaEntity = categoryOptional.get();

    categoryJpaEntity.setUpdatedBy(currentUserId());
    categoryJpaEntity.setActive(false);

    repository.save(categoryJpaEntity);
  }

  private CategoryGatewayResponseDTO mapperToDTO(CategoryJpaEntity mapper) {
    return new CategoryGatewayResponseDTO(
        mapper.getId(), mapper.getName(), mapper.getParentId(), mapper.getCreatedAt());
  }

  private UUID currentUserId() {
    return Objects.requireNonNull(currentUserProvider.getCurrentUserId(), "Current user not found");
  }
}
