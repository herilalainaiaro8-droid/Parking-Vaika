package com.projet.parking.service.impl;

import com.projet.parking.dto.request.UserRequest;
import com.projet.parking.dto.response.UserResponse;
import com.projet.parking.entity.ParkingUser;
import com.projet.parking.exception.ConflictException;
import com.projet.parking.exception.ResourceNotFoundException;
import com.projet.parking.mapper.UserMapper;
import com.projet.parking.repository.ParkingUserRepository;
import com.projet.parking.repository.VehicleRepository;
import com.projet.parking.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final ParkingUserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final UserMapper mapper;

    public UserServiceImpl(ParkingUserRepository userRepository, VehicleRepository vehicleRepository, UserMapper mapper) {
        this.userRepository = userRepository;
        this.vehicleRepository = vehicleRepository;
        this.mapper = mapper;
    }

    @Override
    public UserResponse create(UserRequest request) {
        userRepository.findByEmailIgnoreCase(request.getEmail()).ifPresent(u -> {
            throw new ConflictException("Un utilisateur avec cet email existe deja");
        });
        ParkingUser user = new ParkingUser();
        apply(user, request);
        ParkingUser saved = userRepository.save(user);
        return toResponse(saved);
    }

    @Override
    public UserResponse update(Long id, UserRequest request) {
        ParkingUser user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable : " + id));
        apply(user, request);
        ParkingUser saved = userRepository.save(user);
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getById(Long id) {
        ParkingUser user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable : " + id));
        return toResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponse> search(String nom, Pageable pageable) {
        Page<ParkingUser> page = (nom == null || nom.isBlank())
                ? userRepository.findAll(pageable)
                : userRepository.findByNomContainingIgnoreCase(nom, pageable);
        return page.map(this::toResponse);
    }

    @Override
    public void delete(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("Utilisateur introuvable : " + id);
        }
        userRepository.deleteById(id);
    }

    private UserResponse toResponse(ParkingUser user) {
        long count = vehicleRepository.countByProprietaireId(user.getId());
        return mapper.toResponse(user, (int) count);
    }

    private void apply(ParkingUser user, UserRequest request) {
        user.setNom(request.getNom());
        user.setEmail(request.getEmail());
        user.setTelephone(request.getTelephone());
        user.setCategorie(request.getCategorie());
    }
}
