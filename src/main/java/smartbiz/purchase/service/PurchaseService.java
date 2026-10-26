package smartbiz.purchase.service;

import org.springframework.data.domain.Page;

import smartbiz.purchase.dto.PurchaseRequest;
import smartbiz.purchase.dto.PurchaseResponse;
import smartbiz.purchase.dto.PurchaseSummaryResponse;
import smartbiz.purchase.entity.PurchaseStatus;

public interface PurchaseService {

    PurchaseResponse createPurchase(PurchaseRequest request);

    Page<PurchaseSummaryResponse> getAllPurchases(int page, int size, PurchaseStatus status,
                                                  Long supplierId, String search,
                                                  String sortBy, String direction);

    PurchaseResponse getPurchaseById(Long id);

    PurchaseResponse markOrdered(Long id);

    PurchaseResponse receivePurchase(Long id);

    PurchaseResponse cancelPurchase(Long id);
}