package com.black.blackincmegastore.core.service;



import com.black.blackincmegastore.core.dto.PageResult;

import java.util.List;
import java.util.Optional;

/**
 * Defines common application-service operations for creating, reading,
 * updating, deleting, and paging DTOs.
 *
 * @param <RequestDto> the input type used to create or update an entity
 * @param <Dto> the type returned to callers
 */
public interface BaseService<RequestDto, Dto> {

    Dto create(RequestDto request);

    Optional<Dto> findById(Long id);

    List<Dto> findAll();

    PageResult<Dto> findAll(int page, int size);

    Optional<Dto> update(Long id, RequestDto request);

    Optional<Dto> deleteById(Long id);
}
