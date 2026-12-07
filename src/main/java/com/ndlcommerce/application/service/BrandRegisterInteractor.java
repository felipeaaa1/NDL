package com.ndlcommerce.application.service;

import com.ndlcommerce.application.dto.brand.*;
import com.ndlcommerce.application.model.PaginatedResult;
import com.ndlcommerce.application.port.in.BrandUseCase;
import com.ndlcommerce.application.port.out.BrandPresenter;
import com.ndlcommerce.application.port.out.BrandRepositoryPort;
import com.ndlcommerce.domain.factory.interfaces.BrandFactory;
import com.ndlcommerce.domain.model.interfaces.Brand;
import java.util.Optional;
import java.util.UUID;

public class BrandRegisterInteractor implements BrandUseCase {

  private final BrandRepositoryPort brandRepositoryPort;
  private final BrandPresenter brandPresenter;
  private final BrandFactory brandFactory;

  public BrandRegisterInteractor(
      BrandRepositoryPort brandRepositoryPort,
      BrandPresenter brandPresenter,
      BrandFactory brandFactory) {
    this.brandRepositoryPort = brandRepositoryPort;
    this.brandPresenter = brandPresenter;
    this.brandFactory = brandFactory;
  }

  @Override
  public BrandResponseDTO create(BrandRequestDTO requestDTO) {
    Brand brand = brandFactory.create(requestDTO.name());

    if (!brand.nameIsValid()) {
      return brandPresenter.prepareFailView("NameNotValid");
    }

    if (brandRepositoryPort.existsByName(brand.getName())) {
      return brandPresenter.prepareFailView("ExistByName");
    }

    BrandDbRequestDTO dbRequest = new BrandDbRequestDTO(brand.getName());
    BrandGatewayResponseDTO saved = brandRepositoryPort.save(dbRequest);

    BrandResponseDTO response =
        new BrandResponseDTO(saved.id(), saved.name(), saved.createdAt().toString());

    return brandPresenter.prepareSuccessView(response);
  }

  @Override
  public PaginatedResult<BrandResponseDTO> list(BrandFilterDTO request, int page, int size) {
    BrandDbRequestDTO brandDbRequestDTO =
        new BrandDbRequestDTO(request != null ? request.name() : null);

    PaginatedResult<BrandGatewayResponseDTO> paginatedResult =
        brandRepositoryPort.list(brandDbRequestDTO, page, size);

    PaginatedResult<BrandResponseDTO> response =
        paginatedResult == null ? null : paginatedResult.map(this::mapperToDTO);

    return brandPresenter.prepareListSuccessView(response);
  }

  @Override
  public BrandResponseDTO getById(UUID uuid) {
    Optional<BrandGatewayResponseDTO> optional = brandRepositoryPort.getById(uuid);

    if (optional.isEmpty()) {
      return brandPresenter.prepareFailView("NotFound");
    }

    BrandResponseDTO responseDTO = mapperToDTO(optional.get());

    return brandPresenter.prepareSuccessView(responseDTO);
  }

  @Override
  public BrandResponseDTO updateBrand(UUID uuid, BrandRequestDTO requestDTO) {
    Optional<BrandGatewayResponseDTO> optional = brandRepositoryPort.getById(uuid);

    if (optional.isEmpty()) {
      return brandPresenter.prepareFailView("NotFound");
    }

    if (brandRepositoryPort.existsByNameAndNotId(requestDTO.name(), uuid)) {
      return brandPresenter.prepareFailView("ExistByName");
    }

    Brand brand = brandFactory.create(requestDTO.name());

    if (!brand.nameIsValid()) {
      return brandPresenter.prepareFailView("NameNotValid");
    }

    BrandDbRequestDTO request = new BrandDbRequestDTO(brand.getName());
    BrandGatewayResponseDTO updated = brandRepositoryPort.update(uuid, request);

    return brandPresenter.prepareSuccessView(mapperToDTO(updated));
  }

  @Override
  public BrandResponseDTO deleteBrand(UUID brandId) {
    Optional<BrandGatewayResponseDTO> optional = brandRepositoryPort.getById(brandId);

    if (optional.isEmpty()) {
      return brandPresenter.prepareFailView("NotFound");
    }

    brandRepositoryPort.delete(brandId);

    return brandPresenter.prepareSuccessView(null);
  }

  private BrandResponseDTO mapperToDTO(BrandGatewayResponseDTO brand) {
    return new BrandResponseDTO(brand.id(), brand.name(), brand.createdAt().toString());
  }
}
