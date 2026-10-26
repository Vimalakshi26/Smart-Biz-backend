package smartbiz.sales.service;

import java.time.LocalDate;

import org.springframework.data.domain.Page;

import smartbiz.sales.dto.SaleRequest;
import smartbiz.sales.dto.SaleResponse;
import smartbiz.sales.dto.SaleSummaryResponse;
import smartbiz.sales.entity.SaleStatus;

public interface SaleService {

    SaleResponse createSale(SaleRequest request);

    Page<SaleSummaryResponse> getAllSales(int page, int size, SaleStatus status,
                                          Long customerId, LocalDate fromDate, LocalDate toDate,
                                          String search, String sortBy, String direction);

    SaleResponse getSaleById(Long id);

    SaleResponse cancelSale(Long id);
}