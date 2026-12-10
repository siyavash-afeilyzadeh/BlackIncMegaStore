package com.black.blackincmegastore.users.service;

import com.black.blackincmegastore.core.service.BaseService;
import com.black.blackincmegastore.users.dto.ProfileDto;
import com.black.blackincmegastore.users.dto.ProfileRequest;
import com.black.blackincmegastore.users.dto.UserDto;
import com.black.blackincmegastore.users.dto.UserRequest;

import java.util.Optional;

/**
 * Defines business operations for users and their profiles.
 */
public interface UserService extends BaseService<UserRequest, UserDto> {

    // Finds the profile associated with the specified user.
    Optional<ProfileDto> findProfile(Long userId);

    // Creates or updates the profile associated with the specified user.
    Optional<ProfileDto> saveProfile(Long userId, ProfileRequest request);

}
