package com.projet.parking.exception;

/** Conflit avec l'etat existant du systeme (409) — ex: place deja reservee sur ce creneau. */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
