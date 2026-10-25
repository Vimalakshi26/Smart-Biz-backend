package smartbiz.supplier.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import smartbiz.supplier.dto.SupplierRequest;
import smartbiz.supplier.dto.SupplierResponse;
import smartbiz.supplier.entity.Supplier;
import smartbiz.supplier.exception.DuplicateSupplierException;
import smartbiz.supplier.exception.SupplierNotFoundException;
import smartbiz.supplier.repository.SupplierRepository;

@Service
@Transactional
public class SupplierServiceImpl implements SupplierService {

    private final SupplierRepository supplierRepository;

    public SupplierServiceImpl(SupplierRepository supplierRepository) {
        this.supplierRepository = supplierRepository;
    }

    @Override
    public SupplierResponse createSupplier(SupplierRequest request) {

        String phone = request.getPhone().trim();
        String email = normalizeEmail(request.getEmail());

        if (supplierRepository.existsByPhone(phone)) {
            throw new DuplicateSupplierException("phone", phone);
        }

        if (email != null && supplierRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateSupplierException("email", email);
        }

        Supplier supplier = new Supplier();
        applyRequest(supplier, request, phone, email);

        return SupplierResponse.fromEntity(supplierRepository.save(supplier));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SupplierResponse> getAllSuppliers(int page, int size, String search,
                                                  String sortBy, String direction,
                                                  boolean includeInactive) {

        String term = (search == null || search.isBlank()) ? null : search.trim();

        Sort.Direction sortDirection = direction.equalsIgnoreCase("desc")
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;

        PageRequest pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));

        return supplierRepository.search(term, includeInactive, pageable)
                .map(SupplierResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public SupplierResponse getSupplierById(Long id) {

        return SupplierResponse.fromEntity(findOrThrow(id));
    }

    @Override
    public SupplierResponse updateSupplier(Long id, SupplierRequest request) {

        Supplier supplier = findOrThrow(id);

        String phone = request.getPhone().trim();
        String email = normalizeEmail(request.getEmail());

        if (supplierRepository.existsByPhoneAndIdNot(phone, id)) {
            throw new DuplicateSupplierException("phone", phone);
        }

        if (email != null && supplierRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new DuplicateSupplierException("email", email);
        }

        applyRequest(supplier, request, phone, email);

        return SupplierResponse.fromEntity(supplierRepository.save(supplier));
    }

    @Override
    public void deactivateSupplier(Long id) {

        Supplier supplier = findOrThrow(id);

        supplier.setActive(false);
        supplierRepository.save(supplier);
    }

    @Override
    public SupplierResponse activateSupplier(Long id) {

        Supplier supplier = findOrThrow(id);

        supplier.setActive(true);

        return SupplierResponse.fromEntity(supplierRepository.save(supplier));
    }

    private Supplier findOrThrow(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new SupplierNotFoundException(id));
    }

    private void applyRequest(Supplier supplier, SupplierRequest request,
                              String phone, String email) {

        supplier.setName(request.getName().trim());
        supplier.setContactPerson(blankToNull(request.getContactPerson()));
        supplier.setPhone(phone);
        supplier.setEmail(email);
        supplier.setAddress(blankToNull(request.getAddress()));

        String gstin = blankToNull(request.getGstin());
        supplier.setGstin(gstin == null ? null : gstin.toUpperCase());
    }

    private String normalizeEmail(String email) {
        String value = blankToNull(email);
        return value == null ? null : value.toLowerCase();
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}