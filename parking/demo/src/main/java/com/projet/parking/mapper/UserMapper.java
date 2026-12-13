package com.projet.parking.mapper;

import com.projet.parking.dto.response.UserResponse;
import com.projet.parking.entity.ParkingUser;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public UserResponse toResponse(ParkingUser user, int nombreVehicules) {
        UserResponse r = new UserResponse();
        r.setId(user.getId());
        r.setNom(user.getNom());
        r.setEmail(user.getEmail());
        r.setTelephone(user.getTelephone());
        r.setCategorie(user.getCategorie());
        r.setNombreVehicules(nombreVehicules);
        return r;
    }
}
