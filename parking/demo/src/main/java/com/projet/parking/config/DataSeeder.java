package com.projet.parking.config;

import com.projet.parking.entity.*;
import com.projet.parking.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Jeu de donnees de demonstration (places, utilisateurs, vehicules) charge
 * au demarrage si la base est vide. Permet de tester l'API et l'interface
 * Thymeleaf immediatement, sans devoir tout creer manuellement au prealable.
 */
@Configuration
public class DataSeeder {

    @Bean
    public CommandLineRunner seedDemoData(ParkingSpaceRepository spaceRepository,
                                           ParkingUserRepository userRepository,
                                           VehicleRepository vehicleRepository,
                                           TarifConfigRepository tarifConfigRepository) {
        return args -> {
            if (spaceRepository.count() == 0) {
                seedSpace(spaceRepository, "A1", "A", SpaceType.STANDARD);
                seedSpace(spaceRepository, "A2", "A", SpaceType.STANDARD);
                seedSpace(spaceRepository, "A3", "A", SpaceType.STANDARD);
                seedSpace(spaceRepository, "A4", "A", SpaceType.STANDARD);
                seedSpace(spaceRepository, "A5", "A", SpaceType.VIP);
                seedSpace(spaceRepository, "A6", "A", SpaceType.PMR);
                seedSpace(spaceRepository, "B1", "B", SpaceType.STANDARD);
                seedSpace(spaceRepository, "B2", "B", SpaceType.STANDARD);
                seedSpace(spaceRepository, "B3", "B", SpaceType.STANDARD);
                seedSpace(spaceRepository, "B4", "B", SpaceType.STANDARD);
                seedSpace(spaceRepository, "B5", "B", SpaceType.ABONNE);
                seedSpace(spaceRepository, "B6", "B", SpaceType.ABONNE);
                seedSpace(spaceRepository, "C1", "C", SpaceType.STANDARD);
                seedSpace(spaceRepository, "C2", "C", SpaceType.STANDARD);
                seedSpace(spaceRepository, "C3", "C", SpaceType.STANDARD);
                seedSpace(spaceRepository, "C4", "C", SpaceType.PMR);
            }

            if (userRepository.count() == 0) {
                ParkingUser rakoto = seedUser(userRepository, "Rakoto Jean", "rakoto.jean@exemple.mg", "0341234567", UserCategory.STANDARD);
                ParkingUser rasoa = seedUser(userRepository, "Rasoanirina Vola", "rasoa.vola@exemple.mg", "0331234567", UserCategory.VIP);
                ParkingUser andry = seedUser(userRepository, "Andriamampianina Tojo", "andry.tojo@exemple.mg", "0381234567", UserCategory.PMR);
                ParkingUser miora = seedUser(userRepository, "Ravaka Miora", "miora.ravaka@exemple.mg", "0321234567", UserCategory.STANDARD);

                if (vehicleRepository.count() == 0) {
                    seedVehicle(vehicleRepository, "3001-TBA", "Toyota", "Corolla", VehicleType.VOITURE, rakoto);
                    seedVehicle(vehicleRepository, "4022-TAA", "Mercedes", "Classe C", VehicleType.VOITURE, rasoa);
                    seedVehicle(vehicleRepository, "1099-TAB", "Renault", "Kangoo", VehicleType.UTILITAIRE, andry);
                    seedVehicle(vehicleRepository, "7788-TAC", "Yamaha", "NMAX", VehicleType.MOTO, miora);
                }
            }

            if (tarifConfigRepository.count() == 0) {
                tarifConfigRepository.save(new TarifConfig());
            }
        };
    }

    private void seedSpace(ParkingSpaceRepository repo, String numero, String zone, SpaceType type) {
        ParkingSpace space = new ParkingSpace();
        space.setNumero(numero);
        space.setZone(zone);
        space.setType(type);
        space.setStatut(SpaceStatus.LIBRE);
        repo.save(space);
    }

    private ParkingUser seedUser(ParkingUserRepository repo, String nom, String email, String telephone, UserCategory categorie) {
        ParkingUser user = new ParkingUser();
        user.setNom(nom);
        user.setEmail(email);
        user.setTelephone(telephone);
        user.setCategorie(categorie);
        return repo.save(user);
    }

    private void seedVehicle(VehicleRepository repo, String immatriculation, String marque, String modele,
                              VehicleType type, ParkingUser owner) {
        Vehicle vehicle = new Vehicle();
        vehicle.setImmatriculation(immatriculation);
        vehicle.setMarque(marque);
        vehicle.setModele(modele);
        vehicle.setTypeVehicule(type);
        vehicle.setProprietaire(owner);
        repo.save(vehicle);
    }
}
