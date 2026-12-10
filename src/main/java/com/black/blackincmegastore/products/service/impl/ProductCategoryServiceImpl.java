
package com.black.blackincmegastore.products.service.impl;

import com.black.blackincmegastore.core.dto.PageResult;
import com.black.blackincmegastore.products.dto.ProductCategoryDto;
import com.black.blackincmegastore.products.dto.ProductCategoryRequest;
import com.black.blackincmegastore.products.entity.ProductCategory;
import com.black.blackincmegastore.products.exception.CategoryInUseException;
import com.black.blackincmegastore.products.exception.CategoryNotFoundException;
import com.black.blackincmegastore.products.exception.DuplicateCategoryTitleException;
import com.black.blackincmegastore.products.exception.InvalidParentCategoryException;
import com.black.blackincmegastore.products.mapper.ProductCategoryMapper;
import com.black.blackincmegastore.products.repository.ProductCategoryRepository;
import com.black.blackincmegastore.products.repository.ProductRepository;
import com.black.blackincmegastore.products.service.ProductCategoryService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
/**
 * Implements product category management and hierarchy validation.
 */

@ApplicationScoped
public class ProductCategoryServiceImpl implements ProductCategoryService {

    // Repository used to persist and query product categories.
    @Inject
    private ProductCategoryRepository repository;

    // Repository used to query products by category.
    @Inject
    private ProductRepository productRepository;

    // Mapper used to convert product categories to and from DTOs.
    @Inject
    private ProductCategoryMapper mapper;

    @Transactional
    @Override
    // Creates a category after checking its title and parent.
    public ProductCategoryDto create(ProductCategoryRequest request) {

        checkTitleIsFree(request, null);

        ProductCategory parent = loadParent(request.parentId(), null);

        ProductCategory productCategory = mapper.toEntity(request);
        productCategory.setParentCategory(parent);

        return mapper.toDto(repository.save(productCategory));
    }

    @Transactional
    @Override
    // Looks up a category by its identifier.
    public Optional<ProductCategoryDto> findById(Long id) {
        return repository.findById(id).map(mapper::toDto);
    }

    @Transactional
    @Override
    // Returns all active product categories.
    public List<ProductCategoryDto> findAll() {
        return mapper.toDtoList(repository.findAll());
    }

    @Transactional
    @Override
    // Returns the direct child categories of the specified parent.
    public List<ProductCategoryDto> findSubCategories(Long parentId) {
        return mapper.toDtoList(repository.findSubCategories(parentId));
    }

    @Transactional
    @Override
    // Returns a page of active product categories.
    public PageResult<ProductCategoryDto> findAll(int page, int size) {
        return repository.findPage(page, size)
                .map(mapper::toDto);
    }

    @Transactional
    @Override
    // Updates a category after validating its title and parent.
    public Optional<ProductCategoryDto> update(
            Long id,
            ProductCategoryRequest request
    ) {
        return repository.findById(id)
                .map(productCategory -> {

                    checkTitleIsFree(request, id);

                    ProductCategory parent =
                            loadParent(request.parentId(), id);

                    mapper.updateEntity(request, productCategory);

                    productCategory.setParentCategory(parent);

                    return mapper.toDto(productCategory);
                });
    }

    @Transactional
    @Override
    // Deletes the category when it is not in use.
    public Optional<ProductCategoryDto> deleteById(Long id) {
        return repository.findById(id)
                .map(productCategory -> {

                    checkNotInUse(id);

                    repository.delete(productCategory);

                    return mapper.toDto(productCategory);
                });
    }

    // Ensures no other active category uses the requested title.
    private void checkTitleIsFree(
            ProductCategoryRequest request,
            Long currentId
    ) {
        repository.findByTitle(request.title())
                .ifPresent(productCategory -> {

                    if (currentId == null ||
                            !productCategory.getId().equals(currentId)) {

                        throw new DuplicateCategoryTitleException(
                                request.title()
                        );
                    }
                });
    }

    // Loads and validates the requested parent category.
    private ProductCategory loadParent(
            Long parentId,
            Long currentId
    ) {
        if (parentId == null) {
            return null;
        }

        if (currentId != null && parentId.equals(currentId)) {
            throw new InvalidParentCategoryException(
                    String.valueOf(parentId)
            );
        }

        ProductCategory parent = repository.findById(parentId)
                .orElseThrow(() ->
                        new CategoryNotFoundException("Category " + parentId)
                );

        if (currentId != null) {

            Set<Long> visited = new HashSet<>();
            ProductCategory ancestor = parent;

            while (ancestor != null) {

                Long ancestorId = ancestor.getId();

                if (currentId.equals(ancestorId)) {
                    throw new InvalidParentCategoryException(
                            String.valueOf(parentId)
                    );
                }

                if (!visited.add(ancestorId)) {
                    throw new InvalidParentCategoryException(
                            String.valueOf(parentId)
                    );
                }

                ancestor = ancestor.getParentCategory();
            }
        }

        return parent;
    }

    // Rejects category deletion while products or child categories remain.
    private void checkNotInUse(Long id) {

        long productCount = productRepository.countByCategory(id);
        long subCategoryCount = repository.countSubCategories(id);

        if (productCount > 0 || subCategoryCount > 0) {
            throw new CategoryInUseException(
                    "Category " + id + " is in use"
            );
        }
    }
}
