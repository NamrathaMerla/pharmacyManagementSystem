package com.capg.pharma.catalogservice.service;

import com.capg.pharma.catalogservice.dto.MedicineRequest;
import com.capg.pharma.catalogservice.dto.MedicineResponse;
import com.capg.pharma.catalogservice.entity.Category;
import com.capg.pharma.catalogservice.entity.Medicine;
import com.capg.pharma.catalogservice.exception.CategoryNotFoundException;
import com.capg.pharma.catalogservice.exception.MedicineNotFoundException;
import com.capg.pharma.catalogservice.repository.CategoryRepository;
import com.capg.pharma.catalogservice.repository.MedicineRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/*
 * MedicineService Class
 *
 * Business logic service for medicine catalog operations.
 * Handles CRUD operations for medicines, name-based search,
 * and low-stock reporting. Category validation is performed
 * on create and update operations.
 *
 * Created By: Namratha
 * Date: 30-03-2026
 */
@Service
public class MedicineService {

    private final MedicineRepository medicineRepo;
    private final CategoryRepository categoryRepo;

    /* Method: MedicineService (constructor)
     * Description: Injects the medicine and category repositories.
     * @param medicineRepo - repository for medicine persistence
     * @param categoryRepo - repository for category lookups
     */
    public MedicineService(MedicineRepository medicineRepo, CategoryRepository categoryRepo) {
        this.medicineRepo = medicineRepo;
        this.categoryRepo = categoryRepo;
    }

    /* Method: getAll
     * Description: Retrieves all medicines in the catalog.
     * @return list of all medicines as response DTOs
     */
    public List<MedicineResponse> getAll() {
        return medicineRepo.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    /* Method: getById
     * Description: Retrieves a single medicine by its primary key.
     * @param id - the medicine's primary key
     * @return the medicine as a response DTO
     * @throws MedicineNotFoundException if no medicine exists with the given ID
     */
    public MedicineResponse getById(Long id) {
        return toResponse(medicineRepo.findById(id)
                .orElseThrow(() -> new MedicineNotFoundException("Medicine not found with id: " + id)));
    }

    /* Method: search
     * Description: Searches medicines by name using a case-insensitive partial match.
     * @param name - the search term
     * @return list of matching medicines
     */
    public List<MedicineResponse> search(String name) {
        return medicineRepo.findByNameContainingIgnoreCase(name).stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    /* Method: create
     * Description: Creates a new medicine in the catalog.
     *              Validates the category ID if provided.
     * @param req - the medicine creation request
     * @return the created medicine as a response DTO
     * @throws CategoryNotFoundException if the specified categoryId does not exist
     */
    public MedicineResponse create(MedicineRequest req) {
        Medicine m = new Medicine();
        mapFields(m, req);
        return toResponse(medicineRepo.save(m));
    }

    /* Method: update
     * Description: Updates an existing medicine's details.
     *              Validates the category ID if provided.
     * @param id  - the medicine's primary key
     * @param req - the update request
     * @return the updated medicine as a response DTO
     * @throws MedicineNotFoundException if no medicine exists with the given ID
     * @throws CategoryNotFoundException if the specified categoryId does not exist
     */
    public MedicineResponse update(Long id, MedicineRequest req) {
        Medicine m = medicineRepo.findById(id)
                .orElseThrow(() -> new MedicineNotFoundException("Medicine not found with id: " + id));
        mapFields(m, req);
        return toResponse(medicineRepo.save(m));
    }

    /* Method: delete
     * Description: Deletes a medicine from the catalog by its ID.
     * @param id - the medicine's primary key
     * @throws MedicineNotFoundException if no medicine exists with the given ID
     */
    public void delete(Long id) {
        if (!medicineRepo.existsById(id)) {
            throw new MedicineNotFoundException("Medicine not found with id: " + id);
        }
        medicineRepo.deleteById(id);
    }

    /* Method: getLowStockCount
     * Description: Returns the count of medicines with stock at or below 10 units.
     * @return count of low-stock medicines
     */
    public long getLowStockCount() {
        return medicineRepo.countLowStock();
    }

    /* Method: getLowStockMedicines
     * Description: Returns all medicines with stock at or below 10 units.
     * @return list of low-stock medicines as response DTOs
     */
    public List<MedicineResponse> getLowStockMedicines() {
        return medicineRepo.findLowStockMedicines().stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    /* Method: mapFields
     * Description: Maps fields from a request DTO onto a Medicine entity.
     *              Resolves the category by ID if provided.
     * @param m   - the medicine entity to populate
     * @param req - the source request DTO
     * @throws CategoryNotFoundException if the categoryId is provided but not found
     */
    private void mapFields(Medicine m, MedicineRequest req) {
        m.setName(req.getName());
        m.setDescription(req.getDescription());
        m.setPrice(req.getPrice());
        m.setStockQuantity(req.getStockQuantity());
        m.setRequiresPrescription(req.isRequiresPrescription());
        m.setExpiryDate(req.getExpiryDate());
        if (req.getCategoryId() != null) {
            Category cat = categoryRepo.findById(req.getCategoryId())
                    .orElseThrow(() -> new CategoryNotFoundException("Category not found with id: " + req.getCategoryId()));
            m.setCategory(cat);
        }
    }

    /* Method: toResponse
     * Description: Converts a Medicine entity to a MedicineResponse DTO.
     * @param m - the medicine entity
     * @return the response DTO
     */
    private MedicineResponse toResponse(Medicine m) {
        MedicineResponse r = new MedicineResponse();
        r.setId(m.getId());
        r.setName(m.getName());
        r.setDescription(m.getDescription());
        r.setPrice(m.getPrice());
        r.setStockQuantity(m.getStockQuantity());
        r.setRequiresPrescription(m.isRequiresPrescription());
        r.setExpiryDate(m.getExpiryDate());
        if (m.getCategory() != null) r.setCategoryName(m.getCategory().getName());
        return r;
    }
}
