package com.example.createcustomagentspringboot.product;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductService {

	private final ProductRepository productRepository;

	public ProductService(ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	@Transactional(readOnly = true)
	@Cacheable(cacheNames = "products", key = "'all'")
	public List<Product> findAll() {
		return productRepository.findAll();
	}

	@Transactional(readOnly = true)
	@Cacheable(cacheNames = "products", key = "#id")
	public Product findById(Long id) {
		return productRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
	}

	@Transactional
	@CacheEvict(cacheNames = "products", allEntries = true)
	public Product create(ProductRequest request) {
		return productRepository.save(request.toProduct());
	}

	@Transactional
	@CacheEvict(cacheNames = "products", allEntries = true)
	public List<Product> createAll(List<ProductRequest> requests) {
		return productRepository.saveAll(requests.stream().map(ProductRequest::toProduct).toList());
	}

	@Transactional
	@CacheEvict(cacheNames = "products", allEntries = true)
	public Product update(Long id, ProductRequest request) {
		Product product = productRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
		product.update(request.name(), request.description(), request.price());
		return productRepository.save(product);
	}

	@Transactional
	@CacheEvict(cacheNames = "products", allEntries = true)
	public void delete(Long id) {
		if (!productRepository.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
		}
		productRepository.deleteById(id);
	}
}
