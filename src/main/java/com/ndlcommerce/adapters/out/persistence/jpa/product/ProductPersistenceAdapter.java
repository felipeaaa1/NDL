package com.ndlcommerce.adapters.out.persistence.jpa.product;

import com.ndlcommerce.adapters.out.persistence.jpa.productSku.ProductSkuJpaEntity;
import com.ndlcommerce.adapters.out.persistence.jpa.productSku.ProductSkuJpaRepository;
import com.ndlcommerce.application.dto.product.ProductDbRequestDTO;
import com.ndlcommerce.application.dto.product.ProductResponseDTO;
import com.ndlcommerce.application.dto.product.ProductUpdateCommand;
import com.ndlcommerce.application.exception.ProductBusinessException;
import com.ndlcommerce.application.model.SliceResult;
import com.ndlcommerce.application.port.out.CurrentUserProvider;
import com.ndlcommerce.application.port.out.ProductRegisterDsGateway;
import com.ndlcommerce.domain.model.interfaces.ProductSku;
import java.util.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ProductPersistenceAdapter implements ProductRegisterDsGateway {

  private final ProductJpaRepository repository;
  private final ProductSkuJpaRepository productSkuRepository;
  private final CurrentUserProvider currentUserProvider;

  public ProductPersistenceAdapter(
      ProductJpaRepository repository,
      ProductSkuJpaRepository productSkuRepository,
      CurrentUserProvider currentUserProvider) {
    this.repository = repository;
    this.productSkuRepository = productSkuRepository;
    this.currentUserProvider = currentUserProvider;
  }

  @Override
  public boolean existsByName(String name) {
    return repository.existsByNameAndActive(name, true);
  }

  @Override
  public SliceResult<ProductResponseDTO> list(
      ProductDbRequestDTO requestDTO, Integer page, Integer size) {

    Sort sort = Sort.by(Sort.Order.desc("createdAt")).and(Sort.by(Sort.Order.desc("id")));

    Pageable pageable = PageRequest.of(page, size, sort);

    String nameFilter = Objects.requireNonNullElse(requestDTO.getName(), "");

    String descriptionFilter = Objects.requireNonNullElse(requestDTO.getDescription(), "");

    Slice<ProductJpaEntity> products =
        repository.findProducts(
            nameFilter,
            descriptionFilter,
            requestDTO.getBrand(),
            requestDTO.getCategory(),
            pageable);

    return SliceResult.of(
            products.getContent(), products.getNumber(), products.getSize(), products.hasNext())
        .map(this::mapperToDTO);
  }

  @Transactional
  @Override
  public ProductResponseDTO save(ProductDbRequestDTO requestDTO) {
    ProductJpaEntity productDataMapper = persistEntity(requestDTO);

    return mapperToDTO(productDataMapper);
  }

  @Override
  public Optional<ProductResponseDTO> findById(UUID uuid) {
    Optional<ProductJpaEntity> byIdAndActive = repository.findByIdAndActive(uuid, true);
    if (byIdAndActive.isEmpty()) {
      return Optional.empty();
    }
    ProductJpaEntity productDataMapper = byIdAndActive.get();
    ProductResponseDTO productResponseDTO = this.mapperToDTO(productDataMapper);
    return Optional.of(productResponseDTO);
  }

  @Override
  public boolean existsByNameAndIdNot(String name, UUID uuid) {
    return repository.existsByNameAndIdNotAndActive(name, uuid, true);
  }

  @Override
  public ProductResponseDTO update(UUID productDataMapperId, ProductUpdateCommand requestDTO) {
    Optional<ProductJpaEntity> productDataMapperOptional = repository.findById(productDataMapperId);
    if (productDataMapperOptional.isEmpty()) {
      throw new ProductBusinessException("Product not found");
    }
    ProductJpaEntity productDataMapper = productDataMapperOptional.get();

    productDataMapper.setUpdatedBy(requireCurrentUserId());
    productDataMapper.setName(
        requestDTO.name() == null ? productDataMapper.getName() : requestDTO.name());
    productDataMapper.setDescription(
        requestDTO.description() == null
            ? productDataMapper.getDescription()
            : requestDTO.description());
    productDataMapper.setBrandId(
        requestDTO.brand() == null ? productDataMapper.getBrandId() : requestDTO.brand());
    productDataMapper.setCategoryId(
        requestDTO.category() == null ? productDataMapper.getCategoryId() : requestDTO.category());
    ProductJpaEntity savedProductDataMapper = repository.save(productDataMapper);
    return mapperToDTO(savedProductDataMapper);
  }

  @Override
  public void delete(UUID productId) {
    Optional<ProductJpaEntity> byIdAndActive = repository.findByIdAndActive(productId, true);
    if (byIdAndActive.isEmpty()) {
      return;
    }
    ProductJpaEntity productDataMapper = byIdAndActive.get();
    productDataMapper.setActive(false);
    repository.save(productDataMapper);
  }

  @Override
  public boolean skuCodesExist(Set<String> uniqueSkuCodes) {
    return productSkuRepository.existsBySkuCodeIn(uniqueSkuCodes);
  }

  private ProductJpaEntity persistEntity(ProductDbRequestDTO requestDTO) {

    UUID currentUserId = requireCurrentUserId();

    ProductJpaEntity entity =
        new ProductJpaEntity(
            requestDTO.getName(),
            requestDTO.getDescription(),
            requestDTO.getBrand(),
            requestDTO.getCategory(),
            currentUserId);

    ProductJpaEntity savedProduct = repository.save(entity);
    List<ProductSku> productSkuList = requestDTO.getProductSku();

    List<ProductSkuJpaEntity> productSkuDataMapperList =
        productSkuList.stream()
            .map(
                productSku -> {
                  ProductSkuJpaEntity skuEntity =
                      new ProductSkuJpaEntity(
                          savedProduct.getId(),
                          productSku.getAttributes(),
                          productSku.getPrice(),
                          productSku.getStock(),
                          productSku.getSkuCode(),
                          productSku.isActive(),
                          currentUserId);
                  return skuEntity;
                })
            .toList();

    productSkuRepository.saveAll(productSkuDataMapperList);
    repository.flush();
    return savedProduct;
  }

  private ProductResponseDTO mapperToDTO(ProductJpaEntity productDataMapper) {
    return new ProductResponseDTO(
        productDataMapper.getId(),
        productDataMapper.getName(),
        productDataMapper.getDescription(),
        productDataMapper.getCreatedAt().toString());
  }

  private UUID requireCurrentUserId() {
    return Objects.requireNonNull(
        currentUserProvider.getCurrentUserId(), "Current user is required for product audit");
  }
}
