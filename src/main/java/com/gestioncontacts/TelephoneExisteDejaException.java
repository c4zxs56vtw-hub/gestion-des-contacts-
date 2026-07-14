package com.gestioncontacts;

/**
 * Exception levée lorsqu'on tente d'ajouter ou de modifier
 * un contact avec un numéro de téléphone déjà utilisé par un autre contact.
 */
public class TelephoneExisteDejaException extends Exception {

    public TelephoneExisteDejaException(String telephone) {
        super("Le numéro de téléphone \"" + telephone + "\" est déjà utilisé par un autre contact.");
    }
}
