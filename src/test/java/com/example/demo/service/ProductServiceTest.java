package com.example.demo.service;

import com.example.demo.dto.ProductRequest;
import com.example.demo.dto.ProductResponse;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.model.Product;
import com.example.demo.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository repository;

    @InjectMocks
    private ProductService service;

    @Test
    void createTrimsNameAndReturnsSavedProduct() {
        when(repository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponse response = service.create(new ProductRequest("  Laptop  ", new BigDecimal("1299.99")));

        assertEquals("Laptop", response.getName());
        assertEquals(0, new BigDecimal("1299.99").compareTo(response.getPrice()));
        verify(repository).save(any(Product.class));
    }

    @Test
    void createRejectsBlankName() {
        assertThrows(IllegalArgumentException.class,
                () -> service.create(new ProductRequest(" \t ", BigDecimal.ONE)));
        verifyNoInteractions(repository);
    }

    @Test
    void createRejectsNullName() {
        assertThrows(IllegalArgumentException.class,
                () -> service.create(new ProductRequest(null, BigDecimal.ONE)));
        verifyNoInteractions(repository);
    }

    @Test
    void getByIdReturnsProduct() {
        Product product = new Product("Laptop", new BigDecimal("1299.99"));
        when(repository.findById(4L)).thenReturn(Optional.of(product));

        ProductResponse response = service.getById(4L);

        assertEquals("Laptop", response.getName());
        assertEquals(0, new BigDecimal("1299.99").compareTo(response.getPrice()));
    }

    @Test
    void getByIdThrowsWhenProductDoesNotExist() {
        when(repository.findById(4L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.getById(4L));
    }

    @Test
    void updateTrimsNameAndChangesProduct() {
        Product product = new Product("Old name", BigDecimal.ONE);
        when(repository.findById(4L)).thenReturn(Optional.of(product));
        when(repository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponse response = service.update(4L,
                new ProductRequest("  New name  ", new BigDecimal("2.50")));

        assertEquals("New name", response.getName());
        assertEquals(0, new BigDecimal("2.50").compareTo(response.getPrice()));
        verify(repository).save(product);
    }

    @Test
    void updateRejectsBlankName() {
        when(repository.findById(4L)).thenReturn(Optional.of(new Product("Original", BigDecimal.ONE)));

        assertThrows(IllegalArgumentException.class,
                () -> service.update(4L, new ProductRequest("  ", BigDecimal.ONE)));
    }

    @Test
    void updateThrowsWhenProductDoesNotExist() {
        when(repository.findById(4L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.update(4L, new ProductRequest("Laptop", BigDecimal.ONE)));
    }

    @Test
    void deleteRemovesExistingProduct() {
        when(repository.existsById(4L)).thenReturn(true);

        service.delete(4L);

        verify(repository).deleteById(4L);
    }

    @Test
    void deleteThrowsWhenProductDoesNotExist() {
        when(repository.existsById(4L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> service.delete(4L));
    }

    @Test
    void getProductsRejectsInvalidPriceRanges() {
        assertThrows(IllegalArgumentException.class, () -> service.getProducts(null,
                new BigDecimal("-1"), null, PageRequest.of(0, 10)));
        assertThrows(IllegalArgumentException.class, () -> service.getProducts(null,
                null, new BigDecimal("-1"), PageRequest.of(0, 10)));
        assertThrows(IllegalArgumentException.class, () -> service.getProducts(null,
                new BigDecimal("10"), new BigDecimal("5"), PageRequest.of(0, 10)));
        verifyNoInteractions(repository);
    }
}