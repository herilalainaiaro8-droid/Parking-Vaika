package com.projet.parking.service;

import com.projet.parking.dto.request.UserRequest;
import com.projet.parking.dto.response.UserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {
    UserResponse create(UserRequest request);
    UserResponse update(Long id, UserRequest request);
    UserResponse getById(Long id);
    Page<UserResponse> search(String nom, Pageable pageable);
    void delete(Long id);
}
