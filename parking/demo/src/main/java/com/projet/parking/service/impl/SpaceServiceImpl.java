package com.projet.parking.service.impl;

import com.projet.parking.dto.request.SpaceRequest;
import com.projet.parking.dto.response.OccupancyResponse;
import com.projet.parking.dto.response.SpaceResponse;
import com.projet.parking.entity.ParkingSpace;
import com.projet.parking.entity.SpaceStatus;
import com.projet.parking.entity.SpaceType;
import com.projet.parking.exception.ConflictException;
import com.projet.parking.exception.InvalidOperationException;
import com.projet.parking.exception.ResourceNotFoundException;
import com.projet.parking.mapper.SpaceMapper;
import com.projet.parking.repository.ParkingSpaceRepository;
import com.projet.parking.service.SpaceService;
import com.projet.parking.util.SpaceSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class SpaceServiceImpl implements SpaceService {

    private final ParkingSpaceRepository spaceRepository;
    private final SpaceMapper mapper;

    public SpaceServiceImpl(ParkingSpaceRepository spaceRepository, SpaceMapper mapper) {
        this.spaceRepository = spaceRepository;
        this.mapper = mapper;
    }

    @Override
    public SpaceResponse create(SpaceRequest request) {
        spaceRepository.findByNumeroIgnoreCase(request.getNumero()).ifPresent(s -> {
            throw new ConflictException("Une place avec ce numero existe deja");
        });
        ParkingSpace space = new ParkingSpace();
        space.setNumero(request.getNumero());
        space.setZone(request.getZone());
        space.setType(request.getType());
        space.setStatut(SpaceStatus.LIBRE);
        return mapper.toResponse(spaceRepository.save(space));
    }

    @Override
    public SpaceResponse update(Long id, SpaceRequest request) {
        ParkingSpace space = findOrThrow(id);
        space.setNumero(request.getNumero());
        space.setZone(request.getZone());
        space.setType(request.getType());
        return mapper.toResponse(spaceRepository.save(space));
    }

    @Override
    @Transactional(readOnly = true)
    public SpaceResponse getById(Long id) {
        return mapper.toResponse(findOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SpaceResponse> search(SpaceStatus statut, SpaceType type, String zone, Pageable pageable) {
        Specification<ParkingSpace> spec = Specification.allOf(
                SpaceSpecifications.withStatut(statut),
                SpaceSpecifications.withType(type),
                SpaceSpecifications.withZone(zone));
        return spaceRepository.findAll(spec, pageable).map(mapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SpaceResponse> listAll() {
        return spaceRepository.findAll().stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SpaceResponse> available(SpaceType type) {
        List<ParkingSpace> spaces = (type == null)
                ? spaceRepository.findByStatut(SpaceStatus.LIBRE, Pageable.unpaged()).getContent()
                : spaceRepository.findByStatutAndType(SpaceStatus.LIBRE, type);
        return spaces.stream().map(mapper::toResponse).toList();
    }

    @Override
    public void delete(Long id) {
        ParkingSpace space = findOrThrow(id);
        if (space.getStatut() == SpaceStatus.OCCUPEE || space.getStatut() == SpaceStatus.RESERVEE) {
            throw new InvalidOperationException("Impossible de supprimer une place occupee ou reservee");
        }
        spaceRepository.delete(space);
    }

    @Override
    public void setHorsService(Long id, boolean horsService) {
        ParkingSpace space = findOrThrow(id);
        if (horsService) {
            if (space.getStatut() == SpaceStatus.OCCUPEE) {
                throw new InvalidOperationException("Impossible de mettre hors service une place actuellement occupee");
            }
            space.setStatut(SpaceStatus.HORS_SERVICE);
        } else {
            space.setStatut(SpaceStatus.LIBRE);
        }
        spaceRepository.save(space);
    }

    @Override
    @Transactional(readOnly = true)
    public OccupancyResponse occupancy() {
        long total = spaceRepository.count();
        long libres = spaceRepository.countByStatut(SpaceStatus.LIBRE);
        long occupees = spaceRepository.countByStatut(SpaceStatus.OCCUPEE);
        long reservees = spaceRepository.countByStatut(SpaceStatus.RESERVEE);
        long horsService = spaceRepository.countByStatut(SpaceStatus.HORS_SERVICE);

        Map<String, Long> parType = new LinkedHashMap<>();
        for (SpaceType t : SpaceType.values()) {
            parType.put(t.name(), spaceRepository.countByType(t));
        }
        Map<String, Long> parZone = new LinkedHashMap<>();
        for (ParkingSpace s : spaceRepository.findAll()) {
            parZone.merge(s.getZone(), 1L, Long::sum);
        }

        OccupancyResponse r = new OccupancyResponse();
        r.setTotalPlaces(total);
        r.setPlacesLibres(libres);
        r.setPlacesOccupees(occupees);
        r.setPlacesReservees(reservees);
        r.setPlacesHorsService(horsService);
        r.setTauxOccupationPourcent(total == 0 ? 0 : Math.round((occupees + reservees) * 10000.0 / total) / 100.0);
        r.setParType(parType);
        r.setParZone(parZone);
        return r;
    }

    private ParkingSpace findOrThrow(Long id) {
        return spaceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Place introuvable : " + id));
    }
}
