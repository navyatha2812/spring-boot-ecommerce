
package com.hcl.spring_demo.service;

import com.hcl.spring_demo.model.Product;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

@Service
public class FakeStoreService {

    private final RestClient restClient = RestClient.create();

    public List<Product> fetchAllProducts() {

        return restClient.get()
                .uri("https://fakestoreapi.com/products")
                .retrieve()
                .body(new ParameterizedTypeReference<List<Product>>() {});
    }
}
