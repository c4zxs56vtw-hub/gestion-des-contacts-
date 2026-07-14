package com.gestioncontacts;

/**
 * Exception levée lorsqu'on cherche un contact par son id
 * et qu'aucun contact ne correspond.
 */
public class ContactIntrouvableException extends Exception {

    public ContactIntrouvableException(int id) {
        super("Aucun contact trouvé avec l'id " + id + ".");
    }
}
