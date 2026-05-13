package com.example.coursework_danilov_v.service;


import com.example.coursework_danilov_v.dto.sale.SaleRequest;
import com.example.coursework_danilov_v.dto.sale.SaleResponse;
import com.example.coursework_danilov_v.dto.sale.SalesReportRequest;
import com.example.coursework_danilov_v.dto.sale.SalesReportResponse;
import com.example.coursework_danilov_v.mapper.SaleMapper;
import com.example.coursework_danilov_v.model.*;
import com.example.coursework_danilov_v.repository.ProductRepository;
import com.example.coursework_danilov_v.repository.SaleProductRepository;
import com.example.coursework_danilov_v.repository.SaleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SaleService {

    private final SaleRepository saleRepository;
    private final SecurityService securityService;
    private final ProductRepository productRepository;
    private final SaleProductRepository saleProductRepository;
    private final NotificationService notificationService;

    @Transactional
    public SaleResponse createSale(SaleRequest request) {

        User currentUser = securityService.getCurrentUser();


        Sale sale = new Sale();
        sale.setManager(currentUser);

        Sale saved = saleRepository.save(sale);

        List<SaleProduct> products = request.getProducts().stream().map(item -> {

            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));

            if (item.getQuantity() <= 0) {
                throw new RuntimeException("Invalid quantity");
            }

            if (product.getQuantity() < item.getQuantity()) {
                throw new RuntimeException(
                        "Not enough product in stock: " + product.getName()
                );
            }

            product.setQuantity(product.getQuantity() - item.getQuantity());

            SaleProduct saleProduct = new SaleProduct();
            saleProduct.setSale(saved);
            saleProduct.setProduct(product);
            saleProduct.setQuantity(item.getQuantity());
            saleProduct.setSalePrice(item.getPrice());

            if (product.getQuantity() < product.getMinimumAcceptableQuantity()) {
                if (product.getQuantity() == 0) {
                    notificationService.createNotification("Product " + product.getName() + " is out of stock!", currentUser);
                }
                else notificationService.createNotification("Product " + product.getName() + " has minimum acceptable quantity!", currentUser);
            }

            return saleProductRepository.save(saleProduct);

        }).toList();


        return SaleMapper.toResponse(saved);
    }

    public List<SaleResponse> getAll() {
        return saleRepository.findAll()
                .stream()
                .map(SaleMapper::toResponse)
                .toList();
    }

    public SaleResponse getById(Long id) {
        Sale sale = saleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Sale not found"));

        return SaleMapper.toResponse(sale);
    }

    @Transactional(readOnly = true)
    public SalesReportResponse getReport(SalesReportRequest request) {

        if (request.getStartDate().isAfter(request.getEndDate())) {
            throw new RuntimeException("Start date cannot be after end date");
        }

        List<Sale> sales = saleRepository.findByCreatedAtBetween(
                request.getStartDate(),
                request.getEndDate()
        );

        BigDecimal totalRevenue = BigDecimal.ZERO;
        int totalItems = 0;

        for (Sale sale : sales) {

            List<SaleProduct> items = saleProductRepository.findBySaleId(sale.getId());

            for (SaleProduct item : items) {

                totalRevenue = totalRevenue.add(item.getSalePrice()
                        .multiply(BigDecimal.valueOf(item.getQuantity())));

                totalItems += item.getQuantity();
            }
        }

        SalesReportResponse response = new SalesReportResponse();
        response.setTotalRevenue(totalRevenue);
        response.setTotalProductsSold(totalItems);
        response.setTotalSales(sales.size());
        response.setSales(
                sales.stream()
                        .map(SaleMapper::toResponse)
                        .toList()
        );

        return response;
    }
}
