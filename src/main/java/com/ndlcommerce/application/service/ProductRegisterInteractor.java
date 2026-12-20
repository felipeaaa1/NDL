package com.ndlcommerce.application.service;

import com.ndlcommerce.application.dto.product.ProductCreateCommand;
import com.ndlcommerce.application.dto.product.ProductDbRequestDTO;
import com.ndlcommerce.application.dto.product.ProductFilterDTO;
import com.ndlcommerce.application.dto.product.ProductResponseDTO;
import com.ndlcommerce.application.dto.product.ProductSkuCommand;
import com.ndlcommerce.application.dto.product.ProductUpdateCommand;
import com.ndlcommerce.application.model.SliceResult;
import com.ndlcommerce.application.port.in.ProductInputBoundary;
import com.ndlcommerce.application.port.out.BrandRepositoryPort;
import com.ndlcommerce.application.port.out.CategoryRegisterDsGateway;
import com.ndlcommerce.application.port.out.ProductPresenter;
import com.ndlcommerce.application.port.out.ProductRegisterDsGateway;
import com.ndlcommerce.domain.factory.interfaces.ProductFactory;
import com.ndlcommerce.domain.factory.interfaces.ProductSkuFactory;
import com.ndlcommerce.domain.model.interfaces.Product;
import com.ndlcommerce.domain.model.interfaces.ProductSku;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class ProductRegisterInteractor implements ProductInputBoundary {

  private final ProductRegisterDsGateway productDsGateway;
  private final ProductPresenter productPresenter;
  private final ProductFactory productFactory;
  private final ProductSkuFactory productSkuFactory;
  private final BrandRepositoryPort brandRepositoryPort;
  private final CategoryRegisterDsGateway categoryRegisterDsGateway;

  public ProductRegisterInteractor(
      ProductRegisterDsGateway productDsGateway,
      ProductPresenter productPresenter,
      ProductFactory productFactory,
      ProductSkuFactory productSkuFactory,
      BrandRepositoryPort brandRepositoryPort,
      CategoryRegisterDsGateway categoryRegisterDsGateway) {
    this.productDsGateway = productDsGateway;
    this.productPresenter = productPresenter;
    this.productFactory = productFactory;
    this.productSkuFactory = productSkuFactory;
    this.brandRepositoryPort = brandRepositoryPort;
    this.categoryRegisterDsGateway = categoryRegisterDsGateway;
  }

  @Override
  public ProductResponseDTO create(ProductCreateCommand requestDTO) {
    if (brandRepositoryPort.getById(requestDTO.brand()).isEmpty()) {
      return productPresenter.prepareFailView("BrandNotFound");
    }
    if (categoryRegisterDsGateway.getById(requestDTO.category()).isEmpty()) {
      return productPresenter.prepareFailView("CategoryNotFound");
    }

    List<ProductSku> productSkuList =
        requestDTO.skus().stream()
            .map(
                (ProductSkuCommand productSkuRequestDTO) ->
                    productSkuFactory.create(
                        requestDTO.name(),
                        productSkuRequestDTO.attributes(),
                        productSkuRequestDTO.price(),
                        productSkuRequestDTO.stock(),
                        true))
            .toList();

    if (productSkuList.stream().anyMatch(productSku -> !productSku.isValid())) {
      return productPresenter.prepareFailView("SkuIsNotValid");
    }

    Set<String> uniqueSkuCodes =
        productSkuList.stream().map(ProductSku::getSkuCode).collect(Collectors.toSet());
    if (productSkuList.size() != uniqueSkuCodes.size()) {
      return productPresenter.prepareFailView("SkuCodeDuplicated");
    }

    if (productDsGateway.skuCodesExist(uniqueSkuCodes)) {
      return productPresenter.prepareFailView("SkuAlreadyExists");
    }

    Product product = productFactory.create(requestDTO.name(), requestDTO.description());

    if (!product.nameIsValid()) {
      return productPresenter.prepareFailView("NameNotValid");
    } else if (!product.descriptionIsValid()) {
      return productPresenter.prepareFailView("DescriptionNotValid");
    } else if (productDsGateway.existsByName(product.getName())) {
      return productPresenter.prepareFailView("ExistByName");
    }

    ProductDbRequestDTO dbRequest =
        new ProductDbRequestDTO(
            product.getName(),
            product.getDescription(),
            requestDTO.brand(),
            requestDTO.category(),
            productSkuList,
            true);

    ProductResponseDTO save = productDsGateway.save(dbRequest);

    return productPresenter.prepareSuccessView(save);
  }

  @Override
  public SliceResult<ProductResponseDTO> list(ProductFilterDTO filter, int page, int size) {
    //    TODO: acredito que vamos ter que ajustar isso para filtrar com o SKU, mas vamo que bora
    // por hora com esse null ai
    ProductDbRequestDTO productDbRequestDTO =
        new ProductDbRequestDTO(
            filter != null ? filter.getName() : null,
            filter != null ? filter.getDescription() : null,
            filter != null ? filter.getBrand() : null,
            filter != null ? filter.getCategory() : null,
            null,
            true);

    SliceResult<ProductResponseDTO> ProductResponseDTOList =
        productDsGateway.list(productDbRequestDTO, page, size);

    return productPresenter.prepareListSuccessView(ProductResponseDTOList);
  }

  @Override
  public ProductResponseDTO getById(UUID productId) {
    Optional<ProductResponseDTO> optional = productDsGateway.findById(productId);
    if (optional.isEmpty()) {
      return productPresenter.prepareFailView("NotFound");
    }
    ProductResponseDTO productResponseDTO = optional.get();

    return productPresenter.prepareSuccessView(productResponseDTO);
  }

  @Override
  public ProductResponseDTO updateProduct(UUID productId, ProductUpdateCommand requestDTO) {
    Optional<ProductResponseDTO> optional = productDsGateway.findById(productId);

    if (optional.isEmpty()) {
      return productPresenter.prepareFailView("NotFound");
    }

    if (requestDTO.brand() != null && brandRepositoryPort.getById(requestDTO.brand()).isEmpty()) {
      return productPresenter.prepareFailView("BrandNotFound");
    }

    if (requestDTO.category() != null
        && categoryRegisterDsGateway.getById(requestDTO.category()).isEmpty()) {
      return productPresenter.prepareFailView("CategoryNotFound");
    }

    Product product = productFactory.create(requestDTO.name(), requestDTO.description());

    if (requestDTO.name() != null && !product.nameIsValid()) {
      return productPresenter.prepareFailView("NameNotValid");
    } else if (requestDTO.description() != null && !product.descriptionIsValid()) {
      return productPresenter.prepareFailView("DescriptionNotValid");
    } else if (productDsGateway.existsByNameAndIdNot(product.getName(), productId)) {
      return productPresenter.prepareFailView("ExistByName");
    }

    ProductResponseDTO updateProductResponseDTO =
        productDsGateway.update(optional.get().getUuid(), requestDTO);

    return productPresenter.prepareSuccessView(updateProductResponseDTO);
  }

  @Override
  public ProductResponseDTO deleteProduct(UUID productId) {
    Optional<ProductResponseDTO> optional = productDsGateway.findById(productId);

    if (optional.isEmpty()) {
      return productPresenter.prepareFailView("NotFound");
    }

    productDsGateway.delete(productId);

    return productPresenter.prepareSuccessView(null);
  }
}
