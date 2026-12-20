package com.ndlcommerce.adapters.out.persistence.jpa.productSku;

import com.ndlcommerce.application.dto.productSku.ProductSkuQuery;
import com.ndlcommerce.application.dto.productSku.ProductSkuResponseDTO;
import com.ndlcommerce.application.model.OrderCursor;
import com.ndlcommerce.application.model.SliceResult;
import com.ndlcommerce.application.port.out.ProductSkuRegisterDsGateway;
import java.text.Normalizer;
import java.util.Locale;
import java.util.Objects;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

@Component
public class ProductSkuPersistenceAdapter implements ProductSkuRegisterDsGateway {

  private final ProductSkuJpaRepository repository;

  public ProductSkuPersistenceAdapter(ProductSkuJpaRepository repository) {
    this.repository = repository;
  }

  @Override
  public SliceResult<ProductSkuResponseDTO> list(
      ProductSkuQuery query, OrderCursor cursor, int size) {

    PageRequest pageable =
        PageRequest.ofSize(size)
            .withSort(Sort.by(Sort.Order.asc("createdAt")).and(Sort.by(Sort.Order.desc("id"))));

    Slice<ProductSkuJpaRepository.PublicProductSkuView> result =
        repository.findPublicSkus(
            Objects.requireNonNullElse(query.name(), ""),
            Objects.requireNonNullElse(query.description(), ""),
            cursor == null,
            cursor == null ? null : cursor.createdAt(),
            cursor == null ? null : cursor.id(),
            query.brand(),
            query.category(),
            pageable);

    return SliceResult.of(
            result.getContent(), result.getNumber(), result.getSize(), result.hasNext())
        .map(
            row ->
                new ProductSkuResponseDTO(
                    row.getSkuId(),
                    row.getProductId(),
                    row.getName(),
                    slugify(row.getName()),
                    row.getPrice(),
                    null,
                    row.getCreatedAt(),
                    row.getStock() > 0));
  }

  private String slugify(String name) {
    return Normalizer.normalize(name, Normalizer.Form.NFD)
        .replaceAll("\\p{M}", "")
        .toLowerCase(Locale.ROOT)
        .replaceAll("[^a-z0-9]+", "-")
        .replaceAll("(^-|-$)", "");
  }
}
