package com.fmi.cooking.recipes.service.impl;

import com.fmi.cooking.recipes.dao.UserRepository;
import com.fmi.cooking.recipes.dto.UserRequest;
import com.fmi.cooking.recipes.dto.UserResponse;
import com.fmi.cooking.recipes.entity.User;
import com.fmi.cooking.recipes.exception.DuplicateEntityException;
import com.fmi.cooking.recipes.exception.EntityNotFoundException;
import com.fmi.cooking.recipes.exception.InvalidArgumentException;
import com.fmi.cooking.recipes.exception.InvalidEntityActionException;
import com.fmi.cooking.recipes.mapping.UserMapper;
import com.fmi.cooking.recipes.service.UserService;
import com.fmi.cooking.recipes.util.AuthUtil;
import com.fmi.cooking.recipes.util.Constants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    private final UserMapper userMapper;

    private final AuthUtil authUtil;

    @Autowired
    public UserServiceImpl(UserRepository userRepository, UserMapper userMapper, AuthUtil authUtil) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.authUtil = authUtil;
    }

    @Override
    public Page<UserResponse> getUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(userMapper::toDTO);
    }

    @Override
    public UserResponse getUserById(Long id) {
        if (id == null) {
            throw new InvalidArgumentException(Constants.USER_ID_NULL);
        }

        return userRepository.findById(id).map(userMapper::toDTO).orElseThrow(() -> new EntityNotFoundException(String.format(Constants.USER_WITH_ID_NOT_FOUND, id)));
    }

    @Override
    public UserResponse getUserByUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new InvalidArgumentException(Constants.USERNAME_NULL_OR_BLANK);
        }

        return userRepository.findByUsername(username).map(userMapper::toDTO).orElseThrow(() -> new EntityNotFoundException(String.format(Constants.USER_WITH_USERNAME_NOT_FOUND, username)));
    }

    @Override
    public UserResponse createUser(UserRequest userRequest) {
        if (userRequest == null) {
            throw new InvalidArgumentException(Constants.USER_REQUEST_NULL);
        } else if (!authUtil.canCreateUsers()) {
            throw new InvalidEntityActionException(Constants.CANNOT_CREATE_USER);
        } else if (userRepository.existsByUsername(userRequest.username())) {
            throw new DuplicateEntityException(String.format(Constants.USER_ALREADY_EXISTS, userRequest.username()));
        }

        User user = userRepository.save(userMapper.toEntity(userRequest));
        return userMapper.toDTO(user);
    }

    @Override
    public UserResponse updateUser(Long id, UserRequest userRequest) {
        if (id == null) {
            throw new InvalidArgumentException(Constants.USER_ID_NULL);
        } else if (userRequest == null) {
            throw new InvalidArgumentException(Constants.USER_REQUEST_NULL);
        }

        User user = userRepository.findById(id).orElseThrow(() -> new EntityNotFoundException(String.format(Constants.USER_WITH_ID_NOT_FOUND, id)));
        if (!authUtil.canEditUsers(user)) {
            throw new InvalidEntityActionException(Constants.CANNOT_EDIT_ADMIN);
        } else if (!user.getUsername().equals(userRequest.username()) && userRepository.existsByUsername(userRequest.username())) {
            throw new DuplicateEntityException(String.format(Constants.USER_ALREADY_EXISTS, userRequest.username()));
        }

        userRepository.save(userMapper.updateEntity(userRequest, user));
        return userMapper.toDTO(user);
    }

    @Override
    public void deleteUser(Long id) {
        if (id == null) {
            throw new InvalidArgumentException(Constants.USER_ID_NULL);
        }

        User user = userRepository.findById(id).orElseThrow(() -> new EntityNotFoundException(String.format(Constants.USER_WITH_ID_NOT_FOUND, id)));
        if (!authUtil.canDeleteUsers(user)) {
            throw new InvalidEntityActionException(Constants.CANNOT_DELETE_ADMIN);
        }

        userRepository.deleteById(id);
    }
}
