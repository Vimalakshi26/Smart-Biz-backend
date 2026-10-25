package smartbiz.supplier.service;

import org.springframework.data.domain.Page;

import smartbiz.supplier.dto.SupplierRequest;
import smartbiz.supplier.dto.SupplierResponse;

public interface SupplierService {

    SupplierResponse createSupplier(SupplierRequest request);

    Page<SupplierResponse> getAllSuppliers(int page, int size, String search,
                                           String sortBy, String direction,
                                           boolean includeInactive);

    SupplierResponse getSupplierById(Long id);

    SupplierResponse updateSupplier(Long id, SupplierRequest request);

    void deactivateSupplier(Long id);

    SupplierResponse activateSupplier(Long id);
}