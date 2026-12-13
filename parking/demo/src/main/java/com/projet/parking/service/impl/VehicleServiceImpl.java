package com.projet.parking.service.impl;

import com.projet.parking.dto.request.VehicleRequest;
import com.projet.parking.dto.response.VehicleResponse;
import com.projet.parking.entity.ParkingUser;
import com.projet.parking.entity.Vehicle;
import com.projet.parking.exception.ConflictException;
import com.projet.parking.exception.ResourceNotFoundException;
import com.projet.parking.mapper.VehicleMapper;
import com.projet.parking.repository.ParkingUserRepository;
import com.projet.parking.repository.VehicleRepository;
import com.projet.parking.service.VehicleService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class VehicleServiceImpl implements VehicleService {

    private final VehicleRepository vehicleRepository;
    private final ParkingUserRepository userRepository;
    private final VehicleMapper mapper;

    public VehicleServiceImpl(VehicleRepository vehicleRepository, ParkingUserRepository userRepository, VehicleMapper mapper) {
        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
        this.mapper = mapper;
    }

    @Override
    public VehicleResponse create(VehicleRequest request) {
        vehicleRepository.findByImmatriculationIgnoreCase(request.getImmatriculation()).ifPresent(v -> {
            throw new ConflictException("Un vehicule avec cette immatriculation existe deja");
        });
        Vehicle vehicle = new Vehicle();
        apply(vehicle, request);
        return mapper.toResponse(vehicleRepository.save(vehicle));
    }

    @Override
    public VehicleResponse update(Long id, VehicleRequest request) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule introuvable : " + id));
        apply(vehicle, request);
        return mapper.toResponse(vehicleRepository.save(vehicle));
    }

    @Override
    @Transactional(readOnly = true)
    public VehicleResponse getById(Long id) {
        return mapper.toResponse(vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule introuvable : " + id)));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<VehicleResponse> search(String immatriculation, Pageable pageable) {
        Page<Vehicle> page = (immatriculation == null || immatriculation.isBlank())
                ? vehicleRepository.findAll(pageable)
                : vehicleRepository.findByImmatriculationContainingIgnoreCase(immatriculation, pageable);
        return page.map(mapper::toResponse);
    }

    @Override
    public void delete(Long id) {
        if (!vehicleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vehicule introuvable : " + id);
        }
        vehicleRepository.deleteById(id);
    }

    private void apply(Vehicle vehicle, VehicleRequest request) {
        ParkingUser owner = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable : " + request.getUserId()));
        vehicle.setImmatriculation(request.getImmatriculation());
        vehicle.setMarque(request.getMarque());
        vehicle.setModele(request.getModele());
        vehicle.setTypeVehicule(request.getTypeVehicule());
        vehicle.setProprietaire(owner);
    }
}
