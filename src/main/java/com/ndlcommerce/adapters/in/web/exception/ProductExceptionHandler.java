package com.ndlcommerce.adapters.in.web.exception;

import com.ndlcommerce.adapters.in.web.ProductController;
import com.ndlcommerce.adapters.in.web.dto.ErrorResponseDTO;
import com.ndlcommerce.application.exception.ProductAlreadyExistsException;
import com.ndlcommerce.application.exception.ProductBusinessException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = ProductController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ProductExceptionHandler {

  @ExceptionHandler(ProductBusinessException.class)
  @ResponseStatus(HttpStatus.NOT_ACCEPTABLE)
  public ErrorResponseDTO handleProductBusinessException(ProductBusinessException exception) {
    return ErrorResponseDTO.notAcceptable(exception.getMessage());
  }

  @ExceptionHandler(ProductAlreadyExistsException.class)
  @ResponseStatus(HttpStatus.CONFLICT)
  public ErrorResponseDTO handleProductAlreadyExistsException(
      ProductAlreadyExistsException exception) {
    return ErrorResponseDTO.conflict(exception.getMessage());
  }
}
