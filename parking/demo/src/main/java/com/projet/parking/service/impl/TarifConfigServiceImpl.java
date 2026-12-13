package com.projet.parking.service.impl;

import com.projet.parking.dto.request.TarifConfigRequest;
import com.projet.parking.dto.response.TarifConfigResponse;
import com.projet.parking.entity.TarifConfig;
import com.projet.parking.mapper.TarifConfigMapper;
import com.projet.parking.repository.TarifConfigRepository;
import com.projet.parking.service.TarifConfigService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TarifConfigServiceImpl implements TarifConfigService {

    private final TarifConfigRepository repository;
    private final TarifConfigMapper mapper;

    public TarifConfigServiceImpl(TarifConfigRepository repository, TarifConfigMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public TarifConfigResponse get() {
        return mapper.toResponse(loadOrCreate());
    }

    @Override
    public TarifConfigResponse update(TarifConfigRequest request) {
        TarifConfig config = loadOrCreate();
        config.setTarifHoraireBase(request.getTarifHoraireBase());
        config.setMajorationVipPourcent(request.getMajorationVipPourcent());
        config.setReductionAbonnePourcent(request.getReductionAbonnePourcent());
        config.setForfaitJournalierMontant(request.getForfaitJournalierMontant());
        config.setMajorationDepassementPourcent(request.getMajorationDepassementPourcent());
        return mapper.toResponse(repository.save(config));
    }

    private TarifConfig loadOrCreate() {
        return repository.findById(1L).orElseGet(() -> repository.save(new TarifConfig()));
    }
}
