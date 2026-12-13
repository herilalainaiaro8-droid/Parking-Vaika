package com.projet.parking.exception;

/** Operation invalide au regard de l'etat actuel de la ressource (422). */
public class InvalidOperationException extends RuntimeException {
    public InvalidOperationException(String message) {
        super(message);
    }
}
