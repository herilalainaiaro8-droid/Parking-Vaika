package com.projet.parking.service;

import com.projet.parking.dto.request.TarifConfigRequest;
import com.projet.parking.dto.response.TarifConfigResponse;

public interface TarifConfigService {
    TarifConfigResponse get();
    TarifConfigResponse update(TarifConfigRequest request);
}
