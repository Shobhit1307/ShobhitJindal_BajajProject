package dev.loanflow.product;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.http.HttpStatus.*;

import jakarta.validation.constraints.*;
import java.math.*;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

class ProductTest {
  @Test
  void invalidRangeCannotBeSaved() {
    var products = mock(ProductRepository.class);
    var input =
        new ProductInput(
            "QA",
            "Test",
            "Example",
            "Personal Loan",
            BigDecimal.ZERO,
            BigDecimal.TEN,
            BigDecimal.ONE,
            1,
            12,
            true);
    assertThrows(
        ResponseStatusException.class, () -> new ProductService(products).save(null, input));
    verifyNoInteractions(products);
  }

  @Test
  void reservedProductCannotBeDeleted() {
    var products = mock(ProductRepository.class);
    var p = new Product();
    p.reserved = true;
    when(products.locked(2)).thenReturn(Optional.of(p));
    assertThrows(ResponseStatusException.class, () -> new ProductService(products).delete(2));
    verify(products, never()).delete(any());
  }
}
