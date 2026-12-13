package com.projet.parking.mapper;

import com.projet.parking.dto.response.TarifConfigResponse;
import com.projet.parking.entity.TarifConfig;
import org.springframework.stereotype.Component;

@Component
public class TarifConfigMapper {
    public TarifConfigResponse toResponse(TarifConfig t) {
        TarifConfigResponse r = new TarifConfigResponse();
        r.setTarifHoraireBase(t.getTarifHoraireBase());
        r.setMajorationVipPourcent(t.getMajorationVipPourcent());
        r.setReductionAbonnePourcent(t.getReductionAbonnePourcent());
        r.setForfaitJournalierMontant(t.getForfaitJournalierMontant());
        r.setMajorationDepassementPourcent(t.getMajorationDepassementPourcent());
        return r;
    }
}
