package ir.savarban.business.catalog;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class ProductService {
    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<ProductDtos.Response> list(UUID org) {
        return repository.findAllByOrganizationIdAndActiveTrueOrderByNameAsc(org)
                .stream().map(ProductDtos.Response::from).toList();
    }

    @Transactional
    public ProductDtos.Response create(UUID org, ProductDtos.CreateRequest r) {
        return ProductDtos.Response.from(repository.save(new Product(org, r.name().trim(), r.sku(),
                r.unitPrice(), r.currency(), r.serviceItem())));
    }
}
