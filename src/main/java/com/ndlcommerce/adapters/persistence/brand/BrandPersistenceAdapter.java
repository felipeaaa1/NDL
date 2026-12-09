package com.ndlcommerce.adapters.persistence.brand;

import com.ndlcommerce.application.dto.brand.BrandDbRequestDTO;
import com.ndlcommerce.application.dto.brand.BrandGatewayResponseDTO;
import com.ndlcommerce.application.model.PaginatedResult;
import com.ndlcommerce.application.port.out.BrandRepositoryPort;
import com.ndlcommerce.application.port.out.CurrentUserProvider;
import com.ndlcommerce.application.port.out.JpaBrandRepository;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.*;

public class BrandPersistenceAdapter implements BrandRepositoryPort {

  private final JpaBrandRepository repository;
  private final CurrentUserProvider currentUserProvider;

  public BrandPersistenceAdapter(
      JpaBrandRepository repository, CurrentUserProvider currentUserProvider) {
    this.repository = repository;
    this.currentUserProvider = currentUserProvider;
  }

  @Override
  public boolean existsByName(String name) {
    return repository.existsByNameAndActiveTrue(name);
  }

  @Override
  public BrandGatewayResponseDTO save(BrandDbRequestDTO dbRequest) {
    BrandJpaEntity brandJpaEntity =
        new BrandJpaEntity(dbRequest.name(), currentUserProvider.getCurrentUserId());
    return toGatewayResponse(repository.save(brandJpaEntity));
  }

  @Override
  public PaginatedResult<BrandGatewayResponseDTO> list(
      BrandDbRequestDTO filter, int page, int size) {
    BrandJpaEntity dataMapper = new BrandJpaEntity(filter.getName());

    ExampleMatcher matcher =
        ExampleMatcher.matching()
            .withIgnoreCase()
            .withIgnoreNullValues()
            .withIgnorePaths("id", "createdBy", "createdAt", "updatedBy", "updatedAt")
            .withStringMatcher(ExampleMatcher.StringMatcher.CONTAINING);

    Example<BrandJpaEntity> example = Example.of(dataMapper, matcher);

    Pageable pageable =
        PageRequest.of(page, size, Sort.by(Sort.Order.asc("name"), Sort.Order.asc("id")));
    Page<BrandJpaEntity> pageResult = repository.findAll(example, pageable);

    return new PaginatedResult<>(
        pageResult.getContent().stream().map(this::toGatewayResponse).toList(),
        pageResult.getNumber(),
        pageResult.getSize(),
        pageResult.getTotalElements(),
        pageResult.getTotalPages(),
        pageResult.isFirst(),
        pageResult.isLast());
  }

  @Override
  public Optional<BrandGatewayResponseDTO> getById(UUID uuid) {
    return repository.findByIdAndActiveTrue(uuid).map(this::toGatewayResponse);
  }

  @Override
  public boolean existsByNameAndNotId(String name, UUID uuid) {
    return repository.existsByNameAndIdNotAndActiveTrue(name, uuid);
  }

  @Override
  public BrandGatewayResponseDTO update(UUID uuid, BrandDbRequestDTO dbRequestDTO) {
    Optional<BrandJpaEntity> optional = repository.findByIdAndActiveTrue(uuid);

    if (optional.isEmpty()) {
      return null;
    }

    BrandJpaEntity brandJpaEntity = optional.get();

    brandJpaEntity.setName(
        dbRequestDTO.getName().isEmpty() ? brandJpaEntity.getName() : dbRequestDTO.getName());
    brandJpaEntity.setUpdatedBy(currentUserProvider.getCurrentUserId());

    return toGatewayResponse(repository.save(brandJpaEntity));
  }

  @Override
  public void delete(UUID uuid) {
    Optional<BrandJpaEntity> optional = repository.findByIdAndActiveTrue(uuid);

    if (optional.isEmpty()) {
      return;
    }

    BrandJpaEntity brandJpaEntity = optional.get();

    brandJpaEntity.setUpdatedBy(currentUserProvider.getCurrentUserId());
    brandJpaEntity.setActive(false);

    repository.save(brandJpaEntity);
  }

  private BrandGatewayResponseDTO toGatewayResponse(BrandJpaEntity brand) {
    return new BrandGatewayResponseDTO(brand.getId(), brand.getName(), brand.getCreatedAt());
  }
}
