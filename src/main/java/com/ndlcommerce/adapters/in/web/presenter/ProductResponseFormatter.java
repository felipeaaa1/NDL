package com.ndlcommerce.adapters.in.web.presenter;

import com.ndlcommerce.application.dto.product.ProductResponseDTO;
import com.ndlcommerce.application.exception.ProductAlreadyExistsException;
import com.ndlcommerce.application.exception.ProductBusinessException;
import com.ndlcommerce.application.model.SliceResult;
import com.ndlcommerce.application.port.out.ProductPresenter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Component;

@Component
public class ProductResponseFormatter implements ProductPresenter {

  private static final Map<String, RuntimeException> ERRORS =
      Map.of(
          "NameNotValid",
          new ProductBusinessException(
              "Nome do produto não é válido, Nome deve ter no mínimo 3 e no max 200 letras"),
          "DescriptionNotValid",
          new ProductBusinessException(
              "o Descrição não é válida, Descrição deve ter no mínimo 5 e no max 500 letras"),
          "SkuCodeDuplicated",
          new ProductBusinessException(
              "A lista de SKU contem SKUs duplicados, por favor, verifique a lista de SKU"),
          "ExistByName",
          new ProductAlreadyExistsException("Produto Já cadastrado"),
          "SkuAlreadyExists",
          new ProductAlreadyExistsException("SKU fornecida Já cadastrado"),
          "BrandNotFound",
          new NoSuchElementException("UUID da Marca fornecida não foi encontrado"),
          "CategoryNotFound",
          new NoSuchElementException("UUID da Categoria fornecida não foi encontrado"),
          "SkuIsNotValid",
          new ProductBusinessException("Um ou mais SKUs fornecidos são inválidos"),
          "NotFound",
          new NoSuchElementException());

  @Override
  public ProductResponseDTO prepareSuccessView(ProductResponseDTO product) {
    if (product != null) {
      LocalDateTime date = LocalDateTime.parse(product.getCreatedAt());
      product.setCreatedAt(date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
      return product;
    }
    return null;
  }

  @Override
  public ProductResponseDTO prepareFailView(String error) {
    RuntimeException runtimeException = ERRORS.get(error);
    if (runtimeException != null) {
      throw runtimeException;
    }

    throw new RuntimeException("Erro desconhecido: " + error);
  }

  @Override
  public SliceResult<ProductResponseDTO> prepareListSuccessView(
      SliceResult<ProductResponseDTO> list) {
    list.items()
        .forEach(
            productResponseDTO -> {
              LocalDateTime date = LocalDateTime.parse(productResponseDTO.getCreatedAt());

              productResponseDTO.setCreatedAt(
                  date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
            });
    return list;
  }
}
