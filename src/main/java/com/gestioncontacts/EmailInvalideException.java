package com.gestioncontacts;

/**
 * Exception levée lorsqu'un email ne respecte pas un format valide.
 */
public class EmailInvalideException extends Exception {

    public EmailInvalideException(String email) {
        super("L'email \"" + email + "\" n'a pas un format valide.");
    }
}
